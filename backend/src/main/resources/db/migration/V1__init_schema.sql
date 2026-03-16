-- ============================================================
-- DailyLog 초기 스키마 (PostgreSQL 16)
-- Flyway V1: 전체 테이블 생성
-- ============================================================

-- 1. users
CREATE TABLE IF NOT EXISTS "users" (
    "user_id"       UUID            NOT NULL,
    "email"         VARCHAR(30)     NOT NULL,
    "username"      VARCHAR(30)     NOT NULL,
    "password_hash" VARCHAR(255)    NOT NULL,
    "nickname"      VARCHAR(30)     NOT NULL,
    "name"          VARCHAR(30)     NOT NULL,
    "birth_date"    DATE            NOT NULL,
    "gender"        VARCHAR(10)     NOT NULL,
    "job"           VARCHAR(30)     NULL,
    "region"        VARCHAR(100)    NULL,
    "role"          VARCHAR(20)     NOT NULL DEFAULT 'USER',
    "is_active"     BOOLEAN         NOT NULL DEFAULT TRUE,
    "created_at"    TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at"    TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "PK_USERS" PRIMARY KEY ("user_id"),
    CONSTRAINT "UQ_USERS_EMAIL" UNIQUE ("email")
);

-- 2. common_codes
CREATE TABLE IF NOT EXISTS "common_codes" (
    "code_id"       VARCHAR(20)     NOT NULL,
    "group_code"    VARCHAR(20)     NOT NULL,
    "code_name"     VARCHAR(50)     NOT NULL,
    "sort_order"    INT             NULL,
    "is_use"        BOOLEAN         NOT NULL DEFAULT TRUE,
    CONSTRAINT "PK_COMMON_CODES" PRIMARY KEY ("code_id")
);

-- 3. user_interests
CREATE TABLE IF NOT EXISTS "user_interests" (
    "user_interest_id"  SERIAL          NOT NULL,
    "user_id"           UUID            NOT NULL,
    "code_id"           VARCHAR(20)     NOT NULL,
    CONSTRAINT "PK_USER_INTERESTS" PRIMARY KEY ("user_interest_id"),
    CONSTRAINT "FK_USER_INTERESTS_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id"),
    CONSTRAINT "FK_USER_INTERESTS_CODE" FOREIGN KEY ("code_id") REFERENCES "common_codes"("code_id")
);

-- 4. user_purposes
CREATE TABLE IF NOT EXISTS "user_purposes" (
    "user_purpose_id"   SERIAL          NOT NULL,
    "user_id"           UUID            NOT NULL,
    "code_id"           VARCHAR(20)     NOT NULL,
    CONSTRAINT "PK_USER_PURPOSES" PRIMARY KEY ("user_purpose_id"),
    CONSTRAINT "FK_USER_PURPOSES_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id"),
    CONSTRAINT "FK_USER_PURPOSES_CODE" FOREIGN KEY ("code_id") REFERENCES "common_codes"("code_id")
);

-- 5. conversation_sessions
CREATE TABLE IF NOT EXISTS "conversation_sessions" (
    "session_id"        SERIAL          NOT NULL,
    "user_id"           UUID            NOT NULL,
    "session_date"      DATE            NOT NULL,
    "slot_status_json"  JSONB           NOT NULL DEFAULT '{}'::jsonb,
    "is_completed"      BOOLEAN         NOT NULL DEFAULT FALSE,
    "updated_at"        TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "PK_CONVERSATION_SESSIONS" PRIMARY KEY ("session_id"),
    CONSTRAINT "FK_CONV_SESSIONS_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id")
);

-- 6. conversation_messages
CREATE TABLE IF NOT EXISTS "conversation_messages" (
    "message_id"    BIGSERIAL       NOT NULL,
    "session_id"    INT             NOT NULL,
    "role"          VARCHAR(10)     NOT NULL,
    "content"       TEXT            NOT NULL,
    "created_at"    TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "PK_CONVERSATION_MESSAGES" PRIMARY KEY ("message_id"),
    CONSTRAINT "FK_CONV_MESSAGES_SESSION" FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id")
);

-- 7. diary
CREATE TABLE IF NOT EXISTS "diary" (
    "diary_id"      SERIAL          NOT NULL,
    "session_id"    INT             NOT NULL,
    "user_id"       UUID            NOT NULL,
    "title"         VARCHAR(100)    NOT NULL,
    "body"          TEXT            NULL,
    "tags"          JSONB           NULL,
    "highlights"    JSONB           NULL,
    "challenges"    JSONB           NULL,
    "created_at"    TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at"    TIMESTAMPTZ     NULL,
    CONSTRAINT "PK_DIARY" PRIMARY KEY ("diary_id"),
    CONSTRAINT "FK_DIARY_SESSION" FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id"),
    CONSTRAINT "FK_DIARY_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id")
);

