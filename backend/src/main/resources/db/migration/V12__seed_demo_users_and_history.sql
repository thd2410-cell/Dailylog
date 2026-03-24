-- ============================================================
-- 데모용 가상 유저 + 체크인/일기/감정/추천/평가 시드 데이터
-- DB 초기화 시 Flyway가 자동 적용
-- ============================================================

-- 1. 가상 유저 3명
INSERT INTO users (user_id, email, username, password_hash, nickname, birth_date, gender, job, region, role, is_active)
VALUES
-- password: demo1234 (bcrypt)
('00000000-0000-0000-0000-000000000001', 'demo1@dailylog.app', 'demo_haru', '$2a$10$demoHashPlaceholder000000000000000000000000000000001', '하루', '1998-03-15', 'woman', '디자이너', '서울', 'USER', true),
('00000000-0000-0000-0000-000000000002', 'demo2@dailylog.app', 'demo_maru', '$2a$10$demoHashPlaceholder000000000000000000000000000000002', '마루', '1995-07-22', 'man', '개발자', '대전', 'USER', true),
('00000000-0000-0000-0000-000000000003', 'demo3@dailylog.app', 'demo_bom',  '$2a$10$demoHashPlaceholder000000000000000000000000000000003', '봄이', '2000-01-10', 'woman', '대학생', '부산', 'USER', true)
ON CONFLICT (user_id) DO NOTHING;

-- 2. 온보딩 (목적 + 관심사)
INSERT INTO user_purposes (user_id, code_id) VALUES
('00000000-0000-0000-0000-000000000001', 'PURPOSE_MOOD'),
('00000000-0000-0000-0000-000000000002', 'PURPOSE_STEADY'),
('00000000-0000-0000-0000-000000000003', 'PURPOSE_TODAY')
ON CONFLICT DO NOTHING;

INSERT INTO user_interests (user_id, code_id) VALUES
('00000000-0000-0000-0000-000000000001', 'INTEREST_PHOTO'),
('00000000-0000-0000-0000-000000000001', 'INTEREST_EXHIBIT'),
('00000000-0000-0000-0000-000000000001', 'INTEREST_PET'),
('00000000-0000-0000-0000-000000000002', 'INTEREST_RUNNING'),
('00000000-0000-0000-0000-000000000002', 'INTEREST_TECH'),
('00000000-0000-0000-0000-000000000002', 'INTEREST_READING'),
('00000000-0000-0000-0000-000000000003', 'INTEREST_MOVIE'),
('00000000-0000-0000-0000-000000000003', 'INTEREST_COOKING'),
('00000000-0000-0000-0000-000000000003', 'INTEREST_IDOL')
ON CONFLICT DO NOTHING;

