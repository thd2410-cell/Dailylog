# 0) MSA를 도입하는 ‘정답’ 기준
MSA는 다음 중 **2개 이상**이 확실할 때 가치가 커진다.

- **워크로드 성격이 다름**: CRUD(정합성) vs AI/추천(지연/실패/비용)
- **독립 확장이 필요**: 추천 트래픽만 급증, AI 호출만 급증
- **장애 전파를 막아야 함**: AI가 죽어도 일기 CRUD는 살아야 함
- **배포/릴리즈 주기가 다름**: AI 프롬프트/모델은 자주 바뀜, Core는 안정적

👉 그 전에는 “모듈러 모놀리스”로 시작하는 게 일반적으로 더 빠르고 안전하다.

---

# 1) Bounded Context 상세 설계 (경계 정의)
경계는 “기능 목록”이 아니라 **데이터의 주인(SoT: Source of Truth)** 을 정하는 일이다.

## 1.1 Core Diary Service (SoT: User/Diary/Conversation)
### 책임
- User, ConversationSession, Message, DiaryEntry CRUD
- 세션 종료/일기 생성 요청 이벤트 발행
- 권한/소유권(Owner) 검증의 최종 책임
- 데이터 정합성(트랜잭션) 유지

### 주요 데이터
- users, sessions, messages, diary_entries, emotions(또는 emotion_tags)
- (선택) ai_job_requests 테이블(요청 추적을 Core가 할지 Orchestrator가 할지 결정)

### 대표 API 예시
- POST /sessions (대화 시작)
- POST /sessions/{id}/messages (메시지 저장)
- POST /sessions/{id}/finalize (세션 종료 + 일기 생성 요청 이벤트 발행)
- GET /diaries?cursor=... (커서 기반 조회)

### 분리 포인트
- Core는 “AI 결과”를 **필수로 의존하지 않게** 설계
  - 예: 일기 생성이 늦으면 “생성 중” 상태만 반환

---

## 1.2 AI Orchestrator (SoT: AI Job State / Quota / Retry Policy)
### 책임
- LLM 호출 조율(요약/감정/질문 생성)
- timeout/retry/circuit breaker 정책의 단일화
- 공급자(OpenAI 등)별 쿼터/레이트리밋 관리
- 장시간 작업 비동기 처리(큐 워커)

### 주요 데이터
- ai_jobs (jobId, userId, type, status, attempt, error, createdAt, updatedAt)
- provider_usage (일/분 단위 사용량)
- prompt_templates (버전 관리)

### 대표 처리 흐름
1) Core에서 `DiaryGenerationRequested` 이벤트 발생  
2) Orchestrator가 이벤트 구독 → ai_job 생성(PENDING)  
3) 워커가 실행(RUNNING) → LLM 호출 → 결과 저장  
4) 결과 이벤트 발행(예: `DiaryGenerated`) 또는 Core API 호출로 결과 반영

### 실패/재시도 규칙(샘플)
- 네트워크/timeout: 지수 백오프 재시도(최대 N회)
- 4xx(잘못된 요청): 재시도 금지(즉시 FAILED)
- 429(레이트리밋): 헤더 기반 대기 + 재시도
- Circuit Breaker 열림: 큐에 되돌리거나 DLQ로 이동

---

## 1.3 Personalization / Recommender (SoT: Embedding + Vector Index + Ranking Signals)
### 책임
- 임베딩 생성/업데이트(메시지/요약/일기 기준)
- 벡터DB upsert 및 유사도 검색
- 리랭킹(Recency, 감정 일치도, 목표 정합성)
- 추천 실험(A/B), 탐험-활용(MAB) 로직(선택)

### 주요 데이터
- embeddings_metadata (vectorId, userId, sourceType, sourceId, timestamp, tags, modelVersion)
- features (감정 분포, 토픽 빈도, 루틴 패턴 등)
- (선택) recommendation_logs (노출/클릭/응답)

### 대표 API 예시
- POST /embeddings/upsert (비동기 트리거용)
- GET /recommendations/questions?userId=... (오늘 질문 추천)
- POST /retrieve (RAG 후보 컨텍스트 검색)

### 분리 포인트
- Recommender는 Core DB를 직접 JOIN하지 말고
  - 이벤트 기반으로 필요한 데이터만 복제/축약(denormalize)하는 방향 권장

---

## 1.4 Notification / Scheduler (SoT: Trigger Rules + Delivery State)
### 책임
- 프로액티브 질문/리마인더 트리거 결정(시간/패턴 기반)
- 푸시 발송, 실패 재시도, 빈도 제한
- 사용자 설정(알림 on/off, quiet hours) 반영

### 주요 데이터
- notification_rules, delivery_logs, user_preferences
- schedule_triggers (예: 금요일 21시)

---

# 2) 서비스 간 통신 전략 (Sync vs Async 디테일)

## 2.1 언제 Sync(HTTP/gRPC)인가?
- 사용자 화면에 즉시 필요하고, **실패 시 사용자에게 바로 알릴 수 있는 경우**
- 예: 대화 메시지 저장, 일기 조회, 추천 결과 조회(캐시 가능)

