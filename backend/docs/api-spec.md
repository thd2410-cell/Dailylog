# DailyLog API 명세

Base URL: `http://localhost:8080`

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## 공통

### 인증
- 기본적으로 `Authorization: Bearer {JWT_TOKEN}` 헤더가 필요합니다.
- 공개 API: `/auth/register`, `/auth/login`, `/auth/reissue`, `/auth/logout`, `/auth/password-reset/**`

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

### 에러 코드 목록

| 코드 | 메시지 | HTTP | 설명 |
|------|--------|------|------|
| AUTH_001 | Invalid credentials | 401 | 인증 실패 |
| AUTH_002 | Username already exists | 409 | 중복 아이디 |
| AUTH_003 | Token expired | 401 | 토큰 만료 |
| AUTH_005 | Invalid password | 401 | 비밀번호 불일치 |
| AUTH_006 | 인증코드가 일치하지 않습니다 | 401 | 비밀번호 재설정 인증코드 오류 |
| AUTH_007 | 비밀번호 재설정 토큰이 일치하지 않습니다 | 401 | 재설정 토큰 오류 |
| JWT_001 | 유효하지 않은 JWT 토큰입니다 | 401 | JWT 검증 실패 |
| JWT_002 | 만료된 JWT 토큰입니다 | 401 | JWT 만료 |
| USER_001 | User not found | 404 | 유저 없음 |
| USER_002 | User already exists | 409 | 유저 중복 |
| USER_005 | 새로운 비밀번호가 현재 비밀번호와 같습니다 | 400 | 동일 비밀번호 변경 시도 |
| CHECKIN_001 | Session not found | 404 | 세션 없음 |
| CHECKIN_002 | Session already completed | 400 | 이미 완료된 세션 |
| CHECKIN_003 | Daily checkin limit exceeded | 429 | 체크인 제한 초과 |
| DIARY_001 | Diary not found | 404 | 일기 없음 |
| REC_001 | Recommendation not found | 404 | 추천 없음 |
| SYS_001 | Internal server error | 500 | 서버 내부 오류 |
| SYS_002 | Rate limit exceeded | 429 | 요청 제한 초과 |
| SYS_003 | Invalid input | 400 | 잘못된 입력 |

---

## 1. Auth (`/auth`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/auth/register` | 회원가입 (자동 로그인 포함) | X |
| POST | `/auth/login` | 로그인 | X |
| POST | `/auth/logout` | 로그아웃 | X |
| POST | `/auth/reissue` | 토큰 재발급 | X |
| GET | `/auth/profile` | 프로필 조회 | O |
| PUT | `/auth/profile` | 프로필 수정 | O |
| POST | `/auth/onboarding` | 온보딩 정보 저장 | O |
| PUT | `/auth/change-password` | 비밀번호 변경 | O |
| DELETE | `/auth/account` | 회원 탈퇴 (소프트 딜리트) | O |
| POST | `/auth/password-reset/request` | 비밀번호 재설정 인증번호 발송 | X |
| POST | `/auth/password-reset/verify` | 인증번호 검증 | X |
| PATCH | `/auth/password-reset/confirm` | 새 비밀번호 설정 | X |

### POST /auth/register
```json
// Request
{
  "email": "test@test.com",
  "username": "testuser",
  "password": "password123",
  "nickname": "테스터",
  "birthDate": "1999-12-12",
  "gender": "man",
  "job": "개발자",
  "region": "서울"
}
```
```json
// Response (201)
{
  "userId": "uuid",
  "username": "testuser",
  "accessToken": "jwt...",
  "refreshToken": "jwt...",
  "nickname": "테스터"
}
```
> 회원가입 성공 시 JWT 토큰이 함께 발급되어 별도 로그인 없이 바로 사용 가능합니다.

### POST /auth/login
```json
// Request
{ "username": "testuser", "password": "password123" }
```
```json
// Response
{
  "accessToken": "jwt...",
  "refreshToken": "jwt...",
  "userId": "uuid",
  "nickname": "테스터",
  "onboardingDone": false
}
```

