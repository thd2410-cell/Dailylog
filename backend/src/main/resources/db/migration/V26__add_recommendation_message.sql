-- 추천 메시지 컬럼 추가: AI가 생성한 맞춤 추천 문장 저장
ALTER TABLE recommendations
    ADD COLUMN IF NOT EXISTS recommendation_message TEXT;
