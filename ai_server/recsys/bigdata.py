"""
이벤트 집계 및 피처 스냅샷 / 가중치 학습

Fix 1: 로컬 ndjson → Redis Stream 기반으로 교체.
       REDIS_URL 없으면 로컬 ndjson 폴백(개발 환경).
Fix 6: interactions.csv 없으면 graceful error(크래시 방지).
       cron 스케줄은 recsys_ops.py에서 /train/weights 주기 호출로 관리.
"""
from __future__ import annotations

import json
import os
from collections import Counter, defaultdict
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Any

# Redis 선택적 임포트 (개발 환경은 없어도 동작)
try:
    import redis as _redis
    _REDIS_URL = os.getenv("REDIS_URL", "")
    _redis_client = _redis.from_url(_REDIS_URL, decode_responses=True) if _REDIS_URL else None
except ImportError:
    _redis_client = None

BASE_DIR    = Path(__file__).resolve().parent.parent
DATA_DIR    = BASE_DIR / "data"
EVENT_DIR   = DATA_DIR / "events"
FEATURE_DIR = DATA_DIR / "features"
MODEL_DIR   = DATA_DIR / "models"

for p in (EVENT_DIR, FEATURE_DIR, MODEL_DIR):
    p.mkdir(parents=True, exist_ok=True)

REDIS_STREAM_KEY    = "dailylog:events"
REDIS_MAXLEN        = 500_000           # 약 500K 이벤트 capped stream
REDIS_ACK_SET_KEY   = "dailylog:ack_keys"
REDIS_ACK_TTL_S     = 7 * 24 * 3600    # 7일 — 앱 재전송 안전 윈도우

# ndjson 폴백 환경 전용 — Redis 없이도 재시작 간 중복 방지
NDJSON_ACK_FILE     = EVENT_DIR / "_ack_keys.json"
NDJSON_ACK_MAX      = 50_000           # 최대 보관 키 수 (FIFO 롤링)

# Android 앱은 rec_ 접두사 포함 이름으로 전송 — 집계 시 정규화
ETYPE_NORM: dict[str, str] = {
    "rec_impression":  "impression",
    "rec_interaction": "interaction",
    "rec_rating":      "rating",
    "rec_completion":  "completion",
}


def _utc_now() -> datetime:
    return datetime.now(timezone.utc)


def _load_ndjson_acks() -> list[str]:
    """ndjson 폴백 ack 키 목록 로드 (재시작 간 중복 방지)."""
    if not NDJSON_ACK_FILE.exists():
        return []
    try:
        return json.loads(NDJSON_ACK_FILE.read_text(encoding="utf-8"))
    except Exception:
        return []


def _save_ndjson_acks(acks: list[str]) -> None:
    """ndjson ack 키 저장. NDJSON_ACK_MAX 초과 시 오래된 것부터 제거 (FIFO)."""
    try:
        trimmed = acks[-NDJSON_ACK_MAX:] if len(acks) > NDJSON_ACK_MAX else acks
        NDJSON_ACK_FILE.write_text(json.dumps(trimmed, ensure_ascii=False), encoding="utf-8")
    except Exception:
        pass


def _parse_iso(ts: str | None) -> datetime:
    if not ts:
        return _utc_now()
    try:
        v  = ts.replace("Z", "+00:00")
        dt = datetime.fromisoformat(v)
        if dt.tzinfo is None:
            dt = dt.replace(tzinfo=timezone.utc)
        return dt.astimezone(timezone.utc)
    except Exception:
        return _utc_now()


# ── Fix 1: 이벤트 저장 ─────────────────────────────────────────────────────────

