"""POST /ai/feedback/today
- 인사이트: 6축 웰니스(안정감/성취감/활력/유대감/즐거움/여유) percentile 계산
- 추천: Offline Recall → Online Rank → Bandit → A/B (3개 반환)
"""
from fastapi import APIRouter
from pydantic import BaseModel
from typing import Optional, Literal

from recsys.pipeline import recommend
from recsys.catalog import CATALOG_MAP

router = APIRouter()

NMIN = 200  # 세그먼트 비교 신뢰 최소 샘플 수

WELLNESS_AXES = [
    ("stability",   "안정감"),
    ("achievement", "성취감"),
    ("energy",      "활력"),
    ("connection",  "유대감"),
    ("joy",         "즐거움"),
    ("ease",        "여유"),
]

# 웰니스 축별 낮을 때 추천 전략 (recommendation reason hint)
WELLNESS_STRATEGY = {
    "stability":   "breathing_meditation",  # 호흡/명상
    "achievement": "small_goals",           # 작은 목표 달성
    "energy":      "light_exercise",        # 가벼운 운동
    "connection":  "social_contact",        # 지인 연락
    "joy":         "leisure_activity",      # 즐거운 활동
    "ease":        "rest_relaxation",       # 휴식/이완
}


class FeedbackReq(BaseModel):
    user_key: str
    date_local: str
    mood_vector: dict                      # 하위 호환 (3축)
    wellness_metrics: dict = {}           # 6축 웰니스 (신규)
    age_group: str = "20s"
    constraints: dict = {}
    recent_recs: list[dict] = []
    segment_stats: dict = {}
    segment_mood_population: dict = {}    # 6축 population 포함
    ab_variant: Optional[Literal["A", "B"]] = None


def _percentile(val: float, pop: list[float]) -> int:
    if not pop:
        return 50
    return int(sum(1 for v in pop if v < val) / len(pop) * 100)


def _statement(axis: str, axis_ko: str, pct: int, sample_n: int, age_group: str) -> str:
    if sample_n < NMIN:
        if pct <= 30:
            return f"오늘은 {axis_ko}이 조금 낮은 편이에요. 나를 위한 작은 회복 활동이 도움이 될 수 있어요."
        elif pct >= 70:
            return f"오늘 {axis_ko}이 좋은 상태예요. 이 에너지를 잘 이어가 보세요."
        else:
            return f"오늘 {axis_ko}은 평소와 비슷한 수준이에요. 꾸준한 기록이 패턴을 보여줄 거예요."

    prefix = f"같은 {age_group} 사용자들과 비교하면"
    if pct <= 20:
        return f"{prefix} 오늘 {axis_ko}이 낮은 편이에요. 잠깐이라도 자신을 챙겨보는 건 어떨까요?"
    elif pct <= 40:
        return f"{prefix} 오늘 {axis_ko}이 조금 낮은 편이에요."
    elif pct <= 60:
        return f"{prefix} 오늘 {axis_ko}은 비슷한 수준이에요."
    elif pct <= 80:
        return f"{prefix} 오늘 {axis_ko}이 높은 편이에요. 오늘 하루 잘 보내셨네요!"
    else:
        return f"{prefix} 오늘 {axis_ko}이 매우 높은 편이에요. 이런 날 기억해두면 좋겠어요."


@router.post("/today")
def feedback_today(req: FeedbackReq):
    pop = req.segment_mood_population or {}

    # ── 웰니스 지표 결정 (wellness_metrics 우선, 없으면 mood_vector에서 매핑) ──
    wm = req.wellness_metrics or {}
    if not wm and req.mood_vector:
        mv = req.mood_vector
        # 하위 호환: 3축 → 6축 변환
        def _norm(v: float) -> float:
            return max(0.0, min(1.0, (float(v) + 1.0) / 2.0))
        wm = {
            "stability":   _norm(mv.get("stability", 0.0)),
            "achievement": _norm(mv.get("satisfaction", 0.0)),
            "energy":      _norm(mv.get("vitality", 0.0)),
            "connection":  0.5,
            "joy":         _norm(mv.get("satisfaction", 0.0)),
            "ease":        _norm(mv.get("stability", 0.0)),
        }

    # ── 6축 percentile 계산 ──────────────────────────────────────────────────
    pct_map    = {}
    sample_map = {}
    for axis, _ in WELLNESS_AXES:
        axis_pop       = [float(v) for v in (pop.get(axis) or []) if v is not None]
        val            = float(wm.get(axis, 0.5))
        pct_map[axis]  = _percentile(val, axis_pop)
        sample_map[axis] = len(axis_pop)

    # 50에서 가장 멀리 떨어진 축 = 오늘의 핵심 지표
    metric     = max(pct_map, key=lambda k: abs(pct_map[k] - 50))
    percentile = pct_map[metric]
    sample_n   = sample_map[metric]
    axis_ko    = dict(WELLNESS_AXES).get(metric, metric)

    insight = {
        "metric":           metric,
        "percentile":       percentile,
        "sample_n":         sample_n,
        "statement":        _statement(metric, axis_ko, percentile, sample_n, req.age_group),
        "wellness_pct":     pct_map,    # 6축 전체 percentile
        # 하위 호환 3축
        "stability_pct":    pct_map.get("stability", 50),
        "vitality_pct":     pct_map.get("energy", 50),
        "satisfaction_pct": pct_map.get("joy", 50),
    }

    # ── 추천: mood_vector는 wellness → 3축 변환하여 기존 파이프라인 재사용 ────
    mv_for_rec = req.mood_vector or {
        "stability":    wm.get("stability", 0.5) * 2 - 1,
        "vitality":     wm.get("energy", 0.5)    * 2 - 1,
        "satisfaction": wm.get("joy", 0.5)       * 2 - 1,
    }

    # low_axes: percentile 40 미만인 웰니스 축 → 추천 전략 힌트
    low_axes = [ax for ax, _ in WELLNESS_AXES if pct_map.get(ax, 50) < 40]
    strategy_hint = WELLNESS_STRATEGY.get(low_axes[0], "") if low_axes else ""

    rec = recommend(
        user_key          = req.user_key,
        mood_vector       = mv_for_rec,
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
            "item_id":       iid,
            "title":         item.title          if item else "",
            "desc":          item.desc           if item else "",
            "category":      item.category       if item else "",
            "duration":      int(item.duration_bucket) if item else 0,
            "place":         item.place          if item else "any",
            "social":        item.social         if item else "any",
            "mood_target":   item.mood_target    if item else "",
            "score":         float(r.get("score", 0.0)),
            "rank":          i,
            "reason_code":   reason_code,
            "strategy_hint": strategy_hint if i == 1 else "",
        })

    # 상위 3개만 반환
    rec_items = rec_items[:3]

    exploration = {
        "ab_variant":   rec.get("ab_variant"),
        "candidates_n": int(rec.get("candidates_n", 0)),
        **(rec.get("bandit") or {}),
    }

    return {
        "insight":         insight,
        "recommendations": rec_items,
        "exploration":     exploration,
        "model_version":   "recsys-v3",
    }
