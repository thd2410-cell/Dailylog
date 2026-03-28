"""
POST /ai/recsys/recommend — 추천 서빙 엔드포인트

추천 AI 로직(pipeline + Thompson Sampling + RAG 기반 reason 생성)을 여기로 집중.
Backend는 stats 수집 / 저장만 담당.
"""
import logging
import os
import re
from datetime import date, datetime
from typing import Any

from fastapi import APIRouter
from pydantic import BaseModel

from recsys.catalog import CATALOG_MAP_STR, AXIS_MAP, CATALOG
from recsys.pipeline import recommend
from services.claude_client import get_claude_client

router = APIRouter()
log = logging.getLogger(__name__)

AXIS_KO = {
    "stability":   "안정감",
    "achievement": "성취감",
    "energy":      "활력",
    "connection":  "유대감",
    "joy":         "즐거움",
    "ease":        "여유",
}


# ── Request / Response 모델 ───────────────────────────────────────────────────

class RagSnippet(BaseModel):
    text: str
    date_local: str = ""
    axis: str = ""                 # dominant wellness axis — 없으면 키워드로 추론
    similarity: float = 0.0
    entry_id: str = ""             # diary entryId — activity 연결 식별
    tags: list[str] = []           # 일기 태그 — activity-level rerank용
    days_ago: int = 0              # 앱 계산 경과일 — date_local 파싱 실패 시 fallback


class RecommendReq(BaseModel):
    user_key: str
    selected_axis: str
    wellness_scores: dict[str, float]
    ekman_emotions: dict[str, float] = {}
    constraints: dict[str, Any] = {}
    recent_recs: list[dict] = []
    rag_memory: list[RagSnippet] = []
    segment_stats: dict[str, Any] = {}
    wellness_trend: dict[str, str] = {}  # {axis: "rising"|"falling"|"stable"}
    top_n: int = 3


class RecommendItem(BaseModel):
    item_id: str
    activity_id: int
    title: str
    description: str
    target_axis: str
    score: float
    source: str
    reason_code: str
    reason_text: str
    model_version: str


class RecommendRes(BaseModel):
    ab_variant: str
    candidates_n: int
    items: list[RecommendItem]
    exploration: dict
    model_version: str


# ── 추천 이유 생성 ─────────────────────────────────────────────────────────────

def _rule_reason(title: str, target_axis: str) -> str:
    """RAG 없거나 LLM 실패 시 템플릿 기반 이유."""
    axis_ko = AXIS_KO.get(target_axis, target_axis)
    return f"{axis_ko} 향상에 효과적인 활동이에요."


def _build_reason_texts_batch(
    items: list[tuple[str, str]],   # [(title, target_axis), ...]
    personal_rag_snippets: list[str],
) -> list[str]:
    """
    추천 이유 배치 생성 — 1번의 LLM 호출로 여러 아이템 처리.
    RAG 없으면 전부 템플릿 반환 (LLM 미호출).
    """
    if not personal_rag_snippets or not items:
        return [_rule_reason(title, axis) for title, axis in items]

    rag_text   = "\n".join(f"- {s}" for s in personal_rag_snippets[:3])
    items_text = "\n".join(
        f"{i+1}. {title} (목적: {AXIS_KO.get(axis, axis)} 향상)"
        for i, (title, axis) in enumerate(items)
    )
    prompt = (
        f"사용자의 과거 기록 일부:\n{rag_text}\n\n"
        f"추천 활동 목록:\n{items_text}\n\n"
        f"각 활동에 대한 추천 이유를 번호 순서대로 1문장(30자 이내)씩 작성하세요. "
        f"형식: '1. ...\\n2. ...\\n3. ...' 반말 금지. 없는 내용 추측 금지."
    )
    try:
        msg = get_claude_client().messages.create(
            model="claude-haiku-4-5-20251001",
            max_tokens=200,
            messages=[{"role": "user", "content": prompt}],
        )
        raw = msg.content[0].text.strip() if msg.content else ""
        lines = [ln.lstrip("0123456789. ").strip() for ln in raw.splitlines() if ln.strip()]
        # 파싱 결과와 items 수가 맞으면 반환, 아니면 fallback
        if len(lines) == len(items):
            return lines
        return [_rule_reason(t, a) for t, a in items]
    except Exception as e:
        log.warning("reason_text 배치 LLM 실패: %s", e)
        return [_rule_reason(t, a) for t, a in items]


