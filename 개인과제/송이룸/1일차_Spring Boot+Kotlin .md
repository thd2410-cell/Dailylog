# Day 2 --- MSA Architecture Design

Date: 2026-02-24


------------------------------------------------------------------------

# Day 1 — Spring Boot + Kotlin
Date: 2026-02-23


---
# 0) 전체 아키텍처 그림 (MVP 기준)

Client(App)
   ↓
Controller
   ↓
Service (Business Logic)
   ↓
Repository (DB)
   ↓
Domain(Entity)

+ AI 호출은 별도 Service 계층에서 Orchestration

---

# 1) Kotlin 서버 개발 필수 문법/패턴 (실전 중심)

## 1-1. Kotlin OOP 설계 감각

### data class
- DTO / 응답 객체에 사용
- equals/hashCode 자동 생성
- 불변성 유지 권장 (val 중심)

### sealed class
- 상태 모델링에 매우 중요
예:
- DiaryStatus: PENDING, RUNNING, DONE, FAILED
- AIJobResult: Success / RetryableFailure / PermanentFailure

→ 상태 기반 설계를 자연스럽게 만듦

### object
- Singleton
- ErrorCode 정의, 유틸 클래스

---

## 1-2. Null-Safety 전략

- DB nullable 컬럼과 Kotlin 타입 매핑 전략 명확히
- Entity는 nullable 허용 가능
- Service/DTO에서는 최대한 non-null 유지

실수 포인트:
- `!!` 사용 금지
- Optional 남용 금지

---

## 1-3. Coroutine (필수)

AI 호출은 I/O bound 작업이다.

학습 포인트:
- suspend 함수
- structured concurrency
- withContext(Dispatchers.IO)
- timeout 처리 (withTimeout)

중요:
Spring MVC vs Spring WebFlux 차이 이해

---

## 1-4. 직렬화 차이점

Jackson vs Kotlin serialization

주의:
- default value 처리
- null 포함 여부
- LocalDateTime 직렬화 포맷

---

# 2) Spring Boot 기본 뼈대 (실서비스 기준)

## 2-1. 패키지 구조 권장

com.yourapp
 ├─ user
 ├─ diary
 ├─ conversation
 ├─ recommendation
 ├─ global (exception, config, security)

→ 기능 단위 패키징 (feature-based)

---

## 2-2. 표준 API 응답 구조

```json
{
  "success": true,
  "data": {},
  "error": null,
  "traceId": "abc-123"
}
```

→ 프론트/모바일 협업 시 매우 중요

---

## 2-3. Exception Handling

- BusinessException
- ErrorCode enum 정의
- @ControllerAdvice 전역 처리
- traceId 포함

---

## 2-4. Validation 전략

- Controller에서 @Valid
- Service에서는 비즈니스 검증
- 커스텀 validator 작성 연습

---

# 3) API 설계 체크리스트 (앱 특화 설계)

## 3-1. 핵심 리소스 설계

User
ConversationSession
Message
DiaryEntry
Emotion
Recommendation

관계:
User 1:N ConversationSession
Session 1:N Message
Session 1:1 DiaryEntry

---

## 3-2. 상태 모델링 (매우 중요)

AI 작업은 반드시 상태를 가진다:

- PENDING
- RUNNING
- DONE
- FAILED

왜 필요한가?
- 재시도 처리
- 클라이언트 폴링
- 장애 복구

---

## 3-3. Idempotency 설계

모바일 환경은 네트워크 재시도가 많다.

방법:
- Idempotency-Key 헤더 저장
- 요청 해시 기반 중복 방지

---

## 3-4. Pagination

Offset 기반 X
Cursor 기반 O

이유:
- 대화/로그는 시간 순 정렬
- 성능 개선

---

# 4) Persistence & Transaction (실전 포인트)

## 4-1. Entity 설계 원칙

- Entity는 도메인 로직 포함 가능
- Setter 최소화
- 생성자 중심 생성

---

## 4-2. N+1 문제 이해

- fetch join 사용법
- batch size 설정
- 지연로딩 전략 이해

---

## 4-3. 트랜잭션 설계

- 읽기 전용 트랜잭션 분리
- AI 호출은 트랜잭션 외부에서 수행

주의:
DB 트랜잭션 안에서 외부 API 호출 금지

---

## 4-4. Outbox Pattern (MSA 대비)

- 도메인 이벤트 테이블
- 이벤트 발행 후 큐 전송
- 데이터 정합성 확보

---

# 5) Auth & Security (MVP라도 반드시)

## 5-1. JWT 설계

- Access Token (짧게)
- Refresh Token (길게)
- Rotation 전략

---

## 5-2. Owner Check

모든 일기 조회/수정 시:

WHERE diary.user_id = currentUserId

절대 ID만으로 조회 금지

---

## 5-3. 감사 로그

- 관리자 조회 기록
- 데이터 수정 기록
- IP/traceId 저장


---

# 6) 테스트 전략

## 단위 테스트
- Service 로직 검증

## 통합 테스트
- Testcontainers + DB
- 실제 트랜잭션 흐름 테스트

## Mock 전략
- AI 호출은 Mock 처리

---

# 7) 운영 준비 체크리스트

- OpenAPI 자동 문서화
- traceId 로깅
- 글로벌 에러 포맷 통일
- Health Check endpoint
- DB 마이그레이션 도구 적용

---

## 핵심 인사이트

> 좋은 백엔드는 “기능이 많은 서버”가 아니라  
> “상태를 명확히 모델링하고, 실패를 안전하게 다루는 서버”다.

대화형 + AI 서비스에서는  
특히 **상태 모델링 + 비동기 설계 + 트랜잭션 경계 설정**이 핵심이다.
