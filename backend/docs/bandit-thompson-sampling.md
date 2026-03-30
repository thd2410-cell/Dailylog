# 밴딧 알고리즘 (Thompson Sampling) 아키텍처 문서

## 1. Multi-Armed Bandit이란?

**Multi-Armed Bandit(MAB)** 은 "여러 개의 선택지 중 어떤 것을 골라야 보상이 최대가 될까?"를 반복적으로 학습하는 알고리즘이다.

이름의 유래는 카지노의 슬롯머신(외팔이 강도, one-armed bandit)에서 왔다. 슬롯머신이 10대 있는데, 각각 당첨 확률이 다르다. 제한된 횟수 안에서 어떤 머신을 당겨야 가장 많이 딸 수 있을까? 이것이 MAB 문제다.

### 핵심 딜레마: 탐색 vs 활용 (Exploration vs Exploitation)

| 전략 | 설명 | 위험 |
|------|------|------|
| **활용 (Exploitation)** | 지금까지 가장 잘 된 선택지를 계속 고른다 | 더 좋은 선택지를 영영 발견하지 못할 수 있다 |
| **탐색 (Exploration)** | 아직 잘 모르는 선택지를 시도해본다 | 이미 좋은 걸 두고 나쁜 걸 고를 수 있다 |

**Thompson Sampling**은 이 딜레마를 **확률적으로** 해결한다. 확실히 좋은 건 자주 고르되, 불확실한 것도 가끔 시도하여 점점 더 나은 선택을 학습한다.

---

## 2. Thompson Sampling의 수학적 원리

### Beta 분포

각 활동(Arm)마다 **Beta(alpha, beta)** 분포를 유지한다.

```
alpha = 성공 횟수 + 1.0  (사전 확률 1.0 = Jeffrey's prior)
beta  = 실패 횟수 + 1.0
```

- alpha가 크면 → 분포가 1.0(성공) 쪽으로 치우침 → "이 활동은 좋을 확률이 높다"
- beta가 크면 → 분포가 0.0(실패) 쪽으로 치우침 → "이 활동은 별로일 확률이 높다"
- 둘 다 작으면 → 분포가 넓게 퍼짐 → "아직 잘 모르겠다" → **탐색 대상**

### 선택 과정

```
1. 각 활동의 Beta(alpha, beta) 분포에서 랜덤 샘플 하나를 뽑는다
2. 샘플 값이 가장 높은 활동을 선택한다
3. 사용자 피드백을 받아 alpha 또는 beta를 업데이트한다
4. 다음에 다시 1번부터 반복
```

불확실한(분포가 넓은) 활동은 높은 값이 뽑힐 **가능성**이 있어 자연스럽게 탐색되고, 확실히 좋은 활동은 **대부분** 높은 값이 뽑혀 자주 선택된다.

---

## 3. DailyLog에서의 전체 흐름

```
[사용자 일기 작성 완료]
        |
        v
[웰니스 6축 점수 산출]
  stability, achievement, energy, connection, joy, ease
        |
        v
[가장 낮은 축 = 추천 대상 축 선택]
        |
        v
┌───────────────────────────────────────────────────────────────┐
│                    추천 파이프라인                              │
│                                                               │
│  [1] Recall (후보 생성, 60개)                                  │
│       - 개인화 이력 기반 후보                                    │
│       - 콘텐츠 기반 후보 (축 매칭)                               │
│       - 세그먼트 성과 기반 후보                                  │
│                                                               │
│  [2] Rank (점수 계산)                                          │
│       - 개인 적합도, 세그먼트 성과, 맥락, 다양성 가중 합산         │
│       - 최근 추천 감점, 웰니스 추세 보정                          │
│                                                               │
│  [3] Thompson Sampling (탐색/활용 균형)                         │
│       - Beta 분포에서 샘플링                                     │
│       - 기존 점수와 30:70 블렌딩                                 │
│       - 탐색 여부 감지 (1위가 바뀌었는가?)                        │
│                                                               │
│  [4] 최종 활동 선택 및 추천 메시지 생성                          │
└───────────────────────────────────────────────────────────────┘
        |
        v
[사용자에게 추천 활동 전달]
        |
        v
[다음 날: 피드백 수집 → BanditStat 업데이트 → 학습 순환]
```

---

## 4. 구현 상세: AI 서버 (Python)

### `apply_thompson_sampling()` — 핵심 알고리즘

파일: `ai_server/recsys/pipeline.py` (277행)

