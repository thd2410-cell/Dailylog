-- V1__init_schema.sql
-- DailyLog 전체 스키마 (문서 섹션 4 완전 구현)

-- ── 4.1 사용자 ──────────────────────────────────────────────────────────────
CREATE TABLE users (
    user_id    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    age_group  VARCHAR(10) NOT NULL,          -- "20s", "30s"
    gender     VARCHAR(10),
    locale     VARCHAR(10) NOT NULL DEFAULT 'ko-KR'
);

CREATE TABLE user_settings (
    user_id               UUID PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    time_budget_default   INT  NOT NULL DEFAULT 15,   -- 5/10/15/30/60
    place_preference      VARCHAR(10) NOT NULL DEFAULT 'any',
    social_preference     VARCHAR(10) NOT NULL DEFAULT 'any',
    server_store_raw_diary BOOLEAN NOT NULL DEFAULT TRUE,
    local_rag_enabled      BOOLEAN NOT NULL DEFAULT TRUE
);

-- ── 4.2 체크인 세션/턴 ────────────────────────────────────────────────────────
CREATE TABLE checkin_sessions (
    session_id   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL REFERENCES users(user_id),
    date_local   DATE NOT NULL,
    status       VARCHAR(10) NOT NULL DEFAULT 'active',  -- active/finished/generated
    turn_count   INT NOT NULL DEFAULT 0,
    turn_limit   INT NOT NULL DEFAULT 7,
    filled_slots JSONB NOT NULL DEFAULT '{}',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, date_local)
);

CREATE TABLE checkin_turns (
    turn_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id     UUID NOT NULL REFERENCES checkin_sessions(session_id),
    slot           VARCHAR(20) NOT NULL,
    question_text  TEXT NOT NULL,
    answer_payload JSONB NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_turns_session ON checkin_turns(session_id);

-- ── 4.3 일기 ──────────────────────────────────────────────────────────────────
CREATE TABLE diary_entries (
    entry_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES users(user_id),
    session_id      UUID UNIQUE REFERENCES checkin_sessions(session_id),
    title           VARCHAR(200) NOT NULL,
    content         TEXT NOT NULL,
    highlights      JSONB NOT NULL DEFAULT '[]',
    challenges      JSONB NOT NULL DEFAULT '[]',
    tomorrow_action JSONB NOT NULL DEFAULT '{}',
    tags            TEXT[] NOT NULL DEFAULT '{}',
    mood_vector     JSONB NOT NULL,   -- {stability, vitality, satisfaction} ∈ [-1,1]
    model_version   VARCHAR(30) NOT NULL DEFAULT 'diary-v1',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_diary_user_date ON diary_entries(user_id, created_at DESC);

-- ── 4.4 아이템 카탈로그 ───────────────────────────────────────────────────────
CREATE TABLE items (
    item_id         VARCHAR(60) PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    category        VARCHAR(20) NOT NULL,
    duration_bucket INT NOT NULL,
    place           VARCHAR(10) NOT NULL DEFAULT 'any',
    social          VARCHAR(10) NOT NULL DEFAULT 'solo',
    intensity       VARCHAR(5)  NOT NULL DEFAULT 'low',
    mood_target     VARCHAR(15) NOT NULL,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE
);

-- ── 4.5 추천/인사이트 ─────────────────────────────────────────────────────────
CREATE TABLE recommendations (
    rec_id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID NOT NULL REFERENCES users(user_id),
    date_local     DATE NOT NULL,
    items          JSONB NOT NULL,    -- [{item_id, score, rank, reason_code}]
    chosen_item_id VARCHAR(60),
    model_version  VARCHAR(30) NOT NULL DEFAULT 'recsys-v1',
    exploration    JSONB NOT NULL DEFAULT '{}',
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_rec_user_date ON recommendations(user_id, date_local DESC);

CREATE TABLE insights_daily (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(user_id),
    date_local  DATE NOT NULL,
    segment     JSONB NOT NULL,
    metric      VARCHAR(30) NOT NULL,
    percentile  INT NOT NULL,
    statement   TEXT NOT NULL,
    sample_n    INT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, date_local)
);

-- ── 4.6 이벤트 로그 ───────────────────────────────────────────────────────────
CREATE TABLE events (
    event_id      UUID PRIMARY KEY,    -- idempotency key로 사용
    user_id       UUID NOT NULL REFERENCES users(user_id),
    timestamp     TIMESTAMPTZ NOT NULL,
    event_type    VARCHAR(20) NOT NULL,   -- impression/interaction/completion/rating/mood_checkin
    model_version VARCHAR(30),
    item_id       VARCHAR(60),
    payload       JSONB NOT NULL DEFAULT '{}'
);
CREATE INDEX idx_events_user_ts   ON events(user_id, timestamp DESC);
CREATE INDEX idx_events_item      ON events(item_id);
CREATE INDEX idx_events_type      ON events(event_type);
