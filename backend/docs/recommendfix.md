# Recommendation Fix

## 개요

이번 변경은 AI 서버에서 받는 일기/감정 데이터 형식은 유지하면서, 백엔드 추천 로직과 DB 저장 구조를 개인화 추천에 맞게 확장한 작업이다.

핵심 방향은 다음과 같다.

- 기존의 단순 축 기반 추천을 유지한다.
- 여기에 과거 개인 기록과 추천 평가 이력을 결합한다.
- 추천 결과뿐 아니라 후보 점수 계산 과정도 저장한다.
- `tomorrow_action`은 `content + has_schedule`만 사용하고 시간 정보는 제거한다.

## AI 서버 응답 형식

이전과 현재 모두 기본 응답 구조는 동일하다.

```json
{
  "title": "일기 제목",
  "body": "일기 본문",
  "tags": ["태그1", "태그2"],
  "highlights": ["좋았던 점"],
  "challenges": ["힘들었던 점"],
  "ekman_emotions": {
    "anger": 0.0,
    "disgust": 0.0,
    "fear": 0.1,
    "happiness": 0.6,
    "sadness": 0.1,
    "surprise": 0.1,
    "neutral": 0.1
  },
  "wellness_scores": {
    "stability": 0.4,
    "achievement": 0.6,
    "energy": 0.3,
    "connection": 0.5,
    "joy": 0.4,
    "ease": 0.2
  },
  "selected_axis": "stability",
  "tomorrow_action": {
    "content": "내일 산책하기",
    "has_schedule": true
  }
}
```

현재는 `scheduled_at` 없이 `content + has_schedule`만 사용한다.

규칙은 다음과 같다.

- `content`가 없으면 `has_schedule = false`
- `content`가 있으면 `has_schedule = true`

## 이전 버전과 현재 버전 비교

| 항목 | 이전 버전 | 현재 버전 |
|---|---|---|
| AI 응답 형식 | 일기/감정/축/내일행동 수신 | 동일, 단 `tomorrow_action`은 `content + has_schedule`만 사용 |
| `tomorrow_action` | `content`, `scheduled_at`, `has_schedule` | `content`, `has_schedule` |
| 일기 저장 | `diary`에 `title/body/tags/highlights/challenges` 저장 | 동일 |
| 인사이트 저장 | `daily_insights`에 `ekman_emotions/wellness_scores/selected_axis` 저장 | 동일 |
| 할 일 저장 | `has_schedule=true`면 저장, `due_date` 계산 | `has_schedule=true`면 저장, `due_date`는 null 가능 |
| 추천 저장 | `recommendations`에 최종 1건 저장 | 동일 |
| 후보 점수 저장 | 없음 | `recommendation_impressions`에 저장 |
| 추천 기준 | `selectedAxis` 중심 | `selectedAxis + 과거 개인 기록 + 현재 문맥` |
| 후보 생성 | 축 기준 후보 몇 개 | 축 기준 후보 + 개인 이력 기반 후보 확장 |
| 최종 선택 | Thompson Sampling 중심 | `axis + preference + similarity + context + bandit` 합산 |
| personal_rag | 이름상 개인화 | 실제 과거 일기/평가 기반 개인화 |
| todo와 추천 연결 | 약함 | `activity_id`, `recommended_rec_id`로 직접 연결 |

## 저장 구조

### 1. 체크인 대화 저장

- `conversation_sessions`
  - `session_id`
  - `user_id`
  - `session_date`
  - `slot_status_json`
  - `is_completed`
- `conversation_messages`
  - `session_id`
  - `role`
  - `content`

체크인 과정의 원문 로그는 세션 기준으로 저장된다.

### 2. AI 응답 저장

#### `diary`

- `session_id`
- `user_id`
- `title`
- `body`
- `tags`
- `highlights`
- `challenges`

여기서 `tags`, `highlights`, `challenges`는 JSONB로 저장된다.

#### `daily_insights`

- `session_id`
- `user_id`
- `ekman_emotions`
- `wellness_scores`
- `six_state_scores`
- `selected_axis`

감정 점수와 웰니스 점수는 추천 계산용 요약 데이터다.

### 3. todo 저장

`tomorrow_action.has_schedule = true`이면 `todo_items`에 저장한다.

#### `todo_items`

- `todo_id`
- `user_id`
- `session_id`
- `content`
- `due_date`
- `status`
- `is_completed`
- `activity_id`
- `recommended_rec_id`

현재는 시간 정보를 받지 않으므로 `due_date`는 null일 수 있다.

### 4. 추천 저장

#### `recommendations`

