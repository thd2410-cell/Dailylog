ㅍ-- ============================================================
-- Recommendation schema upgrade for single daily recommendation
-- Adds fields required by routing / recall / feedback flow
-- ============================================================

-- 1. daily_insights: keep existing wellness_scores and add an explicit six-state column
ALTER TABLE daily_insights
    ADD COLUMN IF NOT EXISTS six_state_scores JSONB;

UPDATE daily_insights
SET six_state_scores = wellness_scores
WHERE six_state_scores IS NULL;

ALTER TABLE daily_insights
    ALTER COLUMN six_state_scores SET NOT NULL;

-- 2. recommendations: store routing metadata and creation time
ALTER TABLE recommendations
    ADD COLUMN IF NOT EXISTS selected_axis VARCHAR(20),
    ADD COLUMN IF NOT EXISTS source_type VARCHAR(30),
    ADD COLUMN IF NOT EXISTS candidate_ids JSONB,
    ADD COLUMN IF NOT EXISTS reason_text TEXT,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'fk_recommendations_selected_axis'
    ) THEN
        ALTER TABLE recommendations
            ADD CONSTRAINT fk_recommendations_selected_axis
            FOREIGN KEY (selected_axis) REFERENCES common_codes(code_id);
    END IF;
END $$;

UPDATE recommendations r
SET selected_axis = di.selected_axis
FROM daily_insights di
WHERE r.session_id = di.session_id
  AND r.selected_axis IS NULL;

CREATE INDEX IF NOT EXISTS idx_recommendations_created_at ON recommendations(created_at);
CREATE INDEX IF NOT EXISTS idx_recommendations_user_created_at ON recommendations(user_id, created_at);

-- 3. bandit_stats: materialize alpha/beta and update timestamp for TS bookkeeping
ALTER TABLE bandit_stats
    ADD COLUMN IF NOT EXISTS alpha DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    ADD COLUMN IF NOT EXISTS beta DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;

UPDATE bandit_stats
SET alpha = success_count + 1.0,
    beta = failure_count + 1.0,
    updated_at = CURRENT_TIMESTAMP
WHERE alpha = 1.0
   OR beta = 1.0;

-- 4. recommendation_feedback: one feedback per recommendation
CREATE TABLE IF NOT EXISTS recommendation_feedback (
    recommendation_id     INT             NOT NULL,
    feedback_score_0_10   INT             NOT NULL,
    reward_binary         BOOLEAN         NOT NULL,
    created_at            TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_recommendation_feedback PRIMARY KEY (recommendation_id),
    CONSTRAINT fk_recommendation_feedback_recommendation
        FOREIGN KEY (recommendation_id) REFERENCES recommendations(rec_id),
    CONSTRAINT ck_recommendation_feedback_score
        CHECK (feedback_score_0_10 BETWEEN 0 AND 10)
);

CREATE INDEX IF NOT EXISTS idx_recommendation_feedback_created_at
    ON recommendation_feedback(created_at);

-- Backfill legacy recommendation feedback data if present.
INSERT INTO recommendation_feedback (recommendation_id, feedback_score_0_10, reward_binary, created_at)
SELECT r.rec_id,
       r.feedback_score,
       COALESCE(r.is_success, r.feedback_score >= 7),
       r.created_at
FROM recommendations r
WHERE r.feedback_score IS NOT NULL
ON CONFLICT (recommendation_id) DO NOTHING;
