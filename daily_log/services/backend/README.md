# backend

DailyLog Spring Boot 백엔드 서비스입니다.

## 요구 환경

- Java 17+
- PostgreSQL (선택, 미기동이어도 스텁 API 기동 가능)
- Redis (선택)

## 실행

Windows:

```powershell
.\gradlew.bat bootRun
```

기본 포트: `8080`

## 확인 엔드포인트

- `GET /api/v1/health`
- `GET /actuator/health`

## 스텁 API (모바일 연동 우선)

- Auth: `POST /auth/register`, `POST /auth/login`, `POST /auth/logout`
- Check-in: `POST /checkin/sessions`, `POST /checkin/sessions/{id}/turns`, `POST /checkin/sessions/{id}/finish`
- Diary: `GET /diary/entries/latest`, `GET /diary/entries/{entryId}`
- Feedback: `GET /feedback/today`, `POST /feedback/rate`, `POST /feedback/complete`
