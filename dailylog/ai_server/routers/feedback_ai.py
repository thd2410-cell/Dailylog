"""POST /ai/feedback/today
- 인사이트: segment_mood_population으로 percentile 계산 (Backend 집계값 기반)
- 추천: Offline Recall → Online Rank → Bandit → A/B (Claude 미사용)

Fix 4: 의료/진단 표현 금지, sample_n 작을 때 문구 완화, 가장 극단값 축 선정 개선
"""
from fastapi import APIRouter
from pydantic import BaseModel
from typing import Optional, Literal

from recsys.pipeline import recommend
from recsys.catalog import CATALOG_MAP

router = APIRouter()

NMIN = 200  # 세그먼트 비교 신뢰 최소 샘플 수

class FeedbackReq(BaseModel):
    user_key: str
    date_local: str
    mood_vector: dict
    age_group: str = "20s"
    constraints: dict = {}
    recent_recs: list[dict] = []
    segment_stats: dict = {}
    segment_mood_population: dict = {}
    ab_variant: Optional[Literal["A", "B"]] = None


def _percentile(val: float, pop: list[float]) -> int:
    if not pop:
        return 50
    return int(sum(1 for v in pop if v < val) / len(pop) * 100)


def _statement(axis: str, pct: int, sample_n: int, age_group: str) -> str:
    """Fix 4: 의료/진단 표현 금지 + sample_n 기반 문구 완화"""
    axis_ko = {"stability": "평온·안정감", "vitality": "활력", "satisfaction": "만족감"}
    name = axis_ko.get(axis, axis)

    # sample_n 부족 시 세그먼트 비교 표현 자제 (Fix 4)
    if sample_n < NMIN:
        if pct <= 30:
            return f"오늘은 {name}이 조금 낮은 편이에요. 나를 위한 작은 회복 활동이 도움이 될 수 있어요."
        elif pct >= 70:
            return f"오늘 {name}이 좋은 상태예요. 이 에너지를 잘 이어가 보세요."
        else:
            return f"오늘 {name}은 평소와 비슷한 수준이에요. 꾸준한 기록이 패턴을 보여줄 거예요."

    # 충분한 샘플 — 세그먼트 비교 가능하되 의료 표현 배제 (Fix 4)
    prefix = f"같은 {age_group} 사용자들과 비교하면"
    if pct <= 20:
        return f"{prefix} 오늘 {name}이 낮은 편이에요. 잠깐이라도 자신을 챙겨보는 건 어떨까요?"
    elif pct <= 40:
        return f"{prefix} 오늘 {name}이 조금 낮은 편이에요."
    elif pct <= 60:
        return f"{prefix} 오늘 {name}은 비슷한 수준이에요."
    elif pct <= 80:
        return f"{prefix} 오늘 {name}이 높은 편이에요. 오늘 하루 잘 보내셨네요!"
    else:
        return f"{prefix} 오늘 {name}이 매우 높은 편이에요. 이런 날 기억해두면 좋겠어요."


@router.post("/today")
def feedback_today(req: FeedbackReq):
    pop = req.segment_mood_population or {}
    mv  = req.mood_vector or {}

    # ── 1) 3축 인사이트 계산 ──────────────────────────────────────────────────
    pct_map    = {}
    sample_map = {}
    for axis in ["stability", "vitality", "satisfaction"]:
        axis_pop       = [float(v) for v in (pop.get(axis) or []) if v is not None]
        pct_map[axis]  = _percentile(float(mv.get(axis, 0.0)), axis_pop)
        sample_map[axis] = len(axis_pop)

    # 50에서 가장 멀리 떨어진 축 = 오늘의 핵심 지표 (Fix 4: abs 기반 선정 유지)
    metric    = max(pct_map, key=lambda k: abs(pct_map[k] - 50))
    percentile = pct_map[metric]
    sample_n   = sample_map[metric]

    insight = {
        "metric":           metric,
        "percentile":       percentile,
        "sample_n":         sample_n,
        "statement":        _statement(metric, percentile, sample_n, req.age_group),
        "stability_pct":    pct_map["stability"],
        "vitality_pct":     pct_map["vitality"],
        "satisfaction_pct": pct_map["satisfaction"],
    }

    # ── 2) 추천: Recall → Rank → Bandit → A/B ────────────────────────────────
    rec = recommend(
        user_key          = req.user_key,
        mood_vector       = mv,
        constraints       = req.constraints or {},
        recent_recs       = req.recent_recs or [],
        segment_stats     = req.segment_stats or {},
        ab_variant        = req.ab_variant,
        ratio_b           = 0.5,
        target_candidates = 60,
        top_n             = 10,
    )

    rec_items = []
    for i, r in enumerate(rec.get("items", []) or [], start=1):
        iid  = r.get("item_id")
        item = CATALOG_MAP.get(iid)
        src  = (r.get("source") or "").lower()

        if r.get("bandit") == "explore":    reason_code = "bandit_explore"
        elif src == "offline_recall":       reason_code = "offline_recall"
        elif src == "content_primary":      reason_code = "mood_primary"
        elif src == "content_secondary":    reason_code = "mood_secondary"
        elif src == "segment_popular":      reason_code = "segment_popular"
        else:                               reason_code = "rank_top"

        rec_items.append({
            "item_id":     iid,
            "title":       item.title          if item else "",
            "desc":        item.desc           if item else "",
            "category":    item.category       if item else "",
            "duration":    int(item.duration_bucket) if item else 0,
            "place":       item.place          if item else "any",
            "social":      item.social         if item else "any",
            "mood_target": item.mood_target    if item else "",
            "score":       float(r.get("score", 0.0)),
            "rank":        i,
            "reason_code": reason_code,
        })

    exploration = {
        "ab_variant":   rec.get("ab_variant"),
        "candidates_n": int(rec.get("candidates_n", 0)),
        **(rec.get("bandit") or {}),
    }

    return {
        "insight":         insight,
        "recommendations": rec_items,
        "exploration":     exploration,
        "model_version":   "recsys-v2",
    }
