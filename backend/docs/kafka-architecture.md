# Kafka 아키텍처 문서

## 1. Kafka란?

Apache Kafka는 **분산 이벤트 스트리밍 플랫폼**이다. 쉽게 말해, 서비스 간에 메시지를 주고받는 **우체국** 같은 역할을 한다. 단, 일반 우체국과 다른 점은 편지를 배달한 뒤에도 **일정 기간 보관**해 둔다는 것이다.

### 핵심 개념

| 개념 | 설명 |
|------|------|
| **토픽 (Topic)** | 메시지가 저장되는 카테고리. 우체국의 "우편함 번호"와 같다 |
| **생산자 (Producer)** | 토픽에 메시지를 보내는 쪽 |
| **소비자 (Consumer)** | 토픽에서 메시지를 읽어 처리하는 쪽 |
| **Consumer Group** | 같은 그룹의 소비자들은 파티션을 나눠 병렬 처리한다 |
| **파티션 (Partition)** | 토픽 내부의 분할 단위. 같은 키를 가진 메시지는 같은 파티션에 들어가 순서가 보장된다 |
| **오프셋 (Offset)** | 소비자가 어디까지 읽었는지 추적하는 위치 값 |
| **브로커 (Broker)** | Kafka 서버 인스턴스. 메시지를 저장하고 전달하는 역할 |

---

## 2. DailyLog 서비스에서의 Kafka 전체 흐름

```
사용자가 일기 작성 완료
        |
        v
┌─────────────────────┐       publish       ┌──────────────────────┐       consume       ┌─────────────────────────────┐
│   CheckinService    │ ──────────────────> │  Kafka 브로커         │ ──────────────────> │  ActivityExpansionConsumer   │
│   (생산자 측)        │                     │  토픽: diary-generated│                     │  (소비자)                    │
└─────────────────────┘                     └──────────────────────┘                     └─────────────────────────────┘
                                                                                                    |
                                                                                                    v
                                                                                          ┌─────────────────────────┐
                                                                                          │ ActivityExpansionCandidate │
                                                                                          │ (후보 등록/업데이트)        │
                                                                                          └─────────────────────────┘
                                                                                                    |
                                                                                          등장 3회+ & 긍정 2회+ 충족 시
                                                                                                    |
                                                                                                    v
                                                                                          ┌─────────────────────────┐
                                                                                          │    ActivityCatalog       │
                                                                                          │  (정식 추천 활동으로 승격)  │
                                                                                          └─────────────────────────┘
```

**한 줄 요약**: 사용자가 일기를 완성하면 이벤트가 Kafka로 발행되고, 소비자가 이를 읽어 활동 카탈로그를 자동으로 확장한다.

---

## 3. 생산자 (Producer) 상세

### 이벤트 클래스 - `DiaryGeneratedEvent`

파일: `infrastructure/kafka/DiaryGeneratedEvent.java`

```java
public class DiaryGeneratedEvent {
    private UUID userId;            // 사용자 ID
    private UUID sessionId;         // 체크인 세션 ID
    private String selectedAxis;    // 선택된 웰니스 축 (AXIS_PHYSICAL, AXIS_SOCIAL 등)
    private List<String> actionTags;       // AI가 추출한 행동 태그들
    private Double happinessScore;         // 행복 감정 점수
    private String dominantEmotion;        // 지배적 감정
    private String tomorrowActionContent;  // 내일 실천할 행동
}
```

### 발행자 - `DiaryGeneratedEventPublisher`

파일: `infrastructure/kafka/DiaryGeneratedEventPublisher.java`

```java
@Component
public class DiaryGeneratedEventPublisher {
    public static final String TOPIC = "diary-generated";

    public void publish(DiaryGeneratedEvent event) {
        // sessionId를 키로 사용 → 같은 세션의 이벤트는 같은 파티션에서 순서 보장
        kafkaTemplate.send(TOPIC, event.getSessionId().toString(),
                           objectMapper.writeValueAsString(event));
    }
}
```

