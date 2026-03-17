"""
POST /ai/checkin/next — 질문 생성

Fix 5: JSON 추출을 정규식 기반으로 강건하게
Fix 7: Claude tool_use(Structured Output)로 JSON 실패율 최소화
"""
import json, logging, re
from fastapi import APIRouter
from fastapi.responses import JSONResponse
from pydantic import BaseModel
from services.claude_client import get_claude_client

router = APIRouter()
log    = logging.getLogger(__name__)

SLOTS_KO = {
    "event": "오늘의 사건", "emotion": "감정", "cause": "원인",
    "highlight": "하이라이트", "challenge": "어려움",
    "tomorrow": "내일 계획", "reflection": "돌아보기",
}
PRIORITY = ["event", "emotion", "cause", "highlight", "challenge", "tomorrow", "reflection"]

# ── Structured Output 도구 정의 (Fix 7) ──────────────────────────────────────
TOOLS = [
    {
        "name": "emit_question",
        "description": "체크인 다음 질문을 구조화된 형식으로 출력합니다.",
        "input_schema": {
            "type": "object",
            "properties": {
                "type": {
                    "type": "string",
                    "enum": ["next_question", "finish"],
                    "description": "응답 유형",
                },
                "slot": {
                    "type": "string",
                    "enum": ["event","emotion","cause","highlight","challenge","tomorrow","reflection"],
                    "description": "채울 슬롯 이름 (type=next_question 일 때)",
                },
                "question": {
                    "type": "string",
                    "description": "사용자에게 보여줄 질문 (30자 이내)",
                },
                "input_type": {
                    "type": "string",
                    "enum": ["text", "choice+scale"],
                    "description": "입력 방식. emotion 슬롯은 반드시 choice+scale",
                },
                "choices": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "input_type=choice+scale일 때 선택지 목록",
                },
                "scale": {
                    "type": "object",
                    "properties": {
                        "min": {"type": "integer"},
                        "max": {"type": "integer"},
                    },
                    "description": "감정 강도 척도 (min=0, max=5)",
                },
                "reason": {
                    "type": "string",
                    "description": "type=finish일 때 종료 사유",
                },
            },
            "required": ["type"],
        },
    }
]

SYSTEM = """당신은 따뜻한 일기 진행자입니다. emit_question 도구만 사용해 응답하세요.

규칙:
1. tomorrow 슬롯 질문에는 시간 예산(몇 분 가능한지)을 함께 수집
2. 없는 사실 추측/유도 금지. 질문 1개만.
3. event 채워지고 turn>=4, 또는 turn>=turn_limit → type: finish"""

FALLBACK = {
    "event":      {"type":"next_question","slot":"event","question":"오늘 가장 기억에 남는 일을 짧게 알려줘.","input_type":"text","choices":None,"scale":None},
    "emotion":    {"type":"next_question","slot":"emotion","question":"그때 어떤 감정이었어? 강도도 알려줘.","input_type":"choice+scale",
                   "choices":["기쁨","만족","평온","불안","짜증","슬픔","무기력","뿌듯","설렘","기타"],"scale":{"min":0,"max":5}},
    "tomorrow":   {"type":"next_question","slot":"tomorrow","question":"내일 하고 싶은 일이 있어? 몇 분 정도 낼 수 있어?","input_type":"text","choices":None,"scale":None},
    "cause":      {"type":"next_question","slot":"cause","question":"그 감정이 생긴 이유가 뭐였을까?","input_type":"text","choices":None,"scale":None},
    "highlight":  {"type":"next_question","slot":"highlight","question":"오늘 중 가장 좋았던 순간은?","input_type":"text","choices":None,"scale":None},
    "challenge":  {"type":"next_question","slot":"challenge","question":"오늘 힘들었던 점이 있었어?","input_type":"text","choices":None,"scale":None},
    "reflection": {"type":"next_question","slot":"reflection","question":"오늘 하루를 한마디로 표현하면?","input_type":"text","choices":None,"scale":None},
}


