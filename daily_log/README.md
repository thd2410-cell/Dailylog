# DailyLog Workspace

## 구조 (Mobile-Only)

- `apps/mobile`: Android Compose 앱
- `services/backend`: Spring Boot 백엔드(API 기준점)
- `services/ai`: FastAPI AI 서비스(백엔드 내부 연동)
- `infra`: Docker Compose / Kubernetes 베이스
- `docs/dev`: 개발 문서 모음

## 빠른 시작

1. 환경 점검

```powershell
npm run doctor
```

2. 백엔드 실행

```powershell
npm run dev:backend
```

3. AI 실행

```powershell
npm run ai:setup
npm run dev:ai
```

4. 모바일 실행

- Android Studio에서 `apps/mobile` 오픈
- Gradle Sync 후 에뮬레이터/디바이스로 실행
- CLI 빌드 확인(선택):

```powershell
npm run build:mobile
```

5. 인프라 (Docker 설치 후)

```powershell
npm run infra:up
```

## 문서 인덱스

- `docs/dev/00-doc-index.md`
- `docs/dev/environment-setup.md`
- `docs/dev/frontend-strategy-note.md`
- `docs/dev/project-status-sheet.md`
- `docs/dev/mobile-transition-status.md`
- `docs/dev/file-priority-todo.md`
- `docs/dev/api-gap-log.md`
