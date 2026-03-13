"""POST /ai/feedback/today  — 하위 호환 유지
POST /ai/insight/text    — 새 스키마용 인사이트 텍스트 생성
"""
import anthropic, os, logging
from fastapi import APIRouter
from pydantic import BaseModel
from typing import Optional

router = APIRouter()
log    = logging.getLogger(__name__)

client = anthropic.Anthropic(
    api_key=os.getenv("GMS_KEY"),
    base_url="https://gms.ssafy.io/gmsapi/api.anthropic.com",
)

WELLNESS_AXES = [
    ("stability",   "안정감"),
    ("achievement", "성취감"),
    ("energy",      "활력"),
    ("connection",  "유대감"),
    ("joy",         "즐거움"),
    ("ease",        "여유"),
]
AXIS_KO = dict(WELLNESS_AXES)


# ── 새 스키마: 인사이트 텍스트 생성 ──────────────────────────────────────────
class InsightTextReq(BaseModel):
    user_key: str
    wellness_scores: dict[str, float]
    ekman_emotions: dict[str, float] = {}
    selected_axis: str


@router.post("/text")
def insight_text(req: InsightTextReq):
    axis_ko  = AXIS_KO.get(req.selected_axis, req.selected_axis)
    score    = req.wellness_scores.get(req.selected_axis, 0.5)
    dominant = max(req.ekman_emotions.items(), key=lambda x: x[1])[0] if req.ekman_emotions else "neutral"
    ekman_ko = {"happiness":"기쁨","sadness":"슬픔","anger":"분노","fear":"두려움",
                 "disgust":"혐오","surprise":"놀람","neutral":"평온"}.get(dominant, dominant)

    prompt = (
        f"오늘 사용자의 감정 상태를 따뜻하게 한 문장으로 요약해주세요.\n"
        f"- 주요 웰니스 축: {axis_ko} (점수: {score:.2f} / 1.0)\n"
        f"- 주된 감정: {ekman_ko}\n"
        f"- 전체 웰니스: {req.wellness_scores}\n"
        f"1~2문장, 공감적이고 따뜻한 톤, 반말 금지."
    )

    try:
        msg = client.messages.create(
            model="claude-haiku-4-5-20251001",
            max_tokens=150,
            messages=[{"role": "user", "content": prompt}],
        )
        text = msg.content[0].text.strip() if msg.content else _fallback_text(req.selected_axis, score)
    except Exception as e:
        log.warning("Claude insight text 생성 실패: %s", e)
        text = _fallback_text(req.selected_axis, score)

    return {"insight_text": text, "model_version": "insight-v1"}


def _fallback_text(axis: str, score: float) -> str:
    axis_ko = AXIS_KO.get(axis, axis)
    if score < 0.35:
        return f"오늘은 {axis_ko}이 조금 낮은 편이에요. 나를 위한 작은 회복 활동이 도움이 될 수 있어요."
    elif score > 0.7:
        return f"오늘 {axis_ko}이 좋은 상태예요. 이 에너지를 잘 이어가 보세요."
    else:
        return f"오늘 {axis_ko}은 평소와 비슷한 수준이에요. 꾸준한 기록이 패턴을 보여줄 거예요."


# ── 하위 호환: 기존 /ai/feedback/today 엔드포인트 유지 ───────────────────────
class FeedbackReq(BaseModel):
    user_key: str
    date_local: str = ""
    mood_vector: dict = {}
    wellness_metrics: dict = {}
    age_group: str = "20s"
    constraints: dict = {}
    recent_recs: list[dict] = []
    segment_stats: dict = {}
    segment_mood_population: dict = {}
    # 새 스키마 필드 (선택)
    wellness_scores: dict = {}
    ekman_emotions: dict = {}
    selected_axis: str = ""


@router.post("/today")
def feedback_today(req: FeedbackReq):
    """기존 호환 엔드포인트 — 백엔드가 직접 추천 계산하므로 인사이트 텍스트만 반환"""
    wm = req.wellness_scores or req.wellness_metrics or req.mood_vector or {}
    axis = req.selected_axis or (
        min(wm.items(), key=lambda x: float(x[1]))[0] if wm else "stability"
    )
    score = float(wm.get(axis, 0.5))

    # 인사이트 텍스트
    axis_ko = AXIS_KO.get(axis, axis)
    try:
        msg = client.messages.create(
            model="claude-haiku-4-5-20251001",
            max_tokens=150,
            messages=[{"role": "user", "content":
                f"오늘 사용자의 웰니스 상태를 따뜻하게 한 문장으로 요약해주세요.\n"
                f"주요 축: {axis_ko} (점수: {score:.2f}). 1~2문장, 공감적 톤."}],
        )
        statement = msg.content[0].text.strip() if msg.content else _fallback_text(axis, score)
    except Exception:
        statement = _fallback_text(axis, score)

    return {
        "insight": {
            "metric":       axis,
            "percentile":   50,
            "sample_n":     0,
            "statement":    statement,
            "wellness_pct": {k: int(float(v) * 100) for k, v in wm.items()},
        },
        "recommendations": [],   # 백엔드에서 직접 계산
        "exploration":     {"explored": False},
        "model_version":   "bandit-v1",
    }
