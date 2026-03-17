"""
POST /ai/diary/generate — 일기 생성

7 Ekman 감정 + 6축 웰니스 + tomorrow has_schedule 지원
"""
import json, logging, re
from fastapi import APIRouter
from pydantic import BaseModel
from services.claude_client import get_claude_client

router = APIRouter()
log    = logging.getLogger(__name__)

SLOT_KO = {
    "event": "오늘의 사건", "emotion": "감정(선택+강도)",
    "cause": "원인", "highlight": "하이라이트",
    "challenge": "어려웠던 점", "tomorrow": "내일 계획", "reflection": "돌아보기",
}

# 7 Ekman emotions
EKMAN_EMOTIONS = ["anger", "disgust", "fear", "happiness", "sadness", "surprise", "neutral"]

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
                        "text":         {"type": "string",  "description": "내일 할 일 텍스트"},
                        "time_budget":  {"type": "integer", "description": "예상 소요 시간(분). 명시된 경우 그 값, 없으면 활동 특성으로 추론. 기본 15."},
                        "has_schedule": {"type": "boolean", "description": "구체적 일정(날짜/시간/장소 언급)이 있으면 true"},
                        "place": {
                            "type": "string",
                            "enum": ["indoor", "outdoor", "any"],
                            "description": "활동 장소. 집/실내면 indoor, 공원/야외면 outdoor, 알 수 없으면 any",
                        },
                        "social": {
                            "type": "string",
                            "enum": ["solo", "group", "any"],
                            "description": "활동 유형. 혼자면 solo, 친구/가족과 함께면 group, 알 수 없으면 any",
                        },
                    },
                    "required": ["text", "time_budget", "has_schedule", "place", "social"],
                    "description": "내일 할 일. 소요 시간·장소·혼자/같이 여부를 텍스트에서 추론하세요.",
                },
                "tags": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "2~5개 태그 (명사형)",
                },
                "dominant_emotion": {
                    "type": "string",
                    "enum": EKMAN_EMOTIONS,
                    "description": "오늘 가장 강한 감정 (7 Ekman 중 하나)",
                },
                "ekman_emotions": {
                    "type": "object",
                    "properties": {
                        "anger":     {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "disgust":   {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "fear":      {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "happiness": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "sadness":   {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "surprise":  {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "neutral":   {"type": "number", "minimum": 0.0, "maximum": 1.0},
                    },
                    "required": EKMAN_EMOTIONS,
                    "description": "7 Ekman 감정 각 강도 (0~1). 합계가 반드시 1.0일 필요 없음.",
                },
                "wellness_metrics": {
                    "type": "object",
                    "properties": {
                        "stability":   {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "안정감"},
                        "achievement": {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "성취감"},
                        "energy":      {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "활력"},
                        "connection":  {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "유대감"},
                        "joy":         {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "즐거움"},
                        "ease":        {"type": "number", "minimum": 0.0, "maximum": 1.0, "description": "여유"},
                    },
                    "required": ["stability", "achievement", "energy", "connection", "joy", "ease"],
                    "description": "6축 웰니스 지표 (0~1). 슬롯 텍스트 전체에서 추론.",
                },
            },
            "required": ["title", "content", "highlights", "challenges",
                         "tomorrow_action", "tags", "dominant_emotion",
                         "ekman_emotions", "wellness_metrics"],
        },
    }
]

SYSTEM = """당신은 감수성이 풍부한 일기 작가입니다.
사용자가 제공한 슬롯 데이터만 사용해 일기를 작성하세요.
없는 내용은 절대 추측하지 마세요.
dominant_emotion과 ekman_emotions는 슬롯 텍스트 전체에서 7 Ekman 감정 모델로 분석하세요.
wellness_metrics(안정감/성취감/활력/유대감/즐거움/여유)는 슬롯 텍스트에서 추론하세요.
tomorrow_action 필드 추론 기준:
- has_schedule: 구체적인 날짜/시간/장소/약속이 언급된 경우만 true
- time_budget: 텍스트에 명시된 시간(예: "30분", "한 시간")을 분으로 변환. 없으면 활동 성격으로 추론(짧은 활동=10~15, 운동=30, 약속=60)
- place: 집/방/실내 언급 → indoor, 공원/야외/밖 언급 → outdoor, 모호하면 any
- social: 혼자/나 혼자 언급 → solo, 친구/가족/사람과 언급 → group, 모호하면 any
반드시 emit_diary 도구만 사용해 응답하세요."""


class DiaryReq(BaseModel):
    user_key: str
    session_id: str
    slots: dict
    style_prefs: dict = {"tone": "warm", "length": "medium"}


def _fmt(v) -> str:
    if isinstance(v, dict):
        if "text" in v:   return v["text"]
        if "choice" in v: return f"{v['choice']} (강도 {v.get('scale','?')}/5)"
    return str(v)


def _extract_json_fallback(text: str) -> dict | None:
    m = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", text, re.DOTALL)
    if m:
        try: return json.loads(m.group(1))
        except Exception: pass
    m = re.search(r"(\{[\s\S]*\})", text)
    if m:
        try: return json.loads(m.group(1))
        except Exception: pass
    return None


def _default_wellness() -> dict:
    return {"stability": 0.5, "achievement": 0.5, "energy": 0.5,
            "connection": 0.5, "joy": 0.5, "ease": 0.5}

def _default_ekman() -> dict:
    return {"anger": 0.0, "disgust": 0.0, "fear": 0.0, "happiness": 0.3,
            "sadness": 0.0, "surprise": 0.0, "neutral": 0.7}


@router.post("/generate")
def ai_diary_generate(req: DiaryReq):
    slots_text = "\n".join(f"- {SLOT_KO.get(k,k)}: {_fmt(v)}" for k,v in req.slots.items() if v)
    tone_ko    = {"warm": "따뜻하고 공감적인", "neutral": "담담한", "literary": "문학적인"}.get(
                     req.style_prefs.get("tone", "warm"), "따뜻한")

    user_msg = (
        f"다음 데이터로 {tone_ko} 일기를 emit_diary 도구로 작성해주세요:\n"
        f"{slots_text}\n"
        f"없는 슬롯은 본문에서 언급하지 마세요."
    )

    try:
        msg = get_claude_client().messages.create(
            model="claude-sonnet-4-5-20250929",
            max_tokens=1500,
            system=SYSTEM,
            tools=TOOLS,
            tool_choice={"type": "any"},
            messages=[{"role": "user", "content": user_msg}],
        )

        result = None
        for block in msg.content:
            if block.type == "tool_use" and block.name == "emit_diary":
                result = block.input
                break

        if result is None:
            for block in msg.content:
                if hasattr(block, "text"):
                    result = _extract_json_fallback(block.text)
                    if result: break

        if not result:
            raise ValueError("emit_diary 도구 응답 없음")

        # tomorrow_action 기본값 보정 (LLM 값 우선, 누락된 필드만 채움)
        if "tomorrow_action" in result:
            ta = result["tomorrow_action"]
            ta.setdefault("time_budget", 15)
            ta.setdefault("has_schedule", False)
            ta.setdefault("place", "any")
            ta.setdefault("social", "any")

        # wellness_metrics 범위 clamp [0, 1]
        wm = result.get("wellness_metrics", {})
        result["wellness_metrics"] = {
            k: max(0.0, min(1.0, float(wm.get(k, 0.5))))
            for k in ["stability", "achievement", "energy", "connection", "joy", "ease"]
        }

        # ekman_emotions 범위 clamp [0, 1]
        ek = result.get("ekman_emotions", {})
        result["ekman_emotions"] = {
            k: max(0.0, min(1.0, float(ek.get(k, 0.0))))
            for k in EKMAN_EMOTIONS
        }

        # dominant_emotion 검증
        if result.get("dominant_emotion") not in EKMAN_EMOTIONS:
            # 가장 높은 ekman 값으로 결정
            ek_map = result["ekman_emotions"]
            result["dominant_emotion"] = max(ek_map, key=lambda k: ek_map[k])

        # 하위 호환: mood_vector (3축) → wellness_metrics 기반 생성
        wm = result["wellness_metrics"]
        result["mood_vector"] = {
            "stability":    wm["stability"] * 2 - 1,
            "vitality":     wm["energy"]    * 2 - 1,
            "satisfaction": wm["joy"]       * 2 - 1,
        }

        result["model_version"] = "diary-v2"
        return result

    except Exception as e:
        log.error("일기 생성 실패 (session=%s): %s", req.session_id, e)
        event_text = _fmt(req.slots.get("event", {}))
        return {
            "title": "오늘 하루의 기록",
            "content": f"오늘은 {event_text}. 여러 감정이 교차한 하루였다.",
            "highlights": [], "challenges": [],
            "tomorrow_action": {"text": "", "time_budget": 15, "has_schedule": False, "place": "any", "social": "any"},
            "tags": ["기록", "일상"],
            "dominant_emotion": "neutral",
            "ekman_emotions": _default_ekman(),
            "wellness_metrics": _default_wellness(),
            "mood_vector": {"stability": 0.0, "vitality": 0.0, "satisfaction": 0.0},
            "model_version": "fallback-v2",
        }