# ── RAG 기반 rerank ────────────────────────────────────────────────────────────

# 축 별 폴백 키워드 — RagSnippet.axis가 없을 때만 사용
_AXIS_KEYWORDS: dict[str, list[str]] = {
    "stability":   ["명상", "호흡", "안정", "루틴", "긴장", "불안", "평온"],
    "achievement": ["성취", "완료", "정리", "집중", "공부", "연습", "목표"],
    "energy":      ["운동", "산책", "걷기", "뛰기", "활력", "피곤", "에너지"],
    "connection":  ["전화", "메시지", "친구", "대화", "연락", "만남", "관계"],
    "joy":         ["즐거움", "음악", "노래", "웃음", "재미", "행복", "기쁨"],
    "ease":        ["휴식", "책", "여유", "스트레칭", "목욕", "조용", "편안"],
}


def _rag_rerank_bonus(items: list[dict], rag_memory: list, max_bonus: float = 0.15) -> list[dict]:
    """
    activity-level RAG rerank.
    - 1차: axis 수준 가중치 (wellness axis × similarity × recency)
    - 2차: activity 타이틀/카테고리를 RAG 텍스트에서 키워드 매칭해 activity-level 보너스 추가
    max_bonus=0.15 기준, activity-level은 최대 0.05 추가 (합계 0.20 상한)
    """
    if not rag_memory:
        return items

    today = date.today()
    axis_weights: dict[str, float] = {}
    # activity title → bonus 누적 (소문자 정규화)
    activity_text_weights: dict[str, float] = {}

    for s in rag_memory:
        axis = (getattr(s, "axis", None) or s.get("axis", "") if isinstance(s, dict) else s.axis).strip()
        text = (getattr(s, "text", "") or s.get("text", "")) if isinstance(s, dict) else s.text

        if not axis:
            for ax, kws in _AXIS_KEYWORDS.items():
                if any(kw in text for kw in kws):
                    axis = ax
                    break

        sim        = float(getattr(s, "similarity", 0.5) if not isinstance(s, dict) else s.get("similarity", 0.5))
        date_local = (getattr(s, "date_local", "") if not isinstance(s, dict) else s.get("date_local", ""))

        # days_ago: date_local 파싱 우선, 실패 시 앱이 계산한 days_ago 필드 사용
        try:
            entry_date = datetime.strptime(date_local[:10], "%Y-%m-%d").date() if date_local else today
            days_ago   = max(0, (today - entry_date).days)
        except (ValueError, TypeError):
            days_ago = int(getattr(s, "days_ago", 7) if not isinstance(s, dict) else s.get("days_ago", 7))
        recency = 1.0 / (1.0 + days_ago * 0.3)
        weight  = sim * recency

        if axis:
            axis_weights[axis] = axis_weights.get(axis, 0.0) + weight

        # activity-level: 텍스트 + tags 기반 activity 선호도 패턴 학습
        text_lower = text.lower()
        snippet_tags = (getattr(s, "tags", []) if not isinstance(s, dict) else s.get("tags", [])) or []
        for cat_item in CATALOG:
            kw = cat_item.title[:4].lower()   # 타이틀 앞 4자 키워드
            # 텍스트 매칭 또는 태그 매칭 (태그 매칭은 가중치 1.5배)
            text_hit = kw and kw in text_lower
            tag_hit  = any(kw in t.lower() for t in snippet_tags) if snippet_tags else False
            if text_hit or tag_hit:
                iid = str(cat_item.item_id)
                tag_bonus = 1.5 if tag_hit else 1.0
                activity_text_weights[iid] = activity_text_weights.get(iid, 0.0) + weight * tag_bonus

    if not axis_weights and not activity_text_weights:
        return items

    max_w      = max(axis_weights.values())  if axis_weights      else 1.0
    max_act_w  = max(activity_text_weights.values()) if activity_text_weights else 1.0

    reranked = []
    for item in items:
        iid      = str(item["item_id"])
        cat_item = CATALOG_MAP_STR.get(iid)
        base     = item.get("final_score", item.get("score", 0.0))
        bonus    = 0.0
        if cat_item and cat_item.target_axis in axis_weights:
            bonus += max_bonus * (axis_weights[cat_item.target_axis] / max_w)
        if iid in activity_text_weights:
            bonus += 0.05 * (activity_text_weights[iid] / max_act_w)
        if bonus > 0:
            reranked.append({**item, "final_score": round(base + bonus, 6), "source": item.get("source", "") + "+rag"})
        else:
            reranked.append(item)

    reranked.sort(key=lambda x: x.get("final_score", x.get("score", 0.0)), reverse=True)
    return reranked