```python
def apply_thompson_sampling(ranked, segment_stats, blend=0.3):
    for item in ranked:
        seg = segment_stats.get(item["item_id"], {})

        # 보상률 계산: 완료율 60% + 평점 비율 40%
        reward_rate = 0.6 * completion_rate + 0.4 * (avg_rating / 5.0)

        # Beta 분포 파라미터
        successes = reward_rate * n
        failures  = (1.0 - reward_rate) * n
        alpha = successes + 1.0
        beta  = failures  + 1.0

        # Thompson Sampling: Beta 분포에서 랜덤 샘플
        ts_score = random.betavariate(alpha, beta)

        # 기존 랭킹 점수와 블렌딩 (70% 랭킹 + 30% 밴딧)
        final_score = (1.0 - blend) * item["score"] + blend * ts_score
```

**핵심 포인트:**
- `blend = 0.3`: 최종 점수의 30%가 Thompson Sampling, 70%가 기존 랭킹 점수
- `BANDIT_BLEND` 환경변수로 탐색 비율 조절 가능
- 탐색 감지: Thompson Sampling 적용 전후 1위 활동이 바뀌면 `explored = True`

### 전체 파이프라인 오케스트레이션

파일: `ai_server/recsys/pipeline.py` (329행)

```python
def recommend(user_key, wellness_scores, constraints, recent_recs, segment_stats):
    # 0) A/B 테스트 분기
    variant = assign_variant(user_key)  # SHA256 해시로 안정적 분배

    # 1) Recall - 60개 후보 생성
    candidates = recall(wellness_scores, constraints, ...)
    #   Variant A: 개인화 → 콘텐츠 → 세그먼트 순서
    #   Variant B: 세그먼트 → 콘텐츠 → 개인화 순서

    # 2) Rank - 가중 점수 계산
    ranked = rank(candidates, wellness_scores, ...)
    #   점수 = personal(0.35) + segment(0.25) + context(0.25) + diversity(0.15)

    # 3) Thompson Sampling - 탐색/활용 균형
    final, bandit_meta = apply_thompson_sampling(ranked, segment_stats, blend=0.3)

    return {"ab_variant": variant, "bandit": bandit_meta, "items": final[:top_n]}
```

---

## 5. 구현 상세: Backend (Java)

### `BanditStat` — 상태 저장 모델

파일: `domains/recommendation/domain/model/BanditStat.java`

```java
public class BanditStat {
    private Integer statId;
    private String selectedAxis;     // 웰니스 축 (AXIS_PHYSICAL 등)
    private Integer activityId;      // 활동 ID
    private Integer successCount;    // 성공 횟수
    private Integer failureCount;    // 실패 횟수
    private Double alpha;            // Beta 분포 alpha = successCount + 1.0
    private Double beta;             // Beta 분포 beta = failureCount + 1.0
    private OffsetDateTime updatedAt;
}
```

각 **(축, 활동)** 쌍마다 하나의 BanditStat이 존재한다. 예: `(AXIS_PHYSICAL, 활동13번)` → alpha=5.0, beta=2.0

### `sampleBeta()` — Java에서의 Beta 분포 샘플링

파일: `FeedbackService.java` (943행)

```java
// Beta 분포 샘플링: 두 Gamma 분포의 비율로 계산
private double sampleBeta(double alpha, double beta) {
    double x = sampleGamma(alpha);
    double y = sampleGamma(beta);
    return x / (x + y);   // Beta(alpha, beta)의 샘플
}

// Gamma 분포: Marsaglia & Tsang 알고리즘 (수치적으로 안정적)
private double sampleGamma(double shape) {
    if (shape < 1.0) {
        return sampleGamma(shape + 1.0) * Math.pow(random(), 1.0 / shape);
    }
    double d = shape - 1.0 / 3.0;
    double c = 1.0 / Math.sqrt(9.0 * d);
    // ... rejection sampling loop
}
```

### `pickFinalActivity()` — 최종 활동 선택 (밴딧 통합)

파일: `FeedbackService.java` (626행)

각 후보 활동에 대해 다중 점수를 계산하고 합산한다:

