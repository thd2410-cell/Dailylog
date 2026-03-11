# File Priority TODO (Mobile-Only)

- 기준일: 2026-03-10
- 목적: 모바일 단일 채널 기준으로 다음 수정 파일을 우선순위대로 고정
- 범위: Sprint 1 (`MVP-001` ~ `MVP-006`, `MVP-012`)

## P0-1. API 계약 단일화(문서)

1. `docs/dev/api-spec.csv`
   - Spring 스텁 기준 endpoint/method로 정합화
2. `docs/dev/api-gap-log.md`
   - GAP-001~003을 Done으로 갱신
   - 잔여 항목(GAP-004~005)만 추적
3. `docs/dev/requirements-functional.csv`
   - 구현 상태 컬럼 최신화

## P0-2. 백엔드 핵심 스텁 고도화

1. `services/backend/src/main/java/com/dailylog/backend/stub/InMemoryStubStore.java`
   - 세션/일기/피드백 상태 전이 검증 강화
2. `services/backend/src/main/java/com/dailylog/backend/stub/CheckinStubController.java`
   - 요청 validation 및 응답 스키마 일관성 정리
3. `services/backend/src/main/java/com/dailylog/backend/stub/*Controller.java`
   - 공통 에러 코드/메시지 포맷 도입

## P0-3. 모바일 API 연동

1. 신규: `apps/mobile/app/src/main/java/com/dailylog/mobile/data/ApiClient.kt`
   - base URL, 공통 헤더, 예외 매핑
2. 신규: `apps/mobile/app/src/main/java/com/dailylog/mobile/data/AuthRepository.kt`
   - 가입/로그인/로그아웃
3. 신규: `apps/mobile/app/src/main/java/com/dailylog/mobile/data/CheckinRepository.kt`
   - 세션 시작/턴/종료/히스토리
4. 신규: `apps/mobile/app/src/main/java/com/dailylog/mobile/ui/*`
   - 로그인 -> 체크인 -> 결과 화면 최소 플로우

## P0-4. 검증 자동화

1. 신규: `services/backend/src/test/java/com/dailylog/backend/stub/StubFlowIntegrationTest.java`
   - 회원가입 -> 로그인 -> 세션 시작 -> 턴 -> 종료 smoke
2. 신규: `apps/mobile/app/src/androidTest/...`
   - 핵심 화면 전환 smoke 시나리오 1개
3. `scripts/doctor.ps1`
   - Android SDK/JDK/Gradle CLI 체크 보강

## 오늘 바로 시작할 파일 5개

1. `services/backend/src/main/java/com/dailylog/backend/stub/CheckinStubController.java`
2. `services/backend/src/main/java/com/dailylog/backend/stub/InMemoryStubStore.java`
3. `apps/mobile/app/src/main/java/com/dailylog/mobile/MainActivity.kt`
4. `apps/mobile/app/build.gradle.kts`
5. `docs/dev/api-spec.csv`

## 완료 체크 기준

- 모바일 앱 기준 핵심 API 흐름이 동작할 것
- `npm run build:backend` 통과
- AI `/health` 응답 정상
- Android Studio Gradle Sync 및 앱 실행 확인