**동작 방식:**
1. `CheckinService`에서 일기 작성이 완료되면 `publish()` 호출
2. 이벤트를 JSON 문자열로 직렬화
3. `diary-generated` 토픽에 `sessionId`를 키로 하여 전송
4. 직렬화 실패 또는 전송 실패 시 경고 로그만 남기고 일기 생성은 정상 진행 (장애 격리)

### 호출 지점 - `CheckinService`

파일: `domains/checkin/application/service/CheckinService.java` (359행)

```java
diaryGeneratedEventPublisher.publish(DiaryGeneratedEvent.builder()
        .userId(userId)
        .sessionId(session.getSessionId())
        .selectedAxis(selectedAxis)
        .actionTags(aiResult.getActionTags())
        .happinessScore(aiResult.getEkmanEmotions() != null
                ? aiResult.getEkmanEmotions().getOrDefault("happiness", 0.0d) : 0.0d)
        .dominantEmotion(aiResult.getDominantEmotion())
        .tomorrowActionContent(aiResult.getTomorrowAction() != null
                ? aiResult.getTomorrowAction().getContent() : null)
        .build());
```

---

## 4. 소비자 (Consumer) 상세

### `ActivityExpansionConsumer`

파일: `infrastructure/kafka/ActivityExpansionConsumer.java`

```java
@KafkaListener(topics = "diary-generated", groupId = "${spring.kafka.consumer.group-id}")
@Transactional
public void consume(String payload) {
    DiaryGeneratedEvent event = objectMapper.readValue(payload, DiaryGeneratedEvent.class);
    process(event);
}
```

**처리 로직 단계별:**

### Step 1: 행동 수집 (`collectSeeds`)
- `actionTags`에서 행동 태그들을 추출
- `tomorrowActionContent`에서 내일 행동을 추출
- 중복 제거 후 `CandidateSeed` 목록 생성

### Step 2: 의미적 정규화 (`normalizeAction`)
같은 의미의 다른 표현을 하나로 통합한다.

```
"산책하기", "walk", "stroll" → "walk"
"운동", "exercise", "workout", "스트레칭" → "exercise"
"일기", "journal", "기록", "쓰기" → "journaling"
"휴식", "rest", "relax", "쉬기" → "restrecovery"
```

### Step 3: 임베딩 유사도 매칭 (`findSimilarCandidateByEmbedding`)
정규화로 잡히지 않는 유사 표현은 AI 서버의 임베딩 벡터를 활용하여 **코사인 유사도 0.85 이상**이면 같은 활동으로 판단한다.

### Step 4: 후보 등록/업데이트 (`upsertCandidate`)
- 기존 후보가 있으면 카운트 증가
- 없으면 새 `ActivityExpansionCandidate` 생성
- 행복 점수 0.3 이상이거나 지배 감정이 happiness이면 `positiveCount` 증가

### Step 5: 자동 승격
```
등장 횟수(seenCount) >= 3  AND  긍정 횟수(positiveCount) >= 2
→ ActivityCatalog에 정식 추천 활동으로 등록
```

승격 시 축별 기본값 적용:

| 축 | 기본 시간 | 사회 유형 | 강도 | 카테고리 |
|----|-----------|-----------|------|----------|
| AXIS_PHYSICAL | 15분 | solo | low | physical |
| AXIS_OCCUPATIONAL | 20분 | solo | medium | work |
| AXIS_INTELLECTUAL | 20분 | solo | medium | growth |
| AXIS_SOCIAL | 10분 | group | low | social |
| AXIS_SPIRITUAL | 10분 | solo | low | mindful |

---

## 5. 설정 (Configuration)

