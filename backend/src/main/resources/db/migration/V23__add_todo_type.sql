-- 투두 타입 구분: user_plan(사용자 직접 언급), activity_recommendation(웰니스 기반 추천)
ALTER TABLE todo_items
    ADD COLUMN todo_type VARCHAR(30) NOT NULL DEFAULT 'activity_recommendation';
