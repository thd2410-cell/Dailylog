CREATE TABLE IF NOT EXISTS recommendation_candidate_links (
    recommendation_id INT NOT NULL,
    candidate_id      INT NOT NULL,
    activity_id       INT NOT NULL,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_recommendation_candidate_links PRIMARY KEY (recommendation_id, candidate_id),
    CONSTRAINT fk_recommendation_candidate_links_recommendation
        FOREIGN KEY (recommendation_id) REFERENCES recommendations(rec_id),
    CONSTRAINT fk_recommendation_candidate_links_candidate
        FOREIGN KEY (candidate_id) REFERENCES user_action_candidates(candidate_id),
    CONSTRAINT fk_recommendation_candidate_links_activity
        FOREIGN KEY (activity_id) REFERENCES activity_catalog(activity_id)
);

CREATE INDEX IF NOT EXISTS idx_recommendation_candidate_links_candidate
    ON recommendation_candidate_links(candidate_id);