- `rec_id`
- `user_id`
- `session_id`
- `selected_axis`
- `source_type`
- `candidate_ids`
- `activity_id`
- `reason_text`
- `feedback_score`
- `is_success`
- `created_at`

### 5. 후보 점수 로그 저장

#### `recommendation_impressions`

- `user_id`
- `session_id`
- `rec_id`
- `activity_id`
- `selected_axis`
- `source_type`
- `rank_order`
- `score_total`
- `score_axis`
- `score_preference`
- `score_similarity`
- `score_context`
- `score_bandit`
- `shown_at`

이 테이블은 최종 추천만이 아니라 후보별 점수 계산 과정까지 기록한다.

### 6. 추천 평가 저장

#### `recommendation_feedback`

- `recommendation_id`
- `feedback_score_0_10`
- `reward_binary`
- `created_at`

또한 `bandit_stats`도 함께 업데이트된다.

## 연결 구조

핵심 연결 키는 `session_id`와 `rec_id`다.

### `session_id` 기준 연결

- `conversation_sessions`
- `conversation_messages`
- `diary`
- `daily_insights`
- `recommendations`
- `todo_items`
- `recommendation_impressions`

### `rec_id` 기준 연결

- `recommendations.rec_id`
- `recommendation_feedback.recommendation_id`
- `todo_items.recommended_rec_id`
- `recommendation_impressions.rec_id`

### `activity_id` 기준 연결

- `recommendations.activity_id`
- `todo_items.activity_id`
- `activity_catalog.activity_id`

## 현재 추천 로직

### 이전 버전

1. 체크인 종료
2. AI가 `selected_axis`, `wellness_scores`, `ekman_emotions` 반환
3. 백엔드가 추천 축 선택
4. 축 기준 후보 조회
5. 밴딧으로 최종 1개 선택
6. 추천 저장

한 줄 요약:

`오늘 축 -> 축 후보 -> 밴딧 선택`

### 현재 버전

1. 체크인 종료
2. AI가 동일한 구조의 일기/감정 데이터 반환
3. 백엔드가 `diary`, `daily_insights`, `todo_items` 저장
4. 추천 생성 시 과거 데이터 조회
   - 최근 추천 평가
   - 최근 일기
   - 오늘 텍스트 키워드
5. 축 기준 후보를 더 넓게 확보
6. 후보별 점수 계산
7. 최고 점수 활동을 추천
8. 추천 결과 저장
9. 후보 점수 로그 저장

한 줄 요약:

`오늘 축 + 과거 선호 + 유사 과거 날 + 현재 문맥 + 밴딧`

## 추천 로직 흐름 정리

### 1. 체크인 종료

- 사용자가 체크인을 끝내면 백엔드가 AI 서버에 슬롯 데이터를 보낸다.
- AI 서버는 일기/감정/축/내일행동 데이터를 반환한다.

받는 핵심 데이터는 다음과 같다.

- `body`
- `tags`
- `highlights`
- `challenges`
- `ekman_emotions`
- `wellness_scores`
- `selected_axis`
- `tomorrow_action(content, has_schedule)`

### 2. 오늘 데이터 저장

백엔드는 먼저 오늘 데이터를 저장한다.

- `diary`
  - 일기 본문과 태그/하이라이트/챌린지 저장
- `daily_insights`
  - 감정 점수, 웰니스 점수, 선택 축 저장
- `todo_items`
  - `has_schedule = true`이면 행동 저장

즉 추천 전에 오늘 상태를 먼저 DB에 쌓는다.

### 3. 추천 생성 시작

그 다음 백엔드 `FeedbackService`가 추천을 생성한다.

먼저 오늘 추천의 기준 축을 정한다.

- `selected_axis`가 있으면 우선 사용
- 없으면 `wellness_scores` 중 가장 낮은 축 사용

### 4. 추천 모드 결정

유저 데이터가 충분한지 확인한다.

- 일기 수가 충분하고
- 추천 평가 수가 충분하면
- `personal_rag`
- 아니면 `cohort_based`

즉 개인 데이터가 쌓였으면 개인화 추천으로 간다.

### 5. 후보 활동 조회

선택된 축 기준으로 활동 후보를 가져온다.

- `cohort_based`
  - 전체 사용자 기준 해당 축에서 반응이 좋았던 활동
- `personal_rag`
  - 해당 유저가 그 축에서 과거 반응이 좋았던 활동
- 부족한 후보는 `activity_catalog`에서 채운다

즉 먼저 1차 후보군을 만든다.

### 6. 후보별 점수 계산

