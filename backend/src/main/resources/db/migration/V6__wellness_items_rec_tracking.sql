-- V6__wellness_items_rec_tracking.sql
-- 1) insights_daily 6축 percentile 컬럼 추가
-- 2) items mood_target 3축 → 6축 업데이트 + 신규 아이템
-- 3) rec_items 테이블 (추천 아이템 개별 추적)
-- 4) 누락 인덱스 보완

-- ── 1. insights_daily: 6축 wellness_pct 추가 ─────────────────────────────────
ALTER TABLE insights_daily
    ADD COLUMN IF NOT EXISTS wellness_pct JSONB NOT NULL DEFAULT '{}';

-- ── 2. items: mood_target 6축으로 업데이트 ────────────────────────────────────
UPDATE items SET mood_target = 'achievement' WHERE item_id = 'journaling-reflect';
UPDATE items SET mood_target = 'ease'        WHERE item_id = 'stretching-desk';
UPDATE items SET mood_target = 'ease'        WHERE item_id = 'walk-slow-15';
UPDATE items SET mood_target = 'achievement' WHERE item_id = 'room-tidy-15';
UPDATE items SET mood_target = 'energy'      WHERE item_id = 'soccer-15min-routine';
UPDATE items SET mood_target = 'energy'      WHERE item_id = 'hiit-10min';
UPDATE items SET mood_target = 'joy'         WHERE item_id = 'dance-playlist';
UPDATE items SET mood_target = 'energy'      WHERE item_id = 'cycling-30';
UPDATE items SET mood_target = 'ease'        WHERE item_id = 'reading-novel-20';
UPDATE items SET mood_target = 'achievement' WHERE item_id = 'new-recipe-cook';
UPDATE items SET mood_target = 'connection'  WHERE item_id = 'call-friend';
UPDATE items SET mood_target = 'ease'        WHERE item_id = 'movie-short-doc';
UPDATE items SET mood_target = 'achievement' WHERE item_id = 'letter-to-future-me';
UPDATE items SET mood_target = 'joy'         WHERE item_id = 'playlist-memory';
UPDATE items SET mood_target = 'connection'  WHERE item_id = 'volunteer-micro';
UPDATE items SET mood_target = 'joy'         WHERE item_id = 'photo-walk';
UPDATE items SET mood_target = 'achievement' WHERE item_id = 'study-10min-flashcard';
UPDATE items SET mood_target = 'connection'  WHERE item_id = 'gratitude-share';

-- ── 3. 신규 아이템 (6축 균형 보완) ───────────────────────────────────────────
INSERT INTO items (item_id, title, description, category, duration_bucket, place, social, intensity, mood_target, is_active) VALUES

-- 안정감 (stability)
('cold-shower-2min',    '2분 냉수 샤워',         '따뜻한 물로 시작해 마지막 30초 냉수. 신경계 안정에 효과적.',       '건강', 5,  'indoor',  'solo',     'low',  'stability',   true),
('sleep-prep-routine',  '취침 준비 루틴',         '조명 낮추기 → 핸드폰 멀리 두기 → 10분 스트레칭 → 취침.',        '건강', 15, 'indoor',  'solo',     'low',  'stability',   true),
('candle-focus',        '촛불 집중 명상',         '촛불 하나 켜고 5분간 불꽃만 바라보기. 잡념 차단.',               '명상', 5,  'indoor',  'solo',     'low',  'stability',   true),

-- 성취감 (achievement)
('30min-deep-work',     '30분 딥워크 세션',       '타이머 30분, 알림 끄고 가장 중요한 작업 하나에 집중.',            '공부', 30, 'indoor',  'solo',     'med',  'achievement', true),
('skill-practice-15',   '15분 스킬 연습',         '배우고 싶은 것 (악기·그림·코딩) 15분 집중 연습.',                '공부', 15, 'indoor',  'solo',     'med',  'achievement', true),
('inbox-zero',          '이메일 받은함 정리',      '읽지 않은 메일 분류·답장·삭제. 완료 후 뿌듯함 보장.',            '정리', 15, 'indoor',  'solo',     'low',  'achievement', true),

-- 활력 (energy)
('jump-rope-5min',      '줄넘기 5분',             '리듬에 맞춰 5분 줄넘기. 없으면 제자리 뛰기 대체.',               '운동', 5,  'indoor',  'solo',     'high', 'energy',      true),
('morning-sun-walk',    '햇빛 산책 10분',          '오전에 10분 햇빛 아래 걷기. 세로토닌 분비 촉진.',                '산책', 10, 'outdoor', 'solo',     'low',  'energy',      true),
('cold-water-face',     '냉수 세안 + 기지개',      '냉수로 세안하고 전신 기지개 3세트. 즉각적 활성화.',              '건강', 5,  'indoor',  'solo',     'low',  'energy',      true),

