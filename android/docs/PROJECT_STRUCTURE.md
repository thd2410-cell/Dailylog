# Android Project Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\android`

최종 갱신: `2026-03-31`

이 문서는 현재 워크스페이스의 실제 Android 앱 구조를 기준으로 정리한 최신 구조 문서다. 최근 정리 작업으로 미사용 화면 `SPLASH`, `ONBOARDING`, `CHECKIN`, `FEEDBACK` 관련 라우팅과 전용 화면 코드는 제거된 상태다.

## 최상위 구조

```text
android/
|-- app/
|-- docs/
|-- gradle/
|-- .gradle/
|-- .idea/
|-- .kotlin/
|-- build.gradle.kts
|-- completion_conditions_summary.txt
|-- dailylog-release.jks
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- keystore.properties
|-- keystore.properties.example
|-- local.properties
`-- settings.gradle.kts
```

문서 파일은 루트가 아니라 `android/docs/` 아래에 있다.

## 문서 구조

```text
android/docs/
|-- backend-compatibility-report.md
|-- INTERNAL_TEST_CHECKLIST.md
|-- MAIN_PAGE_CODE_EXPLANATION.md
|-- PROJECT_STRUCTURE.md
`-- REPOSITORY_REFACTOR_PLAN.md
```

## 빌드 대상

- Gradle 루트: `android/`
- 포함 모듈: `:app`
- `settings.gradle.kts`
  - `rootProject.name = "dailylog-android"`
  - `include(":app")`

현재는 멀티모듈 구조가 아니라 `:app` 단일 모듈 구조다.

## 앱 모듈 구조

```text
android/app/src/main/
|-- AndroidManifest.xml
|-- java/com/dailylog/
|   |-- app/
|   |   |-- DailyLogApp.kt
|   |   |-- DiaryReminderScheduler.kt
|   |   `-- MainActivity.kt
|   |-- data/
|   |   |-- device/
|   |   |   `-- CalendarProviderStore.kt
|   |   |-- local/
|   |   |   |-- LocalRagStore.kt
|   |   |   `-- NotificationSettingsEntity.kt
|   |   |-- remote/
|   |   |   |-- SessionStore.kt
|   |   |   |-- api/
|   |   |   |   |-- ApiService.kt
|   |   |   |   `-- RetrofitProvider.kt
|   |   |   `-- dto/
|   |   |       |-- Dtos.kt
|   |   |       `-- JsonParsers.kt
|   |   |-- repository/
|   |   |   |-- AuthRepository.kt
|   |   |   |-- CalendarRepository.kt
|   |   |   |-- CheckinRepository.kt
|   |   |   |-- DiaryRepository.kt
|   |   |   |-- FeedbackRepository.kt
|   |   |   |-- InsightRepository.kt
|   |   |   |-- NotificationSettingsRepository.kt
|   |   |   |-- ProfileGraphRepository.kt
|   |   |   |-- ProfileRepository.kt
|   |   |   `-- SessionRepository.kt
|   |   `-- worker/
|   |       |-- AppDatabase.kt
|   |       `-- OfflineQueue.kt
|   |-- ui/
|   |   |-- CustomAuthFlow.kt
|   |   |-- ProfileModels.kt
|   |   |-- Screens.kt
|   |   |-- ViewModelFactories.kt
|   |   `-- ViewModels.kt
|   |   |-- components/
|   |   |   |-- AuthUi.kt
|   |   |   |-- SignupStatusPopup.kt
|   |   |   `-- StartupPermissionDialog.kt
|   |   `-- screens/
|   |       |-- CustomCalendarScreen.kt
|   |       |-- CustomDiaryScreen.kt
|   |       |-- CustomProfileEditScreen.kt
|   |       |-- CustomProfileScreen.kt
|   |       |-- DevHubScreen.kt
|   |       |-- DiaryDateUtils.kt
|   |       |-- DiaryEditScreen.kt
|   |       |-- DiaryPhotoStickerSection.kt
|   |       |-- DiaryResultScreen.kt
|   |       |-- DiaryWriteScreen.kt
|   |       |-- ForgotPasswordScreen.kt
|   |       |-- LoginScreen.kt
|   |       |-- MainRoomHomeScreen.kt
|   |       |-- MainRoomTutorialScreen.kt
|   |       |-- RecommendationRatingDialog.kt
|   |       |-- SignupCompleteScreen.kt
|   |       |-- SignupStep1Screen.kt
|   |       |-- SignupStep2EmailVerificationScreen.kt
|   |       |-- SignupStep2Screen.kt
|   |       |-- SignupStep3Screen.kt
|   |       |-- SignupStep4Screen.kt
|   |       |-- SignupStep5Screen.kt
|   |       `-- SignupStep6Screen.kt
|   `-- util/
|       |-- AsrManager.kt
|       |-- OperationalDate.kt
|       |-- SttTtsManager.kt
|       `-- TtsStreamPlayer.kt
`-- res/
    |-- drawable/
    |-- font/
    |-- mipmap-*/
    |-- values/
    `-- xml/
