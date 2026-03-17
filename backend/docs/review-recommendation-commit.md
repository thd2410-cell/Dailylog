# 코드 리뷰: "feat : 추천 로직 구현" (cc2946c)

> Author: 송이룸 | Date: 2026-03-17

---

## 1. 변경 파일 요약 (18개 파일, +646 / -529)

| 파일 | 변경 내용 |
|------|----------|
| `build.gradle` | Lombok 버전 `1.18.38` 명시, 테스트에도 Lombok 추가 |
| `docs/api-spec.md` | API 명세 간소화, 추천 1건/일로 변경, 평가 1~10점 |
| `CheckinService.java` | finish 시 `feedbackUseCase.generateRecommendation()` 호출 추가, 폴백 질문 영어 변경 |
| `FeedbackController.java` | `getToday()` 단건 응답, `getPending()` 신규, `complete()` 삭제 |
| `FeedbackRequest.java` | score 범위 1~10, `Complete` 클래스 삭제 |
| `FeedbackResponse.java` | `TodayRecommendation`(단건), `PendingStatus` 추가, `RecommendationItem` 삭제 |
| `FeedbackUseCase.java` | `generateRecommendation()` 추가, `complete()` 삭제 |
| `FeedbackService.java` | 전면 재작성 (Thompson Sampling, 소스타입 분기, 운영일 개념) |
| `BanditStat.java` | `alpha`, `beta`, `updatedAt` 필드 추가 |
| `DailyInsight.java` | `sixStateScoresJson` 필드 추가 |
| `Recommendation.java` | `selectedAxis`, `sourceType`, `candidateIdsJson`, `reasonText`, `createdAt` 추가 |
| `RecommendationFeedback.java` | **신규** 도메인 모델 |
| `V3__recommendation_schema_upgrade.sql` | 스키마 확장 + 신규 테이블 + backfill |
| `DiaryMapper.xml` | `countByUserId` 쿼리 추가 |
| `BanditStatMapper.xml` | alpha/beta/updated_at 반영 |
| `DailyInsightMapper.xml` | six_state_scores 반영 |
| `RecommendationMapper.xml` | 신규 쿼리 다수 추가 |
| `RecommendationFeedbackMapper.xml` | **신규** 매퍼 |

---

## 2. 새로 추가된 기능

| 기능 | 설명 |
|------|------|
| `generateRecommendation()` | 체크인 완료 시 자동 추천 1건 생성 (기존: 조회 시 동적 3건 생성) |
| 소스 타입 분기 | 일기 5개 + 평가 3개 이상 → `personal_rag`, 아니면 → `cohort_based` |
| `GET /feedback/pending` | 전날 미평가 추천 존재 여부 (앱 시작 시 호출) |
| 운영일 개념 | KST 오전 5시 기준으로 날짜 구분 (자정~새벽 사용자 대응) |
| `RecommendationFeedback` | 평가 이력 별도 테이블 분리 |

---

## 3. DB 스키마 변경 (V3 마이그레이션)

```sql
-- daily_insights: six_state_scores JSONB 추가
-- recommendations: selected_axis, source_type, candidate_ids, reason_text, created_at 추가
-- bandit_stats: alpha, beta, updated_at 추가
-- recommendation_feedback: 신규 테이블
-- 인덱스 2개 추가
```

---

## 4. 설계적으로 좋은 점

1. **추천을 사전 생성**: 조회 시 동적 생성 → 체크인 완료 시 사전 생성으로 변경. 조회 API가 단순 읽기가 되어 응답 속도 및 일관성 향상
2. **운영일(Business Day) 도입**: KST 오전 5시 기준 날짜 구분으로 자정~새벽 사용자 UX 개선
3. **소스 타입 분기**: 콜드스타트(cohort_based) / 개인화(personal_rag) 구분으로 신규 사용자 대응
4. **RecommendationFeedback 분리**: 평가 이력 보존으로 분석 용이
5. **BanditStat alpha/beta 물리 저장**: 매번 계산하지 않고 DB에 저장하여 추적 용이
6. **Swagger 어노테이션 강화**: `@Schema`, `@ApiResponses` 등으로 API 문서 품질 향상

---

## 5. 버그 및 잠재적 문제

### 🔴 Critical (빌드 실패)