✅ 패턴: “읽기(Read) API는 Sync가 많다”

## 2.2 언제 Async(메시지 큐)인가?
- 시간이 오래 걸리거나(>1~2초), 실패/재시도가 자연스러운 작업
- 예: 일기 생성, 임베딩 생성, 리랭킹 업데이트, 로그 집계

✅ 패턴: “쓰기/처리(Write/Process) 워크플로우는 Async가 많다”

## 2.3 이벤트 vs 커맨드(메시지 설계)
- **Event**: “이미 일어난 사실” (DiaryCreated, SessionFinalized)
- **Command**: “해줘” (GenerateDiary, UpsertEmbedding)

권장:
- Core → Orchestrator/Reco는 Event 중심
- Orchestrator 내부는 Command(잡 실행) 중심

---

# 3) 데이터 전략 (가장 중요하고 가장 어려운 파트)

## 3.1 DB 분리 원칙
- 서비스마다 DB를 분리하면 장애/배포 독립성이 커짐
- 대신 **조인 불가** → 데이터는 이벤트로 전달해야 함

## 3.2 초기 현실적인 접근(추천)
### 단계 1: 모놀리스 + 단일 DB
- 스키마를 컨텍스트별로 분리(논리적 분리)
- 접근 레이어를 모듈로 나누어 “사실상 분리”

### 단계 2: 모듈러 모놀리스 + Outbox
- Core에서 이벤트를 Outbox 테이블에 기록
- 퍼블리셔가 큐로 전달(정합성 보장)

### 단계 3: 서비스 분리 + DB 분리
- Orchestrator/Reco부터 먼저 분리(장시간/실험성/비용)

---

## 3.3 Outbox 패턴(정합성 핵심)
문제: “DB 저장은 성공했는데, 이벤트 발행은 실패” 같은 불일치가 생김  
해결: 같은 트랜잭션 안에서
1) 도메인 데이터 저장
2) outbox_events에 이벤트 레코드 저장
→ 이후 별도 퍼블리셔가 큐로 전송

---

# 4) 장애 격리(Resilience) — 실서비스 체크리스트

## 4.1 Timeout (기본 중 기본)
- 외부 호출/내부 서비스 호출 모두 timeout을 명시
- “무한 대기”는 큐 적체/스레드 고갈로 이어짐

## 4.2 Retry (조건부)
- 네트워크/timeout만 재시도
- 4xx는 재시도 금지
- 지수 백오프 + jitter

## 4.3 Circuit Breaker
- 외부 AI가 불안정할 때 Core까지 영향 전파 차단
- “열림(open)” 상태에서는 빠르게 실패/대체 경로로 전환

## 4.4 Bulkhead
- AI 호출 스레드/커넥션 풀을 Core와 분리
- 한쪽 고갈이 다른 쪽을 죽이지 않게

## 4.5 DLQ(Dead Letter Queue)
- 계속 실패하는 메시지는 DLQ로 보내고
- 운영자가 원인 분석 후 재처리

---

# 5) 운영(Observability) 관점에서 MSA 필수

## 5.1 Trace ID 전파
- API Gateway → Core → Orchestrator → AI provider까지 traceId 유지
- 장애 시 “어디서 느려졌는지” 즉시 파악

## 5.2 최소 대시보드(추천)
- Core: p95 latency, 5xx rate, DB 연결 수
- Orchestrator: job success rate, timeout rate, queue lag, provider 429 비율
- Reco: vector search p95, recall@K(offline), 추천 응답률(online)
- Notification: send success rate, opt-out rate

---

# 6) 실습 로드맵 (주차별로 쪼개서)

## Step 1 — 모놀리스 내 컨텍스트 분리(필수)
- 패키지/모듈을 Core/AI/Reco/Notify로 분리
- 모듈 간 호출은 인터페이스로 제한

## Step 2 — 이벤트 발행(로컬 이벤트 버스)
- SessionFinalized 시 DiaryGenerationRequested 발행
- Orchestrator가 “구독자”로 동작(아직은 같은 프로세스)

## Step 3 — RabbitMQ(또는 Kafka) 도입
- 이벤트를 큐로 전환
- 워커 프로세스로 분리(실제 비동기)

## Step 4 — Orchestrator 분리(1순위)
- LLM 호출/재시도/쿼터 관리를 분리
- Core는 결과만 수신하여 상태 업데이트

## Step 5 — Recommender 분리(2순위)
- 벡터DB/피처 스토어 붙이기
- 추천 실험/리랭킹 독립 배포

---

# 7) 추천 “최소 MSA 청사진”
처음부터 다 나누지 말고, 운영 리스크가 큰 것부터 분리한다.

1) Core Diary (모놀리스/가장 안정적)  
2) AI Orchestrator (가장 먼저 분리)  
3) Recommender (그 다음)  
4) Notification (마지막)

---

## 핵심 인사이트 (한 줄)
**MSA는 구조가 아니라 운영 전략이다.**  
특히 이 서비스에서는 “AI 장애가 Core를 죽이지 않게” 만드는 것이 MSA 설계의 1번 목표다.
