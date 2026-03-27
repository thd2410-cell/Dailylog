``"""
POST /ai/checkin/next — 자연스러운 대화 + 실시간 슬롯 추론

AI가 친구처럼 대화하며 7가지 슬롯을 자연스럽게 채웁니다.
슬롯 추적은 서버가 담당합니다.
"""
import logging
from fastapi import APIRouter
from pydantic import BaseModel
from services.claude_client import get_claude_client

router = APIRouter()
log    = logging.getLogger(__name__)

ALL_SLOTS = {"event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection"}

TOOL = {
    "name": "reply",
    "description": "사용자에게 보낼 응답과 대화에서 추론한 슬롯을 반환합니다.",
    "input_schema": {
        "type": "object",
        "properties": {
            "message": {
                "type": "string",
                "description": "사용자에게 보낼 메시지. 반말, 짧게, 친구처럼. 공감 먼저, 질문은 하나만.",
            },
            "extracted_slots": {
                "type": "object",
                "description": (
                    "대화 전체에서 추론 가능한 슬롯만 포함. "
                    "불확실하면 넣지 마세요. already_extracted에 있는 것도 새 정보가 있으면 갱신."
                ),
                "properties": {
                    "event":      {"type": "string", "description": "오늘 있었던 일/활동"},
                    "emotion":    {"type": "string", "description": "감정과 강도 (예: 뿌듯함, 강도 4/5)"},
                    "cause":      {"type": "string", "description": "그 감정이 든 이유"},
                    "highlight":  {"type": "string", "description": "오늘 가장 좋았던 순간"},
                    "challenge":  {"type": "string", "description": "힘들었던 점"},
                    "tomorrow":   {"type": "string", "description": "내일 계획"},
                    "reflection": {"type": "string", "description": "하루를 돌아본 생각"},
                },
                "additionalProperties": False,
            },
            "is_done": {
                "type": "boolean",
                "description": "7개 슬롯 모두 채워졌거나 turn_limit 도달했을 때만 true.",
            },
        },
        "required": ["message", "extracted_slots", "is_done"],
    },
}

SYSTEM = """너는 오늘 하루를 같이 돌아봐 주는 따뜻한 친구야. reply 도구만 써서 응답해.

[대화 방식]
- 친구한테 얘기하듯 자연스럽게, 반말로.
- 상대방이 한 말에 먼저 공감하거나 반응해. 그다음에 궁금한 거 하나만 물어봐.
- 질문은 딱 하나. 여러 개 묻지 마.
- 짧고 가볍게. 너무 무겁거나 형식적이지 않게.
- 슬롯 채우려고 캐묻는 티 내지 마. 자연스러운 대화처럼 해.

[나쁜 예 vs 좋은 예]
사용자: "오랜만에 친구들이랑 풋살하고 회식했어"
나쁜 응답: "그때 어떤 감정이 들었나요?"
좋은 응답: "오~ 오랜만에 풋살했구나! 몸은 안 망가졌어?ㅋㅋ 회식까지 했으면 완전 꽉 찬 하루네"

사용자: "뭘 오랜만에 풋살하니까 스트레스도 풀리고 좋았지"
나쁜 응답: "그렇게 느낀 이유가 뭐라고 생각해?"
좋은 응답: "오랜만에 뛰었더니 확실히 달랐겠다ㅋㅋ 회식 분위기는 어땠어?"

[슬롯 추론]
대화에서 자연스럽게 알 수 있는 정보를 extracted_slots에 담아.
- 명시적으로 말하지 않아도 맥락에서 합리적으로 추론되면 포함해.
- 불확실하면 넣지 마.
- already_extracted에 이미 있으면 새 정보가 있을 때만 갱신해.

필요한 7가지 슬롯:
  event(오늘 있었던 일) / emotion(감정+강도) / cause(감정 이유) /
  highlight(가장 좋았던 순간) / challenge(힘든 점) / tomorrow(내일 계획) / reflection(돌아보기)

[마무리 조건]
- 7개 슬롯이 모두 채워졌을 때만 is_done: true로 자연스럽게 마무리해.
- turn >= turn_limit이면 슬롯이 덜 채워져도 반드시 is_done: true.
- 슬롯이 남아있으면 절대 is_done: true 하지 마."""


class NextReq(BaseModel):
    user_key:             str
    session_id:           str
    date_local:           str
    turn_count:           int  = 0
    turn_limit:           int  = 12
    already_extracted:    dict = {}
    conversation_history: list[dict] = []


def _get_tool_result(msg) -> dict | None:
    for block in msg.content:
        if block.type == "tool_use" and block.name == "reply":
            return block.input
    return None


@router.post("/next")
def ai_checkin_next(req: NextReq):
    # turn_limit 초과 → 즉시 종료
    if req.turn_count >= req.turn_limit:
        return {
            "type":            "finish",
            "message":         "오늘 하루 얘기해줘서 고마워. 수고했어!",
            "extracted_slots": req.already_extracted,
            "model_version":   "server-rule",
        }

    # 대화 이력 → Claude messages 형식
    messages = [
        {"role": m["role"], "content": m["content"]}
        for m in req.conversation_history
        if m.get("role") in ("user", "assistant") and m.get("content")
    ]

    # 현재 채워진/빠진 슬롯 계산
    filled  = set(req.already_extracted.keys())
    missing = ALL_SLOTS - filled

    context = (
        f"[현재 상태]\n"
        f"날짜: {req.date_local} | 턴: {req.turn_count}/{req.turn_limit}\n"
        f"already_extracted: {req.already_extracted or '없음'}\n"
        f"아직 못 파악한 슬롯: {sorted(missing) if missing else '없음 (모두 채워짐)'}\n\n"
        f"위 대화에서 슬롯을 추론하고 자연스러운 응답을 reply 도구로 반환해."
    )

    messages_with_ctx = messages + [{"role": "user", "content": context}]

    try:
        msg = get_claude_client().messages.create(
            model="claude-sonnet-4-5-20250929",
            max_tokens=600,
            system=SYSTEM,
            tools=[TOOL],
            tool_choice={"type": "any"},
            messages=messages_with_ctx,
        )

        result = _get_tool_result(msg)
        if not result:
            raise ValueError("tool not called")

        # 슬롯이 덜 채워졌는데 is_done=true면 강제 취소
        newly_filled = set(result.get("extracted_slots", {}).keys())
        all_filled   = filled | newly_filled
        if result.get("is_done") and not ALL_SLOTS.issubset(all_filled) and req.turn_count < req.turn_limit:
            result["is_done"] = False

        return {
            "type":            "finish" if result["is_done"] else "continue",
            "message":         result["message"],
            "extracted_slots": result.get("extracted_slots", {}),
            "model_version":   "conv-v2",
        }

    except Exception as e:
        log.warning("Claude 호출 실패: %s", e)
        return {
            "type":            "continue",
            "message":         "어, 잠깐 딴생각 했어ㅋㅋ 오늘 어떻게 됐어?",
            "extracted_slots": req.already_extracted,
            "model_version":   "error",
        }