### application.yaml

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:kafka:9092}
    consumer:
      group-id: ${KAFKA_CONSUMER_GROUP:dailylog-backend}
      auto-offset-reset: earliest
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
```

| 설정 | 값 | 의미 |
|------|----|------|
| `bootstrap-servers` | `kafka:9092` | Kafka 브로커 주소 |
| `group-id` | `dailylog-backend` | 소비자 그룹 ID |
| `auto-offset-reset` | `earliest` | 처음 연결 시 가장 오래된 메시지부터 읽기 |

### KafkaConfig.java

`KafkaConfig` 클래스에서 Spring Bean으로 등록:
- **ProducerFactory / KafkaTemplate**: 생산자가 메시지를 보내는 데 사용
- **ConsumerFactory / ConcurrentKafkaListenerContainerFactory**: 소비자가 메시지를 받는 데 사용
- `ConcurrentKafkaListenerContainerFactory` 사용으로 멀티스레드 소비 지원

### Docker Compose

```yaml
kafka:
  image: 'apache/kafka:3.7.0'
  environment:
    - KAFKA_NODE_ID=1
    - KAFKA_PROCESS_ROLES=broker,controller    # KRaft 모드 (Zookeeper 불필요)
    - KAFKA_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093
    - KAFKA_LOG_RETENTION_HOURS=168            # 7일간 메시지 보관
  volumes:
    - kafka_data:/var/lib/kafka/data           # 데이터 영속화
  healthcheck:
    test: ["CMD-SHELL", "kafka-topics.sh --bootstrap-server localhost:9092 --list"]
```

- **KRaft 모드**: Zookeeper 없이 Kafka 자체적으로 메타데이터 관리 (3.7.0부터 안정화)
- **단일 브로커**: 현재 개발/소규모 운영 환경에 적합한 구성

---

## 6. 파일 구조

```
backend/src/main/java/com/dailylog/api/
├── global/config/
│   └── KafkaConfig.java                    # Kafka 설정 (Producer/Consumer Factory)
├── infrastructure/kafka/
│   ├── DiaryGeneratedEvent.java            # 이벤트 DTO
│   ├── DiaryGeneratedEventPublisher.java   # 생산자 (이벤트 발행)
│   └── ActivityExpansionConsumer.java       # 소비자 (활동 확장 처리)
└── domains/checkin/application/service/
    └── CheckinService.java                 # 이벤트 발행 트리거 (359행)
```

---

## 7. RabbitMQ 대비 Kafka 선택 타당성

### 7-1. 아키텍처 차이

```
[ RabbitMQ - 메시지 큐 모델 ]
  Producer → Exchange → Queue → Consumer
  메시지가 소비되면 큐에서 삭제됨 (1회성 배달)

[ Kafka - 이벤트 로그 모델 ]
  Producer → Topic(Partition) → Consumer
  메시지가 소비되어도 보관 기간까지 유지됨 (로그처럼 쌓임)