### POST /auth/reissue
```json
// Request
{ "refreshToken": "jwt..." }
```
```json
// Response
{ "accessToken": "jwt...", "refreshToken": "jwt..." }
```

### POST /auth/onboarding
```json
// Request
{
  "purposeCodeIds": ["PURPOSE_STEADY"],
  "interestCodeIds": ["INTEREST_RUNNING", "INTEREST_READING", "INTEREST_TECH"]
}
```
```json
// Response
{ "ok": true }
```

### PUT /auth/change-password
```json
// Request
{ "currentPassword": "old123", "newPassword": "new456" }
```
```json
// Response
{ "ok": true }
```
> 새 비밀번호가 현재 비밀번호와 같으면 `USER_005` 에러 반환

### POST /auth/password-reset/request
```json
// Request
{ "email": "test@test.com" }
```
```json
// Response
{ "message": "입력하신 이메일로 인증코드를 발송했습니다." }
```

### POST /auth/password-reset/verify
```json
// Request
{ "email": "test@test.com", "verifyingCode": "123456" }
```
```json
// Response
{ "resetToken": "abc123def456..." }
```

### PATCH /auth/password-reset/confirm
```json
// Request
{ "email": "test@test.com", "resetToken": "abc123def456...", "newPassword": "newpass789" }
```
```json
// Response
{ "message": "비밀번호 재설정 완료" }
```

### GET /auth/profile
```json
// Response
{
  "userId": "uuid",
  "email": "test@test.com",
  "username": "testuser",
  "nickname": "테스터",
  "gender": "man",
  "birthDate": "1999-12-12",
  "job": "개발자",
  "region": "서울",
  "createdAt": "2026-03-23T09:00:00",
  "purposes": ["꾸준히 일기 써보기"],
  "interests": ["러닝", "독서", "테크"]
}
```

---

## 2. Checkin (`/checkin`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/checkin/start` | 체크인 세션 시작 또는 재개 | O |
| GET | `/checkin/next?sessionId={uuid}` | 다음 AI 질문 조회 | O |
| POST | `/checkin/answer` | 답변 제출 | O |
| POST | `/checkin/finish` | 체크인 종료, 일기/인사이트/추천 생성 | O |
| GET | `/checkin/yesterday-todos` | 어제 추출 일정 조회 | O |
| POST | `/checkin/todos/{todoId}/decision` | 추출 일정 등록 여부 저장 | O |

### POST /checkin/start
```json
// Request (body 선택)
{ "dateLocal": "2026-03-23" }
```
```json
// Response
{
  "sessionId": "uuid",
  "entryId": null,
  "sessionDate": "2026-03-23",
  "status": "active",
  "turnCount": 0,
  "turnLimit": 7
}
```
> `status`값: `active`(진행중), `finished`(대화완료), `generated`(일기생성완료)

### GET /checkin/next
```json
// Response
{
  "type": "text",
  "slot": "emotion",
  "question": "오늘 어떤 감정이 가장 강하게 들었어?",
  "inputType": null,
  "choices": null,
  "scale": null,
  "reason": null,
  "modelVersion": null
}
```

### POST /checkin/answer
```json
// Request
{
  "sessionId": "uuid",
  "slot": "emotion",
  "content": "오늘 좀 피곤했어"
}
```
```json
// Response
{
  "ok": true,
  "turnCount": 1,
  "status": "active",
  "filledCount": 1,
  "nextSlot": "cause",
  "slotStatus": { "emotion": "filled" }
}
```

