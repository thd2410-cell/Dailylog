# Mobile Transition Status

- 작성시각(KST): `2026-03-10 11:37:26 +09:00`
- 작성시각(UTC): `2026-03-10 02:37:26Z`
- 문서 위치 정책: `docs/dev` 고정
- 전환 정책: 2단계 적용 (`문서화 -> 실제 전환`)

## 1) 전환 목표 / 범위

- 목표
  - 서비스 클라이언트를 Android 앱(Kotlin/Compose) 단일 채널로 고정
  - 모바일 외 웹 클라이언트 자산 제거
- 범위
  - 클라이언트: `apps/mobile` 중심
  - 백엔드: `services/backend`를 모바일 외부 API 단일 기준점으로 사용
  - AI: `services/ai`는 백엔드 내부 연동 서비스로 유지

## 2) 결정 로그 (Android-only 근거)

1. 제품 채널
   - 프로젝트 현황시트 기준 서비스 제공 채널이 모바일 앱임
2. 기술 정합성
   - 명세 문서에 모바일 스택이 Android Native(Kotlin/Compose)로 명시됨
3. 일정/리스크
   - Web+Mobile 병행 개발 비용을 제거해 MVP 집중도 향상
4. 운영성
   - 외부 클라이언트 API 기준점을 Spring 백엔드 하나로 단순화 가능

## 3) 단계별 진행현황

| 단계 | 작업 | 상태 |
|---|---|---|
| Phase 1 | 전환 현황시트 생성 및 문서 인덱스 연결 | Done |
| Phase 2-1 | 웹 Mock API 핵심 계약을 Spring 스텁으로 이관 | Done |
| Phase 2-2 | 웹 클라이언트/웹 전용 스크립트 제거 | Done |
| Phase 2-3 | 루트 실행체계를 모바일+백엔드+AI+인프라로 정리 | Done |
| Phase 2-4 | 전환 검증(backend build, ai health, mobile build 확인) | In Progress |

## 4) 작업 로그

| 시각(KST) | 작업자 | 변경 내용 | 근거 문서 |
|---|---|---|---|
| 2026-03-10 11:37:26 | Codex | 모바일 전용 전환 계획 승인 및 적용 시작 | 본 문서, `project-status-sheet.md` |
| 2026-03-10 11:37:26 | Codex | 현황시트 문서 생성 항목 확정 | 사용자 요청사항 |
| 2026-03-10 11:49:55 | Codex | Spring 스텁 API 포함 상태로 `build:backend` 검증 성공 | `services/backend` |
| 2026-03-10 11:50:57 | Codex | AI 서비스 `/health` 응답 검증 성공 | `services/ai/app/main.py` |
| 2026-03-10 11:55:00 | Codex | `apps/web` 제거 및 루트 웹 스크립트 제거 | `package.json`, `README.md` |
| 2026-03-10 12:03:10 | Codex | PostgreSQL 미기동 환경에서도 백엔드 기동되도록 JPA 설정 보강 | `services/backend/src/main/resources/application.yml` |
| 2026-03-10 12:03:36 | Codex | 핵심 API smoke 성공(회원가입 -> 로그인 -> 세션 시작 -> 턴 -> 종료) | `services/backend/stub` |
| 2026-03-10 12:04:43 | Codex | 모바일 Gradle CLI 검증 실패 원인 확인(JDK 25 환경) | `apps/mobile` |
| 2026-03-10 12:18:30 | Codex | Temurin JDK 17 설치 및 모바일 Gradle JDK 경로 고정 | `apps/mobile/gradle.properties` |
| 2026-03-10 12:23:10 | Codex | 모바일 전용 Gradle Wrapper 추가 및 Compose/Kotlin 2.0 호환 설정 반영 | `apps/mobile/gradlew*`, `apps/mobile/build.gradle.kts`, `apps/mobile/app/build.gradle.kts` |
| 2026-03-10 12:25:30 | Codex | `assembleDebug` 빌드 성공(모바일 CLI 빌드 검증 완료) | `apps/mobile` |

## 5) 리스크 / 블로커

- Android Studio/에뮬레이터 실기동 검증 필요
  - 현재 연결된 디바이스가 없어 `installDebug`/실행 단계는 미검증
- 미해결 API 계약 갭 존재 (`GAP-004~005`)
  - 온보딩 저장/사진 업로드 API는 아직 계획 상태

## 6) 다음 액션

1. Android Studio에서 Gradle Sync 및 앱 Run 단계 검증
2. 앱 실행 상태에서 백엔드 스모크 흐름 수동 검증
3. `GAP-004~005` 계약 확정 후 스텁/문서 동시 반영
4. 공통 에러 응답 스키마(`code`, `message`, `traceId`) 도입
