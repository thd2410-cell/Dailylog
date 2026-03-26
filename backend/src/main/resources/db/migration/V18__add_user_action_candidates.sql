CREATE TABLE IF NOT EXISTS user_action_candidates (
    candidate_id          SERIAL PRIMARY KEY,
    user_id               UUID         NOT NULL,
    selected_axis         VARCHAR(20)  NOT NULL,
    source_tag            VARCHAR(100) NOT NULL,
    normalized_action     VARCHAR(100) NOT NULL,
    seen_count            INT          NOT NULL DEFAULT 1,
    positive_count        INT          NOT NULL DEFAULT 0,
    last_happiness_score  DOUBLE PRECISION NULL,
    promoted_activity_id  INT          NULL,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_uac_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_uac_axis FOREIGN KEY (selected_axis) REFERENCES common_codes(code_id),
    CONSTRAINT fk_uac_activity FOREIGN KEY (promoted_activity_id) REFERENCES activity_catalog(activity_id) ON DELETE SET NULL,
    CONSTRAINT uq_uac_user_axis_action UNIQUE (user_id, selected_axis, normalized_action)
);

CREATE INDEX IF NOT EXISTS idx_uac_user_axis
    ON user_action_candidates (user_id, selected_axis);

CREATE INDEX IF NOT EXISTS idx_uac_promoted
    ON user_action_candidates (promoted_activity_id);
