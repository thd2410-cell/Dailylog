"""
DailyLog AI Server — Compute Layer v2
- Claude API 사용: 질문생성(checkin/next), 일기생성(diary/generate),
                   인사이트 텍스트(insight/text), 추천 reason_text(recsys/recommend)
- 추천 랭킹: 룰 + Thompson Sampling + RAG rerank (Bandit)
- DB 직접 접근 없음 — Backend가 stats를 집계해서 전달
"""
import logging
import time
import uuid
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from routers import checkin_ai, diary_ai, feedback_ai, recsys_ops, recsys_serve
# embed_ai: semantic embed 경로 미사용 (앱 LocalRagStore가 wellness 벡터 메모리 담당)
# 재활성화 시: from routers import embed_ai 후 app.include_router(embed_ai.router, ...) 추가
from services.claude_client import init_claude_client

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s — %(message)s")
logger = logging.getLogger(__name__)


@asynccontextmanager
async def lifespan(app: FastAPI):
    init_claude_client()
    yield


app = FastAPI(title="DailyLog AI Server", version="2.0.0", lifespan=lifespan)

# ── 미들웨어: request-id 주입 + latency 로깅 ─────────────────────────────────
@app.middleware("http")
async def request_id_and_logging(request: Request, call_next):
    rid   = request.headers.get("X-Request-ID", str(uuid.uuid4())[:8])
    start = time.perf_counter()
    response = await call_next(request)
    elapsed  = (time.perf_counter() - start) * 1000
    logger.info("req_id=%s %s %s → %s  %.1fms",
                rid, request.method, request.url.path, response.status_code, elapsed)
    response.headers["X-Request-ID"] = rid
    response.headers["X-Latency-Ms"] = f"{elapsed:.1f}"
    return response

# ── 전역 에러 핸들러: 응답 형식 통일 (Fix 9) ──────────────────────────────────
@app.exception_handler(Exception)
async def global_error_handler(request: Request, exc: Exception):
    logger.exception("unhandled error path=%s: %s", request.url.path, exc)
    return JSONResponse(
        status_code=500,
        content={"error": "internal_server_error", "detail": str(exc)},
    )

# ── 라우터 ────────────────────────────────────────────────────────────────────
app.include_router(checkin_ai.router,  prefix="/ai/checkin",  tags=["checkin"])
app.include_router(diary_ai.router,    prefix="/ai/diary",    tags=["diary"])
app.include_router(feedback_ai.router, prefix="/ai/feedback", tags=["feedback"])
app.include_router(feedback_ai.router, prefix="/ai/insight",  tags=["insight"])   # /ai/insight/text
app.include_router(recsys_ops.router,   prefix="/ai/recsys",   tags=["recsys-ops"])
app.include_router(recsys_serve.router, prefix="/ai/recsys",   tags=["recsys-serve"])

@app.get("/health")
def health():
    return {"status": "ok", "version": "2.0.0"}
