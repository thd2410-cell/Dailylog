# AI-feat-setup → feat/EP1 백엔드 머지 계획

> AI-feat-setup(Kotlin/JPA)의 비즈니스 로직을 현재 브랜치(Java/MyBatis 헥사고날)로 포팅

## 현황 비교

| 항목 | 현재 브랜치 (feat/EP1) | AI-feat-setup |
|------|----------------------|---------------|
| 언어 | Java 17 | Kotlin (JDK 21) |
| ORM | MyBatis (XML Mapper) | Spring Data JPA |
| 아키텍처 | 헥사고날 (adapter/port/service/domain) | 레이어드 (api/application/domain) |
| DB 관리 | 수동 schema.sql | Flyway V1~V8 |
| 빌드 | build.gradle (Groovy) | build.gradle.kts (Kotlin DSL) |

## 포팅 원칙

1. **현재 아키텍처 유지** — Java + MyBatis + 헥사고날 구조를 그대로 사용
2. **비즈니스 로직 이식** — AI-feat-setup의 서비스 로직·API 스펙을 Java로 변환
3. **Flyway 도입** — 수동 schema.sql을 Flyway 버전 관리 마이그레이션으로 전환
4. **에픽 단위 커밋** — 각 에픽별로 작업 완료 후 사용자가 직접 커밋

---

## Phase 1: EP-1 보강 — 기반 인프라 및 공통 모듈

> 이미 기초 세팅이 되어 있으므로, AI-feat-setup에서 누락된 부분만 보강

### 1-1. Flyway 마이그레이션 도입
- [ ] `build.gradle`에 Flyway (PostgreSQL) 의존성 추가
- [ ] `application.yaml`에서 수동 schema 초기화 제거, Flyway 설정 추가
- [ ] `src/main/resources/db/migration/V1__init_schema.sql` 작성
  - AI-feat-setup V7 기준 최종 스키마 (users, common_codes, user_interests, user_purposes, conversation_sessions, conversation_messages, activity_catalog, diary, diary_photo, todo_items, bandit_stats, daily_insights, recommendations)
  - `conversation_sessions` — SERIAL PK, `slot_status_json` JSONB
  - `diary` — `tags`, `highlights`, `challenges` JSONB (V8 포함)
- [ ] `src/main/resources/db/migration/V2__seed_data.sql` 작성
  - common_codes 시드 (AXIS 6개, GENDER, PURPOSE, INTEREST 그룹)
  - activity_catalog 36개 활동 시드
  - bandit_stats 초기화 (모든 axis×activity 조합)
- [ ] 기존 `docs/schema.sql`은 참고용으로 유지

### 1-2. 공통 모듈 보강
- [ ] `CommonCode` 도메인 모델 필드 동기화 (`groupCode`, `codeName`, `sortOrder`, `isUse`)
- [ ] `CommonCodeMapper.xml` — 그룹별 조회 쿼리 추가
- [ ] `ErrorCode`에 AI-feat-setup 기준 에러코드 추가 (RATE_LIMIT_EXCEEDED, SESSION_NOT_FOUND 등)
- [ ] `ApiResponse` 형식 통일

### 1-3. 인프라 보강
- [ ] `AiServerClient` — WebClient 기반으로 전환, 4개 엔드포인트 구현
  - `checkinNext()`, `diaryGenerate()`, `getInsight()`, `embedEntry()`
  - 타임아웃, 재시도, 메트릭 기록
- [ ] `AiRequest/AiResponse` DTO 확장 (각 AI 엔드포인트별 요청/응답 분리)
- [ ] `RateLimitService` — Redis 일일 카운터 방식으로 구현
  - 키: `rl:{userId}:{key}:{date}`, TTL 1일
  - CHECKIN_QUESTION(20/일), DIARY_GENERATE(3/일), FEEDBACK(10/일)
- [ ] `ApiMetrics` — Micrometer 카운터/타이머 추가
  - `ai_call_total`, `ai_call_latency_ms`, `recommendation_served_total`, `rate_limit_hit_total`
- [ ] `RequestIdFilter` — MDC 기반 X-Request-ID 전파
- [ ] `build.gradle`에 WebFlux, Micrometer Prometheus 의존성 추가

### 커밋 포인트 ✅
> EP-1 인프라 보강 완료 — schema, 공통모듈, AI 클라이언트, Rate Limit, 메트릭

