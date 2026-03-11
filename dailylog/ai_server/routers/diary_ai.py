"""
POST /ai/diary/generate — 일기 생성

Fix 5: JSON 파싱 강건화 (정규식 추출)
Fix 7: Claude tool_use 기반 Structured Output
"""
import anthropic, os, json, logging, re
from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()
log    = logging.getLogger(__name__)
client = anthropic.Anthropic(
    api_key=os.getenv("GMS_KEY"),
    base_url="https://gms.ssafy.io/gmsapi/api.anthropic.com",
)

SLOT_KO = {
    "event": "오늘의 사건", "emotion": "감정(선택+강도)",
    "cause": "원인", "highlight": "하이라이트",
    "challenge": "어려웠던 점", "tomorrow": "내일 계획", "reflection": "돌아보기",
}

# ── Structured Output 도구 (Fix 7) ────────────────────────────────────────────
TOOLS = [
    {
        "name": "emit_diary",
        "description": "체크인 슬롯 데이터로 일기를 작성합니다.",
        "input_schema": {
            "type": "object",
            "properties": {
                "title": {
                    "type": "string",
                    "description": "일기 제목 (20자 이내, 시적으로)",
                },
                "content": {
                    "type": "string",
                    "description": "일기 본문 (300~500자, 1인칭, 따뜻한 문어체). 없는 슬롯 내용 절대 추측 금지.",
                },
                "highlights": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "오늘의 하이라이트 문장 1~3개",
                },
                "challenges": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "오늘의 어려웠던 점 0~2개",
                },
                "tomorrow_action": {
                    "type": "object",
                    "properties": {
                        "text":        {"type": "string"},
                        "time_budget": {"type": "integer", "description": "분 단위"},
                    },
                    "required": ["text", "time_budget"],
                    "description": "내일 할 일과 소요 시간",
                },
                "tags": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "2~5개 태그 (명사형)",
                },
                "mood_vector": {
                    "type": "object",
                    "properties": {
                        "stability":    {"type": "number", "minimum": -1.0, "maximum": 1.0},
                        "vitality":     {"type": "number", "minimum": -1.0, "maximum": 1.0},
                        "satisfaction": {"type": "number", "minimum": -1.0, "maximum": 1.0},
                    },
                    "required": ["stability", "vitality", "satisfaction"],
                    "description": "감정 벡터. 데이터 없는 축은 0.0",
                },
            },
            "required": ["title", "content", "highlights", "challenges", "tomorrow_action", "tags", "mood_vector"],
        },
    }
]

SYSTEM = """당신은 감수성이 풍부한 일기 작가입니다.
사용자가 제공한 슬롯 데이터만 사용해 일기를 작성하세요.
없는 내용은 절대 추측하지 마세요.
mood_vector는 슬롯 텍스트 전체에서 감정을 분석해 자동으로 추론하세요.
반드시 emit_diary 도구만 사용해 응답하세요."""


class DiaryReq(BaseModel):
    user_key: str
    session_id: str
    slots: dict
    rag_snippets: list[str] = []
    style_prefs: dict = {"tone": "warm", "length": "medium"}


def _fmt(v) -> str:
    if isinstance(v, dict):
        if "text" in v:   return v["text"]
        if "choice" in v: return f"{v['choice']} (강도 {v.get('scale','?')}/5)"
    return str(v)


def _extract_json_fallback(text: str) -> dict | None:
    """Fix 5: 텍스트 응답에서 JSON 안전 추출"""
    m = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", text, re.DOTALL)
    if m:
        try:
            return json.loads(m.group(1))
        except Exception:
            pass
    m = re.search(r"(\{[\s\S]*\})", text)
    if m:
        try:
            return json.loads(m.group(1))
        except Exception:
            pass
    return None


@router.post("/generate")
def ai_diary_generate(req: DiaryReq):
    slots_text = "\n".join(f"- {SLOT_KO.get(k,k)}: {_fmt(v)}" for k,v in req.slots.items() if v)
    rag        = ("\n\n[과거 일기 참고]\n" + "\n".join(req.rag_snippets[:3])) if req.rag_snippets else ""
    tone_ko    = {"warm": "따뜻하고 공감적인", "neutral": "담담한", "literary": "문학적인"}.get(
                     req.style_prefs.get("tone", "warm"), "따뜻한")

    # tomorrow 슬롯에서 time_budget 추출
    tomorrow_val = req.slots.get("tomorrow", {})
    time_budget  = 15
    if isinstance(tomorrow_val, dict) and "time_budget" in tomorrow_val:
        try: time_budget = int(tomorrow_val["time_budget"])
        except Exception: pass

    user_msg = (
        f"다음 데이터로 {tone_ko} 일기를 emit_diary 도구로 작성해주세요:\n"
        f"{slots_text}{rag}\n"
        f"없는 슬롯은 본문에서 언급하지 마세요."
    )

    try:
        msg = client.messages.create(
            model="claude-sonnet-4-5-20250929",
            max_tokens=1200,
            system=SYSTEM,
            tools=TOOLS,
            tool_choice={"type": "any"},   # Fix 7: 도구 호출 강제
            messages=[{"role": "user", "content": user_msg}],
        )

        # Fix 7: tool_use 블록 우선 파싱
        result = None
        for block in msg.content:
            if block.type == "tool_use" and block.name == "emit_diary":
                result = block.input
                break

        # Fix 5: 텍스트 fallback
        if result is None:
            for block in msg.content:
                if hasattr(block, "text"):
                    result = _extract_json_fallback(block.text)
                    if result:
                        break

        if not result:
            raise ValueError("emit_diary 도구 응답 없음")

        # time_budget 강제 반영
        if "tomorrow_action" in result:
            result["tomorrow_action"]["time_budget"] = time_budget

        # mood_vector 범위 clamp [-1, 1]
        mv = result.get("mood_vector", {})
        result["mood_vector"] = {
            k: max(-1.0, min(1.0, float(v)))
            for k, v in mv.items()
        }

        result["model_version"] = "diary-v1"
        return result

    except Exception as e:
        log.error("일기 생성 실패 (session=%s): %s", req.session_id, e)
        event_text = _fmt(req.slots.get("event", {}))
        return {
            "title": "오늘 하루의 기록",
            "content": f"오늘은 {event_text}. 여러 감정이 교차한 하루였다.",
            "highlights": [], "challenges": [],
            "tomorrow_action": {"text": "", "time_budget": time_budget},
            "tags": ["기록", "일상"],
            "mood_vector": {"stability": 0.0, "vitality": 0.0, "satisfaction": 0.0},
            "model_version": "fallback-v1",
        }