```

## 실제 진입점

- 시작 Activity: `app/src/main/java/com/dailylog/app/MainActivity.kt`
- `Application` 클래스: `app/src/main/java/com/dailylog/app/DailyLogApp.kt`
- 기본 시작 분기:
  - 세션 토큰 없음: `LOGIN`
  - 세션 토큰 있음: `HOME`

초기 로딩은 전용 `AppScreen.SPLASH`가 아니라 `showStartupLoading` 상태와 `DailyLogLoadingScreen()`으로 처리된다. 전환 로딩은 `TRANSITION_LOADING`만 유지된다.

## MainActivity 기준 라우팅

현재 `AppScreen` enum:

- `LOGIN`
- `REGISTER`
- `FORGOT_PASSWORD`
- `DEV_HUB`
- `DEV_HUB_DIARY_LOOKUP`
- `HOME`
- `HOME_TUTORIAL`
- `DIARY`
- `DIARY_EDIT`
- `DIARY_WRITE`
- `DIARY_RESULT`
- `CALENDAR`
- `PROFILE`
- `PROFILE_EDIT`
- `INSIGHT_GRAPH`
- `SIGNUP_STEP2_EMAIL_PREVIEW`
- `TRANSITION_LOADING`

최근 제거된 미사용 enum:

- `SPLASH`
- `ONBOARDING`
- `CHECKIN`
- `FEEDBACK`

`MainActivity.kt`는 현재 아래 역할을 함께 가진다.

- 앱 권한 상태 동기화
- 화면 라우팅
- Repository 조립
- ViewModel Factory 제공
- 홈에서의 일기 작성/조회 게이트 정책
- 튜토리얼 노출 여부 저장
- 알림 권한 및 알림 스케줄 저장 처리
- 추천 평가 대기 여부 확인과 팝업 노출

## 현재 화면 흐름 메모

- 로그인 화면 진입 시 초기 권한 요청 플로우가 같이 동작한다.
- 로그인 성공 후에는 `tutorial_seen_{userId}` 값에 따라 `HOME` 또는 `HOME_TUTORIAL`로 간다.
- 홈에서 다른 주요 화면으로 이동할 때는 짧은 `TRANSITION_LOADING`을 거친다.
- 홈의 고양이/메뉴 `일기 작성`은 상위 게이트 로직을 거친 뒤 `DIARY_WRITE`로 들어간다.
- 이전 추천 평가가 남아 있으면 별도 `FEEDBACK` 페이지가 아니라 `RecommendationRatingDialog` 팝업을 먼저 띄운다.
- `DIARY` 화면은 엔트리가 없을 때 로딩 스피너 대신 `"불러올 일기가 없습니다."` 문구를 보여준다.
- 캘린더는 월 보기, 일 보기, 일정 CRUD, 일기 연결까지 모두 포함한다.
- 프로필 수정 화면에는 프로필 수정뿐 아니라 비밀번호 변경, 목적/관심사 재저장, 알림 시간 저장이 같이 들어 있다.
- `DEV_HUB`와 `SIGNUP_STEP2_EMAIL_PREVIEW`는 여전히 개발/검증용 진입점으로 남아 있다.

## 의존성 조립

`rememberAppDependencies()`에서 현재 앱 의존성을 직접 조립한다.

현재 묶이는 주요 객체:

- `SessionStore`
- `SessionRepository`
- `AuthRepository`
- `CalendarRepository`
- `CheckinRepository`
- `DiaryRepository`
- `FeedbackRepository`
- `InsightRepository`
- `NotificationSettingsRepository`
- `ProfileRepository`
- `ProfileGraphRepository`
- `TtsManager`
- `AsrManager`

현재는 `SttManager`를 별도로 만들지 않는다.

그리고 이 객체로 아래 Factory를 제공한다.

- `AuthViewModelFactory`
- `CalendarViewModelFactory`
- `DiaryViewModelFactory`
- `InsightViewModelFactory`
- `ProfileViewModelFactory`
- `DiaryWriteViewModelFactory`
- `FeedbackViewModelFactory`

최근 제거된 Factory:

- `OnboardingViewModelFactory`
- `CheckinViewModelFactory`

즉 현재 구조는 "Repository를 이미 도입했지만 DI 프레임워크 없이 `MainActivity` 내부에서 수동 조립하는 구조"다.

## UI 레이어

### 공통 화면/상태

- `ui/ViewModels.kt`
  - 인증, 프로필, 일기 작성, 일기 조회, 피드백, 인사이트, 캘린더 ViewModel 정의
- `ui/ViewModelFactories.kt`
  - Repository 기반 ViewModel Factory 모음
- `ui/Screens.kt`
  - 로그인, 회원가입, 비밀번호 찾기, 일기 조회, 캘린더, 프로필, 인사이트 같은 공통 Compose 화면 포함
- `ui/ProfileModels.kt`
  - 프로필 대시보드/그래프용 모델

최근 제거된 전용 화면/상태:

- `OnboardingScreen`
- `CheckinScreen`
- `FeedbackScreen`
- `OnboardingViewModel`
- `CheckinViewModel`

### components

- `AuthUi.kt`
  - 인증 공통 UI 조각
- `SignupStatusPopup.kt`
  - 상태 메시지 팝업
- `StartupPermissionDialog.kt`
  - 로그인/일기 작성/알림 권한 요청 시 공용 팝업

### screens

- `MainRoomHomeScreen.kt`
  - 방 씬 기반 홈 화면
  - 메뉴, 벽 달력, 고양이, 일기장, 힌트 애니메이션 포함
- `MainRoomTutorialScreen.kt`
  - 홈 사용법 튜토리얼
- `DiaryWriteScreen.kt`
  - 질문 기반 일기 작성의 현재 실제 진입 화면
- `RecommendationRatingDialog.kt`
  - 전일 추천 평가가 남아 있을 때 띄우는 팝업
- `CustomDiaryScreen.kt`
  - 일기 조회
- `DiaryEditScreen.kt`
  - 일기 수정 및 사진 편집
- `DiaryResultScreen.kt`
  - 작성 결과, 그래프/캘린더/편집 연결
- `CustomCalendarScreen.kt`
  - 월/일 캘린더와 일정 CRUD
- `CustomProfileScreen.kt`
  - 프로필 대시보드
- `CustomProfileEditScreen.kt`
  - 프로필 수정, 비밀번호 변경, 목적/관심사 재저장, 알림 설정
- `DevHubScreen.kt`
  - 개발용 진입 허브
- `SignupStep2EmailVerificationScreen.kt`
  - 개발/검증용 회원가입 이메일 인증 미리보기 화면

## 데이터 레이어

### remote

- `data/remote/api/ApiService.kt`
  - 서버 API 인터페이스
- `data/remote/api/RetrofitProvider.kt`
  - Retrofit/OkHttp 클라이언트
- `data/remote/dto/Dtos.kt`
  - 요청/응답 DTO
- `data/remote/dto/JsonParsers.kt`
  - JSON 파싱 보조 코드
- `data/remote/SessionStore.kt`
  - 토큰, 사용자 ID 등 세션 저장

### repository

- `AuthRepository`
  - 로그인, 회원가입, 프로필 관련 제출
- `SessionRepository`
  - 세션 조회/스트림/삭제
- `CheckinRepository`
  - 질문 세션과 일기 생성
- `DiaryRepository`
  - 일기 조회, 수정, 인접 일기 탐색, 사진 업로드/삭제
- `CalendarRepository`
  - 월/일 캘린더 조회, 공휴일, 일정 CRUD, 기기 캘린더 연동
- `FeedbackRepository`
  - 추천 불러오기와 평가 제출
- `InsightRepository`
  - 인사이트 그래프 조회
- `ProfileRepository`
  - 프로필 조회/수정/비밀번호 변경/탈퇴
- `ProfileGraphRepository`
  - 프로필 대시보드용 캘린더 데이터 보강
- `NotificationSettingsRepository`
  - 사용자별 알림 설정 Room 저장/조회

### local / worker / device

- `data/local/NotificationSettingsEntity.kt`
  - 같은 파일 안에 `NotificationSettingsEntity`, `NotificationSettings`, `NotificationSettingsDao`, `toModel()`이 함께 있다.
- `data/local/LocalRagStore.kt`
  - 같은 파일 안에 `RagEntryEntity`, `RagEntryDao`, `LocalRagStore`가 함께 정의돼 있다.
- `data/worker/AppDatabase.kt`
  - 현재 Entity:
    - `OfflineEventEntity`
    - `RagEntryEntity`
    - `NotificationSettingsEntity`
  - DB 버전: `2`
  - DB 이름: `dailylog.db`
- `data/worker/OfflineQueue.kt`
  - 같은 파일 안에 `OfflineEventEntity`, `OfflineEventDao`, `EventSyncWorker`, `OfflineQueue`가 함께 정의돼 있다.
- `data/device/CalendarProviderStore.kt`
  - Android Calendar Provider 연동

## 권한 / 알림 / 백그라운드 처리

현재 Manifest에 선언된 주요 권한:

- `INTERNET`
- `RECORD_AUDIO`
- `CAMERA`
- `READ_CALENDAR`
- `WRITE_CALENDAR`
- `RECEIVE_BOOT_COMPLETED`
- `POST_NOTIFICATIONS`
- `READ_MEDIA_IMAGES`
- `READ_EXTERNAL_STORAGE` (`maxSdkVersion=32`)

알림 관련 컴포넌트:

- `DiaryReminderScheduler.kt`
  - 알림 채널 생성
  - AlarmManager 예약
  - 알림 표시
- `DiaryReminderReceiver`
  - 예약 시점에 알림 발송 후 다음 알림 재예약
- `DiaryReminderBootReceiver`
  - 부팅/시간 변경 후 알림 재등록

## 리소스 메모

홈/로딩/달력/일기에서 자주 쓰는 주요 drawable 예시:

- `room_background.png`
- `paw_button.png`
- `cat.png`
- `wood_table.png`
- `diary.png`
- `rug.png`
- `flowerpot.png`
- `image_15.png`
- `image_16.png`
- `image_17.png`
- `calendar_background.png`
- `calendar_schedule_card.png`
- `calendar_event_popup_paper.png`
- `diary_result_background.png`
- `loading_cat_frame_000.png` ~ `loading_cat_frame_029.png`

폰트 리소스:

- `preahvihear_regular.ttf`
- `memoment_kkukkukk.ttf`
- `gowun_batang_regular.ttf`
- `cormorant_garamond_variable.ttf`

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
- `versionCode = 2`
- `versionName = "1.0.0-internal.1"`

현재 API 서버 설정:

- `debug`
  - `API_BASE_URL = "https://j14c108.p.ssafy.io/"`
- `release`
  - `API_BASE_URL = "https://j14c108.p.ssafy.io/"`

주요 라이브러리:

- Compose BOM `2024.10.01`
- Lifecycle `2.8.7`
- Retrofit `2.11.0`
- OkHttp `4.12.0`
- Room `2.7.2`
- WorkManager `2.10.0`
- Kotlin Serialization `1.7.3`
- `androidx.security:security-crypto`
- `com.bihe0832.android:lib-sherpa-onnx:8.2.0`

## 유지보수 시 먼저 볼 순서

1. `MainActivity.kt`
   - 현재 진입 화면
   - 권한 게이트
   - 홈 동선 정책
   - 추천 평가 팝업 연결
2. `ViewModels.kt`
   - 화면 상태 흐름
   - 원격/로컬 데이터 반영 방식
3. `data/repository/*`
   - 서버/로컬 연동 실제 로직
4. `ui/screens/*`
   - 실제 사용자 화면
5. `AndroidManifest.xml`, `DiaryReminderScheduler.kt`, `res/xml/*`
   - 권한, 파일 공유, 네트워크, 알림

## 캐시/산출물 경로

보통 직접 유지보수 대상이 아닌 경로:

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`
