g# AI-feat-setup → feat/EP1 백엔드 머지 계획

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

## Phase 1: EP-1 보강 — 기반 인프라 및 공통 모듈 ✅ 완료

> 커밋: `[BE][chore] Flyway 마이그레이션 도입 및 인프라 모듈 구현` (8aaf83f)
> 브랜치: `feat/EP1-be-infra-flyway`

### 1-1. Flyway 마이그레이션 도입
- [x] `build.gradle`에 Flyway (PostgreSQL), WebFlux 의존성 추가
- [x] `application.yaml`에서 Flyway 설정 추가
- [x] `db/migration/V1__init_schema.sql` — 13개 테이블 + 인덱스
- [x] `db/migration/V2__seed_data.sql` — common_codes, activity_catalog 36개, bandit_stats 초기화

### 1-2. 공통 모듈 보강
- [x] `CommonCodeMapper.xml` — findByGroupCode, findByCodeId 쿼리 구현
- [x] `CommonCodePort` / `CommonCodeMapper` — findByCodeId 메서드 추가

### 1-3. 인프라 보강
- [x] `AiServerClient` — WebClient 기반 4개 엔드포인트 (타임아웃/재시도/메트릭)
- [x] `AiRequest/AiResponse` DTO — Insight, Embed, TomorrowAction 추가
- [x] `RateLimitService` — Redis 일일 카운터 (CHECKIN 20, DIARY 3, FEEDBACK 10)
- [x] `ApiMetrics` — ai_call_total, ai_call_latency_ms, recommendation_served_total, rate_limit_hit_total

---

## Phase 2: EP-2 — 온보딩 및 회원 관리 ✅ 완료

> 커밋: `[BE][feat] 온보딩·프로필·비밀번호변경·계정관리 API 구현` (f362d0b)
> 브랜치: `feat/EP2-be-onboarding-profile`

### 2-1. Auth API 확장
- [x] `AuthController` — logout, profile GET/PUT, onboarding, change-password, account DELETE

### 2-2. 도메인 모델 확장
- [x] `RegisterUserCommand`, `AuthRequest.Register` — name, birthDate, gender, job, region 추가
- [x] `AuthResponse.Login` — onboardingDone 플래그 추가
- [x] `AuthResponse.Profile` — purposes/interests 목록 포함
- [x] `UserInterestPort`, `UserPurposePort` — 신규 생성
- [x] `UserInterestMapper.xml`, `UserPurposeMapper.xml` — 신규 생성
- [x] `UserMapper.xml` — updateProfile, updatePassword 쿼리 추가
- [x] `LoadUserPort`, `UserMapper` — updateProfile, updatePassword 추가

### 2-3. 서비스 로직
- [x] `AuthService` — getProfile, updateProfile, saveOnboarding, changePassword, deleteAccount

---

## Phase 3: EP-3 — 대화형 체크인 엔진 ✅ 완료

> 커밋: `[BE][feat] 대화형 체크인 엔진 구현 (7슬롯 플로우, AI 일기 생성, 포트 타입 통일)` (c0b1d8c)
> 브랜치: `feat/EP3-be-checkin-engine`

### 3-1. 포트 타입 통일
- [x] `ConversationSessionPort`, `ConversationMessagePort` — sessionId UUID → Integer
- [x] `DiaryPort`, `TodoItemPort`, `DailyInsightPort` — ID 타입 Integer로 통일
- [x] 관련 어댑터 매퍼 전체 동기화

### 3-2. 체크인 API / 도메인
- [x] `CheckinController` — start, next, answer, finish, yesterday-todos 5개 엔드포인트
- [x] `CheckinUseCase` — 5개 메서드 정의
- [x] `ConversationSessionMapper.xml` — findByUserIdAndSessionDate, findById, save, update, findByUserIdAndDateRange
- [x] `ConversationMessageMapper.xml` — findBySessionIdOrderByCreatedAt, countBySessionId, save

### 3-3. 서비스 로직
- [x] `CheckinService` — 7슬롯 플로우 (폴백 질문, Rate Limit, AI 호출)
- [x] finish → Diary + DailyInsight + TodoItem 동시 생성, selectedAxis 산출
- [x] 비동기 임베딩 (fire-and-forget), `@EnableAsync` 적용