def append_events(events: list[dict[str, Any]]) -> dict[str, Any]:
    """
    이벤트 저장. 응답: {inserted, skipped, failed, acked_keys}
    - inserted:   실제 새로 저장된 이벤트 수
    - skipped:    idempotency_key로 중복 판별되어 건너뛴 수
    - failed:     저장 실패 수
    - acked_keys: 처리 완료(insert or skip) idempotency_key 목록
    """
    inserted: int = 0
    skipped:  int = 0
    failed:   int = 0
    acked_keys: list[str] = []
    # ndjson 폴백 시 재시작 간 persistent dedupe + 배치 내 중복 방지
    _ndjson_acks_list: list[str] = []   # 파일 로드 (Redis 없을 때만 사용)
    _ndjson_acks_set:  set[str]  = set()

    for e in events:
        ikey       = (e.get("idempotency_key") or e.get("idempotencyKey") or "").strip()
        event_type = ETYPE_NORM.get(str(e.get("event_type", "unknown")),
                                    str(e.get("event_type", "unknown")))
        item_id    = e.get("item_id")
        ts         = _parse_iso(e.get("timestamp"))
        day        = ts.date().isoformat()

        row = {
            "idempotency_key": ikey,
            "timestamp":       ts.isoformat(),
            "event_type":      event_type,
            "item_id":         item_id or "",
            "user_key":        e.get("user_key") or "",
            "payload":         json.dumps(e.get("payload") or {}, ensure_ascii=False),
            "model_version":   e.get("model_version") or "",
        }

        # ── Redis 경로 ────────────────────────────────────────────────────────
        if _redis_client:
            try:
                # 중복 검사
                if ikey and _redis_client.sismember(REDIS_ACK_SET_KEY, ikey):
                    skipped += 1
                    acked_keys.append(ikey)
                    continue

                _redis_client.xadd(REDIS_STREAM_KEY, row, maxlen=REDIS_MAXLEN, approximate=True)

                if ikey:
                    _redis_client.sadd(REDIS_ACK_SET_KEY, ikey)
                    _redis_client.expire(REDIS_ACK_SET_KEY, REDIS_ACK_TTL_S)
                    acked_keys.append(ikey)

                inserted += 1
                continue
            except Exception:
                failed += 1
                continue  # Redis 실패 — 재시도를 위해 ack 안 함

        # ── 로컬 ndjson 폴백 ─────────────────────────────────────────────────
        # 첫 번째 ndjson 이벤트 처리 시 persistent ack 목록 로드 (lazy, 1회만)
        if not _ndjson_acks_set:
            _ndjson_acks_list = _load_ndjson_acks()
            _ndjson_acks_set.update(_ndjson_acks_list)

        if ikey and ikey in _ndjson_acks_set:
            skipped += 1
            acked_keys.append(ikey)
            continue

        try:
            path = EVENT_DIR / f"{day}.ndjson"
            with path.open("a", encoding="utf-8") as f:
                f.write(json.dumps(row, ensure_ascii=False) + "\n")
            if ikey:
                _ndjson_acks_list.append(ikey)
                _ndjson_acks_set.add(ikey)
                acked_keys.append(ikey)
            inserted += 1
        except Exception:
            failed += 1

    # ndjson 경로를 사용한 경우 ack 파일 갱신
    if _ndjson_acks_list and not _redis_client:
        _save_ndjson_acks(_ndjson_acks_list)

    return {"inserted": inserted, "skipped": skipped, "failed": failed, "acked_keys": acked_keys}


# ── Fix 1: 이벤트 읽기 ──────────────────────────────────────────────────────────

def _iter_recent_events(days: int = 30):
    since = _utc_now() - timedelta(days=days)

    # Redis Stream에서 읽기
    if _redis_client:
        try:
            since_ms = int(since.timestamp() * 1000)
            entries  = _redis_client.xrange(REDIS_STREAM_KEY, min=f"{since_ms}-0")
            for _msg_id, fields in entries:
                ts = _parse_iso(fields.get("timestamp"))
                if ts < since:
                    continue
                payload = {}
                try:
                    payload = json.loads(fields.get("payload") or "{}")
                except Exception:
                    pass
                yield {
                    "timestamp":     fields.get("timestamp"),
                    "event_type":    fields.get("event_type"),
                    "item_id":       fields.get("item_id") or None,
                    "user_key":      fields.get("user_key") or None,
                    "payload":       payload,
                    "model_version": fields.get("model_version") or None,
                }
            return
        except Exception:
            pass  # Redis 실패 시 파일 폴백

    # 로컬 ndjson 폴백
    for path in sorted(EVENT_DIR.glob("*.ndjson")):
        try:
            day = datetime.fromisoformat(path.stem).replace(tzinfo=timezone.utc)
        except Exception:
            continue
        if day < since:
            continue
        with path.open("r", encoding="utf-8") as f:
            for line in f:
                line = line.strip()
                if not line:
                    continue
                try:
                    obj = json.loads(line)
                except Exception:
                    continue
                ts = _parse_iso(obj.get("timestamp"))
                if ts >= since:
                    yield obj


# ── 피처 스냅샷 빌드 ───────────────────────────────────────────────────────────

