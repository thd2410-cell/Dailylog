from datetime import datetime, timezone
from typing import List

from fastapi import FastAPI
from pydantic import BaseModel, Field

app = FastAPI(title="DailyLog AI Service", version="0.1.0")


class AnalyzeRequest(BaseModel):
    text: str = Field(min_length=1, max_length=4000)


class AnalyzeResponse(BaseModel):
    sentiment: str
    keywords: List[str]
    action_plan: str
    analyzed_at: str


@app.get("/health")
def health() -> dict:
    return {
        "service": "dailylog-ai",
        "status": "ok",
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }


@app.post("/v1/analyze", response_model=AnalyzeResponse)
def analyze(payload: AnalyzeRequest) -> AnalyzeResponse:
    tokens = [token.strip(".,!?") for token in payload.text.split()]
    keywords = [token for token in tokens if len(token) >= 2][:5]
    sentiment = "neutral"
    positive_words = {"좋다", "행복", "즐거움", "성취", "감사"}
    negative_words = {"힘들다", "불안", "우울", "짜증", "걱정"}

    if any(word in payload.text for word in positive_words):
        sentiment = "positive"
    elif any(word in payload.text for word in negative_words):
        sentiment = "negative"

    action_plan = "내일 아침 가장 중요한 한 가지를 먼저 완료하세요."
    return AnalyzeResponse(
        sentiment=sentiment,
        keywords=keywords,
        action_plan=action_plan,
        analyzed_at=datetime.now(timezone.utc).isoformat(),
    )
