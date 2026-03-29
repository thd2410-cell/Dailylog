-- 동일 사용자가 같은 날짜에 세션 중복 생성되는 레이스 컨디션 방지
ALTER TABLE conversation_sessions
    ADD CONSTRAINT uq_session_user_date UNIQUE (user_id, session_date);
