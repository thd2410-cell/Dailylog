# DailyLog API 명세

Base URL: `http://localhost:8080`

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 공통

### 인증
- 기본적으로 `Authorization: Bearer {JWT_TOKEN}` 헤더가 필요합니다.
- 공개 API: `/auth/register`, `/auth/login`, `/auth/refresh`

### 공통 응답 형식
```json
{
  "success": true,
  "data": {},
  "error": null
}
```

### 공통 에러 형식
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "SYS_003",
    "message": "Invalid input"
  }
}
```

## 1. Auth (`/auth`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/auth/register` | 회원가입 | X |
| POST | `/auth/login` | 로그인 | X |
| POST | `/auth/logout` | 로그아웃 | O |
| GET | `/auth/profile` | 프로필 조회 | O |
| PUT | `/auth/profile` | 프로필 수정 | O |
| POST | `/auth/onboarding` | 온보딩 정보 저장 | O |
| PUT | `/auth/change-password` | 비밀번호 변경 | O |
| DELETE | `/auth/account` | 회원 탈퇴 | O |

## 2. Checkin (`/checkin`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/checkin/start` | 체크인 세션 시작 또는 재개 | O |
| GET | `/checkin/next?sessionId={id}` | 다음 질문 조회 | O |
| POST | `/checkin/answer` | 답변 저장 | O |
| POST | `/checkin/finish` | 체크인 종료, 일기/인사이트 생성 | O |
| GET | `/checkin/yesterday-todos` | 전날 Todo 조회 | O |

### POST /checkin/finish
```json
// Request
{ "sessionId": 1 }
```

```json
// Response
{
  "diaryId": 10,
  "title": "오늘 하루를 돌아보며",
  "body": "오늘은 ...",
  "tags": ["회고", "기록"]
}
```

> 체크인 종료 시 일기와 인사이트가 생성되고, 오늘 추천 1건도 함께 생성됩니다.

## 3. Diary (`/diary`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/diary/entry/today` | 오늘 일기 조회 | O |
| GET | `/diary/entries/{entryId}` | 일기 상세 조회 | O |
| PUT | `/diary/entries/{entryId}` | 일기 수정 | O |
| GET | `/diary/entries/{entryId}/photos` | 사진 목록 조회 | O |
| POST | `/diary/entries/{entryId}/photos` | 사진 업로드 | O |
| DELETE | `/diary/entries/{entryId}/photos/{photoId}` | 사진 삭제 | O |

## 4. Calendar (`/calendar`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/calendar?month=YYYY-MM` | 월간 요약 조회 | O |
| GET | `/calendar/day?date=YYYY-MM-DD` | 일간 상세 조회 | O |
| GET | `/calendar/events?date=\|from=&to=` | Todo 목록 조회 | O |
| POST | `/calendar/events` | Todo 생성 | O |
| PUT | `/calendar/events/{todoId}` | Todo 수정 | O |
| DELETE | `/calendar/events/{todoId}` | Todo 삭제 | O |

## 5. Recommendation (`/feedback`)

현재 recommendation 정책은 다음과 같습니다.

- 추천은 체크인 종료 후 일기 생성이 완료되면 하루 1건 생성됩니다.
- `GET /feedback/today`는 오늘 추천 1건만 조회합니다.
- 별점 평가는 다음날 오전 5시, 한국 시간 기준으로 전날 추천 1건에 대해서만 가능합니다.
- 별점은 1~10점이며, 한 번 저장하면 수정할 수 없습니다.
- 별점이 저장되면 평가 완료로 간주됩니다.

| Method | URI | 설명 | 인증 | 비고 |
|--------|-----|------|------|------|
| GET | `/feedback/today?dateLocal=YYYY-MM-DD` | 오늘 추천 1건 조회 | O | 추천이 없으면 `data: null` |
| GET | `/feedback/pending` | 전날 추천 평가 대기 여부 조회 | O | 오전 5시, 한국 시간 기준 |
| POST | `/feedback/rate` | 전날 추천 별점 평가 | O | 1~10점, 1회만 가능 |

### GET /feedback/today
```json
// Response
{
  "recId": 21,
  "activityId": 5,
  "title": "가벼운 스트레칭",
  "description": "5분 동안 목과 어깨를 풀어보세요.",
  "selectedAxis": "vitality",
  "reasonText": "오늘의 부족 축을 보완하기 위해 가벼운 스트레칭을 추천합니다."
}
```

```json
// 추천이 아직 없는 경우
null
```

### GET /feedback/pending
```json
// Response - 전날 추천 평가 필요
{
  "pending": true,
  "yesterdayRecId": 21
}
```

```json
// Response - 평가 완료 또는 전날 추천 없음
{
  "pending": false,
  "yesterdayRecId": null
}
```

### POST /feedback/rate
```json
// Request
{
  "recId": 21,
  "score": 8
}
```

```json
// Response
{ "ok": true }
```

별점 반영 규칙:
- 점수 범위: `1~10`
- 대상: 전날 추천 1건
- 재평가: 불가
- 성공 판정: `7점 이상`

## 6. Insight (`/insight`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/insight/graph?range=week\|month` | 감정/상태 시계열 그래프 조회 | O |

### GET /insight/graph?range=week
```json
// Response
{
  "entries": [
    {
      "date": "2026-03-11",
      "ekmanEmotions": {
        "joy": 0.6,
        "sadness": 0.2,
        "neutral": 0.3
      },
      "wellnessScores": {
        "vitality": 4.2,
        "stability": 6.1,
        "ease": 5.0
      }
    }
  ]
}
```

## 7. Events (`/events`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/events/bulk` | 이벤트 일괄 수집 스텁 | O |
