-- V7: V5에서 잘못 적용된 pending→accepted 일괄 변환 롤백
-- decision_at이 NULL인 항목은 사용자가 결정하지 않은 것이므로 pending으로 복원
UPDATE todo_items
SET status = 'pending'
WHERE status = 'accepted'
  AND decision_at IS NULL;
