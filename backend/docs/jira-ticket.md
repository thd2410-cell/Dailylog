# Jira 티켓 목록

## EP-1. 기반 인프라 및 공통 모듈

- [x] [BE][init] Spring Boot 프로젝트 생성 및 헥사고날 아키텍처 패키지 구조 구성
  - Spring Boot 4.0.3 / Java 21 프로젝트 생성
  - adapter/in, adapter/out, application/port/in, application/port/out, domain 계층 분리
- [x] [BE][init] 기초 의존성 추가 (MyBatis, Redis, Swagger, JWT 등)
  - MyBatis Spring Boot Starter 4.0.1, Redis, SpringDoc OpenAPI 2.8.6, JJWT 0.12.6
- [x] [BE][feat] JWT 토큰 발급 및 검증 로직 구현
  - JwtTokenProvider: access(1h) / refresh(7d) 토큰 생성·파싱
  - 시크릿 키 기반 Claims 관리 (userId, authorities)
- [x] [BE][feat] Spring Security 필터 체인 및 AuthFilter 구현
  - JWT 검증 AuthFilter 등록
  - 공개 엔드포인트 허용 (/auth/register, /auth/login, /auth/refresh, Swagger, Actuator)
  - CORS 설정 (localhost:5173, localhost:3000)
  - Stateless 세션, BCrypt 패스워드 인코딩
- [x] [BE][feat] 회원가입·로그인 API 구현
  - POST /auth/register — 이메일 중복 검증, BCrypt 해싱 후 저장
  - POST /auth/login — AuthenticationManager 인증, JWT 발급
  - UserMapper 연동
- [x] [BE][chore] Flyway 마이그레이션 도입 및 V1 초기 스키마
  - Flyway 의존성 추가, 수동 schema.sql → 버전 관리 전환
  - V1__init_schema.sql: 13개 테이블 (users, common_codes, conversation, diary, recommendation 등)
- [x] [BE][chore] Flyway V2 시드 데이터 및 V3/V4 스키마 확장
  - V2__seed_data.sql: common_codes 그룹, activity_catalog 36개, bandit_stats 초기화
  - V3__recommendation_schema_upgrade.sql: Thompson Sampling 컬럼 확장 (alpha, beta, selected_axis, source_type 등)
  - V4__todo_completed.sql: todo_items에 is_completed 컬럼 추가
- [x] [BE][feat] CommonCode 그룹별 조회 쿼리 및 도메인 모델 구현
  - CommonCode 엔티티, Mapper, Port 작성
  - 그룹별 코드 조회 쿼리
- [x] [BE][feat] ErrorCode 열거형 및 GlobalExceptionHandler 구현
  - 15개 이상 에러 코드 (Auth, JWT, User, Checkin, Diary, Recommendation, System)
  - 중앙 집중식 예외 처리 핸들러
- [x] [BE][feat] ApiResponse 공통 응답 형식 통일
  - ApiResponse\<T\> 제네릭 래퍼 (success/error detail 구조)
- [x] [BE][feat] AI 서버 WebClient 클라이언트 구현
  - checkinNext, diaryGenerate, getInsight, embedEntry 4개 엔드포인트
  - 지수 백오프 재시도 로직, 엔드포인트별 타임아웃 설정 (20~60초)
  - Request/Response DTO 분리
- [x] [BE][feat] Redis 일일 카운터 Rate Limit 구현
  - CHECKIN_QUESTION 20/일, DIARY_GENERATE 3/일, FEEDBACK 10/일
  - Redis 키: userId + limitKey + date 조합
- [x] [BE][feat] Micrometer 메트릭 수집 구현
  - ai_call_total (counter, endpoint/success 태그)
  - ai_call_latency_ms (timer)
  - recommendation_served_total (counter)
  - rate_limit_hit_total (counter, key 태그)
- [x] [BE][feat] RequestIdFilter MDC 기반 요청 추적 구현
  - UUID 생성, X-Request-ID 헤더 전파
  - MDC 통합 로깅 (HIGHEST_PRECEDENCE)
- [x] [BE][chore] build.gradle WebFlux, Flyway, Micrometer Prometheus 의존성 추가
- [x] [BE][feat] Swagger(SpringDoc) API 문서 설정
  - OpenAPI 3.0 JWT Bearer 인증 스키마
  - @Operation, @Tag 어노테이션으로 전체 엔드포인트 문서화

## EP-2. 온보딩 및 회원 관리

- [x] [BE][feat] 온보딩 목적 저장 API 구현
  - POST /auth/onboarding — common_codes 참조하여 purposes 저장
  - UserPurposeMapper 신규 생성
