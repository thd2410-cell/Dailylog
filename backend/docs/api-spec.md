# DailyLog API 명세서

Base URL: `http://localhost:8080`

## 공통

### 인증
- `Authorization: Bearer {JWT_TOKEN}` 헤더 필요
- 공개 엔드포인트: `/auth/register`, `/auth/login`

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

---

## 1. Auth (`/auth`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/auth/register` | 회원가입 | X |
| POST | `/auth/login` | 로그인 | X |
| POST | `/auth/logout` | 로그아웃 | O |
| DELETE | `/auth/account` | 회원탈퇴 | O |
| GET | `/auth/profile` | 프로필 조회 | O |
| PUT | `/auth/profile` | 프로필 수정 | O |
| POST | `/auth/onboarding` | 온보딩 (관심사/목적 설정) | O |
| PUT | `/auth/change-password` | 비밀번호 변경 | O |

### POST /auth/register
```json
// Request
{ "username": "user1", "password": "pass123", "nickname": "닉네임" }
// Response
{ "userId": "uuid", "username": "user1" }
```

### POST /auth/login
```json
// Request
{ "username": "user1", "password": "pass123" }
// Response
{ "token": "jwt.token.here", "userId": "uuid" }
```

### POST /auth/onboarding
```json
// Request
{ "purposeCodeIds": [1, 2], "interestCodeIds": [3, 5, 7] }
```

---

## 2. Checkin (`/checkin`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/checkin/start` | 체크인 시작 | O |
| GET | `/checkin/next?sessionId={id}` | 다음 질문 요청 | O |
| POST | `/checkin/answer` | 답변 제출 | O |
| POST | `/checkin/finish` | 체크인 완료 | O |
| GET | `/checkin/yesterday-todos` | 전일 할일 조회 | O |

### POST /checkin/start
```json
// Response
{ "sessionId": "uuid", "sessionDate": "2026-03-16", "firstQuestion": "오늘 하루 어떠셨나요?" }
```

### POST /checkin/answer
```json
// Request
{ "sessionId": "uuid", "content": "오늘 프로젝트 발표를 했어요" }
// Response
{ "nextQuestion": "발표는 어떻게 진행됐나요?", "currentSlot": "event", "filledSlots": 1 }
```

### POST /checkin/finish
```json
// Request
{ "sessionId": "uuid" }
// Response
{ "diaryId": 1, "title": "프로젝트 발표의 날", "body": "...", "emotions": {...}, "wellnessScores": {...} }
```

---

## 3. Diary (`/diary`, `/calendar`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/diary/entry/today` | 오늘 일기 조회 | O |
| GET | `/diary/entries/{entryId}` | 일기 상세 조회 | O |
| PUT | `/diary/entries/{entryId}` | 일기 수정 | O |
| GET | `/diary/entries/{entryId}/photos` | 사진 목록 조회 | O |
| POST | `/diary/entries/{entryId}/photos` | 사진 업로드 (multipart) | O |
| DELETE | `/diary/entries/{entryId}/photos/{photoId}` | 사진 삭제 | O |
| GET | `/calendar?month=2026-03` | 월간 캘린더 | O |
| GET | `/calendar/day?date=2026-03-16` | 일간 조회 | O |
| GET | `/calendar/events?from=&to=` | 할일 목록 조회 | O |
| POST | `/calendar/events` | 할일 생성 | O |
| PUT | `/calendar/events/{todoId}` | 할일 수정 | O |
| DELETE | `/calendar/events/{todoId}` | 할일 삭제 | O |

---

## 4. Recommendation (`/feedback`, `/insight`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/feedback/today?dateLocal=2026-03-16` | 오늘의 추천 활동 | O |
| POST | `/feedback/rate` | 추천 평가 | O |
| POST | `/feedback/complete` | 활동 완료 | O |
| GET | `/insight/graph?range=week` | 인사이트 그래프 | O |

### POST /feedback/rate
```json
// Request
{ "recId": 1, "score": 4 }
```

### GET /insight/graph?range=week
```json
// Response
{
  "entries": [
    { "date": "2026-03-10", "ekmanEmotions": {"joy": 0.7}, "wellnessScores": {"sleep": 8} }
  ]
}
```
