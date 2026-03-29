# DailyLog 개선 계획서

## 개선 1: 임베딩을 Gemini AI로 전환하여 시맨틱 유사도 도입

### 현재 상태

- `embed_ai.py`에서 Voyage-3 모델을 사용하도록 되어 있으나, API 키 미설정으로 **hash fallback** (MD5 기반 가짜 벡터)으로 동작 중
- 추천 시 유사도 계산은 **키워드 자카드 유사도 + 감정 벡터 L1 거리**로 처리 → 동의어/유사 표현 인식 불가
- 백엔드 `triggerEmbedding()`은 AI 서버를 호출하고 DB에 저장하는 구조가 이미 갖춰져 있음

### 변경 내용

#### AI 서버 (`embed_ai.py`)

| 항목 | 현재 | 변경 후 |
|------|------|---------|
| 모델 | Voyage-3 (Anthropic SDK) | `models/gemini-embedding-exp-03-07` (GMS API) |
| 차원 | 1024 | 768 |
| 비용 | 유료 ($0.06/1M tokens) | 무료 (GMS_KEY 재활용) |
| SDK | `anthropic` | GMS 프록시 HTTP 호출 (기존 GMS_KEY 사용) |

- `_voyage_embed()` → `_gemini_embed()`로 교체
- 기존 hash fallback은 개발환경용으로 유지
- `EMBED_MODEL = "models/gemini-embedding-exp-03-07"`, `PROD_DIM = 768`로 변경
- 별도 SDK 추가 불필요 — 이미 사용 중인 GMS_KEY로 호출

#### 백엔드

- `triggerEmbedding()`: 이미 동작하는 구조이므로 변경 없음
- `diary_embeddings` 테이블: 현재 `embedding_literal` 컬럼(문자열)으로 저장 중 → 유지
- `FeedbackService.calculateSimilarityScore()`: 임베딩 코사인 유사도 반영
  - 임베딩 있을 때: `0.6 × 코사인유사도 + 0.4 × 기존유사도`
  - 임베딩 없을 때: 기존 로직 fallback

#### 작업 순서

1. `embed_ai.py`에서 GMS Gemini 임베딩 함수 구현 (기존 GMS_KEY 환경변수 사용)
2. `EMBED_MODEL`, `PROD_DIM` 상수 변경
3. `FeedbackService`에 코사인 유사도 계산 메서드 추가 및 점수 블렌딩
4. Flyway 마이그레이션: `diary_embeddings` 차원 관련 제약 있으면 수정

---

## 개선 2: 활동 추천을 두 가지로 분리

### 현재 상태

현재 `finish()` 시점에 두 가지가 한꺼번에 처리됨:
1. **tomorrow_action**: 일기에서 LLM이 추출한 "내일 할 일" (사용자가 직접 말한 계획)
2. **recommendation**: 36개 활동 카탈로그에서 웰니스 기반으로 추천한 활동

두 가지가 `tomorrowAction` 맵 하나에 섞여서 응답되고, 투두도 추천 활동 기준으로만 생성됨.
사용자가 직접 말한 계획(tomorrow_action)이 투두로 등록되지 않는 문제가 있음.

### 변경 방향

**두 가지를 명확히 분리한다:**

#### A. 활동 추천 (Activity Recommendation)

- **트리거**: 일기 조회 시 또는 별도 추천 탭에서 호출
- **대상**: 활동 카탈로그 기반 (기본 36개 + 카프카 자동 확장분)
- **로직**: 기존 파이프라인 유지 (Recall → Rank → Thompson Sampling → RAG Rerank)
- **용도**: "오늘의 웰니스를 보완하는 활동"을 제안
- **투두 등록**: 사용자가 수락하면 투두로 등록

#### B. 내일 할 일 추출 (Tomorrow Action Extraction)