- [x] [BE][feat] 온보딩 관심사 저장 API 구현
  - POST /auth/onboarding — interests 저장
  - UserInterestMapper 신규 생성
- [x] [BE][feat] 프로필 조회 API 구현
  - GET /auth/profile — purposes/interests JOIN 포함 프로필 조회
- [x] [BE][feat] 프로필 수정 API 구현
  - PUT /auth/profile — nickname, gender, name, job, region 수정
- [x] [BE][feat] 비밀번호 변경 API 구현
  - PUT /auth/change-password — 현재 비밀번호 검증 후 변경
- [x] [BE][feat] 계정 삭제(소프트 딜리트) API 구현
  - DELETE /auth/account — isActive = false 처리
- [x] [BE][feat] 로그아웃 API 구현
  - POST /auth/logout — stateless 로그아웃
- [x] [BE][feat] User 도메인 모델 확장
  - 필드 추가: name, birthDate, gender, job, region, isActive
  - 로그인 시 onboardingDone 판단 로직 (purposes + interests 존재 여부)

## EP-3. 대화형 체크인 엔진

- [x] [BE][feat] 체크인 세션 시작 API 구현
  - POST /checkin/start — 날짜별 1세션 생성
  - ConversationSession 도메인 모델 (slotStatusJson JSONB, 7슬롯 상태 관리)
  - ConversationSessionMapper.xml 작성
- [x] [BE][feat] 체크인 세션 재개 로직 구현
  - POST /checkin/start — 기존 세션 존재 시 재개 (active/finished/generated 상태 반환)
- [x] [BE][feat] AI 질문 조회 API 구현
  - GET /checkin/next — AI 서버 호출, Rate Limit 적용 (20/일)
  - 슬롯별 다음 질문 결정: event → emotion → cause → highlight → challenge → tomorrow → reflection
- [x] [BE][feat] AI 질문 폴백 로직 구현
  - AI 서버 실패 시 하드코딩된 폴백 질문 반환
- [x] [BE][feat] 체크인 답변 저장 API 구현
  - POST /checkin/answer — 슬롯별 assistant + user 메시지 저장
  - ConversationMessage 도메인 모델 및 Mapper 작성
- [x] [BE][feat] 체크인 턴 제한 및 자동 완료 로직 구현
  - 턴 제한(7) 도달 시 세션 자동 완료
- [x] [BE][feat] 체크인 완료 API 구현
  - POST /checkin/finish — 최소 5슬롯 검증
  - Rate Limit 적용 (DIARY_GENERATE 3/일)
- [x] [BE][feat] 일기 자동 생성 로직 구현 (체크인 완료 시)
  - AI /diary/generate 호출
  - Diary + DailyInsight 동시 생성
  - tags, highlights, challenges JSONB 저장
- [x] [BE][feat] 웰니스 점수 및 감정 분석 산출 로직 구현
  - ekman 감정 + 6축 웰니스 점수 산출
  - selectedAxis (최저 점수 축) 자동 결정
- [x] [BE][feat] 체크인 완료 시 추천 자동 생성 트리거 구현
  - finish 시 RecommendationService 호출하여 추천 생성
- [x] [BE][feat] 체크인 완료 시 내일 투두 자동 생성 구현
  - tomorrowAction.has_schedule 시 다음 날 TodoItem 자동 생성
- [x] [BE][feat] 비동기 임베딩 호출 구현
  - /ai/embed/entry fire-and-forget 호출

## EP-4. AI 일기 생성 및 편집

- [x] [BE][feat] 오늘 일기 조회 API 구현
  - GET /diary/entry/today — 오늘 일기 조회
- [x] [BE][feat] 일기 상세 조회 API 구현
  - GET /diary/entries/{entryId} — 일기 상세 조회
- [x] [BE][feat] 일기 수정 API 구현
  - PUT /diary/entries/{entryId} — 제목/본문 수정
- [x] [BE][feat] Diary 도메인 모델 JSONB 필드 확장
  - tags, highlights, challenges JSONB 필드 추가
  - DiaryMapper.xml — 월별·세션별 조회 쿼리 작성
- [x] [BE][feat] 일기 사진 업로드 API 구현
  - POST /diary/entries/{entryId}/photos — Multipart 파일 업로드, 파일시스템 저장
  - DiaryPhoto 모델 확장 (width, height, fileSize)
- [x] [BE][feat] 일기 사진 목록 조회 API 구현
  - GET /diary/entries/{entryId}/photos — 사진 목록 조회
- [x] [BE][feat] 일기 사진 삭제 API 구현
  - DELETE /diary/entries/{entryId}/photos/{photoId} — 파일 + DB 레코드 삭제
  - DiaryPhotoMapper.xml 작성