-- 8. diary_photo
CREATE TABLE IF NOT EXISTS "diary_photo" (
    "photo_id"      SERIAL          NOT NULL,
    "diary_id"      INT             NOT NULL,
    "image_url"     TEXT            NOT NULL,
    "display_order" INT             NOT NULL DEFAULT 1,
    "uploaded_at"   TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "width"         INT             NULL,
    "height"        INT             NULL,
    "file_size"     BIGINT          NULL,
    CONSTRAINT "PK_DIARY_PHOTO" PRIMARY KEY ("photo_id"),
    CONSTRAINT "FK_DIARY_PHOTO_DIARY" FOREIGN KEY ("diary_id") REFERENCES "diary"("diary_id")
);

-- 9. todo_items
CREATE TABLE IF NOT EXISTS "todo_items" (
    "todo_id"           SERIAL          NOT NULL,
    "user_id"           UUID            NOT NULL,
    "session_id"        INT             NOT NULL,
    "content"           VARCHAR(255)    NOT NULL,
    "due_date"          TIMESTAMPTZ     NULL,
    "google_event_id"   VARCHAR(255)    NULL,
    CONSTRAINT "PK_TODO_ITEMS" PRIMARY KEY ("todo_id"),
    CONSTRAINT "FK_TODO_ITEMS_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id"),
    CONSTRAINT "FK_TODO_ITEMS_SESSION" FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id")
);

-- 10. activity_catalog
CREATE TABLE IF NOT EXISTS "activity_catalog" (
    "activity_id"   SERIAL          NOT NULL,
    "target_axis"   VARCHAR(20)     NOT NULL,
    "title"         VARCHAR(50)     NOT NULL,
    "description"   VARCHAR(100)    NULL,
    CONSTRAINT "PK_ACTIVITY_CATALOG" PRIMARY KEY ("activity_id"),
    CONSTRAINT "FK_ACTIVITY_CATALOG_AXIS" FOREIGN KEY ("target_axis") REFERENCES "common_codes"("code_id")
);

-- 11. recommendations
CREATE TABLE IF NOT EXISTS "recommendations" (
    "rec_id"            SERIAL          NOT NULL,
    "user_id"           UUID            NOT NULL,
    "session_id"        INT             NOT NULL,
    "activity_id"       INT             NOT NULL,
    "feedback_score"    INT             NULL,
    "is_success"        BOOLEAN         NULL,
    CONSTRAINT "PK_RECOMMENDATIONS" PRIMARY KEY ("rec_id"),
    CONSTRAINT "FK_RECOMMENDATIONS_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id"),
    CONSTRAINT "FK_RECOMMENDATIONS_SESSION" FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id"),
    CONSTRAINT "FK_RECOMMENDATIONS_ACTIVITY" FOREIGN KEY ("activity_id") REFERENCES "activity_catalog"("activity_id")
);

-- 12. bandit_stats
CREATE TABLE IF NOT EXISTS "bandit_stats" (
    "stat_id"       SERIAL          NOT NULL,
    "selected_axis" VARCHAR(20)     NOT NULL,
    "activity_id"   INT             NOT NULL,
    "success_count" INT             NOT NULL DEFAULT 0,
    "failure_count" INT             NOT NULL DEFAULT 0,
    CONSTRAINT "PK_BANDIT_STATS" PRIMARY KEY ("stat_id"),
    CONSTRAINT "FK_BANDIT_STATS_AXIS" FOREIGN KEY ("selected_axis") REFERENCES "common_codes"("code_id"),
    CONSTRAINT "FK_BANDIT_STATS_ACTIVITY" FOREIGN KEY ("activity_id") REFERENCES "activity_catalog"("activity_id"),
    CONSTRAINT "UQ_BANDIT_AXIS_ACTIVITY" UNIQUE ("selected_axis", "activity_id")
);

-- 13. daily_insights
CREATE TABLE IF NOT EXISTS "daily_insights" (
    "insight_id"        SERIAL          NOT NULL,
    "session_id"        INT             NOT NULL,
    "user_id"           UUID            NOT NULL,
    "ekman_emotions"    JSONB           NOT NULL,
    "wellness_scores"   JSONB           NOT NULL,
    "selected_axis"     VARCHAR(20)     NOT NULL,
    CONSTRAINT "PK_DAILY_INSIGHTS" PRIMARY KEY ("insight_id"),
    CONSTRAINT "FK_DAILY_INSIGHTS_SESSION" FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id"),
    CONSTRAINT "FK_DAILY_INSIGHTS_USER" FOREIGN KEY ("user_id") REFERENCES "users"("user_id")
);

-- ============================================================
-- 인덱스
-- ============================================================
CREATE UNIQUE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_conv_sessions_user_date ON conversation_sessions(user_id, session_date);
CREATE INDEX IF NOT EXISTS idx_conv_messages_session ON conversation_messages(session_id);
CREATE INDEX IF NOT EXISTS idx_diary_user ON diary(user_id);
CREATE INDEX IF NOT EXISTS idx_diary_session ON diary(session_id);
CREATE INDEX IF NOT EXISTS idx_recommendations_user ON recommendations(user_id);
CREATE INDEX IF NOT EXISTS idx_daily_insights_user ON daily_insights(user_id);
CREATE INDEX IF NOT EXISTS idx_todo_items_user ON todo_items(user_id);