```

### 7-2. 항목별 비교

| 비교 항목 | Kafka | RabbitMQ | DailyLog에 유리한 쪽 |
|-----------|-------|----------|---------------------|
| **메시지 보관** | 설정 기간 동안 보관 (7일) | 소비 후 삭제 | Kafka - 장애 시 재처리 가능 |
| **소비자 추가** | 새 Consumer Group만 추가 | Exchange + Queue 바인딩 필요 | Kafka - 독립적 확장 용이 |
| **처리량** | 배치 I/O, 대량 처리에 최적화 | 메시지 단위 ACK, 소량에 적합 | Kafka - 저녁 피크 시간 대응 |
| **메시지 패턴** | 단방향 스트림 (fire-and-forget) | 양방향 (request-reply) 강점 | Kafka - 우리는 단방향만 필요 |
| **순서 보장** | 파티션 단위 순서 보장 | 기본적으로 보장하지만 제한적 | Kafka - sessionId 키로 보장 |
| **라우팅 복잡도** | 단순 (토픽 기반) | 복잡한 라우팅 가능 (Exchange 패턴) | 동등 - 복잡한 라우팅 불필요 |
| **운영 오버헤드** | KRaft 모드로 단일 컨테이너 | Erlang VM 기반, 단순 운영 | 동등 |

### 7-3. DailyLog 서비스 특성과의 적합성

**1) 이벤트 재처리 가능성**

활동 자동 확장 로직은 통계 기반(등장 3회+, 긍정 2회+)이다. 소비자에 장애가 발생하면 Kafka는 메시지가 보관되어 있으므로 **오프셋만 되돌리면 재처리**할 수 있다. RabbitMQ는 소비된 메시지가 삭제되므로 이 시나리오에서 데이터 유실 위험이 있다.

**2) 소비자 독립 확장**

현재는 `ActivityExpansionConsumer` 하나뿐이지만, 향후 같은 `diary-generated` 이벤트를 소비하는 새 서비스를 추가할 수 있다:
- 통계/대시보드 서비스
- 알림/리마인더 서비스
- 사용자 행동 분석 서비스

Kafka에서는 **새 Consumer Group만 만들면 기존 코드 변경 없이** 독립적으로 소비 가능하다.

**3) 단방향 이벤트 스트림**

일기 생성 → 활동 확장은 **fire-and-forget** 패턴이다. 생산자(CheckinService)는 이벤트를 던지고 결과를 기다리지 않는다. 이는 Kafka의 로그 기반 모델에 정확히 부합한다. RabbitMQ의 강점인 request-reply 패턴이나 복잡한 Exchange 라우팅은 우리 서비스에 필요하지 않다.

**4) 피크 시간 대응**

일기 작성은 저녁 시간대에 집중된다. Kafka는 배치 기반 I/O로 대량 이벤트를 효율적으로 처리하며, 소비자가 자기 속도로 처리할 수 있어 **백프레셔(backpressure) 관리가 자연스럽다**.

**5) 순서 보장**

`sessionId`를 메시지 키로 사용하여 같은 세션의 이벤트는 같은 파티션에 들어간다. 이를 통해 **세션 단위 순서 보장**이 자연스럽게 이루어진다.

---

## 8. 쉬운 비유로 이해하기

### Kafka vs RabbitMQ를 식당으로 비유하면

**RabbitMQ는 "주문 전달 벨" 시스템이다.**

> 손님(Producer)이 주문서를 작성하면 벨이 울리고, 주방(Consumer)이 주문서를 가져간다.
> 주방이 주문서를 가져가면 **벨 위의 주문서는 사라진다**.
> 만약 주방에서 실수로 주문서를 떨어뜨리면? 다시 확인할 방법이 없다.
> 새로운 바(Bar) 코너를 열어서 같은 주문을 받고 싶다면? 주문서를 **복사해서 두 곳에 따로 전달하는 구조**를 새로 만들어야 한다.

**Kafka는 "주문 노트" 시스템이다.**

> 손님(Producer)이 주문을 하면 공용 노트(Topic)에 순서대로 적힌다.
> 주방(Consumer)은 노트를 읽되, **자기가 어디까지 읽었는지 포스트잇(Offset)으로 표시**만 한다.
> 노트의 내용은 지워지지 않는다 (7일간 보관).
> 주방에서 실수했으면? **포스트잇을 앞으로 되돌려서 다시 읽으면 된다** (재처리).
> 새로운 바 코너를 열고 싶다면? **자기만의 포스트잇(Consumer Group)을 하나 붙이면 끝.** 기존 주방과 독립적으로 같은 노트를 읽는다.

### DailyLog에 적용하면

```
[손님 = 사용자의 일기 완성]
        |
        v
[공용 노트 = diary-generated 토픽]
   "오늘 산책했더니 기분이 좋았어요" ← 여기에 기록됨
        |
        v
[주방 = ActivityExpansionConsumer]
   포스트잇으로 "여기까지 읽음" 표시
   "산책" 행동을 발견 → 후보 등록
   3번 이상 등장 + 2번 이상 긍정적 → "산책"을 정식 추천 활동으로 승격!
```

이 구조 덕분에:
- 주방(소비자)이 잠시 멈춰도 노트(토픽)에는 주문이 계속 쌓이고, 다시 켜지면 밀린 것부터 처리한다
- 나중에 "디저트 코너(알림 서비스)"를 추가해도 같은 노트를 독립적으로 읽을 수 있다
- 손님(CheckinService)은 노트에 적기만 하고 주방 상황을 신경 쓰지 않는다 (디커플링)

이것이 우리 서비스에서 RabbitMQ의 "벨 시스템" 대신 Kafka의 "노트 시스템"을 선택한 이유다.
