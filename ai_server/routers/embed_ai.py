"""
POST /ai/embed/entry — 임베딩 생성 → 앱 로컬 RAG 동기화용

[DEAD CODE] main.py에서 라우터 등록 제거됨.
현재 메모리는 LocalRagStore(wellness 6축 벡터)가 담당.
semantic embed 재도입 시: main.py에 include_router 재추가 + AiServerClient.embedEntry() 복구.
"""
import os, logging, re, hashlib, math
from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter()
log    = logging.getLogger(__name__)

# Anthropic 클라이언트 (voyage 임베딩용)
try:
    import anthropic as _anthropic
    _client = _anthropic.Anthropic(api_key=os.getenv("ANTHROPIC_API_KEY", ""))
    _ANTHROPIC_OK = True
except ImportError:
    _client = None
    _ANTHROPIC_OK = False

EMBED_MODEL = "voyage-3"
PROD_DIM    = 1024   # voyage-3 차원
DEV_DIM     = int(os.getenv("EMBED_DIM", str(PROD_DIM)))


class EmbedReq(BaseModel):
    entry_id: str
    content:  str
    tags:     list[str] = []


def _voyage_embed(text: str) -> list[float]:
    """Fix 3: Anthropic voyage-3 임베딩 (의미론적 유사도 가능)"""
    resp   = _client.beta.embeddings.create(model=EMBED_MODEL, input=[text])
    return resp.data[0].embedding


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

    # Fix 3: voyage-3 우선 시도
    if _ANTHROPIC_OK and os.getenv("ANTHROPIC_API_KEY"):
        try:
            vector = _voyage_embed(text)
            return {
                "entry_id": req.entry_id,
                "vector":   vector,
                "dim":      len(vector),
                "model":    EMBED_MODEL,
                "error":    None,
            }
        except Exception as e:
            log.warning("voyage 임베딩 실패 → 해시 폴백: %s", e)

    # Fix 3: 해시 폴백 (개발/테스트 환경)
    log.warning("해시 임베딩 사용 중 — 운영 환경에서는 ANTHROPIC_API_KEY 설정 필요")
    vector = _hash_embed(text, dim=DEV_DIM)
    return {
        "entry_id": req.entry_id,
        "vector":   vector,
        "dim":      DEV_DIM,
        "model":    "hash-fallback",
        "error":    "voyage_unavailable",
    }
