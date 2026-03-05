---

## 1. 온디바이스 멀티모달 추론 (On-device Multimodal Inference)

### Gemma 3 1B IT-INT4

* **Native Multimodal:** 기존의 [Audio → STT → Text] 방식이 아닌, 음성 파형(Waveform) 자체를 모델의 입력 토큰으로 직접 처리할 수 있는 구조입니다. 텍스트로 변환 시 유실되는 **운율(Prosody), 한숨, 떨림** 등을 추론 파라미터로 활용합니다.
* **1B (1 Billion Parameters):** 모바일 기기(S23)의 NPU 성능과 RAM(8GB) 제약을 고려한 초경량 모델입니다. 백그라운드 상주 시에도 시스템 부하를 최소화합니다.
* **INT4 Quantization:** 16비트 가중치를 4비트로 압축하여 모델 크기를 약 1/4로 줄이면서도 추론 속도를 극대화하고 배터리 소모를 절감하는 기법입니다.

---

## 2. 하이브리드 AI 아키텍처 (Hybrid AI Architecture)

### 엣지 컴퓨팅 (Edge Computing) vs 클라우드 (Cloud)

* **Edge (On-device):** VAD(Voice Activity Detection)와 실시간 감정 벡터 추출, 민감 정보 마스킹(Privacy Scrubbing)을 수행합니다. 지연 시간(Latency)이 거의 없는 즉각적인 리액션이 가능합니다.
* **Cloud (Server):** 무거운 빅데이터 클러스터링 연산과 RAG(과거 기록 검색), 삼성 캘린더 API 연동을 담당합니다. 온디바이스에서 정제된 '요약 데이터'만 수신하여 연산 효율을 높입니다.

---

## 3. 빅데이터 클러스터링 및 추천 (Big Data & Recommendation)

### 비지도 학습 기반 클러스터링 (Unsupervised Clustering)

* **DBSCAN/K-Means:** 수만 명의 익명화된 일기 데이터를 사건(Event)과 감정(Emotion) 단위로 군집화합니다.
* **Emotion Trajectory (감정 궤적):** 단순한 점수 분석이 아니라, 시간의 흐름에 따른 감정 변화의 패턴을 분석합니다. (예: '시험 낙방' 클러스터의 평균 회복 기간 도출)

### RAG (Retrieval-Augmented Generation)

* **Vector DB (pgvector/Milvus):** 사용자의 과거 일기를 벡터화하여 저장합니다. 현재 입력된 음성의 벡터값과 가장 유사한 과거의 기억을 소환하여 대화의 맥락(Context)을 보강합니다.

---

## 4. 인프라 및 통신 기술 (Infra & Communication)

### 이벤트 기반 아키텍처 (Event-Driven Architecture)

* **Apache Kafka:** 일기가 완성되는 시점에 이벤트를 발행하여 `Analysis Service`(클러스터링), `Calendar Service`(일정 등록), `Notification Service`(알림)가 각자 독립적으로 작동하게 합니다. (MSA 구조의 핵심)

### 삼성 캘린더 API 연동

* **OAuth 2.0:** 안전한 사용자 인증 및 일정 접근 권한 관리.
* **Function Calling:** LLM이 대화 내용 중 날짜, 시간, 장소, 할 일을 스스로 인식하여 구조화된 데이터(JSON)로 변환해 API를 호출하는 기술입니다.

---

## 5. 핵심 정책 파라미터 (Policy Parameters)

* **Intervention Threshold (개입 임계값):** AI가 언제 말을 걸고 언제 침묵할지 결정하는 감정 농도 수치입니다.
* **Persona Anchor:** 대화 도중 AI의 성격(T/F)이 바뀌지 않도록 고정하는 가중치 벡터입니다.
* **Strategic Transparency:** AI임을 명시하되, '나보다 나를 잘 아는 기록 파트너'로서의 신뢰를 구축하는 UX 정책입니다.

---

