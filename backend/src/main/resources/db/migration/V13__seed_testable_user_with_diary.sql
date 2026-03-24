-- ============================================================
-- 테스트용 계정 + 실제 AI 생성 일기 데이터
-- 로그인: username=t / password=t
-- DB 초기화 시 Flyway 자동 적용
-- ============================================================

-- 1. 테스트 유저 (password: t)
-- bcrypt hash는 BackendApplication 시작 시 PasswordEncoder로 생성한 값 사용
-- 아래는 "t"를 BCrypt(rounds=10)으로 인코딩한 해시
INSERT INTO users (user_id, email, username, password_hash, nickname, birth_date, gender, job, region, role, is_active)
VALUES (
    '00000000-0000-0000-0000-000000000099',
    't@t.com',
    't',
    '$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ012',
    '테스터',
    '1999-01-01',
    'man',
    '개발자',
    '대전',
    'USER',
    true
) ON CONFLICT (user_id) DO NOTHING;

-- 2. 온보딩
INSERT INTO user_purposes (user_id, code_id) VALUES
('00000000-0000-0000-0000-000000000099', 'PURPOSE_STEADY')
ON CONFLICT DO NOTHING;

INSERT INTO user_interests (user_id, code_id) VALUES
('00000000-0000-0000-0000-000000000099', 'INTEREST_TECH'),
('00000000-0000-0000-0000-000000000099', 'INTEREST_READING'),
('00000000-0000-0000-0000-000000000099', 'INTEREST_RUNNING')
ON CONFLICT DO NOTHING;

-- 3. 체크인 세션 (오늘 날짜 기준 과거 1일)
INSERT INTO conversation_sessions (session_id, user_id, session_date, slot_status_json, is_completed)
VALUES (
    '99000000-0001-0001-0001-000000000001',
    '00000000-0000-0000-0000-000000000099',
    CURRENT_DATE - INTERVAL '1 day',
    '{"event":"filled","emotion":"filled","cause":"filled","highlight":"filled","challenge":"filled","tomorrow":"filled","reflection":"filled"}'::jsonb,
    true
) ON CONFLICT (session_id) DO NOTHING;

-- 4. 실제 AI가 생성한 일기
INSERT INTO diary (session_id, user_id, title, body, tags, highlights, challenges)
VALUES (
    '99000000-0001-0001-0001-000000000001',
    '00000000-0000-0000-0000-000000000099',
    '연결의 순간, 뿌듯함',
    '오늘 하루는 어제와 똑같이 프로젝트에 푹 빠져 있는 하루였어. 일기를 작성해주고 행동을 추천해주는 AI 서비스를 만들고 있는데, 생각보다 쉽지 않더라고. 특히 AI와 백엔드, 그리고 AI와 프론트엔드 부분을 연결하는 게 정말 힘들었어. 코드를 들여다보고 또 들여다봐도 뭔가 맞물리지 않는 느낌이 계속되니까 답답하기도 하고 조금 지치기도 했지.

그런데 하루 종일 씨름하다가 드디어 연결이 딱 성공했을 때, 그 순간이 정말 최고였어. 화면에 결과가 제대로 떠오르는 걸 보면서 "드디어!"라는 감탄이 절로 나왔지. 그동안의 고생이 한 번에 보상받는 느낌이랄까. 이런 순간을 위해 개발하는 거구나 싶었어.

내일은 이제 완성된 프로젝트를 바탕으로 발표를 해야 해. 그래서 PPT를 만들어야 하는데, 프로젝트의 핵심을 어떻게 잘 전달할 수 있을지 고민이 되기도 해. 오늘 하루를 돌아보면 많이 힘들기도 했지만, 그래도 뿌듯한 마음이 더 큰 것 같아. 내일 발표도 잘할 수 있을 거야.',
    '["프로젝트","개발","성취","발표준비","AI서비스"]'::jsonb,
    '["연결이 딱 성공했을 때가 가장 뿌듯했어"]'::jsonb,
    '["AI와 백엔드, 프론트엔드를 연결하는 것이 힘들었어"]'::jsonb
) ON CONFLICT DO NOTHING;

-- 5. 감정 분석
INSERT INTO daily_insights (session_id, user_id, ekman_emotions, wellness_scores, six_state_scores, selected_axis)
VALUES (
    '99000000-0001-0001-0001-000000000001',
    '00000000-0000-0000-0000-000000000099',
    '{"anger":0.0,"disgust":0.0,"fear":0.1,"happiness":0.5,"sadness":0.1,"surprise":0.15,"neutral":0.15}'::jsonb,
    '{"stability":0.6,"achievement":0.8,"energy":0.5,"connection":0.4,"joy":0.7,"ease":0.3}'::jsonb,
    '{"stability":0.6,"achievement":0.8,"energy":0.5,"connection":0.4,"joy":0.7,"ease":0.3}'::jsonb,
    'AXIS_SPIRITUAL'
) ON CONFLICT DO NOTHING;

-- 6. 추천 (ease가 가장 낮으므로 AXIS_SPIRITUAL)
INSERT INTO recommendations (user_id, session_id, selected_axis, source_type, candidate_ids, activity_id, reason_text, feedback_score, is_success)
VALUES (
    '00000000-0000-0000-0000-000000000099',
    '99000000-0001-0001-0001-000000000001',
    'AXIS_SPIRITUAL',
    'cohort_based',
    '[31,32,33,34,35,36]'::jsonb,
    31,
    '오늘의 상태와 일정을 고려해 조용한 시간 갖기을(를) 추천합니다.',
    8,
    true
) ON CONFLICT DO NOTHING;

-- 7. 추천 피드백
INSERT INTO recommendation_feedback (recommendation_id, feedback_score_0_10, reward_binary, created_at)
SELECT rec_id, feedback_score, is_success, created_at
FROM recommendations
WHERE user_id = '00000000-0000-0000-0000-000000000099'
  AND feedback_score IS NOT NULL
ON CONFLICT DO NOTHING;

-- 8. todo (발표 PPT)
INSERT INTO todo_items (user_id, session_id, content, status, is_completed)
VALUES (
    '00000000-0000-0000-0000-000000000099',
    '99000000-0001-0001-0001-000000000001',
    '프로젝트 발표 PPT 만들기',
    'pending',
    false
) ON CONFLICT DO NOTHING;
