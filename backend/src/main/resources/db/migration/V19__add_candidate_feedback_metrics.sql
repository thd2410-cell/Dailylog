ALTER TABLE user_action_candidates
    ADD COLUMN recommendation_count INT NOT NULL DEFAULT 0;

ALTER TABLE user_action_candidates
    ADD COLUMN high_score_count INT NOT NULL DEFAULT 0;
