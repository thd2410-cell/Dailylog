-- ============================================================
-- DailyLog 시드 데이터
-- Flyway V2: common_codes + activity_catalog + bandit_stats
-- ============================================================

-- 1. common_codes: 웰니스 6축
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('AXIS_PHYSICAL',    'AXIS', '신체 건강',   1, true),
('AXIS_EMOTIONAL',   'AXIS', '정서 안정',   2, true),
('AXIS_SOCIAL',      'AXIS', '사회적 연결', 3, true),
('AXIS_INTELLECTUAL','AXIS', '지적 성장',   4, true),
('AXIS_SPIRITUAL',   'AXIS', '내면 평화',   5, true),
('AXIS_OCCUPATIONAL','AXIS', '직업 만족',   6, true);

-- 2. common_codes: 성별
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('GENDER_MALE',   'GENDER', '남성', 1, true),
('GENDER_FEMALE', 'GENDER', '여성', 2, true),
('GENDER_OTHER',  'GENDER', '기타', 3, true);

-- 3. common_codes: 사용 목적
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('PURPOSE_EMOTION',  'PURPOSE', '감정 기록',     1, true),
('PURPOSE_HEALTH',   'PURPOSE', '건강 관리',     2, true),
('PURPOSE_GROWTH',   'PURPOSE', '자기 성장',     3, true),
('PURPOSE_HABIT',    'PURPOSE', '습관 형성',     4, true),
('PURPOSE_MEMORY',   'PURPOSE', '추억 저장',     5, true);

-- 4. common_codes: 관심사
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
('INTEREST_EXERCISE',   'INTEREST', '운동',       1, true),
('INTEREST_READING',    'INTEREST', '독서',       2, true),
('INTEREST_MUSIC',      'INTEREST', '음악',       3, true),
('INTEREST_COOKING',    'INTEREST', '요리',       4, true),
('INTEREST_TRAVEL',     'INTEREST', '여행',       5, true),
('INTEREST_ART',        'INTEREST', '예술',       6, true),
('INTEREST_MEDITATION', 'INTEREST', '명상',       7, true),
('INTEREST_SOCIAL',     'INTEREST', '사교 활동',  8, true);

-- 5. activity_catalog: 축별 6개씩, 총 36개
INSERT INTO activity_catalog (target_axis, title, description) VALUES
-- 신체 건강 (AXIS_PHYSICAL)
('AXIS_PHYSICAL', '가벼운 스트레칭', '5분간 전신 스트레칭으로 몸 풀기'),
('AXIS_PHYSICAL', '산책하기', '동네 한 바퀴 15분 걷기'),
('AXIS_PHYSICAL', '물 마시기', '따뜻한 물 한 잔으로 수분 보충'),
('AXIS_PHYSICAL', '심호흡 운동', '4-7-8 호흡법으로 긴장 완화'),
('AXIS_PHYSICAL', '간단한 운동', '스쿼트·플랭크 등 맨몸 운동 10분'),
('AXIS_PHYSICAL', '수면 루틴 지키기', '정해진 시간에 잠들기 시도'),
-- 정서 안정 (AXIS_EMOTIONAL)
('AXIS_EMOTIONAL', '감사 일기 쓰기', '오늘 감사한 일 3가지 적기'),
('AXIS_EMOTIONAL', '좋아하는 음악 듣기', '기분 전환을 위한 음악 감상'),
('AXIS_EMOTIONAL', '명상하기', '5분간 호흡에 집중하는 마음챙김'),
('AXIS_EMOTIONAL', '자연 감상하기', '하늘·나무·바람 등 자연 관찰'),
('AXIS_EMOTIONAL', '감정 일기 쓰기', '지금 느끼는 감정을 글로 표현'),
('AXIS_EMOTIONAL', '따뜻한 차 마시기', '좋아하는 차를 천천히 음미'),
-- 사회적 연결 (AXIS_SOCIAL)
('AXIS_SOCIAL', '가족에게 연락하기', '안부 전화나 메시지 보내기'),
('AXIS_SOCIAL', '친구와 대화하기', '가까운 사람과 근황 나누기'),
('AXIS_SOCIAL', '칭찬하기', '주변 사람에게 진심 어린 칭찬'),
('AXIS_SOCIAL', '봉사 활동 알아보기', '지역 봉사 기회 탐색'),
('AXIS_SOCIAL', '함께 식사하기', '소중한 사람과 밥 한 끼'),
('AXIS_SOCIAL', '감사 표현하기', '고마운 사람에게 마음 전하기'),
-- 지적 성장 (AXIS_INTELLECTUAL)
('AXIS_INTELLECTUAL', '책 읽기', '관심 분야 책 10페이지 읽기'),
('AXIS_INTELLECTUAL', '새로운 것 배우기', '온라인 강의나 튜토리얼 시청'),
('AXIS_INTELLECTUAL', '퍼즐 풀기', '두뇌 활성화를 위한 퍼즐·퀴즈'),
('AXIS_INTELLECTUAL', '일기 회고하기', '과거 일기를 돌아보며 성장 확인'),
('AXIS_INTELLECTUAL', '아이디어 메모하기', '떠오르는 생각을 기록'),
('AXIS_INTELLECTUAL', '다큐멘터리 보기', '흥미로운 주제의 다큐 시청'),
-- 내면 평화 (AXIS_SPIRITUAL)
('AXIS_SPIRITUAL', '조용한 시간 갖기', '혼자만의 고요한 시간 10분'),
('AXIS_SPIRITUAL', '마음챙김 산책', '걸으며 오감에 집중하기'),
('AXIS_SPIRITUAL', '가치관 되새기기', '나에게 중요한 것을 떠올리기'),
('AXIS_SPIRITUAL', '용서 연습하기', '마음속 앙금을 내려놓는 연습'),
('AXIS_SPIRITUAL', '일출·일몰 감상', '자연의 변화를 바라보기'),
('AXIS_SPIRITUAL', '디지털 디톡스', '30분간 스마트폰 내려놓기'),
-- 직업 만족 (AXIS_OCCUPATIONAL)
('AXIS_OCCUPATIONAL', '업무 정리하기', '오늘 할 일 우선순위 정하기'),
('AXIS_OCCUPATIONAL', '작은 성취 기록', '완료한 업무를 체크하고 기록'),
('AXIS_OCCUPATIONAL', '동료에게 피드백 요청', '업무 개선을 위한 의견 구하기'),
('AXIS_OCCUPATIONAL', '스킬 학습하기', '업무 관련 새 기술 30분 학습'),
('AXIS_OCCUPATIONAL', '워라밸 점검하기', '일과 생활 균형 되돌아보기'),
('AXIS_OCCUPATIONAL', '커리어 목표 정리', '단기·장기 커리어 목표 점검');

-- 6. bandit_stats: 모든 축 × 활동 조합 초기화
INSERT INTO bandit_stats (selected_axis, activity_id, success_count, failure_count)
SELECT c.code_id, a.activity_id, 0, 0
FROM common_codes c
CROSS JOIN activity_catalog a
WHERE c.group_code = 'AXIS'
  AND a.target_axis = c.code_id;