### POST /checkin/finish
```json
// Request
{ "sessionId": "uuid" }
```
```json
// Response
{
  "entryId": "42",
  "diary": {
    "title": "긴장 속에서도 잘 마무리한 하루",
    "content": "오늘은 ...",
    "tags": ["발표", "성취"],
    "moodVector": { "stability": 0.6, "achievement": 0.8, ... },
    "dominantEmotion": "happiness",
    "ekmanEmotions": { "happiness": 0.6, "sadness": 0.1, ... },
    "wellnessMetrics": { "stability": 0.6, "achievement": 0.8, ... },
    "highlights": ["발표 성공"],
    "challenges": ["긴장감"],
    "modelVersion": "diary-v2"
  },
  "tomorrowAction": {
    "content": "병원 예약",
    "hasSchedule": true,
    "todoId": 43
  },
  "activityRecommendation": {
    "recId": 21,
    "activityId": 5,
    "title": "4-7-8 호흡법",
    "description": "천천히 호흡하며 마음을 안정시켜 보세요.",
    "selectedAxis": "stability",
    "reasonText": "안정감이 부족해 보여 추천합니다.",
    "todoId": 42
  }
}
```
> `tomorrowAction`: 사용자가 대화 중 직접 언급한 내일 계획 (자동으로 `user_plan` 타입 투두 생성)
> `activityRecommendation`: 웰니스 기반 활동 추천 (사용자 수락 시 `activity_recommendation` 타입 투두 생성)
> 둘 중 하나 또는 모두 `null`일 수 있음
```

### POST /checkin/todos/{todoId}/decision
```json
// Request
{ "registered": true }
```
```json
// Response
{ "ok": true }
```

---

## 3. Diary (`/diary`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/diary/entry/today` | 오늘 일기 조회 | O |
| GET | `/diary/entries/{entryId}` | 일기 상세 조회 | O |
| PUT | `/diary/entries/{entryId}` | 일기 수정 | O |
| GET | `/diary/entries/{entryId}/photos` | 사진 목록 조회 | O |
| POST | `/diary/entries/{entryId}/photos` | 사진 업로드 | O |
| DELETE | `/diary/entries/{entryId}/photos/{photoId}` | 사진 삭제 | O |

---

## 4. Calendar (`/calendar`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| GET | `/calendar?month=YYYY-MM` | 월간 요약 조회 | O |
| GET | `/calendar/day?date=YYYY-MM-DD` | 일별 상세 조회 | O |

---

## 5. Recommendation (`/feedback`)

추천 정책:
- 추천은 체크인 종료 후 일기 생성이 완료되면 하루 1건 자동 생성
- 추천 점수 = `(axisScore + cohortScore + onboardingScore + contextScore + similarSituationScore + banditScore + diversityPenalty) × trendBonus`
- 개인화 가중치는 neutral 감정값(0.2~0.8)으로 블렌딩
- 최근 3일 반복 활동/카테고리에 diversity 페널티 적용
- 요일 기반 컨텍스트: 주말/평일에 따라 활동 유형별 가중치 보정
- 웰니스 추이 반영: 최근 3일 대비 하락 추세 축은 1.25배, 상승 추세 축은 1.1배 가중
- 별점 `7점 이상`이면 성공, 밴딧 통계에 반영
- 암묵적 피드백: 투두 완료(+1 성공), 수락 후 미완료(+0.5 실패), 거절(+0.3 실패), 무시(+0.1 실패)
- 활동 효과 추적: 체크인 시작 시 전날 추천의 웰니스 개선 효과를 측정하여 밴딧 학습에 반영

