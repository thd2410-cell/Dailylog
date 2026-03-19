-- ============================================================
-- todo_items becomes a learning log for extracted schedules
-- ============================================================

ALTER TABLE todo_items
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'pending',
    ADD COLUMN IF NOT EXISTS decision_at TIMESTAMPTZ NULL;

UPDATE todo_items
SET status = 'accepted'
WHERE status = 'pending';
