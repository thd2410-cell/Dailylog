"""추천 파이프라인 v3
A/B 분기(정책 결정) → Recall(후보 생성) → Rank(점수 계산) → Thompson Sampling(탐색)

Fix 2: rank()가 train_rank_weights() 결과(ranker_weights.json)를 실제로 로드해서 사용.
       cold-start면 기본값, 데이터 쌓이면 자동으로 학습 가중치로 전환됨.
v3: A/B를 0번으로 이동해 recall 전략 자체를 분기, ε-greedy → Thompson Sampling 교체.
"""
from __future__ import annotations

import os
import random
from typing import Dict, List, Any, Optional
from collections import defaultdict

from .catalog import CATALOG, CATALOG_MAP, Item
from .artifacts import load_user_topk
from .ab import assign_variant, Variant
from .bigdata import load_rank_weights  # Fix 2

# ── 기본 가중치 (cold-start 또는 ranker_weights.json 없을 때) ─────────────────
DEFAULT_WEIGHTS = {"personal": 0.35, "segment": 0.25, "context": 0.25, "diversity": 0.15}

# ──────────────────────────────────────────────────────────────────────────────
# Helpers
# ──────────────────────────────────────────────────────────────────────────────

def _primary_secondary(mood_vector: dict) -> tuple[str, str]:
    scores    = {k: float(mood_vector.get(k, 0.0)) for k in ["stability", "vitality", "satisfaction"]}
    primary   = min(scores, key=scores.get)
    secondary = sorted(scores, key=scores.get)[1]
    return primary, secondary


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
    mood_vector: dict,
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
    primary, secondary = _primary_secondary(mood_vector)

    personal: List[dict] = []
    content:  List[dict] = []
    segment:  List[dict] = []

    # Offline artifact 기반 후보
    if use_offline_artifacts and user_key:
        user_topk = load_user_topk()
        for iid in user_topk.get(user_key, [])[:target_n]:
            if iid in recent_set:
                continue
            item = CATALOG_MAP.get(iid)
            if not item or not item.is_active or not _ok(item, constraints):
                continue
            personal.append({"item_id": iid, "source": "offline_recall"})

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
        item = CATALOG_MAP.get(iid)
        if not item or not item.is_active or not _ok(item, constraints):
            continue
        segment.append({"item_id": iid, "source": "segment_popular"})

    # Variant에 따라 후보 순서 결정
    if variant == "B":
        out = segment + content + personal   # 인기도 우선
    else:
        out = personal + content + segment   # 개인화 우선

    return _dedupe_keep_order(out)[:target_n]

# ──────────────────────────────────────────────────────────────────────────────
# 2) ONLINE RANK — Fix 2: 학습된 가중치 실제 적용
# ──────────────────────────────────────────────────────────────────────────────

def rank(
    candidates: List[dict],
    mood_vector: dict,
    constraints: dict,
    segment_stats: dict,
    variant: Variant = "A",
    top_n: int = 10,
) -> List[dict]:
    primary, secondary = _primary_secondary(mood_vector)

    # Fix 2: 학습된 가중치 로드. 없으면 기본값 사용.
    loaded_weights, model_ver = load_rank_weights(DEFAULT_WEIGHTS)

    # A/B: variant B는 segment 가중치를 높이는 정책
    if variant == "B":
        # B 정책: segment 비중 올리고 personal 낮추기
        total = sum(loaded_weights.values()) or 1.0
        w = {
            "personal":  max(0.15, loaded_weights["personal"]  * 0.7),
            "segment":   min(0.50, loaded_weights["segment"]   * 1.4),
            "context":   loaded_weights["context"],
            "diversity": loaded_weights["diversity"],
        }
        s = sum(w.values())
        w = {k: round(v / s, 4) for k, v in w.items()}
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
        return s

    cat_count: dict[str, int] = defaultdict(int)
    ranked: List[dict] = []

    for c in candidates:
        iid  = c["item_id"]
        item = CATALOG_MAP.get(iid)
        if not item:
            continue

        seg       = (segment_stats or {}).get(iid, {})
        seg_score = 0.5 * min(float(seg.get("avg_rating", 0.0)) / 5.0, 1.0) \
                  + 0.5 * float(seg.get("completion_rate", 0.0))

        p       = personal_score(item)
        ctx     = context_score(item)
        div_pen = 1.0 / (1.0 + cat_count[item.category])

        score = (w["personal"]  * p
               + w["segment"]  * seg_score
               + w["context"]  * ctx
               + w["diversity"] * div_pen)

        ranked.append({
            "item_id":      iid,
            "score":        round(score, 6),
            "source":       c.get("source", ""),
            "model_version": model_ver,  # Fix 2: 어떤 가중치가 쓰였는지 추적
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
    """
    각 아이템의 완료율/평점 이력에서 Beta 사후분포를 추정하고
    샘플링한 값을 랭커 점수와 blend하여 최종 순위를 결정한다.

    alpha = 성공 횟수 + 1  (Laplace smoothing)
    beta  = 실패 횟수 + 1
    ts_score ~ Beta(alpha, beta)
    final = (1 - blend) * ranker_score + blend * ts_score
    """
    if seed is not None:
        random.seed(seed)

    meta = {"explored": False, "method": "thompson_sampling", "blend": blend}
    if not ranked:
        return ranked, meta

    top_before = ranked[0]["item_id"]
    ts_scored: List[dict] = []

    for item in ranked:
        iid = item["item_id"]
        seg = (segment_stats or {}).get(iid, {})

        n               = max(int(seg.get("n", 0)), 0)
        completion_rate = float(seg.get("completion_rate", 0.5))
        avg_rating      = float(seg.get("avg_rating", 2.5))

        # 완료율과 평점을 합산해 성공/실패 추정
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
    mood_vector: dict,
    constraints: dict,
    recent_recs: List[dict],
    segment_stats: dict,
    ab_variant: Optional[Variant] = None,
    ratio_b: float = 0.5,
    target_candidates: int = 60,
    top_n: int = 10,
) -> dict:
    # 0) A/B 분기 먼저 — recall 전략 자체를 결정
    variant = ab_variant or assign_variant(user_key, ratio_b=ratio_b)

    # 1) Recall — variant에 따라 후보 소스 순서 다름
    candidates = recall(
        mood_vector=mood_vector, constraints=constraints or {},
        recent_recs=recent_recs or [], segment_stats=segment_stats or {},
        target_n=target_candidates, user_key=user_key,
        use_offline_artifacts=True, variant=variant,
    )

    # 2) Rank
    ranked = rank(
        candidates=candidates, mood_vector=mood_vector,
        constraints=constraints or {}, segment_stats=segment_stats or {},
        variant=variant, top_n=max(top_n, 20),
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