def build_feature_snapshot(days: int = 30) -> dict[str, Any]:
    per_item     = defaultdict(lambda: {
        "impressions": 0, "interactions": 0, "completions": 0,
        "ratings": 0, "rating_sum": 0.0, "chosen": 0,
    })
    global_counts = Counter()

    for e in _iter_recent_events(days=days):
        et      = ETYPE_NORM.get(str(e.get("event_type", "unknown")), str(e.get("event_type", "unknown")))
        iid     = e.get("item_id")
        payload = e.get("payload") or {}
        global_counts[et] += 1

        if iid:
            rec = per_item[iid]
            if et == "impression":
                rec["impressions"] += 1
            elif et == "interaction":
                rec["interactions"] += 1
                if payload.get("action") == "chosen":
                    rec["chosen"] += 1
            elif et == "completion":
                rec["completions"] += 1
            elif et == "rating":
                rec["ratings"] += 1
                try:
                    rec["rating_sum"] += float(payload.get("rating", 0))
                except Exception:
                    pass

    item_features: dict[str, dict[str, Any]] = {}
    for iid, r in per_item.items():
        impressions  = max(r["impressions"], 1)
        interactions = max(r["interactions"], 1)
        ratings      = max(r["ratings"], 1)
        item_features[iid] = {
            "impressions":       r["impressions"],
            "interactions":      r["interactions"],
            "completions":       r["completions"],
            "ratings":           r["ratings"],
            "avg_rating":        round(r["rating_sum"] / ratings, 4) if r["ratings"] > 0 else None,
            "interaction_rate":  round(r["interactions"] / impressions, 6),
            "completion_rate":   round(r["completions"]  / impressions, 6),
            "chosen_rate":       round(r["chosen"] / interactions, 6),
        }

    snapshot = {
        "generated_at":  _utc_now().isoformat(),
        "window_days":   days,
        "event_counts":  dict(global_counts),
        "item_features": item_features,
    }
    out = FEATURE_DIR / "latest_features.json"
    out.write_text(json.dumps(snapshot, ensure_ascii=False, indent=2), encoding="utf-8")
    return snapshot


# ── 가중치 학습 ───────────────────────────────────────────────────────────────

def _clamp(x: float, lo: float, hi: float) -> float:
    return max(lo, min(hi, x))


def train_rank_weights(days: int = 30) -> dict[str, Any]:
    snap = build_feature_snapshot(days=days)
    ec   = snap.get("event_counts", {})
    total = float(sum(ec.values()))

    if total < 200:
        weights = {"personal": 0.35, "segment": 0.25, "context": 0.25, "diversity": 0.15}
        mode    = "cold_start"
    else:
        ir = float(ec.get("interaction", 0)) / max(float(ec.get("impression", 1)), 1.0)
        cr = float(ec.get("completion",  0)) / max(float(ec.get("impression", 1)), 1.0)
        rr = float(ec.get("rating",      0)) / max(float(ec.get("interaction", 1)), 1.0)

        personal  = _clamp(0.20 + 0.45 * ir,           0.20, 0.50)
        segment   = _clamp(0.15 + 0.35 * rr + 0.2 * cr, 0.15, 0.45)
        diversity = 0.15
        context   = _clamp(1.0 - personal - segment - diversity, 0.10, 0.40)

        s = personal + segment + context + diversity
        weights = {
            "personal":  round(personal  / s, 4),
            "segment":   round(segment   / s, 4),
            "context":   round(context   / s, 4),
            "diversity": round(diversity / s, 4),
        }
        mode = "heuristic_fit"

    artifact = {
        "model_version": f"ranker-{mode}-v1",
        "trained_at":    _utc_now().isoformat(),
        "window_days":   days,
        "event_total":   int(total),
        "weights":       weights,
    }
    out = MODEL_DIR / "ranker_weights.json"
    out.write_text(json.dumps(artifact, ensure_ascii=False, indent=2), encoding="utf-8")
    return artifact


def load_rank_weights(default: dict[str, float]) -> tuple[dict[str, float], str]:
    """Fix 2 연동: pipeline.rank()에서 호출. 파일 없으면 기본값 반환."""
    path = MODEL_DIR / "ranker_weights.json"
    if not path.exists():
        return default, "ranker-default-v1"
    try:
        obj = json.loads(path.read_text(encoding="utf-8"))
        w   = obj.get("weights", {})
        cand = {
            "personal":  float(w.get("personal",  default["personal"])),
            "segment":   float(w.get("segment",   default["segment"])),
            "context":   float(w.get("context",   default["context"])),
            "diversity": float(w.get("diversity", default["diversity"])),
        }
        s = sum(cand.values())
        if s <= 0:
            return default, "ranker-default-v1"
        norm = {k: round(v / s, 6) for k, v in cand.items()}
        return norm, str(obj.get("model_version", "ranker-custom-v1"))
    except Exception:
        return default, "ranker-default-v1"


def infra_stats() -> dict[str, Any]:
    event_files   = list(EVENT_DIR.glob("*.ndjson"))
    feature_file  = FEATURE_DIR / "latest_features.json"
    model_file    = MODEL_DIR   / "ranker_weights.json"
    redis_ok      = False
    redis_stream_len = 0
    if _redis_client:
        try:
            redis_stream_len = _redis_client.xlen(REDIS_STREAM_KEY)
            redis_ok = True
        except Exception:
            pass
    return {
        "storage_backend":       "redis" if _redis_client else "local_ndjson",
        "redis_ok":              redis_ok,
        "redis_stream_events":   redis_stream_len,
        "local_event_files":     len(event_files),
        "latest_feature_snapshot": feature_file.name if feature_file.exists() else None,
        "latest_model_artifact":   model_file.name   if model_file.exists()   else None,
    }
