-- V9: 온보딩 UI에 맞게 PURPOSE/INTEREST 공통코드 업데이트

-- 기존 user_purposes, user_interests 데이터 삭제 (FK 제약조건)
DELETE FROM user_purposes;
DELETE FROM user_interests;

-- 기존 PURPOSE, INTEREST 코드 삭제
DELETE FROM common_codes WHERE group_code = 'PURPOSE';
DELETE FROM common_codes WHERE group_code = 'INTEREST';

-- PURPOSE 코드 (Android UI 선택지에 맞춤)
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('PURPOSE_STEADY', 'PURPOSE', '꾸준히 일기 써보기', 1, true),
('PURPOSE_MOOD', 'PURPOSE', '나의 기분을 정리하기', 2, true),
('PURPOSE_TODAY', 'PURPOSE', '오늘있었던 일을 정리하기', 3, true);

-- INTEREST 코드 (Android UI 선택지에 맞춤)
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('INTEREST_SING', 'INTEREST', '노래', 1, true),
('INTEREST_GAME', 'INTEREST', '게임', 2, true),
('INTEREST_RUNNING', 'INTEREST', '러닝', 3, true),
('INTEREST_WEBTOON', 'INTEREST', '웹툰', 4, true),
('INTEREST_PET', 'INTEREST', '반려동물', 5, true),
('INTEREST_SNS', 'INTEREST', 'SNS', 6, true),
('INTEREST_HEALTH', 'INTEREST', '건강', 7, true),
('INTEREST_READING', 'INTEREST', '독서', 8, true),
('INTEREST_STARTUP', 'INTEREST', '스타트업', 9, true),
('INTEREST_FINANCE', 'INTEREST', '재테크', 10, true),
('INTEREST_CAREER', 'INTEREST', '커리어', 11, true),
('INTEREST_SELFDEV', 'INTEREST', '자기계발', 12, true),
('INTEREST_PHOTO', 'INTEREST', '사진', 13, true),
('INTEREST_VIDEO', 'INTEREST', '영상', 14, true),
('INTEREST_FASHION', 'INTEREST', '패션', 15, true),
('INTEREST_BEAUTY', 'INTEREST', '뷰티', 16, true),
('INTEREST_LECTURE', 'INTEREST', '강좌', 17, true),
('INTEREST_TECH', 'INTEREST', '테크', 18, true),
('INTEREST_CREATE', 'INTEREST', '창작', 19, true),
('INTEREST_INTERIOR', 'INTEREST', '인테리어', 20, true),
('INTEREST_DRAMA', 'INTEREST', '드라마', 21, true),
('INTEREST_MOVIE', 'INTEREST', '영화', 22, true),
('INTEREST_EXHIBIT', 'INTEREST', '전시', 23, true),
('INTEREST_IDOL', 'INTEREST', '아이돌', 24, true),
('INTEREST_FITNESS', 'INTEREST', '헬스', 25, true),
('INTEREST_COOKING', 'INTEREST', '요리', 26, true);