- [x] [BE][feat] 캘린더 월간 요약 조회 API 구현
  - GET /calendar?month=YYYY-MM — 월간 요약 (웰니스 메트릭 + 주요 감정)
- [x] [BE][feat] 캘린더 일간 상세 조회 API 구현
  - GET /calendar/day?date=YYYY-MM-DD — 일별 상세 (일기 + 사진 + 투두)
  - CalendarService — diary + insight + todo JOIN 집계
- [x] [BE][feat] 투두 목록 조회 API 구현
  - GET /calendar/events — 날짜 범위 필터 조회
- [x] [BE][feat] 투두 수동 생성 API 구현
  - POST /calendar/events — 수동 투두 생성
- [x] [BE][feat] 투두 수정 API 구현
  - PUT /calendar/events/{todoId} — 투두 수정 (완료 상태 포함)
- [x] [BE][feat] 투두 삭제 API 구현
  - DELETE /calendar/events/{todoId} — 투두 삭제
  - TodoItem 모델 (dueDate, googleEventId, isCompleted), TodoItemMapper.xml 작성

## EP-5. 개인화 추천 및 할 일

- [x] [BE][feat] Thompson Sampling 기반 활동 추천 API 구현
  - GET /feedback/today — DailyInsight selectedAxis 기반 top 추천
  - Beta 분포 샘플링 (sampleBeta, sampleGamma — Marsaglia + Tsang 방법)
- [x] [BE][feat] 추천 소스 타입 라우팅 로직 구현
  - Personal RAG: 일기 5개 이상 + 평가 3개 이상 시 활성화
  - Cohort-based: 신규 유저 기본값
  - Neutral emotion 감지 (≥0.5) 시 Personal RAG 트리거
- [x] [BE][feat] 추천 후보 리콜 로직 구현
  - Personal RAG: 유저+축 기반 top 5 후보
  - Cohort: 전체 유저 축별 top 5 후보
  - 부족 시 해당 축 전체 활동으로 채움
- [x] [BE][feat] BanditStat 도메인 모델 및 Mapper 구현
  - alpha/beta 파라미터, success/failure 카운트 관리
  - BanditStatMapper.xml 작성
- [x] [BE][feat] ActivityCatalog 도메인 모델 및 Mapper 구현
  - targetAxis 기반 활동 목록 (36개 시드)
  - ActivityCatalogMapper.xml 작성
- [x] [BE][feat] 추천 피드백(평가) API 구현
  - POST /feedback/rate — 1~10점 평가
  - ≥7 success, <7 failure로 밴딧 업데이트
  - 추천 당 1회 피드백 제한
- [x] [BE][feat] 전일 추천 활동 평가 대기 조회 API 구현
  - GET /feedback/pending — 전일 추천 활동(recommendation)이 미평가 상태인지 확인
  - yesterdayRecId 반환하여 클라이언트에서 평가 유도
- [x] [BE][feat] Redis 추천 캐싱 구현
  - 1시간 캐싱으로 중복 추천 방지
- [x] [BE][feat] Recommendation 도메인 모델 및 Mapper 구현
  - selectedAxis, sourceType, candidateIdsJson, reasonText 필드
  - RecommendationMapper.xml, RecommendationFeedbackMapper.xml 작성
- [x] [BE][feat] 웰니스 인사이트 그래프 API 구현
  - GET /insight/graph?range=week|month — 6축 + 파생지표 시계열 데이터
  - DailyInsight 도메인 모델 (ekmanEmotionsJson, wellnessScoresJson, sixStateScoresJson)
  - DailyInsightMapper.xml 작성
- [x] [BE][feat] 비즈니스 데이 경계 로직 구현
  - KST 05:00 기준 날짜 경계 처리

## EP-6. 아카이브 및 관리

- [x] [BE][feat] 벌크 이벤트 수집 API 스텁 구현
  - POST /events/bulk — no-op 스텁 (추후 요구사항 확정 시 구현)
  - 반환: {"inserted": 0, "skipped": events.size()}

---

## 컨벤션

### Prefix

| Prefix   | 설명                                     |
|----------|------------------------------------------|
| feat     | 새로운 기능 추가                         |
| fix      | 버그 수정                                |
| docs     | 문서 수정                                |
| init     | 프로젝트 생성 및 초기 세팅               |
| test     | 테스트 코드 추가                         |
| refact   | 코드 리팩토링                            |
| style    | 코드 의미에 영향을 주지 않는 변경사항    |
| chore    | 빌드 부분 혹은 패키지 매니저 수정사항    |
| design   | 디자인 작업                              |
