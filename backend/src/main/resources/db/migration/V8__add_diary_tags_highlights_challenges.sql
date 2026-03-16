-- V8: diary 테이블에 tags, highlights, challenges JSONB 컬럼 추가
ALTER TABLE diary ADD COLUMN IF NOT EXISTS tags       JSONB NOT NULL DEFAULT '[]';
ALTER TABLE diary ADD COLUMN IF NOT EXISTS highlights JSONB NOT NULL DEFAULT '[]';
ALTER TABLE diary ADD COLUMN IF NOT EXISTS challenges JSONB NOT NULL DEFAULT '[]';
