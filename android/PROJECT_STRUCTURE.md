# Android Project Structure

기준 경로: `D:\SSAFY\S14P21C108\android`

최종 갱신: `2026-03-18`

이 문서는 현재 워크스페이스의 실제 Android 앱 구조를 기준으로 정리한 문서다.  
이 문서가 설명하는 대상은 루트의 `android/` 모듈이며, `daily_log/apps/mobile/`은 별도의 Android 프로젝트다.

## 최상위 구조

```text
android/
|-- app/
|-- gradle/
|-- .gradle/
|-- .idea/
|-- .kotlin/
|-- android.iml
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
android/app/
|-- build.gradle.kts
|-- proguard-rules.pro
`-- src/main/
    |-- AndroidManifest.xml
    |-- java/com/dailylog/
    |   |-- app/
    |   |   |-- DailyLogApp.kt
    |   |   `-- MainActivity.kt
    |   |-- data/
    |   |   |-- device/
    |   |   |   `-- CalendarProviderStore.kt
    |   |   |-- local/
    |   |   |   `-- LocalRagStore.kt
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
- 현재 `MainActivity`는 Navigation 라이브러리 대신 `AppScreen` enum 기반 분기 라우팅을 사용한다.
- 기본 시작 화면은 현재도 `DEV_HUB`다.

## MainActivity 기준 라우팅

`MainActivity.kt`의 `AppScreen` enum:

- `DEV_HUB`
- `SPLASH`
- `LOGIN`
- `REGISTER`
- `FORGOT_PASSWORD`
- `ONBOARDING`
- `HOME`
- `HOME_TUTORIAL`
- `CHECKIN`
- `DIARY`
- `DIARY_PREVIEW`
- `DIARY_WRITE`
- `DIARY_RESULT`
- `FEEDBACK`
- `CALENDAR`
- `PROFILE`
- `PROFILE_PREVIEW`
- `PROFILE_EDIT`
- `PROFILE_EDIT_PREVIEW`
- `INSIGHT_GRAPH`

화면 흐름 메모:

- 개발 중 빠른 진입은 `DEV_HUB`에서 각 화면으로 직접 이동한다.
- 로그인 이후에는 온보딩 완료 여부에 따라 `ONBOARDING` 또는 `HOME`으로 이동한다.
- 홈에서 일기, 체크인, 캘린더, 프로필, 튜토리얼로 진입한다.
- `PROFILE_PREVIEW`, `PROFILE_EDIT_PREVIEW` 경로도 유지되고 있다.
- `MainActivity` 안에는 실제 API 기반 흐름과 함께 목업 데이터 기반 미리보기 흐름도 같이 존재한다.

## UI 레이어

### 공통 화면/상태

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 인증, 온보딩, 체크인, 피드백, 인사이트 등 공통 Compose 화면이 모여 있다.
  - `CheckinScreen`, `FeedbackScreen`, `InsightGraphScreen`, `PrevDayCheckDialog` 등을 포함한다.

- `app/src/main/java/com/dailylog/ui/ViewModels.kt`
  - 주요 ViewModel 정의 위치.
  - `AuthViewModel`, `OnboardingViewModel`, `CheckinViewModel`, `PrevDayCheckViewModel`, `DiaryViewModel`, `FeedbackViewModel`, `CalendarViewModel`, `ProfileViewModel`, `InsightViewModel` 포함.

- `app/src/main/java/com/dailylog/ui/ViewModelFactories.kt`
  - ViewModel factory 모음.

- `app/src/main/java/com/dailylog/ui/ProfileModels.kt`
  - 프로필 대시보드와 그래프 모델 정의.

### components

- `app/src/main/java/com/dailylog/ui/components/AuthUi.kt`
  - 인증 UI 공통 컴포넌트와 스타일.

- `app/src/main/java/com/dailylog/ui/components/SignupStatusPopup.kt`
  - 회원가입/상태 메시지 팝업.
  - `calendar_schedule_card` 리소스를 배경으로 사용한다.

### screens

- `DevHubScreen.kt`
  - 개발용 화면 허브.

- `MainRoomHomeScreen.kt`
  - 메인 홈.

- `MainRoomTutorialScreen.kt`
  - 홈 튜토리얼 오버레이.

- `CustomCalendarScreen.kt`
  - 메인 캘린더 화면.

- `CustomDiaryScreen.kt`
  - 일기 조회/수정/이전/다음 탐색 화면.

- `DiaryWriteScreen.kt`
  - 일기 작성 화면.

- `DiaryResultScreen.kt`
  - 작성 결과 화면.

- `CustomProfileScreen.kt`
  - 프로필 대시보드 화면.

- `CustomProfileEditScreen.kt`
  - 프로필 수정 화면.

- `LoginScreen.kt`, `ForgotPasswordScreen.kt`
  - 개별 인증 화면 파일.

- `SignupStep1Screen.kt` ~ `SignupStep6Screen.kt`, `SignupCompleteScreen.kt`
  - 단계형 회원가입 화면 자산.

- `RecommendationRatingDialog.kt`
  - 추천 평가 팝업.

## 데이터 레이어

### remote

- `data/remote/api/ApiService.kt`
  - 서버 API 인터페이스.

- `data/remote/api/RetrofitProvider.kt`
  - Retrofit, OkHttp 클라이언트 제공.

- `data/remote/dto/Dtos.kt`
  - API 요청/응답 DTO 모음.

- `data/remote/SessionStore.kt`
  - 토큰, 사용자 상태, 온보딩 여부 등 세션 저장.

### repository

- `AuthRepository.kt`
  - 로그인, 회원가입, 온보딩 저장.

- `SessionRepository.kt`
  - 세션 스토어와 API 클라이언트 연결.

- `CheckinRepository.kt`
  - 체크인 시작, 답변 제출, 일기 생성 흐름.

- `DiaryRepository.kt`
  - 일기 조회, 수정, 보관, 사진 업로드.

- `CalendarRepository.kt`
  - 월/일 캘린더, 일정 CRUD, 공휴일 처리.

- `ProfileRepository.kt`
  - 프로필 조회/수정/비밀번호 변경/탈퇴.

- `ProfileGraphRepository.kt`
  - 프로필 그래프용 기간 데이터 로딩.

- `FeedbackRepository.kt`
  - 추천 항목 평가 및 완료 처리.

- `InsightRepository.kt`
  - 인사이트 그래프 조회.

### local / device / worker

- `data/device/CalendarProviderStore.kt`
  - Android Calendar Provider 연동.

- `data/local/LocalRagStore.kt`
  - 로컬 보조 저장소.

- `data/worker/AppDatabase.kt`
  - Room 데이터베이스 정의.

- `data/worker/OfflineQueue.kt`
  - 오프라인 작업 큐.

## 음성 유틸

- `app/src/main/java/com/dailylog/util/SttTtsManager.kt`
  - `SttManager`
  - `TtsManager`
  - 체크인 및 일부 화면에서 사용하는 음성 입력/출력 유틸.

## 리소스 디렉터리 메모

### font

- `cormorant_garamond_variable.ttf`
- `gowun_batang_regular.ttf`
- `memoment_kkukkukk.ttf`
- `preahvihear_regular.ttf`

### 자주 보게 되는 drawable

- 인증/회원가입
  - `login_background2.png`
  - `signup1_bg_table.png`
  - `signup1_page_sheet.png`
  - `signup1_line.png`
  - `signup1_progress_bg.png`

- 메인 홈
  - `room_background.png`
  - `moonlit_garden_background.png`
  - `wall_calendar.png`
  - `window_culten.png`
  - `cat.png`
  - `wood_table.png`
  - `circular_sofa.png`
  - `profile_menu_icon.png`
  - `tutorial_menu_icon.png`
  - `exit_button.png`

- 캘린더
  - `calendar_background.png`
  - `calendar_schedule_card.png`
  - `calendar_add_event_popup_background.png`
  - `calendar_event_popup_paper.png`
  - `calendar_grid_five_rows.png`
  - `calendar_grid_six_rows.png`
  - `calendar_add_button.png`
  - `calendar_nav_arrow.png`
  - `calendar_speech_bubble.png`
  - `calendar_diary_button.png`
  - `calendar_back_button.png`

- 일기/결과
  - `diary_write_background.png`
  - `diary_question_box.png`
  - `diary_book_open.png`
  - `diary_result_background.png`
  - `diary_graph_popup_paper.png`
  - `diary_edit_button.png`
  - `diary_save_button.png`
  - `diary_share_button.png`
  - `diary_photo_button.png`
  - `diary_graph_button.png`
  - `diary_home_button.png`
  - `diary_calendar_button.png`

- 프로필/감정
  - `profile_edit_page_one.png`
  - `profile_edit_page_two.png`
  - `profile_edit_back_button.png`
  - `profile_settings_reference.png`
  - `emotion_happy.png`
  - `emotion_sad.png`
  - `emotion_fearful.png`
  - `emotion_angry.png`
  - `emotion_disgust.png`
  - `emotion_surprised.png`

## AndroidManifest / 권한

확인 우선 파일: `app/src/main/AndroidManifest.xml`

`MainActivity.kt` 기준으로 실제 요청하는 권한:

- `RECORD_AUDIO`
- `READ_CALENDAR`
- `WRITE_CALENDAR`
- `POST_NOTIFICATIONS` (Android 13 이상)

추가 메모:

- 파일 첨부 연동용 `FileProvider` 설정은 `res/xml/file_paths.xml`과 함께 확인한다.
- 네트워크 정책은 `res/xml/network_security_config.xml`에서 확인한다.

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
- `kapt` 사용

빌드 타입:

- `debug`
  - `API_BASE_URL = "http://10.0.2.2:8080/"`
  - 에뮬레이터 로컬 서버 접속용

- `release`
  - `API_BASE_URL = "https://api.dailylog.app/"`
  - 실제 서버 URL 기준

주요 라이브러리:

- Compose BOM
- Lifecycle Compose
- Retrofit + Jackson
- OkHttp + logging-interceptor
- Room
- WorkManager
- Kotlin Serialization JSON
- AndroidX Security Crypto
- Material

## 유지보수 시 먼저 볼 순서

1. `MainActivity.kt`에서 현재 진입 화면과 화면 이동 조건 확인
2. `ViewModels.kt`에서 상태 흐름 확인
3. 연결된 `data/repository/*`에서 API/저장 로직 확인
4. 실제 화면은 `ui/screens/*` 또는 `ui/Screens.kt`에서 확인
5. 공통 인증 UI는 `ui/components/AuthUi.kt` 확인
6. 리소스 문제는 `res/drawable`, `res/font`, `res/xml` 순서로 확인

## 주의할 점

- 이 문서는 `android/` 프로젝트 기준이다.
- `daily_log/apps/mobile/`도 별도 Gradle 프로젝트이므로 Android Studio에서 어떤 폴더를 열었는지 반드시 구분해야 한다.
- `android/local.properties`와 `daily_log/apps/mobile/local.properties`는 서로 다른 프로젝트의 로컬 환경 파일이다.
- `local.properties`는 로컬 SDK 경로 파일이므로 구조 문서의 관리 대상이 아니고, 팀 공용 설정 파일로 취급하면 안 된다.

## 캐시/산출물 경로

보통 유지보수 대상이 아닌 경로:

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`

이 경로들은 대부분 캐시나 빌드 산출물이다.
