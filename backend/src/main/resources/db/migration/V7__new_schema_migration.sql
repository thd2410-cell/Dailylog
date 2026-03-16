-- V7__new_schema_migration.sql
-- 새 스키마로 전면 전환

-- ── 1. 기존 테이블 제거 ──────────────────────────────────────────────────────────
DROP TABLE IF EXISTS events                CASCADE;
DROP TABLE IF EXISTS rec_items             CASCADE;
DROP TABLE IF EXISTS recommendations       CASCADE;
DROP TABLE IF EXISTS insights_daily        CASCADE;
DROP TABLE IF EXISTS diary_photos          CASCADE;
DROP TABLE IF EXISTS calendar_events       CASCADE;
DROP TABLE IF EXISTS daily_ratings         CASCADE;
DROP TABLE IF EXISTS diary_entries         CASCADE;
DROP TABLE IF EXISTS items                 CASCADE;
DROP TABLE IF EXISTS checkin_turns         CASCADE;
DROP TABLE IF EXISTS checkin_sessions      CASCADE;
DROP TABLE IF EXISTS fcm_tokens            CASCADE;
DROP TABLE IF EXISTS password_reset_tokens CASCADE;
DROP TABLE IF EXISTS user_settings         CASCADE;

-- ── 2. users 테이블 수정 ──────────────────────────────────────────────────────────
ALTER TABLE users
    DROP COLUMN IF EXISTS email,
    DROP COLUMN IF EXISTS age_group,
    DROP COLUMN IF EXISTS locale,
    DROP COLUMN IF EXISTS privacy_consented,
    DROP COLUMN IF EXISTS purposes,
    DROP COLUMN IF EXISTS interests,
    DROP COLUMN IF EXISTS onboarding_done;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS birth_date DATE,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ADD COLUMN IF NOT EXISTS is_active  BOOLEAN      NOT NULL DEFAULT TRUE;

-- nickname, name NULL 방지
UPDATE users SET nickname = COALESCE(nickname, name, username) WHERE nickname IS NULL;
UPDATE users SET name     = COALESCE(name, nickname, username) WHERE name IS NULL;
ALTER TABLE users ALTER COLUMN nickname SET NOT NULL;
ALTER TABLE users ALTER COLUMN name     SET NOT NULL;

-- ── 3. 신규 테이블 생성 ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS common_codes (
    code_id    VARCHAR(20) NOT NULL,
    group_code VARCHAR(20) NOT NULL,
    code_name  VARCHAR(50) NOT NULL,
    sort_order INT         NULL,
    is_use     BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT PK_COMMON_CODES PRIMARY KEY (code_id)
);

CREATE TABLE IF NOT EXISTS user_interests (
    user_interest_id SERIAL      NOT NULL,
    user_id          UUID        NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    code_id          VARCHAR(20) NOT NULL REFERENCES common_codes(code_id),
    CONSTRAINT PK_USER_INTERESTS PRIMARY KEY (user_interest_id)
);

CREATE TABLE IF NOT EXISTS user_purposes (
    user_purpose_id SERIAL      NOT NULL,
    user_id         UUID        NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    code_id         VARCHAR(20) NOT NULL REFERENCES common_codes(code_id),
    CONSTRAINT PK_USER_PURPOSES PRIMARY KEY (user_purpose_id)
);

CREATE TABLE IF NOT EXISTS conversation_sessions (
    session_id       SERIAL      NOT NULL,
    user_id          UUID        NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    session_date     DATE        NOT NULL,
    slot_status_json JSONB       NOT NULL DEFAULT '{}'::jsonb,
    is_completed     BOOLEAN     NOT NULL DEFAULT FALSE,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT PK_CONVERSATION_SESSIONS PRIMARY KEY (session_id)
);

CREATE TABLE IF NOT EXISTS conversation_messages (
    message_id BIGSERIAL   NOT NULL,
    session_id INT         NOT NULL REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    role       VARCHAR(10) NOT NULL,
    content    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT PK_CONVERSATION_MESSAGES PRIMARY KEY (message_id)
);

