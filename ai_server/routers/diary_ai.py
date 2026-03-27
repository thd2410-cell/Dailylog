"""
POST /ai/diary/generate - 일기생성

Generates diary content, tags, action tags, Ekman emotions,
wellness metrics, and tomorrow action from check-in slots.
"""
import json
import logging
import re

from fastapi import APIRouter
from pydantic import BaseModel

from services.claude_client import get_claude_client

router = APIRouter()
log = logging.getLogger(__name__)

SLOT_LABELS = {
    "event": "오늘의 사건",
    "emotion": "감정",
    "cause": "원인",
    "highlight": "하이라이트",
    "challenge": "어려웠던 점",
    "tomorrow": "내일 계획",
    "reflection": "돌아보기",
}

EKMAN_EMOTIONS = ["anger", "disgust", "fear", "happiness", "sadness", "surprise", "neutral"]

TOOLS = [
    {
        "name": "emit_diary",
        "description": "체크인 데이터로 구조화된 일기 결과를 생성합니다.",
        "input_schema": {
            "type": "object",
            "properties": {
                "title": {"type": "string", "description": "20자 이내의 한국어 일기 제목"},
                "content": {"type": "string", "description": "300~500자의 한국어 일기 본문"},
                "highlights": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "오늘의 하이라이트 1~3개",
                },
                "challenges": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "오늘의 어려웠던 점 0~2개",
                },
                "tomorrow_action": {
                    "type": "object",
                    "properties": {
                        "content": {"type": "string", "description": "내일 할 일 또는 계획 텍스트"},
                        "time_budget": {"type": "integer", "description": "예상 소요 시간(분)"},
                        "has_schedule": {"type": "boolean", "description": "구체적 일정이면 true"},
                        "place": {"type": "string", "enum": ["indoor", "outdoor", "any"]},
                        "social": {"type": "string", "enum": ["solo", "group", "any"]},
                    },
                    "required": ["content", "time_budget", "has_schedule", "place", "social"],
                },
                "tags": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "하루를 설명하는 태그 2~5개",
                },
                "action_tags": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "추천 후보가 될 행동 중심 태그 최대 3개",
                },
                "dominant_emotion": {"type": "string", "enum": EKMAN_EMOTIONS},
                "ekman_emotions": {
                    "type": "object",
                    "properties": {
                        "anger": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "disgust": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "fear": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "happiness": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "sadness": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "surprise": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "neutral": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                    },
                    "required": EKMAN_EMOTIONS,
                },
                "wellness_metrics": {
                    "type": "object",
                    "properties": {
                        "stability": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "achievement": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "energy": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "connection": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "joy": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "ease": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                    },
                    "required": ["stability", "achievement", "energy", "connection", "joy", "ease"],
                },
            },
            "required": [
                "title",
                "content",
                "highlights",
                "challenges",
                "tomorrow_action",
                "tags",
                "action_tags",
                "dominant_emotion",
                "ekman_emotions",
                "wellness_metrics",
            ],
        },
    }
]

SYSTEM = """당신은 따뜻하고 섬세한 한국어 일기 작가이자 구조화 추출기입니다.
반드시 emit_diary 도구만 사용해 응답하세요.
제공된 슬롯 데이터만 사용하고, 없는 사실은 추측하지 마세요.

일기 작성 규칙:
- title과 content는 자연스러운 한국어로 작성하세요.
- content는 한국어 1인칭 문어체로, 따뜻하고 감성적이되 과장하지 마세요.
- highlights와 challenges는 본문과 모순되지 않는 짧은 한국어 문장으로 작성하세요.
- tags는 하루를 넓게 설명하는 명사형 태그로 작성하세요.
- action_tags는 실제 추천 후보가 될 행동 중심 태그만 작성하세요.
- dominant_emotion과 ekman_emotions는 7 Ekman 체계에 맞추세요.
- wellness_metrics는 stability, achievement, energy, connection, joy, ease를 0~1 범위로 채우세요.

tomorrow_action 규칙:
- content는 내일 할 일 또는 계획을 한국어로 간단히 작성하세요.
- has_schedule은 구체적인 날짜, 시간, 장소, 약속이 언급된 경우만 true입니다.
- time_budget은 텍스트에 없으면 활동 성격으로 추정한 분 단위 값입니다.
- place는 indoor, outdoor, any 중 하나입니다.
- social은 solo, group, any 중 하나입니다.
"""


class DiaryReq(BaseModel):
    user_key: str
    session_id: str
    slots: dict
    style_prefs: dict = {"tone": "warm", "length": "medium"}


