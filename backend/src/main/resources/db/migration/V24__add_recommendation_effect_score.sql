-- 추천 활동의 실제 웰니스 개선 효과 추적
-- D일 추천 → D+1일 웰니스 변화를 측정하여 저장
ALTER TABLE recommendations
    ADD COLUMN effect_score DOUBLE PRECISION DEFAULT NULL;
