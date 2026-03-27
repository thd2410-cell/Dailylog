# Android Project Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\android`

최종 갱신: `2026-03-23`

이 문서는 현재 워크스페이스의 실제 Android 앱 구조를 기준으로 정리한 문서다.

## 최상위 구조

```text
android/
|-- app/
|-- gradle/
|-- .gradle/
|-- .idea/
|-- .kotlin/
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- INTERNAL_TEST_CHECKLIST.md
|-- local.properties
|-- MAIN_PAGE_CODE_EXPLANATION.md
|-- PROJECT_STRUCTURE.md
|-- REPOSITORY_REFACTOR_PLAN.md
`-- settings.gradle.kts
```

## 빌드 대상

- Gradle 루트: `android/`
- 포함 모듈: `:app`
- `settings.gradle.kts`
  - `rootProject.name = "dailylog-android"`
  - `include(":app")`

## 앱 모듈 구조

```text
android/app/src/main/
|-- AndroidManifest.xml
|-- java/com/dailylog/
|   |-- app/
|   |   |-- DailyLogApp.kt
|   |   `-- MainActivity.kt
|   |-- data/
|   |   |-- device/
|   |   |   `-- CalendarProviderStore.kt
|   |   |-- local/
|   |   |   |-- LocalRagStore.kt
|   |   |   |-- RagEntryDao.kt
|   |   |   `-- RagEntryEntity.kt
|   |   |-- remote/
|   |   |   |-- SessionStore.kt
|   |   |   |-- api/
|   |   |   |   |-- ApiService.kt
|   |   |   |   `-- RetrofitProvider.kt
|   |   |   `-- dto/
|   |   |       `-- Dtos.kt
|   |   |-- repository/
|   |   |   |-- AuthRepository.kt
|   |   |   |-- CalendarRepository.kt
|   |   |   |-- CheckinRepository.kt
|   |   |   |-- DiaryRepository.kt
|   |   |   |-- FeedbackRepository.kt
|   |   |   |-- InsightRepository.kt
|   |   |   |-- ProfileGraphRepository.kt
|   |   |   |-- ProfileRepository.kt
|   |   |   `-- SessionRepository.kt
|   |   `-- worker/
|   |       |-- AppDatabase.kt
|   |       |-- OfflineEventDao.kt
|   |       |-- OfflineEventEntity.kt
|   |       `-- OfflineQueue.kt
|   |-- ui/
|   |   |-- CalendarPopupPreview.kt
|   |   |-- CustomAuthFlow.kt
|   |   |-- ProfileModels.kt
|   |   |-- Screens.kt
|   |   |-- ViewModelFactories.kt
|   |   |-- ViewModels.kt
|   |   |-- components/
|   |   |   |-- AuthUi.kt
|   |   |   `-- SignupStatusPopup.kt
|   |   `-- screens/
|   |       |-- CustomCalendarScreen.kt
|   |       |-- CustomDiaryScreen.kt
|   |       |-- CustomProfileEditScreen.kt
|   |       |-- CustomProfileScreen.kt
|   |       |-- DevHubScreen.kt
|   |       |-- DiaryEditScreen.kt
|   |       |-- DiaryResultScreen.kt
|   |       |-- DiaryWriteScreen.kt
|   |       |-- ForgotPasswordScreen.kt
|   |       |-- LoginScreen.kt
|   |       |-- MainRoomHomeScreen.kt
|   |       |-- MainRoomTutorialScreen.kt
|   |       |-- RecommendationRatingDialog.kt
|   |       |-- SignupCompleteScreen.kt
|   |       |-- SignupStep1Screen.kt
|   |       |-- SignupStep2Screen.kt
|   |       |-- SignupStep3Screen.kt
|   |       |-- SignupStep4Screen.kt
|   |       |-- SignupStep5Screen.kt
|   |       `-- SignupStep6Screen.kt
|   `-- util/
|       `-- SttTtsManager.kt
`-- res/
    |-- drawable/
    |-- font/
    |-- values/
    `-- xml/
