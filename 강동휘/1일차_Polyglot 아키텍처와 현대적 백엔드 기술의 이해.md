## 1. Polyglot (폴리글랏) 아키텍처

### 개념

* **정의**: "다양한 언어(Language)"를 의미하며, 소프트웨어 아키텍처에서는 특정 언어나 기술에 얽매이지 않고 서비스의 목적과 특성에 맞게 **여러 가지 프로그래밍 언어, 프레임워크, 데이터베이스를 혼합하여 사용하는 방식**을 말한다.
* **핵심 가치**: "The Right Tool for the Right Job" (적재적소에 맞는 도구 활용). 모든 문제를 망치(하나의 언어)로 해결하려 하지 않고, 못은 망치로, 나사는 드라이버로 해결하는 효율성을 추구한다.

### 우리 프로젝트의 적용

* **Kotlin (Spring Boot)**: 비즈니스 로직의 안정성, 트랜잭션 관리, 대규모 데이터 처리.
* **Python (FastAPI)**: AI 모델(Whisper, LLM) 서빙, 빠른 프로토타이핑, 비정형 데이터 처리.

---

## 2. Trade-off (트레이드 오프)

### 개념

* **정의**: 두 개의 목표 중 하나를 달성하려면 다른 하나는 희생해야 하는 **상충 관계**. 엔지니어링 설계의 모든 단계는 최선의 선택이 아닌, 최적의 트레이드 오프를 결정하는 과정이다.
* **중요성**: "왜 이 기술을 썼나요?"라는 질문에 "장점만 있어서요"라고 답하는 것이 아니라, **"이러한 단점이 있음에도 불구하고, 우리 상황에서는 이 이점이 더 컸기 때문입니다"**라고 답변할 수 있어야 한다.

---

## 3. Kotlin vs Java: 깊이 있는 비교

### 왜 Kotlin이 현대적인가?

1. **Null Safety (NPE 방지)**: 컴파일 시점에 `null` 가능성을 체크하여 런타임 에러(`NullPointerException`)를 획기적으로 줄인다.
2. **Boilerplate 제거**: Java에서 수동으로 작성하던 Getter/Setter, Equals, HashCode 등을 `data class` 한 줄로 해결한다.
3. **TypeScript와의 친화성**: 변수 선언 방식(val/var)과 함수형 프로그래밍 지원 방식이 모던 JS/TS와 유사하여 프론트엔드 개발자의 백엔드 전환 시 학습 곡선이 낮다.

### Kotlin의 단점 (Trade-off)

* **빌드 속도 (Compile Time)**: Kotlin 컴파일러는 Java보다 훨씬 복잡한 정적 분석(Null 체크, 타입 추론 등)을 수행한다. 또한 코틀린의 마법 같은 문법들을 자바 바이트코드로 변환하는 과정에서 오버헤드가 발생하여 Java보다 빌드 시간이 길다.
* **학습 난이도**: 기초는 쉬우나 **코루틴(Coroutines)**, **Scope Functions(let, run 등)**, **DSL 설계** 등 고급 기능을 'Kotlin스럽게' 사용하려면 상당한 학습 비용이 발생한다.

---

## 4. 인프라 설계: Traefik의 기술적 적합도

* **개념**: Cloud Native 환경에 최적화된 모던 리버스 프록시(Reverse Proxy) 및 로드 밸런서.
* **왜 Nginx가 아닌 Traefik인가?**:
* **동적 구성 (Dynamic Configuration)**: Nginx는 서비스 추가 시 설정 파일(`nginx.conf`)을 수동 수정하고 재시작해야 하지만, Traefik은 Docker 레이블을 실시간 감지하여 자동 라우팅한다.
* **인프라 자동화**: 인프라 담당자가 환경을 한 번 구축해두면, 백엔드 개발자들은 인프라 설정에 신경 쓰지 않고 비즈니스 로직 개발에만 전념할 수 있다.



---

## 5. MSA(Microservices) vs Hybrid 구조

### MSA의 함정

* 서비스별 DB 분리, 네트워크 통신 비용, 분산 트랜잭션 처리 등 인프라 공수가 기하급수적으로 증가한다. 3주 MVP 단계에서는 배보다 배꼽이 더 클 수 있다.

### 우리의 선택: Hybrid Polyglot

* **구조**: 서버 레이어는 Java/Python으로 분리하여 언어적 이점을 취하되, 데이터베이스는 하나로 운영하여 정합성 관리 난이도를 낮춘 형태.
* **선택 이유**: 기술적 도전(Polyglot)과 개발 속도(Shared DB) 사이의 합리적인 트레이드 오프.

---

## 6. 오늘의 결론

> "완벽한 언어나 아키텍처는 없다. 단지 **우리 팀의 숙련도, 주어진 시간에 가장 적합한 조합**을 찾아냈을 뿐이다."

---

### 🚀 다음 학습 목표

* [ ] PostgreSQL `pgvector`를 이용한 벡터 데이터 저장 방식 공부
* [ ] Spring Boot에서 외부 Python 서버(FastAPI)와 통신하는 비동기 클라이언트(WebClient) 학습

```
[ Mobile: React Native (Expo) ]
      |  - Voice (WAV) / Sensors (GPS)
      |  - Standard REST API (JSON)
      V
+------------------------------------------+
|       Infrastructure Layer (Docker)      |
|   [ Traefik / Nginx: Reverse Proxy ]     | 
+----------+-------------------------------+
           |
           | (HTTP/JSON)
           V
+--------------------------+          +--------------------------+
|   Spring Boot (Java)     |  (REST)  |   FastAPI (Python)       |
|  - "The Core Engine"     | <------> |   - "The AI Agent"       |
+--------------------------+          +--------------------------+
| - Java 17+ & Spring Data |          | - STT & LLM Pipeline     |
| - Transaction / Security |          | - Logic for Task Rec     |
+------------+-------------+          +------------+-------------+
             |                                     |
             +---------> [ PostgreSQL ] <----------+
                         (Unified DB)
```