각 후보 활동마다 점수를 계산한다.

- `axisScore`
  - 오늘 부족한 축과 활동의 축이 맞는지
- `preferenceScore`
  - 유저가 과거에 비슷한 활동을 좋아했는지
  - 같은 카테고리, 같은 강도, 같은 solo/group 성향 등
- `similarityScore`
  - 오늘 일기와 비슷한 과거 날이 있었는지
  - 그때 어떤 활동이 잘 먹혔는지
- `contextScore`
  - 오늘 일정이 있는지
  - 일기 텍스트에 피로/사회적 스트레스/활동성 키워드가 있는지
- `banditScore`
  - 탐색용 점수
  - 새로운 활동도 조금 섞기 위해 사용

최종은 이렇게 계산된다.

`finalScore = axisScore + preferenceScore + similarityScore + contextScore + banditScore`

### 7. 최종 추천 선택

- 후보들을 `finalScore` 기준으로 정렬
- 가장 높은 점수의 활동 1개를 최종 추천으로 선택
- `recommendations`에 저장

### 8. 후보 점수 로그 저장

최종 추천만 저장하는 게 아니라, 후보별 계산 결과도 `recommendation_impressions`에 저장한다.

즉 나중에 다음을 분석할 수 있다.

- 왜 이 추천이 나왔는지
- 어떤 후보가 밀렸는지

### 9. todo와 추천 연결

`tomorrow_action.has_schedule = true`라서 `todo_items`가 저장된 경우, 최종 추천의 다음 값을 todo에 연결한다.

- `activity_id`
- `rec_id`

그래서 이 todo가 어떤 추천과 연결된 건지 추적 가능하다.

### 10. 다음날 평가 반영

유저가 다음날 추천을 평가하면 다음 데이터가 업데이트된다.

- `recommendations.feedback_score`
- `recommendation_feedback`
- `bandit_stats`

이 데이터는 이후 추천에서 다시 사용된다.

### 한 줄 흐름

`체크인 종료 -> AI가 오늘 상태 생성 -> DB 저장 -> 축 결정 -> 후보 조회 -> 개인 선호/유사 과거/문맥/밴딧 점수 계산 -> 최종 추천 저장 -> 다음날 평가로 학습`

### 짧은 요약

예전에는 `축 기반 추천`이었다면, 지금은 `축 기반 + 개인 과거 기록 + 유사 일기 + 현재 상황`을 반영하는 개인화 추천 흐름이다.

## 현재 점수 계산 방식

각 후보 활동은 다음 점수의 합으로 평가된다.

- `axisScore`
  - 오늘 부족한 축과 활동 축이 맞는지
- `preferenceScore`
  - 유저가 과거에 비슷한 활동을 높게 평가했는지
- `similarityScore`
  - 오늘 일기와 비슷한 과거 날에 어떤 활동이 잘 먹혔는지
- `contextScore`
  - 오늘 일정성 여부, 피로/사회/활동 관련 키워드가 있는지
- `banditScore`
  - 탐색용 점수

최종적으로:

`finalScore = axisScore + preferenceScore + similarityScore + contextScore + banditScore`

## personal_rag 의미

이전에는 `personal_rag`가 이름만 개인화에 가까웠다.

현재는 실제로 다음 데이터를 사용한다.

- 오늘 일기 텍스트
- 과거 일기 텍스트
- 과거 추천 결과
- 과거 추천 평가

즉 현재 `personal_rag`는 AI 서버가 별도 추천을 내려주는 구조가 아니라,
백엔드가 DB의 과거 개인 데이터를 읽어 유사한 기록을 참고하는 구조다.

## todo 처리 변경

이전:

- `scheduled_at`을 파싱해 `due_date` 생성
- 시간 기반 일정 저장 중심

현재:

- `scheduled_at` 제거
- `content + has_schedule`만 사용
- `due_date`는 null 허용
- 대신 추천과 todo를 연결

즉 현재의 `tomorrow_action`은 시간 추출보다는
"행동이 이미 잡혀 있는가"를 알려주는 신호로 사용된다.

## 결론

이전 버전은 축 기반 추천 시스템이었다.

현재 버전은 다음 구조다.

- AI가 오늘 데이터를 구조화
- 백엔드가 이를 저장
- 과거 개인 기록과 연결
- 후보별 점수 계산
- 최종 개인화 추천 생성
- 추천 결과와 후보 점수 로그 저장

한 줄로 정리하면:

`현재 구조는 AI가 구조화한 오늘 데이터와 누적 개인 기록을 결합해 추천하는 축 기반 개인화 추천 시스템이다.`
