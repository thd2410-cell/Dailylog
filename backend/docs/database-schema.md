# DailyLog Database Schema

> PostgreSQL 16 기준 | 최종 검토: 2026-03-16

## ERD 요약

```
users ──┬── user_interests ──── common_codes
        ├── user_purposes  ──── common_codes
        ├── conversation_sessions ──── conversation_messages
        │         ├── diary ──── diary_photo
        │         ├── todo_items
        │         ├── daily_insights
        │         └── recommendations ──── activity_catalog ──── common_codes
        └──────────────────────────────── bandit_stats ──── activity_catalog
```

---

## 1. users (사용자)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| user_id | UUID | PK, NOT NULL | 사용자 고유 ID |
| email | VARCHAR(30) | NOT NULL, UNIQUE | 로그인 이메일 |
| username | VARCHAR(30) | NOT NULL | 로그인 ID |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt 해시 |
| nickname | VARCHAR(30) | NOT NULL | 닉네임 |
| name | VARCHAR(30) | NOT NULL | 실명 |
| birth_date | DATE | NOT NULL | 생년월일 |
| gender | VARCHAR(10) | NOT NULL | 성별 |
| job | VARCHAR(30) | NULL | 직업 |
| region | VARCHAR(100) | NULL | 거주지역 |
| role | VARCHAR(20) | NOT NULL, DEFAULT 'USER' | USER / MANAGER / ADMIN |
| is_active | BOOLEAN | NOT NULL, DEFAULT TRUE | 활동 상태 |
| created_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 생성일시 |
| updated_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 수정일시 |

---

## 2. common_codes (공통 코드)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| code_id | VARCHAR(20) | PK | 코드 ID (예: WELLNESS_PHYSICAL) |
| group_code | VARCHAR(20) | NOT NULL | 그룹 코드 (예: WELLNESS, INTEREST) |
| code_name | VARCHAR(50) | NOT NULL | 코드명 |
| sort_order | INT | NULL | 정렬 순서 |
| is_use | BOOLEAN | NOT NULL, DEFAULT TRUE | 사용 여부 |

---

## 3. user_interests (사용자 관심사)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| user_interest_id | SERIAL | PK | 자동 증가 ID |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| code_id | VARCHAR(20) | NOT NULL, FK → common_codes | 관심사 코드 |

---

## 4. user_purposes (사용 목적)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| user_purpose_id | SERIAL | PK | 자동 증가 ID |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| code_id | VARCHAR(20) | NOT NULL, FK → common_codes | 목적 코드 |

---

## 5. conversation_sessions (대화 세션)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| session_id | SERIAL | PK | 자동 증가 ID |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| session_date | DATE | NOT NULL | 세션 날짜 |
| slot_status_json | JSONB | NOT NULL, DEFAULT '{}'::jsonb | 슬롯 상태 |
| is_completed | BOOLEAN | NOT NULL, DEFAULT FALSE | 완료 여부 |
| updated_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 수정일시 |

---

## 6. conversation_messages (대화 메시지)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| message_id | BIGSERIAL | PK | 자동 증가 ID |
| session_id | INT | NOT NULL, FK → conversation_sessions | 세션 |
| role | VARCHAR(10) | NOT NULL | user / assistant |
| content | TEXT | NOT NULL | 메시지 내용 |
| created_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 생성일시 |

---

## 7. diary (일기)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| diary_id | SERIAL | PK | 자동 증가 ID |
| session_id | INT | NOT NULL, FK → conversation_sessions | 세션 |
| user_id | UUID | NOT NULL, FK → users | 사용자 (조회 최적화용 비정규화) |
| title | VARCHAR(100) | NOT NULL | 일기 제목 |
| body | TEXT | NULL | 일기 본문 |
| created_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 생성일시 |
| updated_at | TIMESTAMPTZ | NULL | 수정일시 |

---

## 8. diary_photo (일기 사진)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| photo_id | SERIAL | PK | 자동 증가 ID |
| diary_id | INT | NOT NULL, FK → diary | 일기 |
| image_url | TEXT | NOT NULL | 이미지 URL |
| display_order | INT | NOT NULL, DEFAULT 1 | 표시 순서 |
| uploaded_at | TIMESTAMPTZ | NOT NULL, DEFAULT NOW() | 업로드 일시 |
| width | INT | NULL | 가로 픽셀 |
| height | INT | NULL | 세로 픽셀 |
| file_size | BIGINT | NULL | 파일 크기 (bytes) |