```

## 실제 진입점

- 앱 시작 Activity: `app/src/main/java/com/dailylog/app/MainActivity.kt`
- Application 클래스: `app/src/main/java/com/dailylog/app/DailyLogApp.kt`
- 현재 화면 진입은 `DailyLogAppScreen()` 내부에서 세션 토큰 기준으로 결정된다.
  - 토큰 없음: `LOGIN`
  - 토큰 있음: `HOME`
- `DEV_HUB`는 유지되고 있지만 기본 시작 화면은 아니다.

## MainActivity 기준 라우팅

`AppScreen` enum:

- `SPLASH`
- `LOGIN`
- `REGISTER`
- `FORGOT_PASSWORD`
- `ONBOARDING`
- `DEV_HUB`
- `HOME`
- `HOME_TUTORIAL`
- `CHECKIN`
- `DIARY`
- `DIARY_EDIT`
- `DIARY_WRITE`
- `DIARY_RESULT`
- `FEEDBACK`
- `CALENDAR`
- `PROFILE`
- `PROFILE_EDIT`
- `INSIGHT_GRAPH`

## 현재 화면 흐름 메모

- 인증 화면은 `CustomLoginScreen`, `CustomRegisterScreen`, `CustomForgotPasswordScreen`으로 진입한다.
- 홈 화면은 `MainRoomHomeScreen`을 사용한다.
- 홈에서 프로필, 튜토리얼, 임시 페이지, 추천, 일기 작성, 일기장, 캘린더로 이동할 수 있다.
- 홈의 일기 작성 진입은 추천 평가 대기 상태와 오늘 일기 작성 여부를 함께 확인한다.
- 캘린더는 일정 생성, 삭제, 수정까지 모두 연결돼 있다.
- 프로필 수정은 별도 `PROFILE_EDIT` 화면으로 분리돼 있다.

## 의존성 구성

`MainActivity.kt` 안에서 `rememberAppDependencies()`가 현재 앱 의존성을 조립한다.

- `SessionStore`
- `SessionRepository`
- `AuthRepository`
- `CalendarRepository`
- `CheckinRepository`
- `DiaryRepository`
- `FeedbackRepository`
- `InsightRepository`
- `ProfileRepository`
- `ProfileGraphRepository`
- `SttManager`
- `TtsManager`

즉 현재 구조는 "ViewModel -> Repository -> API/Store" 패턴이 이미 1차 적용된 상태다.

## UI 레이어

### 공통 화면/상태

- `ui/Screens.kt`
  - 공통 Compose 화면과 보조 UI.
- `ui/ViewModels.kt`
  - 주요 ViewModel 정의.
- `ui/ViewModelFactories.kt`
  - Repository 기반 ViewModel Factory 모음.
- `ui/ProfileModels.kt`
  - 프로필 대시보드 및 그래프 모델 정의.

### screens

- `MainRoomHomeScreen.kt`
  - 메인 방 홈 화면.
  - 벽 달력, 메뉴, 고양이, 일기장 오브젝트 배치.
- `MainRoomTutorialScreen.kt`
  - 홈, 홈 메뉴, 일기 작성, 일기 결과, 일기 보기, 캘린더를 포함한 장면형 튜토리얼.
- `CustomCalendarScreen.kt`
  - 메인 캘린더.
  - 일정 추가와 기존 일정 수정/삭제 지원.
- `CustomDiaryScreen.kt`
  - 일기 조회 화면.
- `DiaryEditScreen.kt`
  - 일기 수정 화면.
- `DiaryWriteScreen.kt`
  - 질문 기반 일기 작성 화면.
- `DiaryResultScreen.kt`
  - 작성 결과 화면.
- `CustomProfileScreen.kt`
  - 프로필 대시보드.
- `CustomProfileEditScreen.kt`
  - 프로필 수정/비밀번호 변경/관심사/알람 설정 화면.
- `DevHubScreen.kt`
  - 개발용 진입 허브.

## 데이터 레이어

### remote

- `data/remote/api/ApiService.kt`
  - 서버 API 인터페이스.
- `data/remote/api/RetrofitProvider.kt`
  - Retrofit, OkHttp 클라이언트 제공.
- `data/remote/dto/Dtos.kt`
  - 요청/응답 DTO 정의.
- `data/remote/SessionStore.kt`
  - 토큰, 사용자 ID, 닉네임, 온보딩 상태 저장.

### repository

- `AuthRepository`
  - 로그인, 회원가입, 비밀번호 찾기, 온보딩 저장.
- `SessionRepository`
  - 세션 조회/저장/삭제.
- `CheckinRepository`
  - 체크인 시작, 답변 제출, 일기 생성.
- `DiaryRepository`
  - 일기 조회, 수정, 보관, 사진 업로드.
- `CalendarRepository`
  - 월/일 캘린더 조회와 일정 CRUD.
- `ProfileRepository`
  - 프로필 조회/수정/비밀번호 변경/탈퇴.
- `ProfileGraphRepository`
  - 프로필 그래프용 데이터 로드.
- `FeedbackRepository`
  - 추천 평가 관련 처리.
- `InsightRepository`
  - 인사이트 그래프 조회.

### local / device / worker

- `data/device/CalendarProviderStore.kt`
  - Android Calendar Provider 연동.
- `data/local/LocalRagStore.kt`
  - 로컬 보조 저장소.
- `data/worker/AppDatabase.kt`
  - Room DB 엔트리 포인트.
  - DB 이름은 `dailylog.db`.
- `data/worker/OfflineQueue.kt`
  - 오프라인 작업 큐.

## 리소스 메모

홈/튜토리얼/캘린더에서 자주 쓰는 drawable:

- `room_background.png`
- `wall_calendar.png`
- `cat.png`
- `wood_table.png`
- `diary.png`
- `paw_button.png`
- `calendar_background.png`
- `calendar_schedule_card.png`
- `calendar_add_event_popup_background.png`
- `calendar_add_button.png`
- `calendar_back_button.png`
- `diary_result_background.png`

## AndroidManifest / 권한

주요 권한:

- `RECORD_AUDIO`
- `READ_CALENDAR`
- `WRITE_CALENDAR`
- `POST_NOTIFICATIONS` (Android 13 이상)

확인 우선 파일:

- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/xml/file_paths.xml`
- `app/src/main/res/xml/network_security_config.xml`

## 빌드 설정 요약

`app/build.gradle.kts` 기준:

- namespace: `com.dailylog`
- applicationId: `com.dailylog`
- `compileSdk = 35`
- `targetSdk = 35`
- `minSdk = 26`
- Java 17 / Kotlin JVM 17
- Compose 활성화
- `buildConfig = true`

빌드 타입:

- `debug`
  - `API_BASE_URL = "http://10.0.2.2:8080/"`
- `release`
  - `API_BASE_URL = "https://api.dailylog.app/"`

## 유지보수 시 먼저 볼 순서

1. `MainActivity.kt`에서 현재 진입 화면과 화면 이동 조건 확인
2. `ViewModels.kt`에서 상태 흐름 확인
3. `data/repository/*`에서 API/저장 로직 확인
4. `ui/screens/*` 또는 `ui/Screens.kt`에서 실제 화면 확인
5. `res/drawable`과 `res/xml`에서 리소스/권한 설정 확인

## 캐시/산출물 경로

보통 유지보수 대상이 아닌 경로:

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`
