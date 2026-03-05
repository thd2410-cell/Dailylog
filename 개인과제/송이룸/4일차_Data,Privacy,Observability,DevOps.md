# Day 4 — Data, Privacy, Observability, DevOps (실서비스 필수)
Date: 2026-02-26

---

# 0) 기초 개념 정리

### 🔹 Data Risk
- 일기/감정 데이터는 단순 텍스트가 아니라 **민감한 행동/심리 데이터**
- 유출 시 법적 리스크 + 신뢰 붕괴

### 🔹 운영 리스크
- AI 호출 실패
- 큐 적체
- 트래픽 급증
- 외부 API 장애

→ 따라서 “기능 구현”보다 **안정성/보안 설계가 선행되어야 함**

---

# 1) 개인정보/보안 기초 개념

## 1-1. 보안의 3요소 (CIA Triad)
- **Confidentiality**: 인가된 사용자만 접근
- **Integrity**: 데이터가 위변조되지 않음
- **Availability**: 장애 없이 서비스 가능

이 세 가지를 항상 기준으로 설계한다.

---

## 1-2. 최소 수집 원칙 (Data Minimization)
- 이메일은 정말 필요한가?
- 생년월일 대신 연령대는 가능한가?
- 원문 대신 요약 저장은 가능한가?

→ 데이터는 “자산”이 아니라 “부채”라는 관점으로 접근

---

## 1-3. 데이터 분류
- PII: 이메일, 전화번호
- 민감정보: 감정 상태, 건강 추정, 위치 패턴
- 로그 데이터: IP, 디바이스 정보

각 등급에 따라 접근권한/암호화 수준 분리

---

## 1-4. 암호화 기초

### 전송 구간
- HTTPS(TLS) 강제
- HSTS 적용 고려

### 저장 구간
- DB 암호화 (at rest)
- 민감 컬럼 암호화
- 키 관리 시스템(KMS) 사용

---

## 1-5. 접근 제어
- RBAC(Role-Based Access Control)
- 관리자 조회 시 감사 로그 필수
- 사용자 소유권 검증(Owner check)

---

## 1-6. 로깅 주의
- 일기 원문 로그 금지
- 토큰/비밀번호 절대 로그 금지
- 마스킹 전략 적용

---

# 2) AI 연동 시 프라이버시 설계

## 2-1. Prompt 설계 원칙
- 원문 그대로 외부 API에 전달하지 않기
- 요약 후 전달
- 개인정보 제거 필터 적용

## 2-2. 데이터 보관 정책
- 보존 기간 명시 (예: 1년 후 자동 삭제)
- Forget-me API 구현
- 삭제 시:
  - 원문 삭제
  - 임베딩 삭제
  - 캐시 삭제
  - 로그 비식별화

---

# 3) Observability 기초 개념

## 3-1. Observability vs Monitoring
- Monitoring: 미리 정의된 지표 감시
- Observability: 문제 발생 시 원인을 추적 가능

---

## 3-2. 3 Pillars

### Logs
- 구조화 로그(JSON)
- traceId 포함
- log level 전략(INFO/WARN/ERROR)

### Metrics
- QPS
- p95 latency
- error rate
- queue lag

### Traces
- 요청 → 내부 서비스 → AI 호출까지 흐름 추적
- OpenTelemetry 활용

---

## 3-3. SLO / SLA / SLI
- SLI: 측정 지표 (예: 성공률)
- SLO: 목표 (99.5% 성공)
- SLA: 계약 기준

---

## 3-4. 대시보드 구성 예시
- 일기 생성 성공률
- AI 타임아웃률
- 벡터 검색 p95
- 큐 적체 수치

---

# 4) DevOps 기초 개념

## 4-1. CI/CD 기본 흐름
1. 코드 푸시
2. 테스트 자동 실행
3. 빌드
4. Docker 이미지 생성
5. 레지스트리 업로드
6. 배포

---

## 4-2. 환경 분리 전략
- dev
- stage
- prod

환경 변수/비밀 키 분리 필수

---

## 4-3. 컨테이너 기본
- Dockerfile 최적화
- 멀티스테이지 빌드
- health check 설정

---

## 4-4. 배포 전략
- Rolling Update
- Blue/Green
- Canary

---

## 4-5. 마이그레이션 관리
- Flyway/Liquibase
- 스키마 버전 관리
- 롤백 전략 준비

---

# 5) 안정성 패턴

- Rate limiting (특히 AI 호출)
- Timeout 설정 (기본값 금지)
- Retry는 조건부
- Circuit breaker
- Dead-letter queue(DLQ)
- Bulkhead 패턴


---

## 핵심 인사이트

> 개인화 서비스에서 가장 큰 경쟁력은 기능이 아니라 **신뢰**다.  
> 신뢰는 보안, 안정성, 관측 가능성 위에서만 성립한다.