CREATE TABLE IF NOT EXISTS activity_catalog (
    activity_id SERIAL       NOT NULL,
    target_axis VARCHAR(20)  NOT NULL,
    title       VARCHAR(50)  NOT NULL,
    description VARCHAR(200) NULL,
    CONSTRAINT PK_ACTIVITY_CATALOG PRIMARY KEY (activity_id)
);

CREATE TABLE IF NOT EXISTS diary (
    diary_id   SERIAL       NOT NULL,
    session_id INT          NOT NULL REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    user_id    UUID         NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    title      VARCHAR(100) NOT NULL,
    body       TEXT         NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NULL,
    CONSTRAINT PK_DIARY PRIMARY KEY (diary_id)
);

CREATE TABLE IF NOT EXISTS diary_photo (
    photo_id      SERIAL      NOT NULL,
    diary_id      INT         NOT NULL REFERENCES diary(diary_id) ON DELETE CASCADE,
    image_url     TEXT        NOT NULL,
    display_order INT         NOT NULL DEFAULT 0,
    uploaded_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    width         INT         NULL,
    height        INT         NULL,
    file_size     BIGINT      NULL,
    CONSTRAINT PK_DIARY_PHOTO PRIMARY KEY (photo_id)
);

CREATE TABLE IF NOT EXISTS todo_items (
    todo_id         SERIAL       NOT NULL,
    user_id         UUID         NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    session_id      INT          NOT NULL REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    content         VARCHAR(255) NOT NULL,
    due_date        TIMESTAMPTZ  NULL,
    google_event_id VARCHAR(255) NOT NULL DEFAULT '',
    CONSTRAINT PK_TODO_ITEMS PRIMARY KEY (todo_id)
);

CREATE TABLE IF NOT EXISTS bandit_stats (
    stat_id       SERIAL      NOT NULL,
    selected_axis VARCHAR(20) NOT NULL,
    activity_id   INT         NOT NULL REFERENCES activity_catalog(activity_id) ON DELETE CASCADE,
    success_count INT         NOT NULL DEFAULT 0,
    failure_count INT         NOT NULL DEFAULT 0,
    CONSTRAINT PK_BANDIT_STATS       PRIMARY KEY (stat_id),
    CONSTRAINT UQ_BANDIT_AXIS_ACTIVITY UNIQUE (selected_axis, activity_id)
);

CREATE TABLE IF NOT EXISTS daily_insights (
    insight_id      SERIAL      NOT NULL,
    session_id      INT         NOT NULL REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    user_id         UUID        NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    ekman_emotions  JSONB       NOT NULL DEFAULT '{}'::jsonb,
    wellness_scores JSONB       NOT NULL DEFAULT '{}'::jsonb,
    selected_axis   VARCHAR(20) NOT NULL DEFAULT 'stability',
    CONSTRAINT PK_DAILY_INSIGHTS PRIMARY KEY (insight_id)
);

CREATE TABLE IF NOT EXISTS recommendations (
    rec_id         SERIAL  NOT NULL,
    user_id        UUID    NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    session_id     INT     NOT NULL REFERENCES conversation_sessions(session_id) ON DELETE CASCADE,
    activity_id    INT     NOT NULL REFERENCES activity_catalog(activity_id),
    feedback_score INT     NULL,
    is_success     BOOLEAN NULL,
    CONSTRAINT PK_RECOMMENDATIONS PRIMARY KEY (rec_id)
);