- **트리거**: 일기 생성 완료 시 (finish)
- **대상**: 사용자가 대화 중 직접 언급한 내일 계획
- **로직**: LLM이 대화에서 추출 (기존 `tomorrow_action` 필드)
- **용도**: "사용자가 직접 말한 내일 계획"을 일정으로 등록
- **투두 등록**: 자동으로 투두 생성 (사용자가 말한 것이므로)

### 응답 구조 변경

#### 현재 finish 응답

```json
{
  "diary": {
    "tomorrowAction": {
      "schedule_content": "프로젝트 발표 준비",
      "todo_id": 42,
      "has_schedule": true
    }
  },
  "recommendation": {
    "activityId": 5,
    "activityTitle": "4-7-8 호흡법",
    "reasonText": "안정감이 부족해 보여요"
  }
}
```

#### 변경 후 finish 응답

```json
{
  "diary": { ... },
  "tomorrowAction": {
    "content": "프로젝트 발표 준비",
    "hasSchedule": true,
    "todoId": 43
  },
  "activityRecommendation": {
    "activityId": 5,
    "activityTitle": "4-7-8 호흡법",
    "reasonText": "안정감이 부족해 보여요",
    "todoId": 42
  }
}
```

### 작업 순서

#### 백엔드

1. `CheckinService.finish()` 수정
   - `tomorrow_action`에서 추출한 내용으로 투두 생성 (type: `"user_plan"`)
   - 기존 추천 활동 투두 생성 유지 (type: `"activity_recommendation"`)
2. `TodoItem`에 `type` 필드 추가 (`"user_plan"` / `"activity_recommendation"`)
3. `CheckinResponse.Finish` 응답 구조 변경: `tomorrowAction`과 `activityRecommendation` 분리
4. Flyway 마이그레이션: `todo_items` 테이블에 `type` 컬럼 추가

#### AI 서버

- 변경 없음 (이미 `tomorrow_action`과 추천은 별개로 동작 중)

#### 프론트엔드 (안드로이드)

- finish 응답 파싱 변경
- 투두 목록에서 "내가 말한 일정"과 "추천 활동"을 구분 표시

---

## 개선 3: 카프카 활동 자동 확장에 임베딩 유사도 블렌딩

### 현재 상태

카프카 `ActivityExpansionConsumer`가 일기 생성 이벤트를 소비하여 사용자 행동 패턴을 수집하고, 반복 등장 시 활동 카탈로그에 자동 등록하는 구조가 이미 동작 중.

```
일기 생성 → Kafka "diary-generated" 발행
    → ActivityExpansionConsumer 소비
    → actionTags에서 후보 추출
    → 3회 이상 등장 + 2회 이상 긍정 → ActivityCatalog에 자동 등록
```

**현재 한계**: 중복 판단이 룰 기반 키워드 정규화(`canonicalize`)에만 의존
- "산책" = "walk"는 잡지만, "조깅" ↔ "달리기", "헬스" ↔ "운동" 같은 유사 표현은 별개로 취급

### 변경 방향: 룰 기반 + 임베딩 유사도 블렌딩

기존 룰 기반 정규화는 그대로 유지하고, 룰에서 매칭되지 않는 경우에만 임베딩 유사도로 판단하는 fallback 블렌딩 방식 적용.

#### 매칭 흐름

```
새 actionTag 입력
    ↓
1단계: 룰 기반 canonicalize() 시도
    → 매칭됨 → 기존 후보에 합산 (빠르고 확실)
    ↓ 매칭 안됨
2단계: 임베딩 유사도 비교
    → 기존 ActivityExpansionCandidate들과 코사인 유사도 계산
    → 유사도 ≥ 임계값(예: 0.85) → 기존 후보에 합산
    → 유사도 < 임계값 → 새 후보로 등록
```

#### 활용 데이터 확장

현재 `actionTags`만 수집하는 것에 추가로 `tomorrow_action.content`도 카프카 이벤트에 포함하여 후보 소스를 확장.

```java
// DiaryGeneratedEvent에 추가
private String tomorrowActionContent;
```

#### 작업 순서

