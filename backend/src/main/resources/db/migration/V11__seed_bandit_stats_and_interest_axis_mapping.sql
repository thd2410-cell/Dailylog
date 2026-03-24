-- ============================================================
-- 1. bandit_stats 초기 시딩: 활동별 전문가 기반 사전 확률
-- 각 활동을 해당 축에 대해 초기 alpha/beta를 설정
-- alpha가 높을수록 추천될 확률 높음 (성공 사전 편향)
-- ============================================================

INSERT INTO bandit_stats (selected_axis, activity_id, success_count, failure_count, alpha, beta, updated_at)
SELECT
    ac.target_axis,
    ac.activity_id,
    CASE
        -- 인기 활동 (접근성 높음): 성공 3, 실패 1
        WHEN ac.activity_id IN (1,2,7,8,13,14,19,20,25,26,31,32) THEN 3
        -- 보통 활동: 성공 2, 실패 1
        WHEN ac.activity_id IN (3,4,9,10,15,16,21,22,27,28,33,34) THEN 2
        -- 니치 활동 (진입 장벽 있음): 성공 1, 실패 1
        ELSE 1
    END AS success_count,
    1 AS failure_count,
    CASE
        WHEN ac.activity_id IN (1,2,7,8,13,14,19,20,25,26,31,32) THEN 4.0
        WHEN ac.activity_id IN (3,4,9,10,15,16,21,22,27,28,33,34) THEN 3.0
        ELSE 2.0
    END AS alpha,
    2.0 AS beta,
    CURRENT_TIMESTAMP AS updated_at
FROM activity_catalog ac
WHERE NOT EXISTS (
    SELECT 1 FROM bandit_stats bs
    WHERE bs.selected_axis = ac.target_axis AND bs.activity_id = ac.activity_id
);

-- ============================================================
-- 2. 관심사 → 축 매핑 테이블
-- 온보딩 관심사로부터 초기 추천 축을 결정하는 데 사용
-- ============================================================

CREATE TABLE IF NOT EXISTS "interest_axis_mapping" (
    "code_id"       VARCHAR(30)     NOT NULL,
    "target_axis"   VARCHAR(20)     NOT NULL,
    "weight"        DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    CONSTRAINT "PK_INTEREST_AXIS_MAPPING" PRIMARY KEY ("code_id", "target_axis")
);

INSERT INTO interest_axis_mapping (code_id, target_axis, weight) VALUES
-- 신체 건강 (AXIS_PHYSICAL)
('INTEREST_RUNNING',  'AXIS_PHYSICAL', 1.0),
('INTEREST_FITNESS',  'AXIS_PHYSICAL', 1.0),
('INTEREST_HEALTH',   'AXIS_PHYSICAL', 0.8),

-- 정서 안정 (AXIS_EMOTIONAL)
('INTEREST_SING',     'AXIS_EMOTIONAL', 0.8),
('INTEREST_IDOL',     'AXIS_EMOTIONAL', 0.6),
('INTEREST_PET',      'AXIS_EMOTIONAL', 0.8),

-- 사회적 연결 (AXIS_SOCIAL)
('INTEREST_SNS',      'AXIS_SOCIAL', 0.8),
('INTEREST_DRAMA',    'AXIS_SOCIAL', 0.6),
('INTEREST_MOVIE',    'AXIS_SOCIAL', 0.6),

-- 지적 성장 (AXIS_INTELLECTUAL)
('INTEREST_READING',  'AXIS_INTELLECTUAL', 1.0),
('INTEREST_TECH',     'AXIS_INTELLECTUAL', 0.8),
('INTEREST_STARTUP',  'AXIS_INTELLECTUAL', 0.8),
('INTEREST_LECTURE',  'AXIS_INTELLECTUAL', 0.8),
('INTEREST_SELFDEV',  'AXIS_INTELLECTUAL', 0.6),
('INTEREST_CAREER',   'AXIS_INTELLECTUAL', 0.6),
('INTEREST_FINANCE',  'AXIS_INTELLECTUAL', 0.6),

-- 내면 평화 (AXIS_SPIRITUAL)
('INTEREST_EXHIBIT',  'AXIS_SPIRITUAL', 0.8),
('INTEREST_PHOTO',    'AXIS_SPIRITUAL', 0.6),
('INTEREST_INTERIOR', 'AXIS_SPIRITUAL', 0.6),

-- 직업 만족 (AXIS_OCCUPATIONAL)
('INTEREST_CAREER',   'AXIS_OCCUPATIONAL', 0.8),
('INTEREST_STARTUP',  'AXIS_OCCUPATIONAL', 0.6),
('INTEREST_FINANCE',  'AXIS_OCCUPATIONAL', 0.6),

-- 복합 매핑 (여러 축에 걸치는 관심사)
('INTEREST_GAME',     'AXIS_EMOTIONAL', 0.6),
('INTEREST_GAME',     'AXIS_SOCIAL', 0.4),
('INTEREST_WEBTOON',  'AXIS_EMOTIONAL', 0.6),
('INTEREST_COOKING',  'AXIS_PHYSICAL', 0.4),
('INTEREST_COOKING',  'AXIS_EMOTIONAL', 0.6),
('INTEREST_VIDEO',    'AXIS_INTELLECTUAL', 0.6),
('INTEREST_VIDEO',    'AXIS_EMOTIONAL', 0.4),
('INTEREST_FASHION',  'AXIS_EMOTIONAL', 0.6),
('INTEREST_BEAUTY',   'AXIS_EMOTIONAL', 0.6),
('INTEREST_CREATE',   'AXIS_INTELLECTUAL', 0.6),
('INTEREST_CREATE',   'AXIS_SPIRITUAL', 0.4)
ON CONFLICT DO NOTHING;
