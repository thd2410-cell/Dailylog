# 프론트-백엔드 호환성 분석 보고서

> 비교 대상: 안드로이드 (`refact/MO_snakecase`) vs 백엔드/AI 서버 (`develop`, `feat/embeding`)

---

## 1. finish 응답 구조 변경 — 깨짐 위험 (중요)

### 문제: tomorrowAction 위치 이동

**백엔드 변경**: `diary.tomorrowAction` → 최상위 `tomorrowAction`으로 이동, diary에서 제거됨

**프론트 파싱** (`JsonParsers.kt:74`):
```kotlin
tomorrowAction = firstField("diary")?.anyMap("tomorrow_action") ?: anyMap("tomorrow_action")
```

**분석**: fallback으로 최상위 `tomorrow_action`도 시도하므로 **파싱 자체는 동작함**. 하지만:

| 백엔드 필드 | 프론트가 읽는 키 | 호환 |
|-------------|-----------------|------|
| `tomorrowAction.content` | `schedule_content` | ❌ **키 이름 불일치** |
| `tomorrowAction.hasSchedule` | `has_schedule` | ⚠️ camelCase vs snake_case |
| `tomorrowAction.todoId` | `todo_id` | ⚠️ camelCase vs snake_case |

**영향받는 화면**:
- `DiaryResultScreen.kt:238-248` — `has_schedule`, `schedule_content` 키로 접근
- `CustomDiaryScreen.kt:1253-1263` — 동일
- `Screens.kt:761` — `schedule_content` 키로 접근

### 해결 방안

**옵션 A (백엔드 수정)**: `TomorrowActionData`의 JSON 직렬화를 snake_case로 통일하고, `content` → `schedule_content`로 변경

**옵션 B (프론트 수정)**: 파싱 시 `content`와 `schedule_content` 모두 시도
```kotlin
val content = tomorrowAction["content"]?.toString()
    ?: tomorrowAction["schedule_content"]?.toString()
```

**권장**: 옵션 B — 프론트에서 양쪽 키를 모두 시도하는 게 안전

---

## 2. recommendation → activityRecommendation 이름 변경 — 호환됨

**백엔드 변경**: `recommendation` → `activityRecommendation`

**프론트 파싱** (`JsonParsers.kt:79-83`):
```kotlin
recommendation = firstField(
    "activity_recommendation",
    "activityRecommendation",
    "recommendation",
)?.toRecommendationSummary()
```

**분석**: 3가지 필드명을 모두 시도하므로 **문제없음**. 다만 새 필드 `todoId`는 `RecommendationSummary`에 없어서 무시됨 (영향 없음).

---

## 3. RecommendationSummary에 todoId 필드 누락 — 영향 없음 (개선 권장)

**백엔드 변경**: `ActivityRecommendationData`에 `todoId` 필드 추가

**프론트 DTO** (`Dtos.kt:230-241`):
```kotlin
data class RecommendationSummary(
    val recId: Int = 0,
    val activityId: Int = 0,
    val title: String = "",
    val description: String = "",
    val selectedAxis: String = "",
    val reasonText: String = "",
    // todoId 없음
)
```

**분석**: Jackson의 `FAIL_ON_UNKNOWN_PROPERTIES = false` 설정으로 무시됨. 에러는 아니지만 프론트에서 추천 활동의 투두 ID를 사용하려면 필드 추가 필요.

---

## 4. todo_type 필드 — 프론트에서 미사용

**백엔드 변경**: `TodoItem`에 `todoType` 필드 추가 (`user_plan` / `activity_recommendation`)

**프론트**: 투두를 타입별로 구분하는 UI 없음. `CalendarEventRes`에도 `todoType` 필드 없음.

**영향**: 없음. 추후 "내 일정" vs "추천 활동" 구분 UI를 만들려면 DTO에 필드 추가 필요.

---

## 5. snake_case 직렬화 설정 — 주의 필요

**프론트** (`RetrofitProvider.kt`):
```kotlin
mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
```

Jackson이 자동으로 camelCase → snake_case 변환합니다. 즉:
- 백엔드가 `hasSchedule`로 보내면 → 프론트는 `has_schedule`로 읽음 ✅
- 백엔드가 `todoId`로 보내면 → 프론트는 `todo_id`로 읽음 ✅
- 백엔드가 `activityRecommendation`으로 보내면 → 프론트는 `activity_recommendation`으로 읽음 ✅

**결론**: Jackson SNAKE_CASE 전략 덕분에 camelCase 응답도 자동 변환됨. 대부분의 호환성 문제가 해소됨.

단, `tomorrowAction`의 내부 키 이름 변경(`schedule_content` → `content`)은 Jackson 전략과 무관하게 **직접 문자열로 접근**하므로 영향 있음.

---

## 6. 로컬 RAG 임베딩 차원 불일치 — 잠재적 문제

**프론트** (`LocalRagStore.kt`): Room DB에 임베딩을 JSON 배열로 저장하고 코사인 유사도 검색

**백엔드**: 임베딩 차원이 1024 → 768로 변경됨

**분석**: 프론트의 LocalRagStore는 백엔드 임베딩과 직접 연동하지 않음 (로컬 전용). 하지만 향후 서버에서 임베딩을 내려줄 때 차원이 달라지면 기존 로컬 데이터와 유사도 비교가 안 됨.

**현재 영향**: 없음 (독립 동작)
**향후 주의**: 서버 임베딩과 동기화하는 기능 추가 시 차원 확인 필요

---

## 7. checkin/next API — 호환됨

| 항목 | 프론트 | 백엔드 | 호환 |
|------|--------|--------|------|
| 파라미터명 | `session_id` (Query) | `session_id` (RequestParam) | ✅ |
| 응답 파싱 | `toNextQuestionRes()` | NextQuestion DTO | ✅ |

---

## 8. 네트워크 타임아웃 — 적절함

| 프론트 | 백엔드 (AI 서버 호출) | 비교 |
|--------|----------------------|------|
| connect: 10s | - | OK |
| read: 60s | checkinNext: 30s, diaryGenerate: 60s | ✅ 프론트가 더 넉넉 |
| write: 30s | - | OK |

---

## 요약: 수정 필요 항목

### 반드시 수정 (배포 전)

| # | 문제 | 위치 | 수정 방법 |
|---|------|------|-----------|
| 1 | `tomorrowAction` 내부 키 불일치: `content` vs `schedule_content` | `DiaryResultScreen.kt`, `CustomDiaryScreen.kt`, `Screens.kt` | 두 키 모두 시도하도록 수정 |

### 권장 수정 (기능 완성)

| # | 문제 | 위치 | 수정 방법 |
|---|------|------|-----------|
| 2 | `RecommendationSummary`에 `todoId` 없음 | `Dtos.kt` | 필드 추가 |
| 3 | `CalendarEventRes`에 `todoType` 없음 | `Dtos.kt` | 필드 추가 (UI 구분용) |
| 4 | `FinishRes`에 최상위 `tomorrowAction` 별도 파싱 없음 | `Dtos.kt`, `JsonParsers.kt` | `TomorrowActionData` DTO 추가 |

### 영향 없음 (확인 완료)

- recommendation 이름 변경 (`firstField` fallback으로 처리됨)
- snake_case 자동 변환 (Jackson 설정)
- 임베딩 차원 변경 (로컬 독립 동작)
- 네트워크 타임아웃 (충분함)
- checkin 플로우 API (변경 없음)
- feedback/rate API (변경 없음)
