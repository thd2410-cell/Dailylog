# Kafka 기동 실패 트러블슈팅

## 현재 상태
- Spring Boot 4.0.3 + spring-kafka (버전 미명시, BOM 관리)
- `DiaryGeneratedEventPublisher` — `KafkaTemplate<String, String>` 필요 (Producer)
- `ActivityExpansionConsumer` — `@KafkaListener` 사용 → `kafkaListenerContainerFactory` 필요 (Consumer)
- Spring Boot Kafka **auto-configuration이 동작하지 않음** (Producer/Consumer 빈 모두 미생성)

## 가능성 높은 원인 3가지

### 1순위: `@EnableKafka`만 있고 Consumer 인프라 빈이 없음
- `@EnableKafka`는 `@KafkaListener`를 활성화하지만, 실제 `ConsumerFactory`와 `ConcurrentKafkaListenerContainerFactory` 빈이 필요
- 현재 `KafkaConfig`에 Producer 빈만 수동 등록 → Consumer 빈 누락
- **해결:** `ConsumerFactory` + `ConcurrentKafkaListenerContainerFactory` 빈을 `KafkaConfig`에 추가

### 2순위: Spring Boot 4.0.3과 spring-kafka 간 auto-configuration 호환성 문제
- Spring Boot 4.x에서 auto-configuration 등록 메커니즘이 변경됨
- `spring-kafka`의 BOM 관리 버전이 Spring Boot 4.x의 auto-config 방식과 맞지 않아 `KafkaAutoConfiguration`이 아예 로드되지 않음
- **해결:** 수동 빈 등록으로 우회 (1순위 해결과 동일)

### 3순위: `io.spring.dependency-management:1.1.7`과 Spring Boot 4.0.3 BOM 불일치
- dependency-management 플러그인 버전이 Spring Boot 4.x BOM과 호환되지 않아 spring-kafka 버전이 잘못 resolve됨
- **해결:** 플러그인 버전 업그레이드 또는 spring-kafka 버전 명시적 지정

## 실행 계획
- [x] 1단계: `KafkaConfig`에 `ConsumerFactory` + `ConcurrentKafkaListenerContainerFactory` 빈 추가
- [ ] 2단계: 재배포 후 확인
- [ ] 3단계: 실패 시 spring-kafka 버전 명시 또는 플러그인 버전 조정