-- 유대감 (connection)
('voice-message-friend','친구에게 음성 메시지',    '텍스트 대신 30초 음성 메시지로 안부 전하기.',                     '대화', 5,  'any',     'together', 'low',  'connection',  true),
('board-game-online',   '온라인 보드게임',         '친구 또는 가족과 30분 온라인 보드게임.',                          '게임', 30, 'indoor',  'together', 'low',  'connection',  true),
('compliment-3people',  '주변인 3명 칭찬하기',     '오늘 만난 사람들에게 진심 어린 칭찬 한 마디씩.',                 '대화', 5,  'any',     'together', 'low',  'connection',  true),

-- 즐거움 (joy)
('webtoon-episode',     '웹툰 1화 읽기',           '즐기던 웹툰 1화. 가벼운 즐거움으로 기분 환기.',                  '독서', 10, 'indoor',  'solo',     'low',  'joy',         true),
('favorite-snack',      '좋아하는 간식 음미하기',  '좋아하는 간식을 천천히, 핸드폰 없이 오감으로 즐기기.',           '휴식', 10, 'indoor',  'solo',     'low',  'joy',         true),
('comedy-clip-10',      '재미있는 영상 10분',      '좋아하는 예능·코미디 클립 10분 시청.',                           '영화', 10, 'indoor',  'solo',     'low',  'joy',         true),

-- 여유 (ease)
('hot-bath-20',         '반신욕 20분',             '38~40도 물에 20분 반신욕. 전신 이완과 수면 질 개선.',             '건강', 20, 'indoor',  'solo',     'low',  'ease',        true),
('instrumental-music',  '클래식/재즈 음악 감상',   '좋아하는 악기 음악을 눈 감고 15분. 머릿속 소음 차단.',           '음악', 15, 'indoor',  'solo',     'low',  'ease',        true),
('nature-sound-rest',   '자연 소리 휴식',          '빗소리·파도 소리·숲 소리 틀고 10분 아무것도 안 하기.',           '명상', 10, 'indoor',  'solo',     'low',  'ease',        true)

ON CONFLICT (item_id) DO NOTHING;

-- ── 4. rec_items 테이블 (추천 아이템 개별 추적) ───────────────────────────────
CREATE TABLE IF NOT EXISTS rec_items (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rec_id        UUID NOT NULL REFERENCES recommendations(rec_id) ON DELETE CASCADE,
    item_id       VARCHAR(60) NOT NULL,
    score         FLOAT NOT NULL DEFAULT 0,
    rank          INT NOT NULL,
    reason_code   VARCHAR(50),
    strategy_hint TEXT,
    rated         INT CHECK (rated BETWEEN 1 AND 5),      -- 사용자 평점 1~5
    completed     BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at  TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_rec_items_rec  ON rec_items(rec_id);
CREATE INDEX IF NOT EXISTS idx_rec_items_item ON rec_items(item_id);

-- ── 5. 누락 인덱스 보완 ───────────────────────────────────────────────────────
-- 일기: 사용자별 보관 여부 + 날짜 복합
CREATE INDEX IF NOT EXISTS idx_diary_user_archived_date
    ON diary_entries(user_id, is_archived, created_at DESC);

-- 캘린더 이벤트: 사용자별 조회
CREATE INDEX IF NOT EXISTS idx_cal_events_user
    ON calendar_events(user_id);

-- 체크인 세션: 날짜별 빠른 조회 (UNIQUE이지만 명시적 인덱스)
CREATE INDEX IF NOT EXISTS idx_checkin_user_date
    ON checkin_sessions(user_id, date_local);

-- 인사이트: 사용자별 날짜 조회
CREATE INDEX IF NOT EXISTS idx_insights_user_date
    ON insights_daily(user_id, date_local);

-- 이벤트 로그: 아이템 + 타입 복합 (bandit 쿼리 가속)
CREATE INDEX IF NOT EXISTS idx_events_item_type
    ON events(item_id, event_type, timestamp DESC)
    WHERE item_id IS NOT NULL;

-- 일별 별점: 사용자 + 날짜 복합
CREATE INDEX IF NOT EXISTS idx_daily_ratings_user_date
    ON daily_ratings(user_id, date_local);
