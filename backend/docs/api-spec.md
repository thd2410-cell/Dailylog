# DailyLog API 명세

Base URL: `http://localhost:8080`

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 공통

### 인증
- 기본적으로 `Authorization: Bearer {JWT_TOKEN}` 헤더가 필요합니다.
- 공개 API: `/auth/register`, `/auth/login`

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
| POST | `/checkin/answer` | 답변 제출 | O |
| POST | `/checkin/finish` | 체크인 종료, 일기/인사이트/추천 생성 | O |
| POST | `/checkin/todos/{todoId}/decision` | 추출 일정 등록 여부 저장 | O |

### POST /checkin/finish
```json
// Request
{ "sessionId": 1 }
```

```json
// Response
{
  "diaryId": 10,
  "title": "긴장 속에서도 잘 마무리한 하루",
  "body": "오늘은 ...",
  "tags": ["발표", "성취"],
  "extractedTodo": {
    "todoId": 3,
    "content": "병원 예약",
    "dueDate": "2026-03-19T14:00:00",
    "status": "pending"
  }
}
```

설명:
- 체크인 종료 시 실제 답변을 기준으로 AI 일기를 생성합니다.
- 일기, 인사이트, 추천 1건을 함께 생성합니다.
- 대화에서 일정과 시간이 추출되면 `todo_items`에 `pending` 상태로 저장하고 응답에 함께 내려줍니다.

### POST /checkin/todos/{todoId}/decision
```json
// Request
{
  "registered": true
}
```

```json
// Response
{ "ok": true }
```

설명:
- `registered=true` 이면 `todo_items.status = accepted`
- `registered=false` 이면 `todo_items.status = rejected`
- 이 데이터는 일정 등록 여부 학습용 로그로 사용합니다.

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

캘린더 프로바이더 일정 등록은 프론트가 직접 처리합니다.  
백엔드는 일기와 인사이트를 날짜 기준으로 조회하는 역할만 담당합니다.

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/calendar?month=YYYY-MM` | 월간 요약 조회 | O |
| GET | `/calendar/day?date=YYYY-MM-DD` | 일별 상세 조회 | O |

## 5. Recommendation (`/feedback`)

현재 recommendation 정책은 다음과 같습니다.

- 추천은 체크인 종료 후 일기 생성이 완료되면 하루 1건 생성됩니다.
- `GET /feedback/today`는 오늘 추천 1건만 조회합니다.
- 별점 평가는 한국 시간 오전 5시 기준 전날 추천 1건에 대해서만 가능합니다.
- 별점은 `1~10`점이며 한 번만 입력할 수 있습니다.
- 별점 입력이 완료되면 평가 완료로 간주합니다.

| Method | URI | 설명 | 인증 | 비고 |
|--------|-----|------|------|------|
| GET | `/feedback/today?dateLocal=YYYY-MM-DD` | 오늘 추천 1건 조회 | O | 추천이 없으면 `data: null` |
| GET | `/feedback/pending` | 전날 추천 평가 대기 여부 조회 | O | 오전 5시 기준 |
| POST | `/feedback/rate` | 전날 추천 별점 평가 | O | `1~10`, 1회만 가능 |

### GET /feedback/today
```json
// Response
{
  "recId": 21,
  "activityId": 5,
  "title": "가벼운 스트레칭",
  "description": "5분 동안 목과 어깨를 풀어보세요.",
  "selectedAxis": "AXIS_PHYSICAL",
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
        "AXIS_PHYSICAL": 4.2,
        "AXIS_EMOTIONAL": 6.1,
        "AXIS_SPIRITUAL": 5.0
      }
    }
  ]
}
```

## 7. Events (`/events`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/events/bulk` | 이벤트 수집 스텁 | O |