| # | 문제 | 설명 |
|---|------|------|
| 1 | **`RecommendationFeedbackPort` 누락** | `FeedbackService`에서 주입받아 `save()` 호출하지만, 포트 인터페이스 + 어댑터 매퍼 Java 파일이 커밋에 없음 → **빌드 실패** |
| 2 | **`RecommendationPort` 메서드 누락** | `findByUserIdAndSessionDate`, `countRatedByUserId`, `findTopActivityIdsByUserAndAxis`, `findTopActivityIdsByAxis` — XML에는 쿼리 있지만 Java 인터페이스에 선언 안 됨 → **빌드 실패** |
| 3 | **`DiaryPort.countByUserId()` 누락** | XML에 쿼리는 있지만 Java 인터페이스에 없음 → **빌드 실패** |
| 4 | **V3 SQL 첫 줄 오타** | `ㅍ-- ====...` 한글 `ㅍ`이 포함 → **Flyway 마이그레이션 실패** |

### 🟡 Major (동작 오류 가능)

| # | 문제 | 설명 |
|---|------|------|
| 5 | **웰니스 축 이름 불일치** | API 명세는 `vitality`/`stability`/`ease`로 변경했지만, 코드 fallback은 `"AXIS_EMOTIONAL"`. `common_codes` FK 위반 가능 |
| 6 | **`sixStateScoresJson` 중복 저장** | `wellnessScores`와 동일한 값을 그대로 넣고 있음. 별도 AI 응답 필드가 있어야 하는 것 아닌지 확인 필요 |
| 7 | **폴백 질문 영어 변경** | `FALLBACK_QUESTIONS`가 전부 영어로 변경됨. 한국 사용자에게 AI 장애 시 영어 질문이 노출됨 |
| 8 | **`bandit_stats` backfill WHERE 조건** | `WHERE alpha = 1.0 OR beta = 1.0`은 DEFAULT 값과 동일하여 향후 신규 행도 의도치 않게 업데이트됨 |

### 🟢 Minor

| # | 문제 | 설명 |
|---|------|------|
| 9 | **`pickFinalActivity` N+1 쿼리** | 후보 5개에 대해 개별 DB 조회. 배치 조회(`findByIds`)가 바람직 |
| 10 | **에러 코드 미구분** | rate()에서 재평가 시도와 ID 불일치가 모두 `INVALID_INPUT`으로 동일 |스
| 11 | **`dateLocal` 파싱 예외 미처리** | 잘못된 형식 입력 시 `DateTimeParseException` → 500 에러 |

---

## 6. 기존 코드(be-dev)와 충돌 가능성

| 영역 | 충돌 내용 |
|------|----------|
| **Flyway V3** | be-dev에 이미 `V3__todo_completed_rec_created.sql`이 있음. 이 커밋도 V3 → **버전 충돌. 하나를 V4로 변경 필요** |
| **FeedbackUseCase 인터페이스** | `complete()` 삭제, `generateRecommendation()` 추가, `getToday()` 반환 타입 변경 → 양쪽 불일치 |
| **FeedbackService** | 전면 재작성이므로 3-way merge 불가. 하나를 선택해야 함 |
| **FeedbackController** | `complete` 엔드포인트 삭제, `pending` 추가 → 양쪽 불일치 |
| **CheckinService** | finish 내 `generateRecommendation()` 호출 추가 → 병합 시 수동 적용 필요 |
| **Recommendation 모델** | 필드 확장이 다름 (be-dev: createdAt만, 이 커밋: 5개 필드) |

---

## 7. 개선 제안

### 즉시 수정 필요
1. **누락된 포트 인터페이스/메서드 추가** — 빌드 불가 상태
2. **V3 SQL 오타 `ㅍ` 제거**
3. **Flyway 버전 충돌 해결** — V4로 변경

### 설계 개선
4. **트랜잭션 분리**: `CheckinService.finish()` 내 `generateRecommendation()`을 `@TransactionalEventListener`로 분리하여, 추천 생성 실패가 일기 저장을 롤백하지 않도록
5. **Rate Limiting 재검토**: 추천 조회 API에서 Rate Limiting이 완전히 제거됨. 최소한의 제한 유지 권장
6. **웰니스 축 이름 통일**: `AXIS_*` vs `vitality`/`stability` 혼재. 한쪽으로 통일 필요
7. **폴백 질문 한국어 유지**: 또는 다국어 지원 구조로 변경

### 성능
8. **`findByIds` 배치 조회** 추가로 N+1 해소
9. **추천 조회 캐싱**: 당일 변하지 않는 데이터이므로 간단한 캐싱 유효