---

## Phase 2: EP-2 — 온보딩 및 회원 관리

> 기존 auth에 온보딩·프로필 관리 기능 추가

### 2-1. Auth API 확장
- [ ] `AuthController` 엔드포인트 추가
  - `POST /auth/logout` — 세션 무효화 (토큰 블랙리스트 or no-op)
  - `DELETE /auth/account` — 소프트 딜리트 (`isActive = false`)
  - `GET /auth/profile` — 프로필 조회 (purposes/interests 포함)
  - `PUT /auth/profile` — 프로필 수정 (nickname, gender, name, job, region)
  - `POST /auth/onboarding` — 목적·관심사 저장 (common_codes 참조)
  - `PUT /auth/change-password` — 비밀번호 변경

### 2-2. 도메인 모델 확장
- [ ] `User` 필드 추가: `name`, `birthDate`, `gender`, `job`, `region`, `isActive`
- [ ] `UserInterest`, `UserPurpose` 모델 — `codeId`로 common_codes 참조
- [ ] `UserMapper.xml` — 프로필 조회/수정, 소프트딜리트 쿼리 추가
- [ ] `UserInterestMapper.xml`, `UserPurposeMapper.xml` 신규 생성

### 2-3. 서비스 로직
- [ ] `AuthService` 확장
  - 로그인 시 `onboardingDone` 판단 (purposes + interests 모두 존재)
  - 비밀번호 변경 시 현재 비밀번호 검증
  - 프로필 조회 시 purposes/interests JOIN

### 커밋 포인트 ✅
> EP-2 온보딩 및 회원 관리 완료

---

## Phase 3: EP-3 — 대화형 체크인 엔진

> 7슬롯 체크인 대화 플로우 전체 구현

### 3-1. 체크인 API 구현
- [ ] `CheckinController` 엔드포인트
  - `POST /checkin/start` — 세션 시작/재개 (날짜별 1세션)
  - `GET /checkin/next?sessionId=` — AI 다음 질문 요청 (Rate Limit 적용)
  - `POST /checkin/answer` — 답변 제출 (슬롯별 assistant+user 메시지 저장)
  - `POST /checkin/finish` — 일기 생성 트리거 (최소 5슬롯 필수)
  - `GET /checkin/yesterday-todos` — 어제 투두 조회

### 3-2. 도메인 모델
- [ ] `ConversationSession` — `slotStatusJson`(JSONB) 필드로 7슬롯 상태 관리
  - 슬롯: event, emotion, cause, highlight, challenge, tomorrow, reflection
- [ ] `ConversationMessage` — role(assistant/user), content, sessionId 참조
- [ ] `ConversationSessionMapper.xml` — 날짜별 조회, 완료 처리 쿼리
- [ ] `ConversationMessageMapper.xml` — 세션별 메시지 조회, 카운트 쿼리

### 3-3. 서비스 로직 (CheckinService)
- [ ] `start` — 해당 날짜 세션 존재 시 재개, 없으면 생성
- [ ] `next` — AI 서버 `/ai/checkin/next` 호출, 실패 시 하드코딩 폴백 질문
- [ ] `answer` — 슬롯 상태 업데이트, 턴 제한(7) 도달 시 자동 완료
- [ ] `finish` — AI `/ai/diary/generate` 호출 → Diary, DailyInsight, TodoItem 생성
  - ekman 감정 + 6축 웰니스 점수 저장
  - `selectedAxis` = 최저 점수 축
  - `tomorrowAction.has_schedule == true`이면 TodoItem 생성
- [ ] 비동기 임베딩 — `/ai/embed/entry` 호출 (fire-and-forget)

### 커밋 포인트 ✅
> EP-3 대화형 체크인 엔진 완료

---

## Phase 4: EP-4 — AI 일기 생성 및 편집

> 일기 CRUD + 사진 관리 + 캘린더 뷰

### 4-1. 일기 API
- [ ] `DiaryController` 엔드포인트
  - `GET /diary/entry/today` — 오늘 일기 조회
  - `GET /diary/entries/{entryId}` — 일기 상세
  - `PUT /diary/entries/{entryId}` — 제목/본문 수정
  - `GET /diary/entries/{entryId}/photos` — 사진 목록
  - `POST /diary/entries/{entryId}/photos` — 사진 업로드 (Multipart)
  - `DELETE /diary/entries/{entryId}/photos/{photoId}` — 사진 삭제

