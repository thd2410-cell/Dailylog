-- V4__missing_features.sql
-- PRD 미구현 기능 스키마 추가

-- ── us-f-003: 온보딩 (사용 목적 & 관심사) ────────────────────────────────────
ALTER TABLE users ADD COLUMN IF NOT EXISTS purposes       TEXT[]  NOT NULL DEFAULT '{}';
ALTER TABLE users ADD COLUMN IF NOT EXISTS interests      TEXT[]  NOT NULL DEFAULT '{}';
ALTER TABLE users ADD COLUMN IF NOT EXISTS onboarding_done BOOLEAN NOT NULL DEFAULT FALSE;

-- ── us-f-005: FCM 토큰 관리 ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS fcm_tokens (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    token      TEXT NOT NULL,
    device_id  VARCHAR(200),
    is_active  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_fcm_user  ON fcm_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_fcm_token ON fcm_tokens(token);

-- ── di-f-002: 일기 사진 첨부 ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS diary_photos (
    photo_id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entry_id   UUID NOT NULL REFERENCES diary_entries(entry_id) ON DELETE CASCADE,
    user_id    UUID NOT NULL REFERENCES users(user_id)          ON DELETE CASCADE,
    url        TEXT NOT NULL,
    sort_order INT  NOT NULL DEFAULT 0,
    metadata   JSONB NOT NULL DEFAULT '{}',   -- {rotation, width, height}
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_photo_entry ON diary_photos(entry_id);

-- ── di-f-003: 일기 수정 / 보관 ───────────────────────────────────────────────
ALTER TABLE diary_entries ADD COLUMN IF NOT EXISTS is_archived BOOLEAN     NOT NULL DEFAULT FALSE;
ALTER TABLE diary_entries ADD COLUMN IF NOT EXISTS updated_at  TIMESTAMPTZ;

-- ── ci-f-001: 전날 성과 체크 (별점) ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS daily_ratings (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    date_local DATE NOT NULL,
    rating     INT  NOT NULL CHECK (rating BETWEEN 0 AND 10),
    comment    TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, date_local)
);