| Method | URI | 설명 | 인증 | 비고 |
|--------|-----|------|------|------|
| GET | `/feedback/today?dateLocal=YYYY-MM-DD` | 오늘 추천 1건 조회 | O | 추천 없으면 `data: null` |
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
  "reasonText": "오늘의 상태와 일정을 고려해 가벼운 스트레칭을(를) 추천합니다."
}
```

### 추천 이유 텍스트 유형
| 우세 점수 | 텍스트 패턴 |
|-----------|------------|
| similarity | "과거 비슷한 날의 반응을 참고해 {활동}을(를) 추천합니다." |
| preference | "최근 선호 패턴을 반영해 {활동}을(를) 추천합니다." |
| context | "오늘의 상태와 일정을 고려해 {활동}을(를) 추천합니다." |
| bandit | "새로운 활동을 탐색해보세요! {활동}은(는) 어떨까요?" |
| axis (기본) | "오늘 부족한 {축} 축을 보완하기 위해 {활동}을(를) 추천합니다." |

### GET /feedback/pending
```json
// Response
{ "pending": true, "yesterdayRecId": 21 }
```

### POST /feedback/rate
```json
// Request
{ "recId": 21, "score": 8 }
```
```json
// Response
{ "ok": true }
```

---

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
      "date": "2026-03-17",
      "ekmanEmotions": {
        "happiness": 0.6,
        "sadness": 0.1,
        "anger": 0.0,
        "fear": 0.0,
        "surprise": 0.1,
        "disgust": 0.0,
        "neutral": 0.2
      },
      "wellnessScores": {
        "stability": 0.7,
        "achievement": 0.5,
        "energy": 0.4,
        "connection": 0.5,
        "joy": 0.7,
        "ease": 0.3
      }
    }
  ]
}
```

---

## 7. Events (`/events`)

| Method | URI | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/events/bulk` | 이벤트 수집 스텁 | O |

---

## 데이터 모델 참조

### 웰니스 6축
| 축 코드 | 한글명 |
|---------|--------|
| AXIS_PHYSICAL | 신체 건강 |
| AXIS_EMOTIONAL | 정서 안정 |
| AXIS_SOCIAL | 사회적 연결 |
| AXIS_INTELLECTUAL | 지적 성장 |
| AXIS_SPIRITUAL | 내면 평화 |
| AXIS_OCCUPATIONAL | 직업 만족 |

### Ekman 7감정
`anger`, `disgust`, `fear`, `happiness`, `sadness`, `surprise`, `neutral` (각 0.0~1.0)

### 투두 타입
| todo_type | 설명 | 생성 시점 |
|-----------|------|-----------|
| `user_plan` | 사용자가 대화에서 직접 언급한 내일 계획 | finish 시 자동 (status: accepted) |
| `activity_recommendation` | 웰니스 기반 활동 추천 | finish 시 자동 (status: pending) |

### 체크인 슬롯
`event`, `emotion`, `cause`, `highlight`, `challenge`, `tomorrow`, `reflection` (총 7개, 최소 5개 필요)

### 온보딩 코드

**목적 (PURPOSE)**
| code_id | 표시명 |
|---------|--------|
| PURPOSE_STEADY | 꾸준히 일기 써보기 |
| PURPOSE_MOOD | 나의 기분을 정리하기 |
| PURPOSE_TODAY | 오늘있었던 일을 정리하기 |

**관심사 (INTEREST)** — 26개
| code_id | 표시명 |
|---------|--------|
| INTEREST_SING | 노래 |
| INTEREST_GAME | 게임 |
| INTEREST_RUNNING | 러닝 |
| INTEREST_WEBTOON | 웹툰 |
| INTEREST_PET | 반려동물 |
| INTEREST_SNS | SNS |
| INTEREST_HEALTH | 건강 |
| INTEREST_READING | 독서 |
| INTEREST_STARTUP | 스타트업 |
| INTEREST_FINANCE | 재테크 |
| INTEREST_CAREER | 커리어 |
| INTEREST_SELFDEV | 자기계발 |
| INTEREST_PHOTO | 사진 |
| INTEREST_VIDEO | 영상 |
| INTEREST_FASHION | 패션 |
| INTEREST_BEAUTY | 뷰티 |
| INTEREST_LECTURE | 강좌 |
| INTEREST_TECH | 테크 |
| INTEREST_CREATE | 창작 |
| INTEREST_INTERIOR | 인테리어 |
| INTEREST_DRAMA | 드라마 |
| INTEREST_MOVIE | 영화 |
| INTEREST_EXHIBIT | 전시 |
| INTEREST_IDOL | 아이돌 |
| INTEREST_FITNESS | 헬스 |
| INTEREST_COOKING | 요리 |
