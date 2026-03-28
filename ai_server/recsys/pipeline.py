"""추천 파이프라인 v4
A/B 분기(정책 결정) → Recall(후보 생성) → Rank(점수 계산) → Thompson Sampling(탐색)

v4: 6축 wellness(stability/achievement/energy/connection/joy/ease) 구조로 전면 재작성.
    pipeline이 기대하는 Item 타입 = Activity (catalog.py의 Item 별칭).
    CATALOG_MAP_STR(문자열 키) 사용으로 item_id 타입 불일치 해소.
v5: 요일 기반 추천 컨텍스트 반영 (주말/평일 가중치 보정)
"""
from __future__ import annotations

import os
import random
from datetime import date, timedelta
from typing import Dict, List, Any, Optional
from collections import defaultdict

from .catalog import CATALOG, CATALOG_MAP_STR, Item
from .artifacts import load_user_topk
from .ab import assign_variant, Variant
from .bigdata import load_rank_weights

# ── 6축 웰니스 ─────────────────────────────────────────────────────────────────
WELLNESS_AXES = ["stability", "achievement", "energy", "connection", "joy", "ease"]

# ── 기본 가중치 (cold-start 또는 ranker_weights.json 없을 때) ─────────────────
DEFAULT_WEIGHTS = {"personal": 0.35, "segment": 0.25, "context": 0.25, "diversity": 0.15}

# ──────────────────────────────────────────────────────────────────────────────
# Helpers
# ──────────────────────────────────────────────────────────────────────────────

def _primary_secondary(wellness_scores: dict) -> tuple[str, str]:
    """6축 wellness_scores에서 가장 낮은 두 축을 반환 (primary=최저, secondary=2번째)"""
    scores = {k: float(wellness_scores.get(k, 0.5)) for k in WELLNESS_AXES}
    sorted_axes = sorted(scores, key=scores.get)
    return sorted_axes[0], sorted_axes[1]


def _ok(item: Item, constraints: dict) -> bool:
    time_budget = int(constraints.get("time_budget", 15))
    place_pref  = constraints.get("place", "any")
    social_pref = constraints.get("social", "any")
    if item.duration_bucket > time_budget:
        return False
    if place_pref != "any" and item.place != "any" and item.place != place_pref:
        return False
    if social_pref != "any" and item.social != "any" and item.social != social_pref:
        return False
    return True


def _day_of_week_bonus(item: "Item") -> float:
    """내일 요일에 따른 활동 적합도 보정 (일기는 오늘 작성, 활동은 내일 수행)"""
    tomorrow = date.today() + timedelta(days=1)
    is_weekend = tomorrow.weekday() >= 5  # 토(5), 일(6)
    is_friday  = tomorrow.weekday() == 4
    is_sunday  = tomorrow.weekday() == 6  # 내일이 월요일 전날

    if is_weekend or is_friday:
        # 주말/금요일: outdoor, group, 긴 활동 선호
        if item.place == "outdoor":  return 1.2
        if item.social == "group":   return 1.15
        if item.duration_bucket >= 30: return 1.1
    elif is_sunday:
        # 일요일 저녁(내일 월요일): 안정감/여유 활동 선호
        if item.mood_target in ("stability", "ease"): return 1.2
    else:
        # 평일: indoor, solo, 짧은 활동 선호
        if item.place == "indoor" and item.duration_bucket <= 15: return 1.1
        if item.social == "solo": return 1.05

    return 1.0


def _dedupe_keep_order(items: List[dict]) -> List[dict]:
    seen, out = set(), []
    for x in items:
        iid = x.get("item_id")
        if not iid or iid in seen:
            continue
        seen.add(iid)
        out.append(x)
    return out

# ──────────────────────────────────────────────────────────────────────────────
# 1) RECALL — 후보 생성
# ──────────────────────────────────────────────────────────────────────────────