```java
// 각 후보 활동에 대해
for (Integer activityId : candidateIds) {
    BanditStat stat = statMap.get(activityId);
    double alpha = stat.getAlpha();   // 성공 + 1.0
    double beta  = stat.getBeta();    // 실패 + 1.0

    // --- 점수 구성 요소들 ---
    double axisScore              = 0.3 * cohortWeight;      // 축 매칭
    double cohortScore            = cohortAvg * cohortWeight; // 코호트 평균
    double contextScore           = contextScore(activity);   // 맥락 (스트레스, 일정 등)
    double onboardingScore        = interestWeight * 0.2;     // 온보딩 관심사
    double similarSituationScore  = ragScore * personalWeight;// 유사 상황 RAG
    double banditScore            = sampleBeta(alpha, beta) * 0.35;  // ★ 밴딧
    double diversityPenalty       = recentPenalty;             // 최근 중복 감점
    double trendBonus             = trendMultiplier;           // 웰니스 추세

    double totalScore = (모든 점수 합산) * trendBonus;
}
```

**밴딧의 가중치**: `sampleBeta(alpha, beta) * 0.35` — 전체 점수의 약 35% 영향

---

## 6. 피드백 순환: 어떻게 학습하는가

### 명시적 피드백 — `rate()` 메서드

파일: `FeedbackService.java` (133행)

사용자가 추천 활동에 1~10점 평가를 하면:

```
점수 >= 7 (SUCCESS_SCORE_THRESHOLD)
  → successCount + 1  → alpha 증가  → "이 활동 좋았다"

점수 < 7
  → failureCount + 1  → beta 증가   → "이 활동 별로였다"
```

### 암묵적 피드백 — `resolveImplicitFeedback()`

파일: `FeedbackService.java` (1253행)

사용자의 행동 패턴도 학습 신호로 활용한다:

| 투두 상태 | 피드백 | beta 가산 | 의미 |
|-----------|--------|-----------|------|
| 완료 (completed) | 긍정 | successCount + 1 | "실제로 했다 = 좋은 추천" |
| 거절 (rejected) | 부정 | + 0.3 | "하기 싫었다 = 약한 부정" |
| 수락했지만 미완료 | 부정 | + 0.5 | "하려고 했지만 안 했다 = 중간 부정" |
| 무시/대기 (pending) | 약한 부정 | + 0.1 | "관심 없었다 = 아주 약한 부정" |

### 효과 측정 — `measurePreviousEffect()`

파일: `FeedbackService.java` (195행)

어제 추천한 활동이 실제로 웰니스 향상에 기여했는지 측정한다:

```
오늘 웰니스 점수 - 어제 웰니스 점수 = effect

effect > 0 (웰니스 향상됨)
  → successCount + 1 (보너스 성공 신호)
  → "이 활동이 실제로 도움이 됐다"
```

### 피드백 순환 다이어그램

```
[Day 1]  추천 생성
    sampleBeta(alpha=3.0, beta=2.0) → 0.72 (높은 샘플 → 선택됨)
         |
         v
[Day 2]  사용자 피드백: 8점 (긍정)
    successCount: 2 → 3
    alpha: 3.0 → 4.0    ← "이 활동 점점 확신"
         |
         + 투두 완료됨 → successCount: 3 → 4, alpha: 4.0 → 5.0
         |
         + 웰니스 향상됨 → successCount: 4 → 5, alpha: 5.0 → 6.0
         |
         v
[Day 3]  다음 추천 시
    sampleBeta(alpha=6.0, beta=2.0) → 0.81 (더 높은 확률로 선택)
```

---

## 7. 초기 시딩 (Cold Start 해결)

파일: `db/migration/V11__seed_bandit_stats_and_interest_axis_mapping.sql`

서비스 초기에 아무 데이터가 없으면 모든 활동이 동일한 확률을 가진다. 이를 방지하기 위해 **전문가 기반 사전 확률**을 설정한다:

```sql
-- 인기 활동 (접근성 높음): alpha=4.0, beta=2.0 → 기대 성공률 ~67%
WHEN activity_id IN (1,2,7,8,13,14,19,20,25,26,31,32) THEN alpha=4.0

-- 보통 활동: alpha=3.0, beta=2.0 → 기대 성공률 ~60%
WHEN activity_id IN (3,4,9,10,15,16,21,22,27,28,33,34) THEN alpha=3.0

-- 니치 활동 (진입 장벽 있음): alpha=2.0, beta=2.0 → 기대 성공률 ~50%
ELSE alpha=2.0
```

| 활동 유형 | alpha | beta | 기대 성공률 | 분포 특성 |
|-----------|-------|------|-------------|-----------|
| 인기 활동 | 4.0 | 2.0 | 67% | 좁은 분포 → 자주 선택 |
| 보통 활동 | 3.0 | 2.0 | 60% | 중간 분포 |
| 니치 활동 | 2.0 | 2.0 | 50% | 넓은 분포 → 탐색 대상 |