-- ── 4. common_codes 시드 ───────────────────────────────────────────────────────
INSERT INTO common_codes (code_id, group_code, code_name, sort_order, is_use) VALUES
-- 6축 웰니스
('stability',   'AXIS', '안정감', 1, true),
('achievement', 'AXIS', '성취감', 2, true),
('energy',      'AXIS', '활력',   3, true),
('connection',  'AXIS', '유대감', 4, true),
('joy',         'AXIS', '즐거움', 5, true),
('ease',        'AXIS', '여유',   6, true),
-- 성별
('MALE',   'GENDER', '남성', 1, true),
('FEMALE', 'GENDER', '여성', 2, true),
('OTHER',  'GENDER', '기타', 3, true),
-- 사용 목적
('PURPOSE_STRESS',  'PURPOSE', '스트레스 해소', 1, true),
('PURPOSE_GROWTH',  'PURPOSE', '자기계발',     2, true),
('PURPOSE_HEALTH',  'PURPOSE', '건강관리',     3, true),
('PURPOSE_SOCIAL',  'PURPOSE', '관계 개선',    4, true),
('PURPOSE_SLEEP',   'PURPOSE', '수면 개선',    5, true),
('PURPOSE_EMOTION', 'PURPOSE', '감정 관리',    6, true),
-- 관심사
('INTEREST_EXERCISE', 'INTEREST', '운동', 1, true),
('INTEREST_READING',  'INTEREST', '독서', 2, true),
('INTEREST_MUSIC',    'INTEREST', '음악', 3, true),
('INTEREST_COOKING',  'INTEREST', '요리', 4, true),
('INTEREST_TRAVEL',   'INTEREST', '여행', 5, true),
('INTEREST_GAME',     'INTEREST', '게임', 6, true),
('INTEREST_ART',      'INTEREST', '예술', 7, true),
('INTEREST_MOVIE',    'INTEREST', '영화', 8, true),
('INTEREST_SOCIAL',   'INTEREST', '사교', 9, true)
ON CONFLICT (code_id) DO NOTHING;

