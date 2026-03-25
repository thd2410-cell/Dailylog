# DailyLog Backend Architecture

## 기술 스택

| 구분 | 기술 |
|------|------|
| Language | Java 21 (preview features) |
| Framework | Spring Boot 4.0.3 |
| ORM | MyBatis 4.0.1 |
| DB | PostgreSQL 16 |
| Cache | Redis 7 |
| Auth | JWT (stateless) |
| Build | Gradle (Groovy DSL) |
| Container | Docker (multi-stage) |

## 아키텍처: 헥사고날 (Ports & Adapters)

```
        ┌─────────────────────────────────────────────┐
        │              Adapter (In)                    │
        │         Web Controllers / DTOs               │
        └──────────────────┬──────────────────────────┘
                           │ calls
        ┌──────────────────▼──────────────────────────┐
        │           Application Layer                  │
        │  ┌─────────────┐    ┌────────────────────┐  │
        │  │  Port (In)   │    │    Service          │  │
        │  │  UseCase I/F │◄───│    (구현체)          │  │
        │  └─────────────┘    └────────┬───────────┘  │
        │                              │ depends on    │
        │                     ┌────────▼───────────┐  │
        │                     │    Port (Out)       │  │
        │                     │    Repository I/F   │  │
        │                     └────────────────────┘  │
        └──────────────────────────────────────────────┘
                           │ implemented by
        ┌──────────────────▼──────────────────────────┐
        │              Adapter (Out)                   │
        │     MyBatis Mappers / External Clients       │
        └─────────────────────────────────────────────┘
                           │
        ┌──────────────────▼──────────────────────────┐
        │              Domain Layer                    │
        │         Entities / Value Objects              │
        └─────────────────────────────────────────────┘
```

### 의존성 규칙
- **Domain** → 아무것도 의존하지 않음 (순수 POJO)
- **Application** → Domain만 의존
- **Adapter** → Application(Port) 의존, 외부 라이브러리 의존 가능

## 디렉토리 구조

```
backend/
├── docs/                                    # 프로젝트 문서
│   ├── architecture.md                      # 아키텍처 설계서 (이 문서)
│   └── api-spec.md                          # API 명세서
├── Dockerfile
├── build.gradle
├── settings.gradle
└── src/
    ├── main/
    │   ├── java/com/dailylog/api/
    │   │   ├── BackendApplication.java
    │   │   │
    │   │   ├── domains/                     # ── 도메인별 모듈 ──
    │   │   │   ├── auth/
    │   │   │   │   ├── adapter/
    │   │   │   │   │   ├── in/web/          # Controller, Request/Response DTO
    │   │   │   │   │   │   ├── AuthController.java
    │   │   │   │   │   │   └── dto/
    │   │   │   │   │   └── out/persistence/ # MyBatis Mapper (Port Out 구현)
    │   │   │   │   │       └── UserMapper.java
    │   │   │   │   ├── application/
    │   │   │   │   │   ├── port/
    │   │   │   │   │   │   ├── in/          # UseCase 인터페이스
    │   │   │   │   │   │   └── out/         # Repository 포트 인터페이스
    │   │   │   │   │   └── service/         # UseCase 구현체
    │   │   │   │   │       └── AuthService.java
    │   │   │   │   └── domain/
    │   │   │   │       └── model/           # 도메인 엔티티
    │   │   │   │           └── User.java
    │   │   │   │
    │   │   │   ├── checkin/                 # (동일 구조)
    │   │   │   ├── diary/                   # (동일 구조)
    │   │   │   └── recommendation/          # (동일 구조)
    │   │   │
    │   │   ├── global/                      # ── 공통/횡단 관심사 ──
    │   │   │   ├── config/                  # Spring 설정
    │   │   │   │   ├── SecurityConfig.java
    │   │   │   │   └── WebConfig.java
    │   │   │   ├── security/                # JWT 인증
    │   │   │   │   ├── JwtTokenProvider.java
    │   │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   │   └── SecurityUtils.java
    │   │   │   ├── common/                  # 공용 DTO, 예외
    │   │   │   │   ├── dto/ApiResponse.java
    │   │   │   │   └── exception/
    │   │   │   └── external/                # 외부 시스템 클라이언트
    │   │   │       └── ai/
    │   │   │           └── AiServerClient.java
    │   │   │
    │   │   └── infrastructure/              # ── 인프라 어댑터 ──
    │   │       ├── redis/RateLimitService.java
    │   │       └── observability/
    │   │
    │   └── resources/
    │       ├── application.yaml
    │       └── mapper/                      # MyBatis XML 매퍼
    │           ├── auth/
    │           ├── checkin/
    │           ├── diary/
    │           └── recommendation/
    │
    └── test/java/com/dailylog/api/
```