니치 활동은 분포가 넓어서 높은 값이 뽑힐 **가능성**이 있다. 이를 통해 신규 서비스에서도 다양한 활동이 탐색된다.

---

## 8. 데이터베이스 스키마

```sql
CREATE TABLE bandit_stats (
    stat_id        SERIAL PRIMARY KEY,
    selected_axis  VARCHAR(20) NOT NULL,    -- 웰니스 축
    activity_id    INT NOT NULL,            -- 활동 ID
    success_count  INT NOT NULL DEFAULT 0,  -- 성공 횟수
    failure_count  INT NOT NULL DEFAULT 0,  -- 실패 횟수
    alpha          DOUBLE PRECISION NOT NULL DEFAULT 1.0,  -- Beta 분포 alpha
    beta           DOUBLE PRECISION NOT NULL DEFAULT 1.0,  -- Beta 분포 beta
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(selected_axis, activity_id)      -- 축+활동 쌍으로 유니크
);
```

---

## 9. A/B 테스트 연동

파일: `ai_server/recsys/ab.py`

```python
def assign_variant(user_key, ratio_b=0.5):
    # SHA256 해시로 사용자를 안정적으로 A/B 그룹에 배정
    # 같은 사용자는 항상 같은 그룹 (결정적 분배)
```

| 구분 | Variant A | Variant B |
|------|-----------|-----------|
| Recall 순서 | 개인화 → 콘텐츠 → 세그먼트 | 세그먼트 → 콘텐츠 → 개인화 |
| 개인 가중치 | 원본 유지 | 0.7배 감소 |
| 세그먼트 가중치 | 원본 유지 | 1.4배 증가 |
| 목적 | 개인화 우선 | 인기도 우선 |

두 Variant 모두 Thompson Sampling이 동일하게 적용되어, A/B 테스트와 밴딧 탐색이 독립적으로 작동한다.

---

## 10. 파일 구조

```
# Backend (Java) — 피드백 수집, BanditStat 관리
backend/src/main/java/com/dailylog/api/
├── domains/recommendation/
│   ├── domain/model/
│   │   ├── BanditStat.java                    # 밴딧 상태 모델 (alpha, beta)
│   │   ├── Recommendation.java                # 추천 기록
│   │   └── RecommendationFeedback.java        # 피드백 기록
│   ├── application/
│   │   ├── service/FeedbackService.java       # ★ 핵심: 밴딧 샘플링 + 피드백 업데이트
│   │   └── port/out/BanditStatPort.java       # 밴딧 DB 포트
│   └── adapter/out/persistence/
│       └── BanditStatMapper.java              # MyBatis 매퍼
├── resources/
│   ├── mapper/recommendation/
│   │   └── BanditStatMapper.xml               # SQL 매핑
│   └── db/migration/
│       ├── V1__init_schema.sql                # bandit_stats 테이블 생성
│       └── V11__seed_bandit_stats_...sql      # 초기 시딩

# AI Server (Python) — 추천 파이프라인, Thompson Sampling
ai_server/recsys/
├── pipeline.py          # ★ 핵심: Recall → Rank → Thompson Sampling
├── catalog.py           # 활동 카탈로그 (36개 활동, 6축)
├── bigdata.py           # 이벤트 집계, 가중치 학습
├── ab.py                # A/B 테스트 분기
└── offline_train.py     # 오프라인 협업 필터링
```

---

## 11. 설정 및 환경변수

| 환경변수 | 기본값 | 설명 |
|----------|--------|------|
| `BANDIT_BLEND` | `0.3` | Thompson Sampling 블렌딩 비율 (0.0=탐색 없음, 1.0=전부 탐색) |
| `REDIS_URL` | (없음) | 이벤트 저장소. 없으면 로컬 ndjson 폴백 |
| `TRAIN_CRON_HOURS` | `24` | 랭킹 가중치 재학습 주기 |

| 상수 (Java) | 값 | 위치 |
|--------------|-----|------|
| `SUCCESS_SCORE_THRESHOLD` | 7 | FeedbackService — 7점 이상이면 성공 |
| 밴딧 가중치 | 0.35 | pickFinalActivity — 전체 점수의 35% |
| 다양성 감점 (같은 활동) | -0.30 | pickFinalActivity |
| 다양성 감점 (같은 카테고리) | -0.15 | pickFinalActivity |

---

## 12. 쉬운 비유로 이해하기

