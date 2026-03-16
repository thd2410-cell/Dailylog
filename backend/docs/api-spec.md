# DailyLog API 명세서

Base URL: `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui.html`

## 공통

### 인증
- `Authorization: Bearer {JWT_TOKEN}` 헤더 필요
- 공개 엔드포인트: `/auth/register`, `/auth/login`, `/auth/refresh`

### 응답 형식
```json
{
  "success": true,
  "data": { ... },
  "error": null
}
```

### 에러 응답
```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "AUTH_001",
    "message": "Invalid credentials"
  }
}
```

### 에러 코드

| 코드 | 메시지 | HTTP |
|------|--------|------|
| AUTH_001 | Invalid credentials | 401 |
| AUTH_002 | Username already exists | 409 |
| AUTH_005 | Invalid password | 401 |
| USER_001 | User not found | 404 |
| USER_002 | User already exists | 409 |
| USER_003 | User disabled | 403 |
| CHECKIN_001 | Session not found | 404 |
| CHECKIN_002 | Session already completed | 400 |
| CHECKIN_003 | Daily checkin limit exceeded | 429 |
| DIARY_001 | Diary not found | 404 |
| REC_001 | Recommendation not found | 404 |
| SYS_002 | Rate limit exceeded | 429 |
| SYS_003 | Invalid input | 400 |

---

## 1. Auth (`/auth`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/auth/register` | 회원가입 | X |
| POST | `/auth/login` | 로그인 | X |
| POST | `/auth/logout` | 로그아웃 | O |
| GET | `/auth/profile` | 프로필 조회 | O |
| PUT | `/auth/profile` | 프로필 수정 | O |
| POST | `/auth/onboarding` | 온보딩 (목적·관심사 저장) | O |
| PUT | `/auth/change-password` | 비밀번호 변경 | O |
| DELETE | `/auth/account` | 회원탈퇴 (소프트 딜리트) | O |

### POST /auth/register
```json
// Request
{
  "email": "user@example.com",
  "username": "user1",
  "password": "pass123",
  "nickname": "닉네임",
  "name": "홍길동",
  "birthDate": "1995-03-15",
  "gender": "GENDER_MALE",
  "job": "개발자",
  "region": "서울"
}
// Response 201
{ "userId": "uuid", "username": "user1" }
```

### POST /auth/login
```json
// Request
{ "email": "user@example.com", "password": "pass123" }
// Response
{
  "accessToken": "jwt.access.token",
  "refreshToken": "jwt.refresh.token",
  "userId": "uuid",
  "onboardingDone": false
}
```

### GET /auth/profile
```json
// Response
{
  "userId": "uuid",
  "email": "user@example.com",
  "username": "user1",
  "nickname": "닉네임",
  "name": "홍길동",
  "gender": "GENDER_MALE",
  "job": "개발자",
  "region": "서울",
  "purposes": [
    { "codeId": "PURPOSE_EMOTION", "groupCode": "PURPOSE", "codeName": "감정 기록", "sortOrder": 1, "isUse": true }
  ],
  "interests": [
    { "codeId": "INTEREST_EXERCISE", "groupCode": "INTEREST", "codeName": "운동", "sortOrder": 1, "isUse": true }
  ]
}
```

### PUT /auth/profile
```json
// Request
{ "nickname": "새닉네임", "name": "홍길동", "gender": "GENDER_MALE", "job": "디자이너", "region": "부산" }
// Response
{ "ok": true }
```

### POST /auth/onboarding
```json
// Request
{
  "purposeCodeIds": ["PURPOSE_EMOTION", "PURPOSE_HEALTH"],
  "interestCodeIds": ["INTEREST_EXERCISE", "INTEREST_READING"]
}
// Response
{ "ok": true }
```

### PUT /auth/change-password
```json
// Request
{ "currentPassword": "oldPass", "newPassword": "newPass" }
// Response
{ "ok": true }
```

### POST /auth/logout · DELETE /auth/account
```json
// Response
{ "ok": true }
```

---

## 2. Checkin (`/checkin`)

