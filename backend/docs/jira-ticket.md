# Jira 티켓 목록

## EP-1. 기반 인프라 및 공통 모듈

- [BE][init] 프로젝트 스캐폴딩 및 기초 의존성 설정
  - Spring Boot 프로젝트 생성, 헥사고날 아키텍처 패키지 구조 구성
  - MyBatis, Redis, Swagger, JWT 등 공통 의존성 추가
- [BE][feat] 로그인/회원가입 인증 기능 구현
  - JWT 기반 토큰 발급 및 검증, Security 필터 적용
  - 회원가입·로그인 API, UserMapper 연동
- [BE][fix] 인증 기능 빌드 에러 수정 및 DB 초기화 설정
  - 빌드 에러 해결, 팀원 인증 코드 통합
  - DB 스키마 초기화 스크립트 적용
- [BE][chore] Flyway 마이그레이션 도입 및 DB 스키마 통일
  - Flyway 의존성 추가, 수동 schema.sql → 버전 관리 마이그레이션 전환
  - V1 초기 스키마 (users, common_codes, conversation, diary, recommendation 전 테이블)
  - V2 시드 데이터 (common_codes 그룹, activity_catalog 36개, bandit_stats 초기화)
- [BE][feat] 공통 모듈 보강 (ErrorCode, CommonCode, ApiResponse)
  - CommonCode 그룹별 조회 쿼리, ErrorCode 확장 (RATE_LIMIT, SESSION_NOT_FOUND 등)
  - ApiResponse 형식 통일
- [BE][feat] AI 서버 클라이언트 WebClient 기반 구현
  - checkinNext, diaryGenerate, getInsight, embedEntry 4개 엔드포인트
  - 타임아웃·재시도·메트릭 기록, 엔드포인트별 Request/Response DTO 분리
- [BE][feat] Redis Rate Limit 및 Observability 구현
  - Redis 일일 카운터 Rate Limit (CHECKIN_QUESTION 20/일, DIARY_GENERATE 3/일, FEEDBACK 10/일)
  - Micrometer 메트릭 (ai_call_total, ai_call_latency_ms, recommendation_served_total)
  - RequestIdFilter MDC 기반 X-Request-ID 전파
- [BE][chore] build.gradle WebFlux, Flyway, Micrometer Prometheus 의존성 추가

## EP-2. 온보딩 및 회원 관리

- [BE][feat] 온보딩 목적·관심사 저장 API 구현
  - POST /auth/onboarding — common_codes 참조하여 purposes/interests 저장
  - UserInterestMapper, UserPurposeMapper 신규 생성
- [BE][feat] 프로필 조회·수정 API 구현
  - GET /auth/profile — purposes/interests JOIN 포함 프로필 조회
  - PUT /auth/profile — nickname, gender, name, job, region 수정
- [BE][feat] 비밀번호 변경 및 계정 관리 API 구현
  - PUT /auth/change-password — 현재 비밀번호 검증 후 변경
  - DELETE /auth/account — 소프트 딜리트 (isActive = false)
  - POST /auth/logout
- [BE][feat] User 도메인 모델 확장
  - User 필드 추가: name, birthDate, gender, job, region, isActive
  - 로그인 시 onboardingDone 판단 로직 (purposes + interests 존재 여부)

## EP-3. 대화형 체크인 엔진

- [BE][feat] 체크인 세션 시작·재개 API 구현
  - POST /checkin/start — 날짜별 1세션, 존재 시 재개
  - ConversationSession 도메인 모델 (slotStatusJson JSONB, 7슬롯 상태 관리)
  - ConversationSessionMapper.xml 작성
- [BE][feat] 체크인 AI 질문·답변 API 구현
  - GET /checkin/next — AI 서버 호출, Rate Limit 적용, 실패 시 폴백 질문
  - POST /checkin/answer — 슬롯별 assistant+user 메시지 저장, 턴 제한(7) 자동 완료
  - ConversationMessage 도메인 모델 및 Mapper 작성
- [BE][feat] 체크인 완료 및 일기 자동 생성 구현
  - POST /checkin/finish — 최소 5슬롯 검증, AI /diary/generate 호출
  - Diary + DailyInsight + TodoItem 동시 생성
  - ekman 감정 + 6축 웰니스 점수, selectedAxis(최저 점수 축) 산출
  - tomorrowAction.has_schedule 시 다음 날 TodoItem 자동 생성
  - 비동기 임베딩 (/ai/embed/entry) fire-and-forget 호출
- [BE][feat] 어제 투두 조회 API 구현
  - GET /checkin/yesterday-todos — 전일 세션 기반 투두 목록 반환

## EP-4. AI 일기 생성 및 편집

- [BE][feat] 일기 CRUD API 구현
  - GET /diary/entry/today — 오늘 일기 조회
  - GET /diary/entries/{entryId} — 일기 상세 조회
  - PUT /diary/entries/{entryId} — 제목/본문 수정
  - Diary 도메인 모델에 tags, highlights, challenges JSONB 필드 추가
  - DiaryMapper.xml — 월별·세션별 조회 쿼리 작성
- [BE][feat] 일기 사진 업로드·삭제 API 구현
  - POST /diary/entries/{entryId}/photos — Multipart 파일 업로드, 파일시스템 저장
  - GET /diary/entries/{entryId}/photos — 사진 목록 조회
  - DELETE /diary/entries/{entryId}/photos/{photoId} — 파일 + DB 레코드 삭제
  - DiaryPhoto 모델 확장 (width, height, fileSize), DiaryPhotoMapper.xml 작성
- [BE][feat] 캘린더 월간·일간 조회 API 구현
  - GET /calendar?month=YYYY-MM — 월간 요약 (웰니스 메트릭 + 주요 감정)
  - GET /calendar/day?date=YYYY-MM-DD — 일별 상세 (일기 + 사진 + 투두)
  - CalendarService — diary + insight + todo JOIN 집계
- [BE][feat] 투두(이벤트) CRUD API 구현
  - GET /calendar/events — 날짜 범위 필터 조회
  - POST /calendar/events — 수동 투두 생성
  - PUT /calendar/events/{todoId} — 투두 수정
  - DELETE /calendar/events/{todoId} — 투두 삭제
  - TodoItem 모델 (dueDate, googleEventId), TodoItemMapper.xml 작성

## EP-5. 개인화 추천 및 할 일

- [BE][feat] Thompson Sampling 기반 활동 추천 API 구현
  - GET /feedback/today — DailyInsight selectedAxis 기반 top 3 추천
  - BanditStat success/failure로 Beta 분포 샘플링, Redis 1시간 캐싱
  - ActivityCatalog, BanditStat 도메인 모델 및 Mapper 작성
- [BE][feat] 추천 피드백(평가·완료) API 구현
  - POST /feedback/rate — 1~5점 평가 (≥4 success, ≤2 failure로 밴딧 업데이트)
  - POST /feedback/complete — 활동 완료 시 success 카운트 증가
  - Recommendation 도메인 모델 및 Mapper 작성
- [BE][feat] 웰니스 인사이트 그래프 API 구현
  - GET /insight/graph?range=week|month — 6축 + 파생지표 시계열 데이터
  - DailyInsight 도메인 모델 (ekmanEmotions, wellnessScores JSONB), Mapper 작성

## EP-6. 아카이브 및 관리

- [BE][feat] 벌크 이벤트 수집 API 스텁 구현
  - POST /events/bulk — no-op 스텁 (추후 요구사항 확정 시 구현)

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