1. 개선 1(Gemini 임베딩) 완료 후 진행
2. `DiaryGeneratedEvent`에 `tomorrowActionContent` 필드 추가
3. `CheckinService`에서 이벤트 발행 시 `tomorrow_action.content` 포함
4. `ActivityExpansionConsumer.collectSeeds()`에서 `tomorrowActionContent`도 후보에 추가
5. `ActivityExpansionConsumer.upsertCandidate()`에 임베딩 유사도 fallback 로직 추가
   - `canonicalize()`로 매칭 안 되면 → Gemini 임베딩으로 기존 후보와 유사도 비교
   - 임계값 이상이면 기존 후보에 합산, 미만이면 새 후보 생성

---

## 개선 4: 요일 기반 추천 컨텍스트 반영

### 현재 상태

추천 파이프라인의 `context_score`가 시간/장소/사회성 제약 필터링만 수행. 내일이 평일인지 주말인지에 따라 추천이 달라지지 않음.

### 변경 방향

일기 작성 시점 기준으로 **내일의 요일**을 추천 컨텍스트에 반영.

- **주말(금요일 저녁~일요일)**: outdoor, group, 긴 시간(30분+) 활동 가중치 상향
- **평일 전날(일요일 저녁)**: 안정감·여유 축 활동 가중치 상향
- **평일**: indoor, solo, 짧은 시간(15분 이하) 활동 가중치 상향

#### 작업 순서

1. `pipeline.py`의 `_context_score()`에 요일 파라미터 추가
2. 요일별 가중치 테이블 정의 (place, social, duration 보정)
3. `recsys_serve.py`에서 추천 요청 시 내일 요일 전달

---

## 개선 5: 시퀀스 패턴 학습 — 연속 추천 피로도 방지 및 감정 흐름 반영

### 현재 상태

매일의 추천이 독립적. 어제 무엇을 추천했는지, 최근 며칠간 감정 흐름이 어떤지 고려하지 않음. `diversity_penalty`가 일부 중복을 방지하지만 단일 세션 내에서만 동작.

### 변경 방향

#### A. 연속 추천 피로도

- 최근 N일간 추천된 활동 이력을 조회
- 같은 활동이 3일 연속 추천되지 않도록 감점
- 같은 카테고리가 연속되면 다른 카테고리로 분산

#### B. 감정 흐름 기반 추천

- 최근 3일간 웰니스 변화 방향(상승/하락/정체) 확인
- 하락 추세면 해당 축 보완 활동 가중치 추가 상향
- 상승 추세면 유지 활동 추천 (효과 있는 것을 계속)

#### 작업 순서

1. `FeedbackService`에서 최근 N일 추천 이력 조회 로직 추가
2. `pipeline.py`의 Rank 단계에 연속 추천 감점 반영
3. `DailyInsight`에서 최근 3일 웰니스 추이 계산
4. 웰니스 추이를 추천 요청 컨텍스트에 포함

---

## 개선 6: 투두 완료 여부를 밴딧 학습에 반영 (암묵적 피드백)

### 현재 상태

밴딧 학습이 사용자의 **명시적 평점(1~10점)**에만 의존. `TodoItem.isCompleted` 필드가 있지만 추천 학습에 활용되지 않음. 추천을 무시한 것, 수락했지만 완료 안 한 것 등의 암묵적 신호가 버려지고 있음.

### 변경 방향

| 사용자 행동 | 현재 | 변경 후 |
|-------------|------|---------|
| 추천 수락 + 완료 + 높은 평점 | 성공 (alpha +1) | 동일 |
| 추천 수락 + 완료 + 낮은 평점 | 실패 (beta +1) | 동일 |
| 추천 수락 + **미완료** | 반영 안 됨 | **약한 실패** (beta +0.5) |
| 추천 **거절** | 반영 안 됨 | **약한 실패** (beta +0.3) |
| 추천 **무시** (수락도 거절도 안 함) | 반영 안 됨 | **무시 신호** (beta +0.1) |