## 도메인 상세

### 1. Auth (인증/사용자)

| 구성요소 | 클래스 | 설명 |
|---------|--------|------|
| Domain Model | `User` | 사용자 (UUID PK, username, nickname, birthDate, gender, job, region) |
| Domain Model | `CommonCode` | 공통코드 마스터 (groupCode, codeName) |
| Domain Model | `UserInterest` | 사용자 관심사 (userId, codeId) |
| Domain Model | `UserPurpose` | 사용자 목적 (userId, codeId) |
| Port In | `AuthUseCase` | register, login, getProfile, updateProfile, onboarding, changePassword |
| Port Out | `UserPort` | findByUsername, save, update, deactivate |
| Port Out | `CommonCodePort` | findByGroupCode |
| Adapter In | `AuthController` | REST API (`/auth/**`) |
| Adapter Out | `UserMapper` | MyBatis 매퍼 |
| Adapter Out | `CommonCodeMapper` | MyBatis 매퍼 |

**API 엔드포인트:**
- `POST /auth/register` — 회원가입
- `POST /auth/login` — 로그인 (JWT 발급)
- `POST /auth/logout` — 로그아웃
- `DELETE /auth/account` — 회원탈퇴
- `GET /auth/profile` — 프로필 조회
- `PUT /auth/profile` — 프로필 수정
- `POST /auth/onboarding` — 관심사/목적 설정
- `PUT /auth/change-password` — 비밀번호 변경

### 2. Checkin (체크인 대화)

| 구성요소 | 클래스 | 설명 |
|---------|--------|------|
| Domain Model | `ConversationSession` | 대화 세션 (sessionDate, slotStatusJson, isCompleted) |
| Domain Model | `ConversationMessage` | 대화 메시지 (role, content) |
| Port In | `CheckinUseCase` | start, next, answer, finish, yesterdayTodos |
| Port Out | `ConversationSessionPort` | findByUserIdAndDate, save, update |
| Port Out | `ConversationMessagePort` | findBySessionId, save |
| Adapter In | `CheckinController` | REST API (`/checkin/**`) |
| Adapter Out | `ConversationSessionMapper` | MyBatis 매퍼 |
| Adapter Out | `ConversationMessageMapper` | MyBatis 매퍼 |

**API 엔드포인트:**
- `POST /checkin/start` — 체크인 시작
- `GET /checkin/next` — 다음 질문 요청 (AI)
- `POST /checkin/answer` — 답변 제출
- `POST /checkin/finish` — 체크인 완료 → 일기 자동 생성
- `GET /checkin/yesterday-todos` — 전일 할일 조회

**핵심 플로우:**
1. start → 세션 생성
2. next/answer 반복 (7개 슬롯: event, emotion, cause, highlight, challenge, tomorrow, reflection)
3. finish → AI 일기 생성 + 인사이트 저장 + 임베딩 처리

### 3. Diary (일기/캘린더)

