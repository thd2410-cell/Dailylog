-- V5__extended_user_schema.sql
-- 사용자 확장 필드, 7-Ekman 감정, 6축 웰니스, 캘린더 이벤트

-- ── 사용자 확장 필드 ──────────────────────────────────────────────────────────
ALTER TABLE users ADD COLUMN IF NOT EXISTS username         VARCHAR(50)  UNIQUE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS name             VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS birthday         DATE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS job              VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS region           VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS privacy_consented BOOLEAN NOT NULL DEFAULT FALSE;

-- ── 일기 감정 / 웰니스 확장 ────────────────────────────────────────────────────
-- dominant_emotion: 7 Ekman (anger/disgust/fear/happiness/sadness/surprise/neutral)
ALTER TABLE diary_entries ADD COLUMN IF NOT EXISTS dominant_emotion VARCHAR(20);
-- ekman_emotions: {"anger":0.1,"disgust":0.0,"fear":0.2,"happiness":0.7,"sadness":0.0,"surprise":0.1,"neutral":0.2}
ALTER TABLE diary_entries ADD COLUMN IF NOT EXISTS ekman_emotions   JSONB NOT NULL DEFAULT '{}';
-- wellness_metrics: 6축 {"stability":0.8,"achievement":0.6,"energy":0.5,"connection":0.4,"joy":0.7,"ease":0.6}
ALTER TABLE diary_entries ADD COLUMN IF NOT EXISTS wellness_metrics JSONB NOT NULL DEFAULT '{}';

-- ── 캘린더 이벤트 ────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS calendar_events (
    event_id    UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    date_local  DATE         NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    start_time  TIME,
    end_time    TIME,
    source      VARCHAR(50)  NOT NULL DEFAULT 'manual',  -- 'manual' | 'ai_auto' (내일 슬롯 자동 생성)
    entry_id    UUID         REFERENCES diary_entries(entry_id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_cal_events_user_date ON calendar_events(user_id, date_local);
CREATE INDEX IF NOT EXISTS idx_cal_events_entry     ON calendar_events(entry_id);
