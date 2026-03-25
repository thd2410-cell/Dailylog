"""Offline Recall 학습(배치) 스크립트.

Fix 6: interactions.csv 없어도 크래시하지 않고 graceful 종료.
       cron 스케줄 지원: TRAIN_CRON_HOURS 환경변수로 주기 설정.

input:  interactions.csv  (user_key,item_id,event,ts)
        또는 Redis Stream (REDIS_URL 환경변수)
output:
  artifacts/user_topk.json : user_key -> [item_id, ...]  (implicit score 기반)
  artifacts/item_sim.json  : item_id  -> [similar_item_id, ...]  (co-occurrence)

사용:
  python -m recsys.offline_train             # 1회 실행
  python -m recsys.offline_train --watch     # TRAIN_CRON_HOURS마다 반복
"""
from __future__ import annotations

import argparse
import csv
import json
import logging
import os
import time
from collections import Counter, defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, List

log = logging.getLogger(__name__)
logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s — %(message)s")

ARTIFACT_DIR  = Path(os.getenv("RECSYS_ARTIFACT_DIR",  Path(__file__).parent / "artifacts"))
INPUT_CSV     = Path(os.getenv("RECSYS_INTERACTIONS_CSV", Path(__file__).parent / "data" / "interactions.csv"))
TRAIN_CRON_H  = float(os.getenv("TRAIN_CRON_HOURS", "24"))   # Fix 6: 기본 24시간

EVENT_WEIGHT = {
    "impression":      0.1,
    "click":           1.0,
    "save":            1.5,
    "complete":        3.0,
    "completion":      3.0,   # bigdata.py 정규화 후 alias
    "interaction":     1.0,   # rec_interaction 정규화 후 alias
    "rating_5":        3.0,
    "rating_4":        2.0,
    "rating_3":        1.0,
    "skip":           -0.5,
}

# Android 앱 이벤트 타입 정규화 (rec_ 접두사 제거)
_ETYPE_NORM: dict[str, str] = {
    "rec_impression":  "impression",
    "rec_interaction": "interaction",
    "rec_rating":      "rating",
    "rec_completion":  "completion",
}


def _safe_float(x: str) -> float:
    try:
        return float(x)
    except Exception:
        return 0.0


def _load_from_csv() -> tuple[dict, dict]:
    """Fix 6: 파일 없어도 빈 결과 반환. 크래시 없음."""
    ui: dict[str, Counter] = defaultdict(Counter)
    user_items: dict[str, list] = defaultdict(list)

    if not INPUT_CSV.exists():
        log.warning("interactions.csv 없음 (%s). 빈 artifact로 초기화.", INPUT_CSV)
        return {}, {}

    with open(INPUT_CSV, "r", encoding="utf-8") as f:
        reader = csv.DictReader(f)
        for row in reader:
            u = (row.get("user_key") or "").strip()
            i = (row.get("item_id")  or "").strip()
            e = (row.get("event")    or "impression").strip()
            if not u or not i:
                continue
            w = EVENT_WEIGHT.get(e, _safe_float(row.get("weight", "")) or 0.1)
            ui[u][i] += w
            if w > 0:
                user_items[u].append(i)

    return dict(ui), dict(user_items)


def _load_from_redis() -> tuple[dict, dict]:
    """Redis Stream에서 이벤트 로드 (REDIS_URL 있을 때)"""
    try:
        import redis as _redis
        url = os.getenv("REDIS_URL", "")
        if not url:
            return {}, {}
        r   = _redis.from_url(url, decode_responses=True)
        entries = r.xrange("dailylog:events")
    except Exception as exc:
        log.warning("Redis 로드 실패: %s", exc)
        return {}, {}

    ui: dict[str, Counter] = defaultdict(Counter)
    user_items: dict[str, list] = defaultdict(list)

    for _mid, fields in entries:
        u  = fields.get("user_key",  "")
        i  = fields.get("item_id",   "")
        et = _ETYPE_NORM.get(fields.get("event_type", "impression"), fields.get("event_type", "impression"))
        if not u or not i:
            continue
        try:
            payload = json.loads(fields.get("payload") or "{}")
        except Exception:
            payload = {}

        # event_type → weight 매핑
        if et == "rating":
            rating = int(payload.get("rating", 3))
            key    = f"rating_{min(rating, 5)}"
            w      = EVENT_WEIGHT.get(key, 1.0)
        else:
            w = EVENT_WEIGHT.get(et, 0.1)

        ui[u][i] += w
        if w > 0:
            user_items[u].append(i)

    return dict(ui), dict(user_items)


def train(topk_user: int = 200, topk_sim: int = 50) -> dict:
    ARTIFACT_DIR.mkdir(parents=True, exist_ok=True)

    # Redis 우선, 없으면 CSV
    ui, user_items = _load_from_redis()
    if not ui:
        ui, user_items = _load_from_csv()

    # Fix 6: 데이터 없어도 빈 artifact 저장 (크래시 방지)
    user_topk: dict[str, list] = {u: [i for i, _ in c.most_common(topk_user)] for u, c in ui.items()}

    co: dict[str, Counter] = defaultdict(Counter)
    for items in user_items.values():
        uniq = list(dict.fromkeys(items))
        for a in uniq:
            for b in uniq:
                if a != b:
                    co[a][b] += 1
    item_sim: dict[str, list] = {a: [b for b, _ in c.most_common(topk_sim)] for a, c in co.items()}

    (ARTIFACT_DIR / "user_topk.json").write_text(
        json.dumps(user_topk, ensure_ascii=False), encoding="utf-8"
    )
    (ARTIFACT_DIR / "item_sim.json").write_text(
        json.dumps(item_sim, ensure_ascii=False), encoding="utf-8"
    )

    result = {
        "trained_at":      datetime.now(timezone.utc).isoformat(),
        "users":           len(user_topk),
        "items_with_sim":  len(item_sim),
        "source":          "redis" if ui and os.getenv("REDIS_URL") else "csv",
    }
    log.info("offline train done: %s", result)
    return result


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--watch", action="store_true", help="TRAIN_CRON_HOURS마다 반복 실행")
    args = parser.parse_args()

    if args.watch:
        interval = TRAIN_CRON_H * 3600
        log.info("watch mode: %s시간마다 재학습", TRAIN_CRON_H)
        while True:
            try:
                train()
            except Exception as e:
                log.error("학습 실패 (계속 실행): %s", e)
            time.sleep(interval)
    else:
        print(json.dumps(train(), ensure_ascii=False))


if __name__ == "__main__":
    main()
