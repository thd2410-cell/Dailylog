그러CREATE TABLE IF NOT EXISTS diary_embeddings (
    diary_id       INT              NOT NULL,
    user_id        UUID             NOT NULL,
    embedding      vector(1024)     NOT NULL,
    model_version  VARCHAR(50)      NULL,
    created_at     TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_diary_embeddings PRIMARY KEY (diary_id),
    CONSTRAINT fk_diary_embeddings_diary FOREIGN KEY (diary_id) REFERENCES diary(diary_id) ON DELETE CASCADE,
    CONSTRAINT fk_diary_embeddings_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_diary_embeddings_user_id
    ON diary_embeddings (user_id);

CREATE INDEX IF NOT EXISTS idx_diary_embeddings_cosine
    ON diary_embeddings
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);