def recall(
    wellness_scores: dict,
    constraints: dict,
    recent_recs: List[dict],
    segment_stats: dict,
    target_n: int = 60,
    user_key: Optional[str] = None,
    use_offline_artifacts: bool = True,
    variant: "Variant" = "A",
) -> List[dict]:
    """
    Variant A: personal(offline) → content → segment 순서 (개인화 우선)
    Variant B: segment → content → personal(offline) 순서 (인기도 우선)
    """
    recent_set = {r.get("item_id") for r in (recent_recs or []) if r.get("item_id")}
    primary, secondary = _primary_secondary(wellness_scores)

    personal: List[dict] = []
    content:  List[dict] = []
    segment:  List[dict] = []

    # Offline artifact 기반 후보
    if use_offline_artifacts and user_key:
        user_topk = load_user_topk()
        for iid in user_topk.get(user_key, [])[:target_n]:
            if iid in recent_set:
                continue
            item = CATALOG_MAP_STR.get(str(iid))
            if not item or not item.is_active or not _ok(item, constraints):
                continue
            personal.append({"item_id": str(iid), "source": "offline_recall"})

    # Content-based 후보
    for item in CATALOG:
        if not item.is_active or item.item_id in recent_set or not _ok(item, constraints):
            continue
        if item.mood_target == primary:
            content.append({"item_id": item.item_id, "source": "content_primary"})
        elif item.mood_target == secondary:
            content.append({"item_id": item.item_id, "source": "content_secondary"})

    # Segment 성과 기반 후보
    seg_sorted = sorted(
        [(iid, stats) for iid, stats in (segment_stats or {}).items()],
        key=lambda x: float(x[1].get("completion_rate", 0.0)),
        reverse=True,
    )
    for iid, _stats in seg_sorted[:max(0, target_n // 2)]:
        if iid in recent_set:
            continue
        item = CATALOG_MAP_STR.get(str(iid))
        if not item or not item.is_active or not _ok(item, constraints):
            continue
        segment.append({"item_id": str(iid), "source": "segment_popular"})

    if variant == "B":
        out = segment + content + personal
    else:
        out = personal + content + segment

    return _dedupe_keep_order(out)[:target_n]

# ──────────────────────────────────────────────────────────────────────────────
# 2) ONLINE RANK
# ──────────────────────────────────────────────────────────────────────────────

def _recency_penalty(item_id: str, recent_recs: List[dict], max_days: int = 3) -> float:
    """최근 N일 내 같은 활동이 추천된 횟수에 따라 감점. 3일 연속이면 0.4배."""
    count = sum(1 for r in (recent_recs or []) if str(r.get("item_id", "")) == item_id)
    if count == 0:
        return 1.0
    if count == 1:
        return 0.7
    if count == 2:
        return 0.5
    return 0.4


def _wellness_trend_boost(item: "Item", wellness_trend: dict) -> float:
    """최근 3일 웰니스 추이(상승/하락/정체)에 따른 가중치 보정.
    wellness_trend: {axis: "rising" | "falling" | "stable"}
    - 하락 추세 축: 해당 축 활동 가중치 상향 (보완 강화)
    - 상승 추세 축: 해당 축 활동 가중치 유지 (효과 있는 것 계속)
    """
    if not wellness_trend:
        return 1.0
    trend = wellness_trend.get(item.mood_target, "stable")
    if trend == "falling":
        return 1.25
    if trend == "rising":
        return 1.1
    return 1.0


def rank(
    candidates: List[dict],
    wellness_scores: dict,
    constraints: dict,
    segment_stats: dict,
    variant: Variant = "A",
    top_n: int = 10,
    selected_axis: Optional[str] = None,
    recent_recs: Optional[List[dict]] = None,
    wellness_trend: Optional[dict] = None,
) -> List[dict]:
    primary, secondary = _primary_secondary(wellness_scores)
    # 사용자가 명시적으로 선택한 축이 있으면 primary로 덮어씀
    if selected_axis and selected_axis in WELLNESS_AXES:
        primary = selected_axis

    loaded_weights, model_ver = load_rank_weights(DEFAULT_WEIGHTS)

    if variant == "B":
        s = sum(loaded_weights.values()) or 1.0
        w = {
            "personal":  max(0.15, loaded_weights["personal"]  * 0.7),
            "segment":   min(0.50, loaded_weights["segment"]   * 1.4),
            "context":   loaded_weights["context"],
            "diversity": loaded_weights["diversity"],
        }
        total = sum(w.values())
        w = {k: round(v / total, 4) for k, v in w.items()}
    else:
        w = loaded_weights

    def personal_score(item: Item) -> float:
        if item.mood_target == primary:   return 1.0
        if item.mood_target == secondary: return 0.6
        return 0.2

    def context_score(item: Item) -> float:
        time_budget = int(constraints.get("time_budget", 15))
        place_pref  = constraints.get("place", "any")
        social_pref = constraints.get("social", "any")
        s = 1.0
        if item.duration_bucket > time_budget: s *= 0.0
        if place_pref  != "any" and item.place  != "any" and item.place  != place_pref:  s *= 0.4
        if social_pref != "any" and item.social != "any" and item.social != social_pref: s *= 0.4
        s *= _day_of_week_bonus(item)
        return s

    cat_count: dict[str, int] = defaultdict(int)
    ranked: List[dict] = []

    for c in candidates:
        iid  = c["item_id"]
        item = CATALOG_MAP_STR.get(str(iid))
        if not item:
            continue

        seg       = (segment_stats or {}).get(str(iid), {})
        seg_score = 0.5 * min(float(seg.get("avg_rating", 0.0)) / 5.0, 1.0) \
                  + 0.5 * float(seg.get("completion_rate", 0.0))

        p       = personal_score(item)
        ctx     = context_score(item)
        div_pen = 1.0 / (1.0 + cat_count[item.category])

        score = (w["personal"]  * p
               + w["segment"]  * seg_score
               + w["context"]  * ctx
               + w["diversity"] * div_pen)

        score *= _recency_penalty(str(iid), recent_recs)
        score *= _wellness_trend_boost(item, wellness_trend)

        ranked.append({
            "item_id":       str(iid),
            "score":         round(score, 6),
            "source":        c.get("source", ""),
            "model_version": model_ver,
            "features": {
                "personal":  round(p, 4),
                "segment":   round(seg_score, 4),
                "context":   round(ctx, 4),
                "diversity": round(div_pen, 4),
                "weights":   w,
            },
        })
        cat_count[item.category] += 1

    ranked.sort(key=lambda x: x["score"], reverse=True)
    return ranked[:top_n]

# ──────────────────────────────────────────────────────────────────────────────
# 3) BANDIT — Thompson Sampling
# ──────────────────────────────────────────────────────────────────────────────

def apply_thompson_sampling(
    ranked: List[dict],
    segment_stats: dict,
    blend: float = 0.3,
    seed: Optional[int] = None,
) -> tuple[List[dict], dict]:
    if seed is not None:
        random.seed(seed)

    meta = {"explored": False, "method": "thompson_sampling", "blend": blend}
    if not ranked:
        return ranked, meta

    top_before = ranked[0]["item_id"]
    ts_scored: List[dict] = []

    for item in ranked:
        iid = item["item_id"]
        seg = (segment_stats or {}).get(str(iid), {})

        n               = max(int(seg.get("n", 0)), 0)
        completion_rate = float(seg.get("completion_rate", 0.5))
        avg_rating      = float(seg.get("avg_rating", 2.5))

        reward_rate = 0.6 * completion_rate + 0.4 * (avg_rating / 5.0)
        successes   = reward_rate * n
        failures    = (1.0 - reward_rate) * n

        alpha = successes + 1.0
        beta  = failures  + 1.0

        ts_score    = random.betavariate(alpha, beta)
        final_score = (1.0 - blend) * item["score"] + blend * ts_score

        ts_scored.append({
            **item,
            "ts_score":    round(ts_score, 6),
            "final_score": round(final_score, 6),
        })

    ts_scored.sort(key=lambda x: x["final_score"], reverse=True)

    if ts_scored[0]["item_id"] != top_before:
        meta["explored"]        = True
        meta["explore_item_id"] = ts_scored[0]["item_id"]

    return ts_scored, meta

# ──────────────────────────────────────────────────────────────────────────────
# Orchestration  0→A/B  1→Recall  2→Rank  3→Thompson Sampling
# ──────────────────────────────────────────────────────────────────────────────

def recommend(
    user_key: str,
    wellness_scores: dict,
    constraints: dict,
    recent_recs: List[dict],
    segment_stats: dict,
    ab_variant: Optional[Variant] = None,
    ratio_b: float = 0.5,
    target_candidates: int = 60,
    top_n: int = 10,
    selected_axis: Optional[str] = None,
    wellness_trend: Optional[dict] = None,
) -> dict:
    # 0) A/B 분기
    variant = ab_variant or assign_variant(user_key, ratio_b=ratio_b)

    # 1) Recall
    candidates = recall(
        wellness_scores=wellness_scores,
        constraints=constraints or {},
        recent_recs=recent_recs or [],
        segment_stats=segment_stats or {},
        target_n=target_candidates,
        user_key=user_key,
        use_offline_artifacts=True,
        variant=variant,
    )

    # 2) Rank
    ranked = rank(
        candidates=candidates,
        wellness_scores=wellness_scores,
        constraints=constraints or {},
        segment_stats=segment_stats or {},
        variant=variant,
        top_n=max(top_n, 20),
        selected_axis=selected_axis,
        recent_recs=recent_recs or [],
        wellness_trend=wellness_trend,
    )

    # 3) Thompson Sampling
    blend = float(os.getenv("BANDIT_BLEND", "0.3"))
    final, bandit_meta = apply_thompson_sampling(
        ranked, segment_stats=segment_stats or {}, blend=blend,
    )

    return {
        "ab_variant":   variant,
        "candidates_n": len(candidates),
        "bandit":       bandit_meta,
        "items":        final[:top_n],
    }