def _fmt(value) -> str:
    if isinstance(value, dict):
        if "content" in value:
            return value["content"]
        if "text" in value:
            return value["text"]
        if "choice" in value:
            return f"{value['choice']} (scale {value.get('scale', '?')}/5)"
    return str(value)


def _extract_json_fallback(text: str) -> dict | None:
    fenced = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", text, re.DOTALL)
    if fenced:
        try:
            return json.loads(fenced.group(1))
        except Exception:
            pass

    raw = re.search(r"(\{[\s\S]*\})", text)
    if raw:
        try:
            return json.loads(raw.group(1))
        except Exception:
            pass
    return None


def _default_wellness() -> dict:
    return {
        "stability": 0.5,
        "achievement": 0.5,
        "energy": 0.5,
        "connection": 0.5,
        "joy": 0.5,
        "ease": 0.5,
    }


def _default_ekman() -> dict:
    return {
        "anger": 0.0,
        "disgust": 0.0,
        "fear": 0.0,
        "happiness": 0.3,
        "sadness": 0.0,
        "surprise": 0.0,
        "neutral": 0.7,
    }


@router.post("/generate")
def ai_diary_generate(req: DiaryReq):
    slots_text = "\n".join(
        f"- {SLOT_LABELS.get(key, key)}: {_fmt(value)}"
        for key, value in req.slots.items()
        if value
    )

    tone = req.style_prefs.get("tone", "warm")
    tone_ko = {
        "warm": "따뜻하고 공감적인",
        "neutral": "담담하고 차분한",
        "literary": "조금 더 문학적인",
    }.get(tone, "따뜻하고 공감적인")
    user_msg = (
        f"다음 체크인 슬롯을 바탕으로 {tone_ko} 한국어 일기를 작성해주세요.\n"
        f"{slots_text}\n"
        "구조는 emit_diary 도구 스키마를 따르고, 없는 내용은 절대 추측하지 마세요."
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
                    if result:
                        break

        if not result:
            raise ValueError("emit_diary 도구 응답 없음")

        if "tomorrow_action" in result:
            tomorrow = result["tomorrow_action"]
            if "content" not in tomorrow and "text" in tomorrow:
                tomorrow["content"] = tomorrow.pop("text")
            tomorrow.setdefault("time_budget", 15)
            tomorrow.setdefault("content", "")
            tomorrow.setdefault("has_schedule", False)
            tomorrow.setdefault("place", "any")
            tomorrow.setdefault("social", "any")

        result["tags"] = [
            str(tag).strip()
            for tag in (result.get("tags", []) or [])
            if str(tag).strip()
        ][:5]
        result["action_tags"] = [
            str(tag).strip()
            for tag in (result.get("action_tags", []) or [])
            if str(tag).strip()
        ][:3]

        wellness = result.get("wellness_metrics", {})
        result["wellness_metrics"] = {
            key: max(0.0, min(1.0, float(wellness.get(key, 0.5))))
            for key in ["stability", "achievement", "energy", "connection", "joy", "ease"]
        }

        ekman = result.get("ekman_emotions", {})
        result["ekman_emotions"] = {
            key: max(0.0, min(1.0, float(ekman.get(key, 0.0))))
            for key in EKMAN_EMOTIONS
        }

        if result.get("dominant_emotion") not in EKMAN_EMOTIONS:
            ek_map = result["ekman_emotions"]
            result["dominant_emotion"] = max(ek_map, key=lambda key: ek_map[key])

        wm = result["wellness_metrics"]
        result["mood_vector"] = {
            "stability": wm["stability"] * 2 - 1,
            "vitality": wm["energy"] * 2 - 1,
            "satisfaction": wm["joy"] * 2 - 1,
        }
        result["model_version"] = "diary-v2"
        return result

    except Exception as e:
        log.error("일기 생성 실패 (session=%s): %s", req.session_id, e)
        event_text = _fmt(req.slots.get("event", {}))
        return {
            "title": "오늘 하루의 기록",
            "content": f"오늘은 {event_text}. 여러 생각과 감정이 스쳐 지나간 하루였다.",
            "highlights": [],
            "challenges": [],
            "tomorrow_action": {
                "content": "",
                "time_budget": 15,
                "has_schedule": False,
                "place": "any",
                "social": "any",
            },
            "tags": ["기록", "일상"],
            "action_tags": [],
            "dominant_emotion": "neutral",
            "ekman_emotions": _default_ekman(),
            "wellness_metrics": _default_wellness(),
            "mood_vector": {"stability": 0.0, "vitality": 0.0, "satisfaction": 0.0},
            "model_version": "fallback-v2",
        }