### Thompson Sampling을 맛집 탐색으로 비유하면

당신이 **새로운 동네로 이사**를 왔다고 하자. 점심마다 어디서 먹을지 골라야 한다. 식당이 6개 있다.

---

**1주차 — 초기 상태 (Cold Start)**

6개 식당에 대해 아는 게 거의 없다. 하지만 리뷰 사이트에서 대략적인 평판은 본다.

```
A식당: 리뷰 많고 평점 높음  → alpha=4, beta=2  "아마 맛있을걸" (확신 있는 긍정)
B식당: 리뷰 보통           → alpha=3, beta=2  "괜찮을 듯" (보통)
C식당: 리뷰 거의 없음       → alpha=2, beta=2  "모르겠다" (불확실)
```

Thompson Sampling은 각 식당의 "맛있을 확률"을 **추첨**한다:
- A식당: 0.55 ~ 0.85 사이에서 주로 뽑힘 (분포가 좁고 높음)
- C식당: 0.15 ~ 0.85 사이에서 뽑힘 (분포가 넓음 → 가끔 높은 값이 나옴!)

→ A식당이 대부분 선택되지만, C식당도 **가끔** 선택되어 시도해볼 기회를 얻는다.

---

**2주차 — 학습 진행**

A식당을 5번 가서 4번 맛있었다. C식당을 2번 가서 2번 다 맛있었다!

```
A식당: alpha=8, beta=3  → 기대 성공률 73%, 분포 좁음 (잘 아는 맛집)
C식당: alpha=4, beta=2  → 기대 성공률 67%, 분포 아직 넓음 (아직 확신은 부족)
```

→ C식당은 아직 데이터가 적어서 분포가 넓다. 높은 값이 뽑히면 A식당을 이길 수도 있다.
→ 그래서 **몇 번 더 가보게 되고**, 정말 맛집이면 alpha가 계속 올라간다.

---

**한 달 후 — 수렴**

```
A식당: alpha=15, beta=5  → 75%, 분포 매우 좁음 (확정 맛집)
C식당: alpha=12, beta=3  → 80%, 분포 좁음 (숨은 맛집 발굴 성공!)
D식당: alpha=3, beta=10  → 23%, 분포 좁음 (확정 별로)
```

→ C식당이 실은 A보다 더 맛있었다! 탐색 덕분에 발견했다.
→ D식당은 여러 번 가봤지만 계속 별로였으므로 더 이상 선택되지 않는다.
→ 이제 알고리즘은 높은 확신을 가지고 C > A > B > ... 순서로 추천한다.

---

### DailyLog에 적용하면

```
[식당 = 추천 활동 36개 (6개 축 x 6개 활동)]
[점심 선택 = 매일 하나의 활동 추천]
[맛있었다 = 사용자 평점 7점 이상 + 투두 완료 + 웰니스 향상]
[맛없었다 = 평점 7점 미만 + 투두 거절/미완료]

매일의 추천이 곧 "어느 식당에 갈까?"를 정하는 것이다.
```

**구체적인 예시:**

> 사용자 A의 AXIS_PHYSICAL(신체) 축이 가장 낮다.
>
> 밴딧이 6개 신체 활동 중 하나를 고른다:
> - "스트레칭" (alpha=8, beta=2) → 자주 추천되고 반응 좋았음
> - "줄넘기" (alpha=2, beta=2) → 아직 한 번도 추천 안 됨
>
> Thompson Sampling으로 추첨:
> - 스트레칭: 0.78 뽑힘
> - 줄넘기: 0.83 뽑힘 ← 불확실한 활동에서 높은 값이 나옴!
>
> → **줄넘기가 탐색적으로 추천됨** ("새로운 반응을 탐색하기 위해 줄넘기를 추천합니다.")
>
> 사용자가 줄넘기를 하고 8점 평가 + 웰니스 향상:
> - 줄넘기: alpha=2→5, beta=2 유지
> → 다음에 줄넘기가 추천될 확률이 크게 올라감
>
> 반대로 줄넘기를 거절(rejected)했다면:
> - 줄넘기: alpha=2 유지, beta=2→2.3 (약한 부정)
> → 다음에 줄넘기가 추천될 확률이 약간 내려감

이것이 DailyLog의 밴딧 알고리즘이 **"매일 더 나은 추천"** 을 만들어가는 방식이다. 확실히 좋은 활동은 자주 추천하되, 아직 모르는 활동도 가끔 시도해서 **숨은 보석**을 찾아낸다.