| 구성요소 | 클래스 | 설명 |
|---------|--------|------|
| Domain Model | `Diary` | 일기 (title, body, tags[], highlights[], challenges[]) |
| Domain Model | `DiaryPhoto` | 일기 사진 (imageUrl, displayOrder) |
| Domain Model | `TodoItem` | 할일 (content, dueDate, googleEventId) |
| Port In | `DiaryUseCase` | getToday, getById, update, uploadPhoto, deletePhoto |
| Port In | `CalendarUseCase` | month, day, listTodos, createTodo, updateTodo, deleteTodo |
| Port Out | `DiaryPort`, `DiaryPhotoPort`, `TodoItemPort` | 각 엔티티 영속성 포트 |
| Adapter In | `DiaryController` | REST API (`/diary/**`) |
| Adapter In | `CalendarController` | REST API (`/calendar/**`) |

**API 엔드포인트:**
- `GET /diary/entry/today` — 오늘 일기 조회
- `GET /diary/entries/{entryId}` — 일기 상세 조회
- `PUT /diary/entries/{entryId}` — 일기 수정
- `POST /diary/entries/{entryId}/photos` — 사진 업로드
- `DELETE /diary/entries/{entryId}/photos/{photoId}` — 사진 삭제
- `GET /calendar?month=` — 월간 캘린더
- `GET /calendar/day?date=` — 일간 조회
- `GET/POST/PUT/DELETE /calendar/events` — 할일 CRUD

### 4. Recommendation (추천/인사이트)

| 구성요소 | 클래스 | 설명 |
|---------|--------|------|
| Domain Model | `Recommendation` | 추천 기록 (activityId, feedbackScore, isSuccess) |
| Domain Model | `DailyInsight` | 일간 인사이트 (ekmanEmotions, wellnessScores, selectedAxis) |
| Domain Model | `ActivityCatalog` | 활동 카탈로그 (targetAxis, title, description) |
| Domain Model | `BanditStat` | 밴딧 통계 (successCount, failureCount) |
| Port In | `FeedbackUseCase` | feedbackToday, rate, complete |
| Port In | `InsightUseCase` | graph(range) |
| Port Out | `RecommendationPort`, `DailyInsightPort`, `ActivityCatalogPort`, `BanditStatPort` |
| Adapter In | `FeedbackController` (`/feedback/**`), `InsightController` (`/insight/**`) |

**API 엔드포인트:**
- `GET /feedback/today` — 오늘의 추천 활동 조회
- `POST /feedback/rate` — 추천 평가
- `POST /feedback/complete` — 활동 완료 기록
- `GET /insight/graph?range=week|month` — 인사이트 그래프 데이터

### 5. Global (횡단 관심사)

| 구성요소 | 설명 |
|---------|------|
| `SecurityConfig` | CSRF 비활성화, stateless 세션, 공개 엔드포인트 설정 |
| `JwtTokenProvider` | JWT 생성/검증 (HS256, 24h 만료) |
| `JwtAuthenticationFilter` | Bearer 토큰 추출 및 SecurityContext 설정 |
| `SecurityUtils` | 현재 인증된 userId 추출 유틸 |
| `ApiResponse<T>` | 통일된 API 응답 래퍼 |
| `GlobalExceptionHandler` | 전역 예외 핸들러 |
| `AiServerClient` | AI 서버 HTTP 클라이언트 (checkinNext, diaryGenerate, embed, insight) |

### 6. Infrastructure

| 구성요소 | 설명 |
|---------|------|
| `RateLimitService` | Redis 기반 일일 요청 제한 (checkin:20, diary:3, feedback:10) |
| `RequestIdFilter` | X-Request-ID 전파 (MDC 로깅) |
| `ApiMetrics` | Prometheus 메트릭 (ai_call_total, rate_limit_hit_total 등) |

## 설정 (application.yaml)

```yaml
spring.datasource:     # PostgreSQL (docker-compose 환경변수 바인딩)
spring.data.redis:     # Redis (host, port)
mybatis:               # mapper-locations, camelCase 매핑
jwt.secret:            # JWT 시크릿 (환경변수)
ai.server.url:         # AI 서버 URL
rate-limit:            # 도메인별 일일 제한
server.port: 8080
```