---

## 9. todo_items (할일)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| todo_id | SERIAL | PK | 자동 증가 ID |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| session_id | INT | NOT NULL, FK → conversation_sessions | 세션 |
| content | VARCHAR(255) | NOT NULL | 할일 내용 |
| due_date | TIMESTAMPTZ | NULL | 마감일시 |
| google_event_id | VARCHAR(255) | NULL | Google Calendar 연동 ID |

---

## 10. activity_catalog (활동 카탈로그)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| activity_id | SERIAL | PK | 자동 증가 ID |
| target_axis | VARCHAR(20) | NOT NULL, FK → common_codes | 웰니스 축 |
| title | VARCHAR(50) | NOT NULL | 활동명 |
| description | VARCHAR(100) | NULL | 활동 설명 |

---

## 11. recommendations (추천)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| rec_id | SERIAL | PK | 자동 증가 ID |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| session_id | INT | NOT NULL, FK → conversation_sessions | 세션 |
| activity_id | INT | NOT NULL, FK → activity_catalog | 추천 활동 |
| feedback_score | INT | NULL | 피드백 점수 |
| is_success | BOOLEAN | NULL | 성공 여부 |

---

## 12. bandit_stats (밴딧 통계)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| stat_id | SERIAL | PK | 자동 증가 ID |
| selected_axis | VARCHAR(20) | NOT NULL, FK → common_codes | 웰니스 축 |
| activity_id | INT | NOT NULL, FK → activity_catalog | 활동 |
| success_count | INT | NOT NULL, DEFAULT 0 | 성공 횟수 |
| failure_count | INT | NOT NULL, DEFAULT 0 | 실패 횟수 |
| | | UNIQUE(selected_axis, activity_id) | 축+활동 유니크 |

---

## 13. daily_insights (일일 인사이트)

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| insight_id | SERIAL | PK | 자동 증가 ID |
| session_id | INT | NOT NULL, FK → conversation_sessions | 세션 |
| user_id | UUID | NOT NULL, FK → users | 사용자 |
| ekman_emotions | JSONB | NOT NULL | 에크만 감정 분석 |
| wellness_scores | JSONB | NOT NULL | 웰니스 점수 |
| selected_axis | VARCHAR(20) | NOT NULL | 선택된 웰니스 축 |

---

## 인덱스

```sql
CREATE UNIQUE INDEX idx_users_email ON users(email);
CREATE INDEX idx_conv_sessions_user_date ON conversation_sessions(user_id, session_date);
CREATE INDEX idx_conv_messages_session ON conversation_messages(session_id);
CREATE INDEX idx_diary_user ON diary(user_id);
CREATE INDEX idx_diary_session ON diary(session_id);
CREATE INDEX idx_recommendations_user ON recommendations(user_id);
CREATE INDEX idx_daily_insights_user ON daily_insights(user_id);
CREATE INDEX idx_todo_items_user ON todo_items(user_id);
```

---

## Java 도메인 모델 수정 필요 사항

| 모델 | 필드 | 현재 Java 타입 | SQL 타입 | 수정 필요 |
|------|------|---------------|---------|----------|
| CommonCode | codeId | Long | VARCHAR(20) | → String |
| UserInterest | codeId | Long | VARCHAR(20) | → String |
| UserPurpose | codeId | Long | VARCHAR(20) | → String |
| ConversationSession | sessionId | UUID | SERIAL(INT) | → Integer |
| ConversationMessage | sessionId | UUID | INT | → Integer |
| Diary | sessionId | UUID | INT | → Integer |
| TodoItem | sessionId | UUID | INT | → Integer |
| DailyInsight | sessionId | UUID | INT | → Integer |
| Recommendation | sessionId | UUID | INT | → Integer |
| TodoItem | dueDate | LocalDate | TIMESTAMPTZ | → LocalDateTime |
| Diary | tags, highlights, challenges | List<String> | 없음 | SQL에 추가 or Java에서 제거 |
| DiaryPhoto | - | - | Key 컬럼 제거됨 | 보정 버전 사용 |