### 4-2. 캘린더 API
- [ ] `CalendarController` 엔드포인트
  - `GET /calendar?month=YYYY-MM` — 월간 요약 (웰니스 + 감정)
  - `GET /calendar/day?date=YYYY-MM-DD` — 일별 상세 (일기 + 사진 + 투두)
  - `GET /calendar/events?date=|from=&to=` — 투두 필터 조회
  - `POST /calendar/events` — 수동 투두 생성
  - `PUT /calendar/events/{todoId}` — 투두 수정
  - `DELETE /calendar/events/{todoId}` — 투두 삭제

### 4-3. 도메인 / 매퍼
- [ ] `Diary` — `tags`, `highlights`, `challenges` JSONB 필드 추가
- [ ] `DiaryPhoto` — `width`, `height`, `fileSize` 필드 추가
- [ ] `TodoItem` — `dueDate`, `googleEventId` 필드
- [ ] `DiaryMapper.xml` — 월별 조회, 세션별 조회 쿼리
- [ ] `DiaryPhotoMapper.xml` — 일기별 사진 CRUD
- [ ] `TodoItemMapper.xml` — 날짜 범위 조회, 세션별 조회

### 4-4. 서비스 로직
- [ ] `DiaryService` — 파일시스템 사진 저장/삭제, URL 생성
- [ ] `CalendarService` — 월간/일별 집계 (diary + insight + todo JOIN)

### 커밋 포인트 ✅
> EP-4 AI 일기 및 캘린더 완료

---

## Phase 5: EP-5 — 개인화 추천 및 할 일

> Thompson Sampling 밴딧 기반 활동 추천

### 5-1. 추천 API
- [ ] `FeedbackController` 엔드포인트
  - `GET /feedback/today?dateLocal=` — 오늘의 추천 3개 (밴딧 알고리즘)
  - `POST /feedback/rate` — 추천 평가 (1~5점)
  - `POST /feedback/complete` — 활동 완료 표시

### 5-2. 인사이트 API
- [ ] `InsightController` 엔드포인트
  - `GET /insight/graph?range=week|month` — 웰니스 시계열 데이터 (6축 + 파생지표)

### 5-3. 도메인 / 매퍼
- [ ] `ActivityCatalog` — `targetAxis`, `title`, `description`
- [ ] `BanditStat` — `selectedAxis`, `activityId`, `successCount`, `failureCount`
- [ ] `DailyInsight` — `ekmanEmotions`(JSONB), `wellnessScores`(JSONB), `selectedAxis`
- [ ] `Recommendation` — `feedbackScore`, `isSuccess`
- [ ] 각 도메인별 Mapper.xml 작성

### 5-4. 서비스 로직
- [ ] `FeedbackService` — Thompson Sampling 구현
  - DailyInsight에서 `selectedAxis` 조회
  - 해당 축의 ActivityCatalog 필터링
  - BanditStat의 success/failure로 Beta 분포 샘플링
  - 상위 3개 추천, Redis 1시간 캐싱
  - 평가: score ≥ 4 → success, score ≤ 2 → failure
- [ ] `InsightService` — 기간별 웰니스 점수 시계열 조회

### 커밋 포인트 ✅
> EP-5 개인화 추천 완료

---

## Phase 6: EP-6 — 아카이브 및 관리 (Stub)

> 현재 AI-feat-setup에서도 스텁 상태

- [ ] `EventsController` — `POST /events/bulk` 벌크 이벤트 수집 (no-op stub)
- [ ] 추후 요구사항 확정 시 구현

### 커밋 포인트 ✅
> EP-6 아카이브 스텁 완료

---

## 작업 순서 요약

```
Phase 1 (EP-1) ─→ Phase 2 (EP-2) ─→ Phase 3 (EP-3) ─→ Phase 4 (EP-4) ─→ Phase 5 (EP-5) ─→ Phase 6 (EP-6)
  인프라 보강        온보딩/프로필       체크인 엔진        일기/캘린더         추천 시스템         아카이브
```

각 Phase 완료 시 사용자에게 알림 → 사용자가 커밋 메시지 작성 후 다음 Phase 진행
