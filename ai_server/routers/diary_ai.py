"""
POST /ai/diary/generate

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
    "event": "event",
    "emotion": "emotion",
    "cause": "cause",
    "highlight": "highlight",
    "challenge": "challenge",
    "tomorrow": "tomorrow",
    "reflection": "reflection",
}

EKMAN_EMOTIONS = ["anger", "disgust", "fear", "happiness", "sadness", "surprise", "neutral"]

TOOLS = [
    {
        "name": "emit_diary",
        "description": "Generate a diary result from check-in data.",
        "input_schema": {
            "type": "object",
            "properties": {
                "title": {"type": "string"},
                "content": {"type": "string"},
                "highlights": {"type": "array", "items": {"type": "string"}},
                "challenges": {"type": "array", "items": {"type": "string"}},
                "tomorrow_action": {
                    "type": "object",
                    "properties": {
                        "content": {"type": "string"},
                        "time_budget": {"type": "integer"},
                        "has_schedule": {"type": "boolean"},
                        "place": {"type": "string", "enum": ["indoor", "outdoor", "any"]},
                        "social": {"type": "string", "enum": ["solo", "group", "any"]},
                    },
                    "required": ["content", "time_budget", "has_schedule", "place", "social"],
                },
                "tags": {"type": "array", "items": {"type": "string"}},
                "action_tags": {"type": "array", "items": {"type": "string"}},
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

SYSTEM = """You generate a diary result from check-in slots.
Use only the provided slot data.
Do not invent facts that are not grounded in the input.
Return the result using the emit_diary tool.
tags should describe the day broadly.
action_tags should contain only actionable recommendation candidates.
dominant_emotion and ekman_emotions must follow the 7 Ekman emotions.
wellness_metrics must contain stability, achievement, energy, connection, joy, and ease in the 0~1 range.
For tomorrow_action:
- has_schedule is true only when there is a concrete scheduled plan
- time_budget is estimated in minutes if missing
- place is one of indoor, outdoor, any
- social is one of solo, group, any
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
    user_msg = (
        f"Generate a {tone} diary result from the following check-in slots.\n"
        f"{slots_text}\n"
        "Do not invent missing details."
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
            raise ValueError("emit_diary tool output not found")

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
        log.error("Diary generation failed (session=%s): %s", req.session_id, e)
        event_text = _fmt(req.slots.get("event", {}))
        return {
            "title": "Today diary",
            "content": f"Today was about {event_text}. I am recording the day briefly.",
            "highlights": [],
            "challenges": [],
            "tomorrow_action": {
                "content": "",
                "time_budget": 15,
                "has_schedule": False,
                "place": "any",
                "social": "any",
            },
            "tags": ["record", "daily"],
            "action_tags": [],
            "dominant_emotion": "neutral",
            "ekman_emotions": _default_ekman(),
            "wellness_metrics": _default_wellness(),
            "mood_vector": {"stability": 0.0, "vitality": 0.0, "satisfaction": 0.0},
            "model_version": "fallback-v2",
        }
