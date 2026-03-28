-- Gemini embedding 모델 전환: vector(1024) → vector(768)
-- 기존 임베딩 데이터는 hash fallback이므로 전부 삭제 후 컬럼 재생성

DROP INDEX IF EXISTS idx_diary_embeddings_cosine;

DELETE FROM diary_embeddings;

ALTER TABLE diary_embeddings
    DROP COLUMN embedding;

ALTER TABLE diary_embeddings
    ADD COLUMN embedding vector(768) NOT NULL;

CREATE INDEX idx_diary_embeddings_cosine
    ON diary_embeddings
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);