| Method | URI | 설명 | 인증 | Rate Limit |
|--------|-----|------|------|------------|
| POST | `/checkin/start` | 체크인 세션 시작/재개 | O | - |
| GET | `/checkin/next?sessionId={id}` | 다음 AI 질문 요청 | O | 20/일 |
| POST | `/checkin/answer` | 답변 제출 | O | - |
| POST | `/checkin/finish` | 체크인 완료 및 일기 생성 | O | 3/일 |
| GET | `/checkin/yesterday-todos` | 전일 투두 조회 | O | - |

### POST /checkin/start
```json
// Request (body 생략 가능 — 기본값 오늘)
{ "dateLocal": "2026-03-17" }
// Response
{
  "sessionId": 1,
  "sessionDate": "2026-03-17",
  "status": "active",
  "turnCount": 0,
  "turnLimit": 7
}
```
> `status`: `active` | `finished` | `generated`

### GET /checkin/next?sessionId=1
```json
// Response
{
  "question": "오늘 하루 중 가장 기억에 남는 일은 무엇이었나요?",
  "slot": "event"
}
```

### POST /checkin/answer
```json
// Request
{ "sessionId": 1, "slot": "event", "content": "오늘 프로젝트 발표를 했어요" }
// Response
{
  "nextSlot": "emotion",
  "slotStatus": { "event": "filled" },
  "filledSlots": 1,
  "sessionCompleted": false
}
```
> 슬롯: `event`, `emotion`, `cause`, `highlight`, `challenge`, `tomorrow`, `reflection`

### POST /checkin/finish
```json
// Request
{ "sessionId": 1 }
// Response
{
  "diaryId": 1,
  "title": "프로젝트 발표의 날",
  "body": "오늘은 프로젝트 발표를 했다...",
  "tags": ["발표", "성취", "긴장"]
}
```
> 최소 5슬롯 필수. Diary + DailyInsight + TodoItem(선택) 자동 생성.

### GET /checkin/yesterday-todos
```json
// Response
{
  "todos": [
    { "todoId": 1, "content": "아침 운동하기", "dueDate": "2026-03-17T00:00:00" }
  ]
}
```

---

## 3. Diary (`/diary`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/diary/entry/today` | 오늘 일기 조회 | O |
| GET | `/diary/entries/{entryId}` | 일기 상세 조회 | O |
| PUT | `/diary/entries/{entryId}` | 일기 수정 (제목/본문) | O |
| GET | `/diary/entries/{entryId}/photos` | 사진 목록 조회 | O |
| POST | `/diary/entries/{entryId}/photos` | 사진 업로드 (multipart) | O |
| DELETE | `/diary/entries/{entryId}/photos/{photoId}` | 사진 삭제 | O |

### GET /diary/entry/today
```json
// Response (일기 없으면 data: null)
{
  "diaryId": 1,
  "sessionId": 1,
  "title": "프로젝트 발표의 날",
  "body": "오늘은 프로젝트 발표를 했다...",
  "tags": ["발표", "성취"],
  "highlights": ["팀원들의 호응이 좋았다"],
  "challenges": ["시간 배분이 어려웠다"],
  "createdAt": "2026-03-17T15:30:00",
  "updatedAt": null
}
```

### PUT /diary/entries/{entryId}
```json
// Request
{ "title": "수정된 제목", "body": "수정된 본문" }
// Response
{ "ok": true }
```

### POST /diary/entries/{entryId}/photos
```
Content-Type: multipart/form-data
Part: file (이미지 파일)
```
```json
// Response
{
  "photoId": 1,
  "imageUrl": "http://localhost:8080/uploads/uuid_photo.jpg",
  "displayOrder": 1,
  "width": null,
  "height": null,
  "fileSize": 204800
}
```

---

## 4. Calendar (`/calendar`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/calendar?month=YYYY-MM` | 월간 요약 | O |
| GET | `/calendar/day?date=YYYY-MM-DD` | 일별 상세 | O |
| GET | `/calendar/events?date=\|from=&to=` | 투두 목록 조회 | O |
| POST | `/calendar/events` | 수동 투두 생성 | O |
| PUT | `/calendar/events/{todoId}` | 투두 수정 | O |
| DELETE | `/calendar/events/{todoId}` | 투두 삭제 | O |

