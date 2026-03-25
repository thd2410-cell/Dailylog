-- todo_items: 완료 상태 추가
ALTER TABLE todo_items ADD COLUMN IF NOT EXISTS is_completed BOOLEAN NOT NULL DEFAULT FALSE;