# ── 엔드포인트 ────────────────────────────────────────────────────────────────

@router.post("/recommend", response_model=RecommendRes)
def recsys_recommend(req: RecommendReq):
    try:
        result = recommend(
            user_key=req.user_key,
            wellness_scores=req.wellness_scores,
            constraints=req.constraints,
            recent_recs=req.recent_recs,
            segment_stats=req.segment_stats,
            top_n=max(req.top_n + 5, 15),   # 여유있게 후보 생성 후 자름
            selected_axis=req.selected_axis,
            wellness_trend=req.wellness_trend or {},
        )
    except Exception as e:
        log.error("pipeline 오류 (user=%s): %s", req.user_key, e)
        return RecommendRes(
            ab_variant="A", candidates_n=0, items=[],
            exploration={}, model_version="serve-v1",
        )

    # RAG rerank: similarity + recency 가중 보너스 후 top_n 슬라이스
    candidates = result["items"]
    if req.rag_memory:
        candidates = _rag_rerank_bonus(candidates, req.rag_memory)

    has_rag     = bool(req.rag_memory)
    reason_code = "bandit_rag" if has_rag else "bandit_thompson"
    snippet_texts = [s.text for s in req.rag_memory]

    # top_n 후보 먼저 확정
    top_candidates = [
        (str(item["item_id"]), item)
        for item in candidates[:req.top_n]
        if CATALOG_MAP_STR.get(str(item["item_id"]))
    ]

    # reason_text: 1번 배치 LLM 호출
    batch_input  = [(CATALOG_MAP_STR[iid].title, CATALOG_MAP_STR[iid].target_axis) for iid, _ in top_candidates]
    reason_texts = _build_reason_texts_batch(batch_input, snippet_texts)

    final_items: list[RecommendItem] = []
    for (iid, ranked_item), reason in zip(top_candidates, reason_texts):
        cat_item = CATALOG_MAP_STR[iid]
        final_items.append(RecommendItem(
            item_id=iid,
            activity_id=cat_item.activity_id,
            title=cat_item.title,
            description=cat_item.description,
            target_axis=cat_item.target_axis,
            score=float(ranked_item.get("final_score", ranked_item.get("score", 0.0))),
            source=ranked_item.get("source", ""),
            reason_code=reason_code,
            reason_text=reason,
            model_version=ranked_item.get("model_version", "serve-v1"),
        ))

    return RecommendRes(
        ab_variant=result.get("ab_variant", "A"),
        candidates_n=result.get("candidates_n", 0),
        items=final_items,
        exploration=result.get("bandit", {}),
        model_version="serve-v1",
    )
