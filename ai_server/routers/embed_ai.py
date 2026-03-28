"""
POST /ai/embed/entry — Gemini 임베딩 생성 → 일기 RAG 및 활동 유사도에 활용

GMS 프록시를 통해 Gemini embedding 모델을 호출하여 768차원 시맨틱 벡터를 생성.
GMS_KEY 미설정 시 해시 기반 폴백으로 동작 (개발/테스트 환경 전용).
"""
import os, logging, re, hashlib, math
import httpx
from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()
log    = logging.getLogger(__name__)

EMBED_MODEL = "models/gemini-embedding-exp-03-07"
PROD_DIM    = 768
DEV_DIM     = int(os.getenv("EMBED_DIM", str(PROD_DIM)))

_GMS_KEY       = os.getenv("GMS_KEY", "")
_GMS_BASE_URL  = "https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com"

# GMS 프록시에서 지원하는 엔드포인트 모델명 후보 (순서대로 시도)
_ENDPOINT_MODELS = [
    "text-embedding-004",
    "embedding-001",
    "gemini-embedding-exp-03-07",
]


class EmbedReq(BaseModel):
    entry_id: str
    content:  str
    tags:     list[str] = []


def _gemini_embed(text: str) -> list[float]:
    """GMS 프록시를 통한 Gemini 임베딩 호출 (768차원). 여러 엔드포인트 모델명을 시도."""
    body = {"model": EMBED_MODEL, "content": {"parts": [{"text": text}]}}
    last_error = None

    for endpoint_model in _ENDPOINT_MODELS:
        url = f"{_GMS_BASE_URL}/v1beta/models/{endpoint_model}:embedContent?key={_GMS_KEY}"
        try:
            resp = httpx.post(
                url,
                headers={"Content-Type": "application/json"},
                json=body,
                timeout=30.0,
            )
            if resp.status_code == 200:
                log.info("Gemini 임베딩 성공: endpoint=%s", endpoint_model)
                return resp.json()["embedding"]["values"]
            log.warning("Gemini 임베딩 %s 실패: status=%s body=%s",
                        endpoint_model, resp.status_code, resp.text[:300])
            last_error = Exception(f"{endpoint_model}: {resp.status_code}")
        except Exception as e:
            log.warning("Gemini 임베딩 %s 호출 오류: %s", endpoint_model, e)
            last_error = e

    raise last_error or Exception("모든 Gemini 엔드포인트 실패")


def _hash_embed(text: str, dim: int = DEV_DIM) -> list[float]:
    """개발 환경 폴백 — 의미론적 유사도 없음, 운영 사용 금지"""
    vec    = [0.0] * dim
    tokens = re.findall(r"[\w가-힣]+", (text or "").lower())
    if not tokens:
        return vec
    for tok in tokens:
        h   = hashlib.md5(tok.encode()).digest()
        idx = int.from_bytes(h[:4], "big") % dim
        val = (int.from_bytes(h[4:8], "big") % 1000) / 1000.0
        vec[idx] += val
    norm = math.sqrt(sum(x * x for x in vec)) or 1.0
    return [x / norm for x in vec]


@router.post("/entry")
def embed_entry(req: EmbedReq):
    text = f"{' '.join(req.tags)} {req.content[:800]}"

    if _GMS_KEY:
        try:
            vector = _gemini_embed(text)
            return {
                "entry_id": req.entry_id,
                "vector":   vector,
                "dim":      len(vector),
                "model":    EMBED_MODEL,
                "error":    None,
            }
        except Exception as e:
            log.warning("Gemini 임베딩 실패 → 해시 폴백: %s", e)

    log.warning("해시 임베딩 사용 중 — 운영 환경에서는 GMS_KEY 설정 필요")
    vector = _hash_embed(text, dim=DEV_DIM)
    return {
        "entry_id": req.entry_id,
        "vector":   vector,
        "dim":      DEV_DIM,
        "model":    "hash-fallback",
        "error":    "gemini_unavailable",
    }
