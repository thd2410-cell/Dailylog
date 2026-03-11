# 개발환경 세팅 가이드 (Mobile-Only)

## 현재 구조

- Frontend Mobile: `apps/mobile` (Android Native + Jetpack Compose)
- Backend: `services/backend` (Spring Boot 3.5.11)
- AI: `services/ai` (FastAPI)
- Infra: `infra` (Docker Compose + K8s base manifest)

## 사전 점검

```powershell
npm run doctor
```

## 1) 모바일(Android)

요구사항:
- Android Studio 최신 안정 버전
- Android SDK 35
- JDK 17+

실행:
1. Android Studio에서 `apps/mobile` 폴더를 연다.
2. Gradle Sync를 수행한다.
3. 에뮬레이터/실기기를 선택해서 앱을 실행한다.

CLI 빌드 검증:

```powershell
npm run build:mobile
```

## 2) 백엔드(Spring Boot)

```powershell
npm run dev:backend
```

- URL: `http://localhost:8080`
- Health: `http://localhost:8080/api/v1/health`

## 3) AI(FastAPI)

처음 1회:

```powershell
npm run ai:setup
```

실행:

```powershell
npm run dev:ai
```

- URL: `http://localhost:8001`
- Health: `http://localhost:8001/health`

## 4) 인프라(Docker)

Docker Desktop 설치 후:

```powershell
npm run infra:up
```

종료:

```powershell
npm run infra:down
```

## 운영 원칙

- 외부(모바일) 기준 API는 `services/backend` 단일 기준점으로 사용한다.
- `services/ai`는 모바일 직접 호출이 아니라 백엔드 내부 연동 서비스로 유지한다.
- 웹 클라이언트는 제품 범위 밖이므로 개발환경에서 제외한다.
