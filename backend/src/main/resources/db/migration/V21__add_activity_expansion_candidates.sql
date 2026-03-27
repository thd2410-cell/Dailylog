CREATE TABLE IF NOT EXISTS activity_expansion_candidates (
    candidate_id           SERIAL PRIMARY KEY,
    selected_axis          VARCHAR(40)  NOT NULL,
    source_text            VARCHAR(255) NOT NULL,
    normalized_action      VARCHAR(120) NOT NULL,
    source_type            VARCHAR(30)  NOT NULL,
    seen_count             INT          NOT NULL DEFAULT 1,
    positive_count         INT          NOT NULL DEFAULT 0,
    promoted_activity_id   INT          NULL,
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aec_axis FOREIGN KEY (selected_axis) REFERENCES common_codes(code_id),
    CONSTRAINT fk_aec_activity FOREIGN KEY (promoted_activity_id) REFERENCES activity_catalog(activity_id) ON DELETE SET NULL,
    CONSTRAINT uq_aec_axis_action UNIQUE (selected_axis, normalized_action)
);

CREATE INDEX IF NOT EXISTS idx_aec_axis_seen
    ON activity_expansion_candidates (selected_axis, seen_count DESC, positive_count DESC);

CREATE INDEX IF NOT EXISTS idx_aec_promoted
    ON activity_expansion_candidates (promoted_activity_id);
