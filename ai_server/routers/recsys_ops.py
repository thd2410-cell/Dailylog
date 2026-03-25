"""
/ai/recsys/* — 내부 운영 API

Fix 10: 내부 토큰 인증 (기존 유지) + 요청 rate limit (slowapi).
Fix 6:  /train/weights, /features/build 에 cron 주기 힌트 헤더 추가.
"""
from __future__ import annotations

import os
import time
from typing import Any

from fastapi import APIRouter, Header, HTTPException, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field

from recsys.bigdata import append_events, build_feature_snapshot, infra_stats, train_rank_weights
from recsys.offline_train import train as offline_train

router = APIRouter()

# ── 간이 rate limit (slowapi 없이 메모리 카운터로 구현) ───────────────────────
_CALL_LOG: dict[str, list[float]] = {}
_RATE_LIMITS = {
    "train":    (2,  3600),   # 1시간 최대 2회
    "features": (5,  3600),   # 1시간 최대 5회
    "ingest":   (60, 60),     # 1분 최대 60회
}

def _rate_check(key: str, window_s: float, max_calls: int) -> bool:
    now = time.time()
    log = _CALL_LOG.setdefault(key, [])
    _CALL_LOG[key] = [t for t in log if now - t < window_s]
    if len(_CALL_LOG[key]) >= max_calls:
        return False
    _CALL_LOG[key].append(now)
    return True


def _require_internal_token(x_internal_token: str | None):
    expected = os.getenv("AI_INTERNAL_TOKEN", "")
    if expected and x_internal_token != expected:
        raise HTTPException(status_code=401, detail="invalid internal token")


# ── 모델 ──────────────────────────────────────────────────────────────────────

class EventIn(BaseModel):
    idempotency_key: str | None = None   # 재전송 중복 방지 키
    timestamp:       str | None = None
    event_type:      str
    item_id:         str | None = None
    user_key:        str | None = None
    model_version:   str | None = None
    payload:         dict[str, Any] = Field(default_factory=dict)


class IngestReq(BaseModel):
    events: list[EventIn]


class BuildReq(BaseModel):
    days: int = 30


# ── 엔드포인트 ────────────────────────────────────────────────────────────────

@router.get("/stats")
def recsys_stats(x_internal_token: str | None = Header(default=None)):
    _require_internal_token(x_internal_token)
    return infra_stats()


@router.post("/events/ingest")
def recsys_ingest(req: IngestReq, x_internal_token: str | None = Header(default=None)):
    _require_internal_token(x_internal_token)
    if not _rate_check("ingest", 60, 60):
        raise HTTPException(status_code=429, detail="rate limit: max 60 ingest/min")
    payload = [e.model_dump() for e in req.events]
    return append_events(payload)


@router.post("/features/build")
def recsys_build_features(req: BuildReq, x_internal_token: str | None = Header(default=None)):
    _require_internal_token(x_internal_token)
    if not _rate_check("features", 3600, 5):
        raise HTTPException(status_code=429, detail="rate limit: max 5 builds/hour")
    days = max(1, min(req.days, 180))
    snap = build_feature_snapshot(days=days)
    return {
        "generated_at":  snap["generated_at"],
        "window_days":   snap["window_days"],
        "event_counts":  snap["event_counts"],
        "item_count":    len(snap["item_features"]),
        # Fix 6: cron 힌트 — 이 값을 Backend cron이 확인해서 주기 조정 가능
        "next_build_hint_hours": 6,
    }


@router.post("/train/weights")
def recsys_train_weights(req: BuildReq, x_internal_token: str | None = Header(default=None)):
    _require_internal_token(x_internal_token)
    if not _rate_check("train", 3600, 2):
        raise HTTPException(status_code=429, detail="rate limit: max 2 trains/hour")
    days   = max(1, min(req.days, 180))
    result = train_rank_weights(days=days)
    # Fix 6: cron 힌트
    result["next_train_hint_hours"] = 24
    return result


@router.post("/train/offline-recall")
def recsys_train_offline(x_internal_token: str | None = Header(default=None)):
    """offline_train: user_topk / item_sim 배치 학습"""
    _require_internal_token(x_internal_token)
    if not _rate_check("train", 3600, 2):
        raise HTTPException(status_code=429, detail="rate limit: max 2 trains/hour")
    try:
        result = offline_train()
        result["next_train_hint_hours"] = 24
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