### 3-4. 연관 도메인 매퍼 XML 구현
- [x] `DiaryMapper.xml` — findById, findByUserIdAndSessionId, findByUserIdAndMonth, save, update
- [x] `TodoItemMapper.xml` — findByUserIdAndDateRange, findByUserIdAndSessionId, findById, save, update, deleteById
- [x] `DailyInsightMapper.xml` — findBySessionId, findLatestByUserId, save
- [x] `Diary` 모델 — tagsJson, highlightsJson, challengesJson JSONB 필드 추가

---

## Phase 4: EP-4 — AI 일기 생성 및 편집 ✅ 완료

> 커밋: `[BE][feat] 일기 CRUD·사진 업로드·캘린더 뷰·투두 관리 API 구현` (9a8047b)
> 브랜치: `feat/EP4-be-diary-calendar`

### 4-1. 일기 API
- [x] `DiaryController` — today, detail, update, photos list, upload, delete (6개 엔드포인트)
- [x] `DiaryUseCase` — getToday, getById, update, getPhotos, uploadPhoto, deletePhoto
- [x] `DiaryService` — 파일시스템 사진 저장/삭제, URL 생성

### 4-2. 캘린더 API
- [x] `CalendarController` — month, day, events list/create/update/delete (6개 엔드포인트)
- [x] `CalendarUseCase` — getMonth, getDay, listTodos, createTodo, updateTodo, deleteTodo
- [x] `CalendarService` — 월간/일별 집계 (diary + insight + todo JOIN)

### 4-3. 도메인 / 매퍼
- [x] `DiaryPhotoPort` — diaryId/photoId Integer로 수정
- [x] `DiaryPhotoMapper.xml` — findByDiaryId, findById, save, deleteById
- [x] `DiaryResponse` — MonthSummary, DaySummary(감정+웰니스), DayDetail 추가
- [x] `V1__init_schema.sql` — todo_items.session_id nullable로 변경
- [x] `application.yaml` — file.upload-dir, file.base-url 설정 추가

---

## Phase 5: EP-5 — 개인화 추천 및 할 일 ✅ 완료

> 커밋: `[BE][feat] Thompson Sampling 활동 추천·피드백·웰니스 인사이트 API 구현` (04bc34f)
> 브랜치: `feat/EP5-be-recommendation`

### 5-1. 추천 API
- [x] `FeedbackController` — today, rate, complete (3개 엔드포인트)
- [x] `FeedbackUseCase` — getToday, rate, complete

### 5-2. 인사이트 API
- [x] `InsightController` — graph (1개 엔드포인트)
- [x] `InsightUseCase` — getGraph

### 5-3. 도메인 / 매퍼
- [x] `ActivityCatalogPort`, `BanditStatPort`, `RecommendationPort` — ID 타입 Integer 통일
- [x] `DailyInsightPort` — findByUserIdWithDateRange 추가
- [x] `DailyInsight` 모델 — sessionDate 필드 추가 (JOIN용)
- [x] `ActivityCatalogMapper.xml`, `BanditStatMapper.xml` — 신규 생성
- [x] `RecommendationMapper.xml`, `DailyInsightMapper.xml` — 쿼리 구현

### 5-4. 서비스 로직
- [x] `FeedbackService` — Thompson Sampling (Beta-Bernoulli), Gamma→Beta 샘플링, Redis 1시간 캐싱
- [x] `InsightService` — 기간별(week/month) 웰니스 시계열 조회

---

## Phase 6: EP-6 — 아카이브 및 관리 (Stub) ✅ 완료

> 커밋: `[BE][feat] 벌크 이벤트 수집 API 스텁 구현`
> 브랜치: `feat/EP6-be-archive-stub`

- [x] `EventsController` — `POST /events/bulk` no-op 스텁
- [ ] 추후 요구사항 확정 시 구현

---

## 작업 완료 요약

```
Phase 1 (EP-1) ✅ ─→ Phase 2 (EP-2) ✅ ─→ Phase 3 (EP-3) ✅ ─→ Phase 4 (EP-4) ✅ ─→ Phase 5 (EP-5) ✅ ─→ Phase 6 (EP-6) ✅
  인프라 보강          온보딩/프로필         체크인 엔진          일기/캘린더           추천 시스템           아카이브
```

전체 6개 Phase 포팅 완료 (2026-03-17)