### GET /calendar?month=2026-03
```json
// Response
{
  "days": [
    {
      "date": "2026-03-17",
      "hasDiary": true,
      "title": "프로젝트 발표의 날",
      "dominantEmotion": "joy",
      "wellnessScores": {
        "AXIS_PHYSICAL": 7.5,
        "AXIS_EMOTIONAL": 8.0,
        "AXIS_SOCIAL": 6.5,
        "AXIS_INTELLECTUAL": 8.5,
        "AXIS_SPIRITUAL": 7.0,
        "AXIS_OCCUPATIONAL": 9.0
      }
    }
  ]
}
```

### GET /calendar/day?date=2026-03-17
```json
// Response
{
  "date": "2026-03-17",
  "diary": { "diaryId": 1, "sessionId": 1, "title": "...", "body": "...", "tags": [], "highlights": [], "challenges": [] },
  "photos": [{ "photoId": 1, "imageUrl": "...", "displayOrder": 1 }],
  "todos": [{ "todoId": 1, "content": "아침 운동", "dueDate": "2026-03-18T00:00:00" }],
  "wellnessScores": { "AXIS_PHYSICAL": 7.5, "AXIS_EMOTIONAL": 8.0 },
  "ekmanEmotions": { "joy": 0.7, "sadness": 0.1 }
}
```

### POST /calendar/events
```json
// Request
{ "content": "팀 회의 준비", "dueDate": "2026-03-18" }
// Response
{ "todoId": 2, "userId": "uuid", "content": "팀 회의 준비", "dueDate": "2026-03-18T00:00:00" }
```

### PUT /calendar/events/{todoId}
```json
// Request
{ "content": "수정된 투두", "dueDate": "2026-03-19" }
// Response
{ "ok": true }
```

---

## 5. Recommendation (`/feedback`)

| Method | URI | 설명 | 인증 | Rate Limit |
|--------|-----|------|------|------------|
| GET | `/feedback/today?dateLocal=YYYY-MM-DD` | 오늘의 추천 활동 3개 | O | 10/일 |
| POST | `/feedback/rate` | 추천 평가 (1~5점) | O | - |
| POST | `/feedback/complete` | 활동 완료 표시 | O | - |

### GET /feedback/today
```json
// Response (Redis 1시간 캐싱)
{
  "selectedAxis": "AXIS_PHYSICAL",
  "insightText": "최근 신체 건강 점수가 낮습니다. 가벼운 운동을 추천합니다.",
  "recommendations": [
    { "recId": 1, "activityId": 2, "title": "산책하기", "description": "동네 한 바퀴 15분 걷기", "targetAxis": "AXIS_PHYSICAL" },
    { "recId": 2, "activityId": 5, "title": "간단한 운동", "description": "스쿼트·플랭크 등 맨몸 운동 10분", "targetAxis": "AXIS_PHYSICAL" },
    { "recId": 3, "activityId": 1, "title": "가벼운 스트레칭", "description": "5분간 전신 스트레칭으로 몸 풀기", "targetAxis": "AXIS_PHYSICAL" }
  ]
}
```
> Thompson Sampling (Beta-Bernoulli) 알고리즘으로 최적 활동 선택

### POST /feedback/rate
```json
// Request
{ "recId": 1, "score": 4 }
// Response
{ "ok": true }
```
> score >= 4 → success, score <= 2 → failure

### POST /feedback/complete
```json
// Request
{ "recId": 1 }
// Response
{ "ok": true }
```

---

## 6. Insight (`/insight`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/insight/graph?range=week\|month` | 웰니스 시계열 그래프 | O |

### GET /insight/graph?range=week
```json
// Response
{
  "entries": [
    {
      "date": "2026-03-11",
      "ekmanEmotions": { "joy": 0.6, "sadness": 0.2, "anger": 0.05, "fear": 0.05, "disgust": 0.02, "surprise": 0.08 },
      "wellnessScores": { "AXIS_PHYSICAL": 7.0, "AXIS_EMOTIONAL": 6.5, "AXIS_SOCIAL": 8.0, "AXIS_INTELLECTUAL": 7.5, "AXIS_SPIRITUAL": 6.0, "AXIS_OCCUPATIONAL": 7.0 }
    }
  ]
}
```
> `range=week` → 최근 7일, `range=month` → 최근 30일

---

## 7. Events (`/events`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/events/bulk` | 벌크 이벤트 수집 (스텁) | O |

### POST /events/bulk
```json
// Request
[{ "type": "app_open", "timestamp": "2026-03-17T09:00:00Z" }]
// Response
{ "inserted": 0, "skipped": 1 }
```