class NextReq(BaseModel):
    user_key: str
    session_id: str
    date_local: str
    state: dict
    conversation_history: list[dict] = []  # [{"role": "assistant"|"user", "content": "..."}]


def _extract_tool_input(msg) -> dict | None:
    """tool_use 블록에서 input 추출"""
    for block in msg.content:
        if block.type == "tool_use" and block.name == "emit_question":
            return block.input
    return None


def _extract_json_fallback(text: str) -> dict | None:
    """Fix 5: 텍스트 응답에서 JSON을 정규식으로 안전하게 추출"""
    # 코드블록 우선
    m = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", text, re.DOTALL)
    if m:
        try:
            return json.loads(m.group(1))
        except Exception:
            pass
    # 코드블록 없으면 중괄호 범위 추출
    m = re.search(r"(\{[\s\S]*\})", text)
    if m:
        try:
            return json.loads(m.group(1))
        except Exception:
            pass
    return None


@router.post("/next")
def ai_checkin_next(req: NextReq):
    filled     = req.state.get("filled_slots", {})
    missing    = req.state.get("missing_slots", [])
    turn_count = req.state.get("turn_count", 0)
    turn_limit = req.state.get("turn_limit", 7)

    # 서버 사이드 finish 조건
    has_min = "event" in filled
    if turn_count >= turn_limit or (has_min and turn_count >= 4 and not missing):
        return {"type": "finish", "reason": "done", "model_version": "server-rule"}

    next_slot = next((s for s in PRIORITY if s in missing), None)
    if not next_slot:
        return {"type": "finish", "reason": "all_filled", "model_version": "server-rule"}

    # 최근 4턴 대화 이력 포함 (같은 질문 반복 방지)
    history_text = ""
    if req.conversation_history:
        recent = req.conversation_history[-8:]  # 최대 4턴(질문+답변 각 1쌍)
        lines = []
        for m in recent:
            role = "진행자" if m.get("role") == "assistant" else "사용자"
            lines.append(f"[{role}] {m.get('content', '')}")
        history_text = "\n\n[최근 대화]\n" + "\n".join(lines) if lines else ""

    user_msg = (
        f"날짜: {req.date_local}\n"
        f"채워진 슬롯: {json.dumps(filled, ensure_ascii=False)}\n"
        f"다음 슬롯: {next_slot} ({SLOTS_KO.get(next_slot,'')})\n"
        f"턴: {turn_count}/{turn_limit}"
        f"{history_text}\n\n"
        f"금지: 이미 대화에서 언급된 내용 재질문 금지. 슬롯 '{next_slot}' 질문 1개를 emit_question 도구로 생성하세요."
    )

    try:
        msg = get_claude_client().messages.create(
            model="claude-sonnet-4-5-20250929",
            max_tokens=400,
            system=SYSTEM,
            tools=TOOLS,
            tool_choice={"type": "any"},   # Fix 7: 도구 호출 강제
            messages=[{"role": "user", "content": user_msg}],
        )

        # Fix 7: tool_use 블록 우선 파싱
        result = _extract_tool_input(msg)

        # tool_use 없으면 Fix 5: 텍스트에서 JSON 정규식 추출
        if result is None:
            for block in msg.content:
                if hasattr(block, "text"):
                    result = _extract_json_fallback(block.text)
                    if result:
                        break

        if not result or result.get("type") not in ("next_question", "finish"):
            raise ValueError(f"invalid result: {result}")

        result["model_version"] = "qgen-v1"
        return result

    except Exception as e:
        log.warning("Claude 질문 생성 실패 (slot=%s) → 폴백: %s", next_slot, e)
        fb = dict(FALLBACK.get(next_slot, FALLBACK["event"]))
        fb["model_version"] = "fallback-v1"
        return fb
