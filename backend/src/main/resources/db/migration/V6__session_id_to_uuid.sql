-- V6: session_id를 SERIAL(INT)에서 UUID로 변경
-- 영향 테이블: conversation_sessions, conversation_messages, diary, todo_items, recommendations, daily_insights

-- 1. FK 제약조건 제거
ALTER TABLE conversation_messages DROP CONSTRAINT "FK_CONV_MESSAGES_SESSION";
ALTER TABLE diary DROP CONSTRAINT "FK_DIARY_SESSION";
ALTER TABLE todo_items DROP CONSTRAINT "FK_TODO_ITEMS_SESSION";
ALTER TABLE recommendations DROP CONSTRAINT "FK_RECOMMENDATIONS_SESSION";
ALTER TABLE daily_insights DROP CONSTRAINT "FK_DAILY_INSIGHTS_SESSION";

-- 2. 인덱스 제거
DROP INDEX IF EXISTS idx_conv_messages_session;
DROP INDEX IF EXISTS idx_diary_session;

-- 3. conversation_sessions PK 변경
ALTER TABLE conversation_sessions DROP CONSTRAINT "PK_CONVERSATION_SESSIONS";
ALTER TABLE conversation_sessions ALTER COLUMN session_id DROP DEFAULT;
ALTER TABLE conversation_sessions
    ALTER COLUMN session_id SET DATA TYPE UUID USING gen_random_uuid();
ALTER TABLE conversation_sessions
    ALTER COLUMN session_id SET DEFAULT gen_random_uuid();
ALTER TABLE conversation_sessions
    ADD CONSTRAINT "PK_CONVERSATION_SESSIONS" PRIMARY KEY (session_id);

-- 4. 자식 테이블 session_id 컬럼 타입 변경
ALTER TABLE conversation_messages
    ALTER COLUMN session_id SET DATA TYPE UUID USING (
        SELECT cs.session_id FROM conversation_sessions cs
        WHERE cs.session_id IS NOT NULL LIMIT 1
    );

ALTER TABLE diary
    ALTER COLUMN session_id SET DATA TYPE UUID USING (
        SELECT cs.session_id FROM conversation_sessions cs
        WHERE cs.session_id IS NOT NULL LIMIT 1
    );

ALTER TABLE todo_items
    ALTER COLUMN session_id SET DATA TYPE UUID USING (
        SELECT cs.session_id FROM conversation_sessions cs
        WHERE cs.session_id IS NOT NULL LIMIT 1
    );

ALTER TABLE recommendations
    ALTER COLUMN session_id SET DATA TYPE UUID USING (
        SELECT cs.session_id FROM conversation_sessions cs
        WHERE cs.session_id IS NOT NULL LIMIT 1
    );

ALTER TABLE daily_insights
    ALTER COLUMN session_id SET DATA TYPE UUID USING (
        SELECT cs.session_id FROM conversation_sessions cs
        WHERE cs.session_id IS NOT NULL LIMIT 1
    );

-- 5. FK 제약조건 재생성
ALTER TABLE conversation_messages
    ADD CONSTRAINT "FK_CONV_MESSAGES_SESSION"
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id);

ALTER TABLE diary
    ADD CONSTRAINT "FK_DIARY_SESSION"
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id);

ALTER TABLE todo_items
    ADD CONSTRAINT "FK_TODO_ITEMS_SESSION"
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id);

ALTER TABLE recommendations
    ADD CONSTRAINT "FK_RECOMMENDATIONS_SESSION"
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id);

ALTER TABLE daily_insights
    ADD CONSTRAINT "FK_DAILY_INSIGHTS_SESSION"
    FOREIGN KEY (session_id) REFERENCES conversation_sessions(session_id);

-- 6. 인덱스 재생성
CREATE INDEX IF NOT EXISTS idx_conv_messages_session ON conversation_messages(session_id);
CREATE INDEX IF NOT EXISTS idx_diary_session ON diary(session_id);

-- 7. SERIAL 시퀀스 제거 (더 이상 필요 없음)
DROP SEQUENCE IF EXISTS conversation_sessions_session_id_seq;
