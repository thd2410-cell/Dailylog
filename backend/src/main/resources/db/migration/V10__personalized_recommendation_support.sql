-- ============================================================
-- Personalized recommendation support
-- ============================================================

ALTER TABLE activity_catalog
    ADD COLUMN IF NOT EXISTS duration_min INT NOT NULL DEFAULT 15,
    ADD COLUMN IF NOT EXISTS place_type VARCHAR(20) NOT NULL DEFAULT 'any',
    ADD COLUMN IF NOT EXISTS social_type VARCHAR(20) NOT NULL DEFAULT 'any',
    ADD COLUMN IF NOT EXISTS intensity VARCHAR(20) NOT NULL DEFAULT 'low',
    ADD COLUMN IF NOT EXISTS category VARCHAR(30) NOT NULL DEFAULT 'mindful';

UPDATE activity_catalog
SET duration_min = CASE activity_id
        WHEN 1 THEN 5 WHEN 2 THEN 15 WHEN 3 THEN 5 WHEN 4 THEN 5 WHEN 5 THEN 10 WHEN 6 THEN 10
        WHEN 7 THEN 10 WHEN 8 THEN 10 WHEN 9 THEN 5 WHEN 10 THEN 15 WHEN 11 THEN 10 WHEN 12 THEN 10
        WHEN 13 THEN 10 WHEN 14 THEN 10 WHEN 15 THEN 15 WHEN 16 THEN 30 WHEN 17 THEN 20 WHEN 18 THEN 10
        WHEN 19 THEN 15 WHEN 20 THEN 20 WHEN 21 THEN 15 WHEN 22 THEN 15 WHEN 23 THEN 10 WHEN 24 THEN 20
        WHEN 25 THEN 10 WHEN 26 THEN 15 WHEN 27 THEN 10 WHEN 28 THEN 10 WHEN 29 THEN 20 WHEN 30 THEN 30
        WHEN 31 THEN 10 WHEN 32 THEN 10 WHEN 33 THEN 15 WHEN 34 THEN 30 WHEN 35 THEN 15 WHEN 36 THEN 15
        ELSE duration_min
    END,
    place_type = CASE activity_id
        WHEN 2 THEN 'outdoor' WHEN 10 THEN 'outdoor' WHEN 16 THEN 'outdoor'
        WHEN 26 THEN 'outdoor' WHEN 29 THEN 'outdoor'
        ELSE 'indoor'
    END,
    social_type = CASE activity_id
        WHEN 13 THEN 'group' WHEN 14 THEN 'group' WHEN 15 THEN 'group'
        WHEN 16 THEN 'group' WHEN 17 THEN 'group' WHEN 18 THEN 'group'
        ELSE 'solo'
    END,
    intensity = CASE activity_id
        WHEN 2 THEN 'medium' WHEN 5 THEN 'medium' WHEN 16 THEN 'medium'
        WHEN 34 THEN 'medium'
        ELSE 'low'
    END,
    category = CASE
        WHEN activity_id BETWEEN 1 AND 6 THEN 'physical'
        WHEN activity_id BETWEEN 7 AND 12 THEN 'emotional'
        WHEN activity_id BETWEEN 13 AND 18 THEN 'social'
        WHEN activity_id BETWEEN 19 AND 24 THEN 'growth'
        WHEN activity_id BETWEEN 25 AND 30 THEN 'mindful'
        WHEN activity_id BETWEEN 31 AND 36 THEN 'work'
        ELSE category
    END;

ALTER TABLE todo_items
    ADD COLUMN IF NOT EXISTS completed_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS activity_id INT NULL,
    ADD COLUMN IF NOT EXISTS recommended_rec_id INT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'FK_TODO_ITEMS_ACTIVITY'
    ) THEN
        ALTER TABLE "todo_items"
            ADD CONSTRAINT "FK_TODO_ITEMS_ACTIVITY"
            FOREIGN KEY ("activity_id") REFERENCES "activity_catalog"("activity_id");
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'FK_TODO_ITEMS_RECOMMENDATION'
    ) THEN
        ALTER TABLE "todo_items"
            ADD CONSTRAINT "FK_TODO_ITEMS_RECOMMENDATION"
            FOREIGN KEY ("recommended_rec_id") REFERENCES "recommendations"("rec_id");
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS recommendation_impressions (
    "impression_id"    BIGSERIAL        NOT NULL,
    "user_id"          UUID             NOT NULL,
    "session_id"       UUID             NOT NULL,
    "rec_id"           INT              NULL,
    "activity_id"      INT              NOT NULL,
    "selected_axis"    VARCHAR(20)      NOT NULL,
    "source_type"      VARCHAR(30)      NOT NULL,
    "rank_order"       INT              NOT NULL,
    "score_total"      DOUBLE PRECISION NULL,
    "score_axis"       DOUBLE PRECISION NULL,
    "score_preference" DOUBLE PRECISION NULL,
    "score_similarity" DOUBLE PRECISION NULL,
    "score_context"    DOUBLE PRECISION NULL,
    "score_bandit"     DOUBLE PRECISION NULL,
    "shown_at"         TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "PK_RECOMMENDATION_IMPRESSIONS" PRIMARY KEY ("impression_id"),
    CONSTRAINT "FK_REC_IMPRESSIONS_USER"
        FOREIGN KEY ("user_id") REFERENCES "users"("user_id"),
    CONSTRAINT "FK_REC_IMPRESSIONS_SESSION"
        FOREIGN KEY ("session_id") REFERENCES "conversation_sessions"("session_id"),
    CONSTRAINT "FK_REC_IMPRESSIONS_REC"
        FOREIGN KEY ("rec_id") REFERENCES "recommendations"("rec_id"),
    CONSTRAINT "FK_REC_IMPRESSIONS_ACTIVITY"
        FOREIGN KEY ("activity_id") REFERENCES "activity_catalog"("activity_id")
);

CREATE INDEX IF NOT EXISTS idx_recommendation_impressions_user_shown_at
    ON recommendation_impressions(user_id, shown_at DESC);
CREATE INDEX IF NOT EXISTS idx_recommendation_impressions_session
    ON recommendation_impressions(session_id);