-- 3. 체크인 세션 (유저당 5일치)
INSERT INTO conversation_sessions (session_id, user_id, session_date, slot_status_json, is_completed) VALUES
-- 하루 (user1)
('10000000-0001-0001-0001-000000000001', '00000000-0000-0000-0000-000000000001', '2026-03-17', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0001-0001-0001-000000000002', '00000000-0000-0000-0000-000000000001', '2026-03-18', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0001-0001-0001-000000000003', '00000000-0000-0000-0000-000000000001', '2026-03-19', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0001-0001-0001-000000000004', '00000000-0000-0000-0000-000000000001', '2026-03-20', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0001-0001-0001-000000000005', '00000000-0000-0000-0000-000000000001', '2026-03-21', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
-- 마루 (user2)
('10000000-0002-0002-0002-000000000001', '00000000-0000-0000-0000-000000000002', '2026-03-17', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0002-0002-0002-000000000002', '00000000-0000-0000-0000-000000000002', '2026-03-18', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0002-0002-0002-000000000003', '00000000-0000-0000-0000-000000000002', '2026-03-19', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0002-0002-0002-000000000004', '00000000-0000-0000-0000-000000000002', '2026-03-20', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0002-0002-0002-000000000005', '00000000-0000-0000-0000-000000000002', '2026-03-21', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
-- 봄이 (user3)
('10000000-0003-0003-0003-000000000001', '00000000-0000-0000-0000-000000000003', '2026-03-17', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0003-0003-0003-000000000002', '00000000-0000-0000-0000-000000000003', '2026-03-18', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0003-0003-0003-000000000003', '00000000-0000-0000-0000-000000000003', '2026-03-19', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0003-0003-0003-000000000004', '00000000-0000-0000-0000-000000000003', '2026-03-20', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true),
('10000000-0003-0003-0003-000000000005', '00000000-0000-0000-0000-000000000003', '2026-03-21', '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb, true)
ON CONFLICT (session_id) DO NOTHING;

-- 4. 일기 (세션당 1개)
INSERT INTO diary (session_id, user_id, title, body, tags, highlights, challenges) VALUES
-- 하루
('10000000-0001-0001-0001-000000000001', '00000000-0000-0000-0000-000000000001', '봄바람이 부는 날', '오늘 산책하면서 벚꽃이 피기 시작한 걸 봤다. 마음이 따뜻해졌다.', '["산책","벚꽃","봄"]'::jsonb, '["벚꽃 발견"]'::jsonb, '["업무 스트레스"]'::jsonb),
('10000000-0001-0001-0001-000000000002', '00000000-0000-0000-0000-000000000001', '조용한 하루', '오늘은 특별한 일 없이 조용히 지나갔다. 명상을 해보니 마음이 편안해졌다.', '["명상","평온"]'::jsonb, '["마음챙김 성공"]'::jsonb, '["집중력 부족"]'::jsonb),
('10000000-0001-0001-0001-000000000003', '00000000-0000-0000-0000-000000000001', '친구와의 대화', '오랜만에 친구와 전화로 이야기했다. 서로의 근황을 나누니 기분이 좋았다.', '["친구","대화","관계"]'::jsonb, '["친구와 연락"]'::jsonb, '["외로움"]'::jsonb),
('10000000-0001-0001-0001-000000000004', '00000000-0000-0000-0000-000000000001', '새로운 시도', '사진 편집을 배워보기 시작했다. 어렵지만 재미있다.', '["사진","배움","도전"]'::jsonb, '["새로운 취미"]'::jsonb, '["피곤함"]'::jsonb),
('10000000-0001-0001-0001-000000000005', '00000000-0000-0000-0000-000000000001', '감사한 하루', '반려동물과 함께한 시간이 소중했다. 작은 것에 감사하는 하루.', '["반려동물","감사","힐링"]'::jsonb, '["반려동물 산책"]'::jsonb, '["불안감"]'::jsonb),
-- 마루
('10000000-0002-0002-0002-000000000001', '00000000-0000-0000-0000-000000000002', '러닝 데이', '아침에 5km 러닝을 했다. 몸이 가벼워지는 느낌이 좋다.', '["러닝","운동","아침"]'::jsonb, '["5km 달성"]'::jsonb, '["근육통"]'::jsonb),
('10000000-0002-0002-0002-000000000002', '00000000-0000-0000-0000-000000000002', '코딩 몰입', '새로운 기술 스택을 공부했다. 집중하니 시간이 금방 갔다.', '["코딩","학습","테크"]'::jsonb, '["기술 학습"]'::jsonb, '["눈 피로"]'::jsonb),
('10000000-0002-0002-0002-000000000003', '00000000-0000-0000-0000-000000000002', '독서의 밤', '자기 전에 책을 읽었다. 좋은 구절을 메모해뒀다.', '["독서","밤","기록"]'::jsonb, '["좋은 구절 발견"]'::jsonb, '["수면 부족"]'::jsonb),
('10000000-0002-0002-0002-000000000004', '00000000-0000-0000-0000-000000000002', '팀 프로젝트', '동료들과 협업이 잘 돼서 뿌듯했다. 성과가 나오기 시작한다.', '["팀","협업","성과"]'::jsonb, '["프로젝트 진전"]'::jsonb, '["회의 피로"]'::jsonb),
('10000000-0002-0002-0002-000000000005', '00000000-0000-0000-0000-000000000002', '휴식의 중요성', '오늘은 일부러 쉬었다. 충전이 필요했던 날.', '["휴식","충전","여유"]'::jsonb, '["온전한 휴식"]'::jsonb, '["게으름 죄책감"]'::jsonb),
-- 봄이
('10000000-0003-0003-0003-000000000001', '00000000-0000-0000-0000-000000000003', '영화 감상', '인상 깊은 영화를 봤다. 감정이 풍부해진 느낌.', '["영화","감상","감정"]'::jsonb, '["좋은 영화 발견"]'::jsonb, '["과제 스트레스"]'::jsonb),
('10000000-0003-0003-0003-000000000002', '00000000-0000-0000-0000-000000000003', '요리 도전', '처음으로 파스타를 만들어봤다. 맛있게 됐다!', '["요리","파스타","도전"]'::jsonb, '["요리 성공"]'::jsonb, '["설거지 귀찮음"]'::jsonb),
('10000000-0003-0003-0003-000000000003', '00000000-0000-0000-0000-000000000003', '콘서트 후기', '좋아하는 아이돌 콘서트 영상을 봤다. 에너지 충전!', '["아이돌","콘서트","에너지"]'::jsonb, '["팬 활동"]'::jsonb, '["시험 걱정"]'::jsonb),
('10000000-0003-0003-0003-000000000004', '00000000-0000-0000-0000-000000000003', '카페에서 공부', '카페에서 과제를 했다. 분위기 바꾸니 집중이 잘 됐다.', '["카페","공부","집중"]'::jsonb, '["과제 완료"]'::jsonb, '["졸림"]'::jsonb),
('10000000-0003-0003-0003-000000000005', '00000000-0000-0000-0000-000000000003', '가족 통화', '엄마랑 오래 통화했다. 따뜻한 마음이 들었다.', '["가족","통화","따뜻함"]'::jsonb, '["가족 소통"]'::jsonb, '["향수병"]'::jsonb)
ON CONFLICT DO NOTHING;

-- 5. 감정 분석 (daily_insights)
INSERT INTO daily_insights (session_id, user_id, ekman_emotions, wellness_scores, six_state_scores, selected_axis) VALUES
-- 하루: 감정적/영적 성향
('10000000-0001-0001-0001-000000000001', '00000000-0000-0000-0000-000000000001', '{"happiness":0.6,"sadness":0.1,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.7,"achievement":0.5,"energy":0.4,"connection":0.5,"joy":0.7,"ease":0.3}'::jsonb, '{"stability":0.7,"achievement":0.5,"energy":0.4,"connection":0.5,"joy":0.7,"ease":0.3}'::jsonb, 'AXIS_SPIRITUAL'),
('10000000-0001-0001-0001-000000000002', '00000000-0000-0000-0000-000000000001', '{"happiness":0.3,"sadness":0.1,"anger":0.0,"fear":0.1,"surprise":0.0,"disgust":0.0,"neutral":0.5}'::jsonb, '{"stability":0.8,"achievement":0.4,"energy":0.3,"connection":0.3,"joy":0.5,"ease":0.7}'::jsonb, '{"stability":0.8,"achievement":0.4,"energy":0.3,"connection":0.3,"joy":0.5,"ease":0.7}'::jsonb, 'AXIS_EMOTIONAL'),
('10000000-0001-0001-0001-000000000003', '00000000-0000-0000-0000-000000000001', '{"happiness":0.5,"sadness":0.2,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.6,"achievement":0.4,"energy":0.4,"connection":0.8,"joy":0.6,"ease":0.4}'::jsonb, '{"stability":0.6,"achievement":0.4,"energy":0.4,"connection":0.8,"joy":0.6,"ease":0.4}'::jsonb, 'AXIS_SOCIAL'),
('10000000-0001-0001-0001-000000000004', '00000000-0000-0000-0000-000000000001', '{"happiness":0.4,"sadness":0.0,"anger":0.0,"fear":0.1,"surprise":0.3,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.5,"achievement":0.7,"energy":0.3,"connection":0.4,"joy":0.5,"ease":0.3}'::jsonb, '{"stability":0.5,"achievement":0.7,"energy":0.3,"connection":0.4,"joy":0.5,"ease":0.3}'::jsonb, 'AXIS_INTELLECTUAL'),
('10000000-0001-0001-0001-000000000005', '00000000-0000-0000-0000-000000000001', '{"happiness":0.7,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.7,"achievement":0.5,"energy":0.5,"connection":0.6,"joy":0.8,"ease":0.5}'::jsonb, '{"stability":0.7,"achievement":0.5,"energy":0.5,"connection":0.6,"joy":0.8,"ease":0.5}'::jsonb, 'AXIS_EMOTIONAL'),
-- 마루: 신체/지적 성향
('10000000-0002-0002-0002-000000000001', '00000000-0000-0000-0000-000000000002', '{"happiness":0.5,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.4}'::jsonb, '{"stability":0.6,"achievement":0.7,"energy":0.8,"connection":0.4,"joy":0.6,"ease":0.3}'::jsonb, '{"stability":0.6,"achievement":0.7,"energy":0.8,"connection":0.4,"joy":0.6,"ease":0.3}'::jsonb, 'AXIS_PHYSICAL'),
('10000000-0002-0002-0002-000000000002', '00000000-0000-0000-0000-000000000002', '{"happiness":0.4,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.2,"disgust":0.0,"neutral":0.4}'::jsonb, '{"stability":0.5,"achievement":0.8,"energy":0.4,"connection":0.3,"joy":0.5,"ease":0.2}'::jsonb, '{"stability":0.5,"achievement":0.8,"energy":0.4,"connection":0.3,"joy":0.5,"ease":0.2}'::jsonb, 'AXIS_INTELLECTUAL'),
('10000000-0002-0002-0002-000000000003', '00000000-0000-0000-0000-000000000002', '{"happiness":0.3,"sadness":0.1,"anger":0.0,"fear":0.0,"surprise":0.0,"disgust":0.0,"neutral":0.6}'::jsonb, '{"stability":0.7,"achievement":0.6,"energy":0.3,"connection":0.3,"joy":0.4,"ease":0.6}'::jsonb, '{"stability":0.7,"achievement":0.6,"energy":0.3,"connection":0.3,"joy":0.4,"ease":0.6}'::jsonb, 'AXIS_SPIRITUAL'),
('10000000-0002-0002-0002-000000000004', '00000000-0000-0000-0000-000000000002', '{"happiness":0.6,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.3}'::jsonb, '{"stability":0.6,"achievement":0.8,"energy":0.5,"connection":0.7,"joy":0.7,"ease":0.3}'::jsonb, '{"stability":0.6,"achievement":0.8,"energy":0.5,"connection":0.7,"joy":0.7,"ease":0.3}'::jsonb, 'AXIS_OCCUPATIONAL'),
('10000000-0002-0002-0002-000000000005', '00000000-0000-0000-0000-000000000002', '{"happiness":0.3,"sadness":0.1,"anger":0.0,"fear":0.0,"surprise":0.0,"disgust":0.0,"neutral":0.6}'::jsonb, '{"stability":0.6,"achievement":0.3,"energy":0.2,"connection":0.4,"joy":0.4,"ease":0.8}'::jsonb, '{"stability":0.6,"achievement":0.3,"energy":0.2,"connection":0.4,"joy":0.4,"ease":0.8}'::jsonb, 'AXIS_PHYSICAL'),
-- 봄이: 사회/감정 성향
('10000000-0003-0003-0003-000000000001', '00000000-0000-0000-0000-000000000003', '{"happiness":0.5,"sadness":0.1,"anger":0.0,"fear":0.0,"surprise":0.2,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.5,"achievement":0.4,"energy":0.6,"connection":0.5,"joy":0.7,"ease":0.4}'::jsonb, '{"stability":0.5,"achievement":0.4,"energy":0.6,"connection":0.5,"joy":0.7,"ease":0.4}'::jsonb, 'AXIS_EMOTIONAL'),
('10000000-0003-0003-0003-000000000002', '00000000-0000-0000-0000-000000000003', '{"happiness":0.7,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.2,"disgust":0.0,"neutral":0.1}'::jsonb, '{"stability":0.6,"achievement":0.7,"energy":0.5,"connection":0.4,"joy":0.8,"ease":0.4}'::jsonb, '{"stability":0.6,"achievement":0.7,"energy":0.5,"connection":0.4,"joy":0.8,"ease":0.4}'::jsonb, 'AXIS_INTELLECTUAL'),
('10000000-0003-0003-0003-000000000003', '00000000-0000-0000-0000-000000000003', '{"happiness":0.8,"sadness":0.0,"anger":0.0,"fear":0.0,"surprise":0.1,"disgust":0.0,"neutral":0.1}'::jsonb, '{"stability":0.5,"achievement":0.3,"energy":0.8,"connection":0.6,"joy":0.9,"ease":0.3}'::jsonb, '{"stability":0.5,"achievement":0.3,"energy":0.8,"connection":0.6,"joy":0.9,"ease":0.3}'::jsonb, 'AXIS_EMOTIONAL'),
('10000000-0003-0003-0003-000000000004', '00000000-0000-0000-0000-000000000003', '{"happiness":0.4,"sadness":0.1,"anger":0.0,"fear":0.1,"surprise":0.0,"disgust":0.0,"neutral":0.4}'::jsonb, '{"stability":0.5,"achievement":0.6,"energy":0.4,"connection":0.3,"joy":0.4,"ease":0.3}'::jsonb, '{"stability":0.5,"achievement":0.6,"energy":0.4,"connection":0.3,"joy":0.4,"ease":0.3}'::jsonb, 'AXIS_OCCUPATIONAL'),
('10000000-0003-0003-0003-000000000005', '00000000-0000-0000-0000-000000000003', '{"happiness":0.6,"sadness":0.2,"anger":0.0,"fear":0.0,"surprise":0.0,"disgust":0.0,"neutral":0.2}'::jsonb, '{"stability":0.7,"achievement":0.4,"energy":0.4,"connection":0.8,"joy":0.6,"ease":0.5}'::jsonb, '{"stability":0.7,"achievement":0.4,"energy":0.4,"connection":0.8,"joy":0.6,"ease":0.5}'::jsonb, 'AXIS_SOCIAL')
ON CONFLICT DO NOTHING;

-- 6. 추천 (세션당 1개, 해당 축의 활동 추천)
INSERT INTO recommendations (user_id, session_id, selected_axis, source_type, candidate_ids, activity_id, reason_text, feedback_score, is_success) VALUES
-- 하루
('00000000-0000-0000-0000-000000000001', '10000000-0001-0001-0001-000000000001', 'AXIS_SPIRITUAL', 'cohort_based', '[31,32,33]'::jsonb, 31, '오늘 부족한 AXIS_SPIRITUAL 축을 보완하기 위해 조용한 시간 갖기을(를) 추천합니다.', 8, true),
('00000000-0000-0000-0000-000000000001', '10000000-0001-0001-0001-000000000002', 'AXIS_EMOTIONAL', 'cohort_based', '[7,8,9]'::jsonb, 8, '오늘의 상태와 일정을 고려해 좋아하는 음악 듣기을(를) 추천합니다.', 9, true),
('00000000-0000-0000-0000-000000000001', '10000000-0001-0001-0001-000000000003', 'AXIS_SOCIAL', 'cohort_based', '[19,20,21]'::jsonb, 19, '오늘 부족한 AXIS_SOCIAL 축을 보완하기 위해 가족에게 연락하기을(를) 추천합니다.', 7, true),
('00000000-0000-0000-0000-000000000001', '10000000-0001-0001-0001-000000000004', 'AXIS_INTELLECTUAL', 'cohort_based', '[25,26,27]'::jsonb, 25, '새로운 활동을 탐색해보세요! 책 읽기은(는) 어떨까요?', 6, false),
('00000000-0000-0000-0000-000000000001', '10000000-0001-0001-0001-000000000005', 'AXIS_EMOTIONAL', 'personal_rag', '[7,8,9,10]'::jsonb, 7, '최근 선호 패턴을 반영해 감사 일기 쓰기을(를) 추천합니다.', 8, true),
-- 마루
('00000000-0000-0000-0000-000000000002', '10000000-0002-0002-0002-000000000001', 'AXIS_PHYSICAL', 'cohort_based', '[1,2,3]'::jsonb, 2, '오늘 부족한 AXIS_PHYSICAL 축을 보완하기 위해 산책하기을(를) 추천합니다.', 9, true),
('00000000-0000-0000-0000-000000000002', '10000000-0002-0002-0002-000000000002', 'AXIS_INTELLECTUAL', 'cohort_based', '[25,26,27]'::jsonb, 26, '오늘의 상태와 일정을 고려해 새로운 것 배우기을(를) 추천합니다.', 8, true),
('00000000-0000-0000-0000-000000000002', '10000000-0002-0002-0002-000000000003', 'AXIS_SPIRITUAL', 'cohort_based', '[31,32,33]'::jsonb, 31, '오늘 부족한 AXIS_SPIRITUAL 축을 보완하기 위해 조용한 시간 갖기을(를) 추천합니다.', 7, true),
('00000000-0000-0000-0000-000000000002', '10000000-0002-0002-0002-000000000004', 'AXIS_OCCUPATIONAL', 'cohort_based', '[31,32,33]'::jsonb, 32, '최근 선호 패턴을 반영해 작은 성취 기록을(를) 추천합니다.', 8, true),
('00000000-0000-0000-0000-000000000002', '10000000-0002-0002-0002-000000000005', 'AXIS_PHYSICAL', 'personal_rag', '[1,2,5]'::jsonb, 1, '과거 비슷한 날의 반응을 참고해 가벼운 스트레칭을(를) 추천합니다.', 5, false),
-- 봄이
('00000000-0000-0000-0000-000000000003', '10000000-0003-0003-0003-000000000001', 'AXIS_EMOTIONAL', 'cohort_based', '[7,8,9]'::jsonb, 8, '오늘의 상태와 일정을 고려해 좋아하는 음악 듣기을(를) 추천합니다.', 9, true),
('00000000-0000-0000-0000-000000000003', '10000000-0003-0003-0003-000000000002', 'AXIS_INTELLECTUAL', 'cohort_based', '[25,26,27]'::jsonb, 25, '새로운 활동을 탐색해보세요! 책 읽기은(는) 어떨까요?', 7, true),
('00000000-0000-0000-0000-000000000003', '10000000-0003-0003-0003-000000000003', 'AXIS_EMOTIONAL', 'cohort_based', '[7,8,10]'::jsonb, 10, '오늘 부족한 AXIS_EMOTIONAL 축을 보완하기 위해 자연 감상하기을(를) 추천합니다.', 8, true),
('00000000-0000-0000-0000-000000000003', '10000000-0003-0003-0003-000000000004', 'AXIS_OCCUPATIONAL', 'cohort_based', '[31,32,33]'::jsonb, 31, '오늘의 상태와 일정을 고려해 업무 정리하기을(를) 추천합니다.', 6, false),
('00000000-0000-0000-0000-000000000003', '10000000-0003-0003-0003-000000000005', 'AXIS_SOCIAL', 'personal_rag', '[19,20,21]'::jsonb, 19, '과거 비슷한 날의 반응을 참고해 가족에게 연락하기을(를) 추천합니다.', 9, true)
ON CONFLICT DO NOTHING;

-- 7. 추천 피드백 (recommendations에서 feedback_score가 있는 것들)
INSERT INTO recommendation_feedback (recommendation_id, feedback_score_0_10, reward_binary, created_at)
SELECT rec_id, feedback_score, is_success, created_at
FROM recommendations
WHERE feedback_score IS NOT NULL
  AND user_id IN (
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000002',
    '00000000-0000-0000-0000-000000000003'
  )
ON CONFLICT DO NOTHING;