#### 작업 순서

1. `FeedbackService.rate()`에 투두 완료 여부 확인 로직 추가
2. `BanditStat` 업데이트 시 완료/미완료/거절/무시 상태별 가중치 차등 적용
3. 일정 기간(예: 3일) 경과 후 미완료 투두를 자동으로 암묵적 피드백 처리하는 스케줄러 추가

---

## 개선 7: 활동 효과 추적 — 추천 활동이 실제로 웰니스를 개선했는지 측정

### 현재 상태

```
오늘 웰니스 분석 → 활동 추천 → 끝
```

추천한 활동이 실제로 다음날 웰니스 개선에 기여했는지 추적하지 않음. 데이터는 이미 있음 (전날 추천 + 오늘 웰니스 점수).

### 변경 방향

```
D일 웰니스 분석 → 활동 추천 → D+1일 웰니스 분석 → 효과 측정
```

#### 효과 측정 로직

```
효과 = D+1일 해당 축 웰니스 점수 - D일 해당 축 웰니스 점수
```

- 효과 > 0: 해당 활동이 이 사용자에게 긍정적 → 밴딧 alpha 보너스
- 효과 ≤ 0: 효과 없음 → 별도 패널티 없음 (외부 요인이 클 수 있으므로)

#### 사용자에게 보여주기

- 인사이트 화면에서 "지난주 명상을 3회 했고, 안정감이 평균 12% 개선되었어요" 표시
- 추천 이유에 "지난번에 이 활동 후 안정감이 올랐어요" 반영

#### 작업 순서

1. 체크인 시작 시 전날 추천 + 오늘 웰니스를 비교하는 로직 추가
2. `Recommendation` 테이블에 `effectScore` 컬럼 추가
3. 효과 점수를 밴딧 학습에 보조 신호로 반영
4. 인사이트 API에 활동 효과 요약 데이터 추가
5. 추천 reason_text 생성 시 과거 효과 데이터 컨텍스트로 제공

---

## 진행 상태

| 순서 | 작업 | 상태 |
|------|------|------|
| 1 | 임베딩 OpenAI text-embedding-3-small 전환 | ✅ 완료 (Gemini 미지원으로 OpenAI로 변경) |
| 2 | diary_embeddings vector(768) 마이그레이션 | ✅ 완료 |
| 3 | 투두 type 분리 + finish 응답 변경 | ✅ 완료 |
| 4 | 투두 완료 여부 → 밴딧 학습 반영 | ✅ 완료 |
| 5 | 요일 기반 추천 컨텍스트 | ✅ 완료 |
| 6 | 연속 추천 피로도 + 감정 흐름 반영 | ✅ 완료 |
| 7 | 카프카 활동 확장에 임베딩 블렌딩 | ✅ 완료 |
| 8 | 활동 효과 추적 | ✅ 완료 |
| 9 | 카프카 역직렬화 수정 | ✅ 완료 |
| 10 | P0 보안 수정 (소유권 검증, admin 인가, 민감정보) | ✅ 완료 |
| 11 | P1 수정 (세션 UNIQUE, 날짜 파싱, 파일 검증, N+1) | ✅ 완료 |
| 12 | P2 수정 (캘린더 입력 검증) | ✅ 완료 |

---

## 재임베딩 실행 가이드

### 전제조건
- OpenAI 임베딩이 정상 동작 확인 완료 (text-embedding-3-small, 768차원)

### EC2에서 실행

```bash
# 1. JWT 토큰 획득 (ADMIN 역할 필요)
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

# 2. 재임베딩 실행
curl -s -X POST http://localhost:8080/api/admin/reembed-all \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool
```

### 확인

```bash
docker exec -it c108-db-1 psql -U dailylog -d dailylog -c \
  "SELECT diary_id, model_version FROM diary_embeddings LIMIT 5;"
```

`model_version`이 `text-embedding-3-small`이면 성공.