-- ── 5. activity_catalog 시드 (36개) ───────────────────────────────────────────
INSERT INTO activity_catalog (target_axis, title, description) VALUES
-- 안정감 (stability)
('stability', '4-7-8 호흡법',      '4초 들숨·7초 정지·8초 날숨 5세트. 긴장 해소에 즉효.'),
('stability', '바디스캔 명상',     '발끝부터 머리까지 신체 감각에 집중하는 20분 명상.'),
('stability', '2분 냉수 샤워',     '따뜻한 물로 시작해 마지막 30초 냉수. 신경계 안정.'),
('stability', '취침 준비 루틴',    '조명 낮추기→핸드폰 끄기→10분 스트레칭→취침.'),
('stability', '촛불 집중 명상',    '촛불 하나 켜고 5분간 불꽃만 바라보기. 잡념 차단.'),
('stability', '15분 천천히 걷기',  '스마트폰 없이 주변 소리에 집중하며 걷기.'),
-- 성취감 (achievement)
('achievement', '감사일기 3줄 쓰기',   '오늘 감사한 것 3가지를 천천히 적기.'),
('achievement', '방 정리 15분',        '책상·침대 주변 빠른 정리.'),
('achievement', '30분 딥워크 세션',    '타이머 30분, 알림 끄고 중요한 작업 하나에 집중.'),
('achievement', '15분 스킬 연습',      '배우고 싶은 것(악기·그림·코딩) 15분 집중 연습.'),
('achievement', '이메일 받은함 정리',  '읽지 않은 메일 분류·답장·삭제. 완료 후 뿌듯함.'),
('achievement', '플래시카드 10분 복습','Anki로 외우고 싶은 것 빠른 복습.'),
-- 활력 (energy)
('energy', '10분 HIIT',          '버피·점프스쿼트·마운틴클라이머 인터벌.'),
('energy', '축구 드리블 루틴',   '공 하나로 할 수 있는 드리블·슈팅 루틴 15분.'),
('energy', '자전거 30분 라이딩', '동네 한 바퀴. 경로는 매번 조금씩 바꿔보기.'),
('energy', '줄넘기 5분',         '리듬에 맞춰 5분 줄넘기. 없으면 제자리 뛰기 대체.'),
('energy', '햇빛 산책 10분',     '오전에 10분 햇빛 아래 걷기. 세로토닌 분비 촉진.'),
('energy', '냉수 세안 + 기지개', '냉수로 세안하고 전신 기지개 3세트. 즉각적 활성화.'),
-- 유대감 (connection)
('connection', '친구에게 전화하기',    '오랫동안 연락 못한 친구 1명에게 10분 전화.'),
('connection', '마이크로 자원봉사',    '동네 SNS에서 10분짜리 도움 요청 찾아 응답.'),
('connection', '감사 메시지 보내기',   '오늘 고마웠던 사람 1명에게 짧은 메시지 전송.'),
('connection', '친구에게 음성 메시지','텍스트 대신 30초 음성 메시지로 안부 전하기.'),
('connection', '온라인 보드게임',      '친구 또는 가족과 30분 온라인 보드게임.'),
('connection', '주변인 3명 칭찬하기',  '오늘 만난 사람들에게 진심 어린 칭찬 한 마디씩.'),
-- 즐거움 (joy)
('joy', '댄스 플레이리스트 챌린지','좋아하는 노래 3곡에 맞춰 자유롭게 몸 흔들기.'),
('joy', '추억의 플레이리스트',     '학창시절에 듣던 노래 모아 재생.'),
('joy', '포토 산책',              '오늘의 색을 테마로 사진 찍으며 걷기.'),
('joy', '웹툰 1화 읽기',          '즐기던 웹툰 1화. 가벼운 즐거움으로 기분 환기.'),
('joy', '좋아하는 간식 음미하기', '좋아하는 간식을 천천히, 핸드폰 없이 오감으로 즐기기.'),
('joy', '재미있는 영상 10분',     '좋아하는 예능·코미디 클립 10분 시청.'),
-- 여유 (ease)
('ease', '책상 스트레칭 루틴',   '어깨·목·허리 위주 10분 스트레칭.'),
('ease', '소설 20페이지 읽기',   '장르 무관. 판타지·추리·로맨스 중 지금 끌리는 것으로.'),
('ease', '단편 다큐 시청',       '30분 이내 단편 다큐.'),
('ease', '반신욕 20분',          '38~40도 물에 20분 반신욕. 전신 이완과 수면 질 개선.'),
('ease', '클래식/재즈 음악 감상','좋아하는 악기 음악을 눈 감고 15분. 머릿속 소음 차단.'),
('ease', '자연 소리 휴식',       '빗소리·파도 소리·숲 소리 틀고 10분 아무것도 안 하기.');

-- ── 6. bandit_stats 초기화 ────────────────────────────────────────────────────
INSERT INTO bandit_stats (selected_axis, activity_id, success_count, failure_count)
SELECT ac.target_axis, ac.activity_id, 1, 1
FROM activity_catalog ac
ON CONFLICT (selected_axis, activity_id) DO NOTHING;

-- ── 7. 인덱스 ─────────────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_conv_sessions_user_date  ON conversation_sessions(user_id, session_date DESC);
CREATE INDEX IF NOT EXISTS idx_conv_messages_session    ON conversation_messages(session_id);
CREATE INDEX IF NOT EXISTS idx_diary_user_date          ON diary(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_diary_photo_diary        ON diary_photo(diary_id);
CREATE INDEX IF NOT EXISTS idx_todo_user                ON todo_items(user_id);
CREATE INDEX IF NOT EXISTS idx_bandit_axis_activity     ON bandit_stats(selected_axis, activity_id);
CREATE INDEX IF NOT EXISTS idx_daily_insights_user      ON daily_insights(user_id);
CREATE INDEX IF NOT EXISTS idx_recommendations_session  ON recommendations(session_id);
CREATE INDEX IF NOT EXISTS idx_user_interests_user      ON user_interests(user_id);
CREATE INDEX IF NOT EXISTS idx_user_purposes_user       ON user_purposes(user_id);
