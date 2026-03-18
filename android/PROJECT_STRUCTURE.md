# Android Project Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\android`

최종 갱신: `2026-03-18`

이 문서는 현재 워크스페이스의 실제 파일 구조와 실행 흐름 기준으로 정리한 문서입니다.  
이전 문서가 3월 17일 목업 구조 중심이었다면, 현재는 API 연동용 `repository` 계층과 `MainActivity`의 실제 앱 흐름을 함께 반영합니다.

## 최상위 구조

```text
android/
|-- app/
|-- gradle/
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- INTERNAL_TEST_CHECKLIST.md
|-- MAIN_PAGE_CODE_EXPLANATION.md
|-- PROJECT_STRUCTURE.md
|-- REPOSITORY_REFACTOR_PLAN.md
`-- settings.gradle.kts
```

## 실제 작업 구조

```text
android/
`-- app/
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
        |   |   |   `-- AuthUi.kt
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
            |   |-- strings.xml
            |   `-- themes.xml
            `-- xml/
                |-- file_paths.xml
                `-- network_security_config.xml
```

## 이번 비교에서 확인된 주요 차이

- 문서에 없던 `data/repository/` 계층이 현재 핵심 데이터 접근 레이어로 추가되어 있음
- `SttManager.kt`, `TtsManager.kt` 두 파일이 아니라 실제로는 `util/SttTtsManager.kt` 한 파일에 함께 정의되어 있음
- `MainActivity.kt` 기준 실제 흐름은 로그인/회원가입/온보딩/체크인/피드백/인사이트 그래프까지 포함함
- 예전 문서의 인증 설명은 `SignupStep*` 중심이었지만, 현재 메인 진입 플로우는 `CustomLoginScreen`, `CustomRegisterScreen`, `OnboardingScreen` 조합이 우선임
- 예전 문서에서 제거되었다고 적힌 일부 리소스가 현재는 다시 존재함
  - `diary_result_background.png`
  - `diary_graph_popup_paper.png`

## 앱 시작점 / 실제 라우팅

- `app/src/main/java/com/dailylog/app/MainActivity.kt`
  - 현재 시작 화면은 여전히 `DEV_HUB`
  - 권한 요청 처리
    - `RECORD_AUDIO`
    - `READ_CALENDAR`
    - `WRITE_CALENDAR`
    - `POST_NOTIFICATIONS` (Android 13+)
  - `SessionStore`, 각 `Repository`, 각 `ViewModelFactory`, `SttManager`, `TtsManager`를 이 파일에서 묶어서 주입
  - 실제 라우팅 enum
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

## 현재 기준 주요 화면

### 개발 진입 허브

- `app/src/main/java/com/dailylog/ui/screens/DevHubScreen.kt`
  - 현재 앱의 임시 시작 허브
  - 로그인, 회원가입, 온보딩, 홈, 체크인, 캘린더, 프로필, 인사이트 그래프 등으로 이동

### 인증 / 회원가입 / 온보딩

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 실제 메인 플로우에서 사용되는 공용 인증/온보딩 화면 포함
  - `CustomLoginScreen`
  - `CustomRegisterScreen`
  - `CustomForgotPasswordScreen`
  - `OnboardingScreen`

- `app/src/main/java/com/dailylog/ui/components/AuthUi.kt`
  - 인증 화면용 폰트, 색상, 입력 필드, 버튼 공통 UI

- `app/src/main/java/com/dailylog/ui/CustomAuthFlow.kt`
  - 별도 인증 조합 화면 파일
  - 현재 `MainActivity`의 주 라우팅에서는 직접 사용하지 않음

- `app/src/main/java/com/dailylog/ui/screens/SignupStep1Screen.kt` ~ `SignupStep6Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupCompleteScreen.kt`
  - 커스텀 회원가입 단계형 화면 자산
  - 현재 메인 라우팅의 기본 회원가입 흐름과는 분리된 상태

### 홈 / 튜토리얼

- `app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt`
  - 메인 방 화면
  - 프로필, 튜토리얼, 일기, 캘린더, 추천 평가 팝업 진입

- `app/src/main/java/com/dailylog/ui/screens/MainRoomTutorialScreen.kt`
  - 메인 방 튜토리얼 오버레이

### 체크인 / 전날 확인

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - `CheckinScreen`
  - `PrevDayCheckDialog`
  - 체크인 질문 응답, STT/TTS 사용, 전날 할 일 확인 다이얼로그 포함

### 일기

- `app/src/main/java/com/dailylog/ui/screens/CustomDiaryScreen.kt`
  - 저장된 일기 조회 / 수정 / 보관

- `app/src/main/java/com/dailylog/ui/screens/DiaryWriteScreen.kt`
  - 일기 작성 화면

- `app/src/main/java/com/dailylog/ui/screens/DiaryResultScreen.kt`
  - 일기 결과 화면
  - 홈 / 캘린더 / 인사이트 그래프 / 사진 첨부 액션 연결

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - `DiaryScreen`
  - `DiaryEditDialog`
  - 일부 공용 일기 UI와 프리뷰가 여기에 존재

### 추천 피드백 / 인사이트

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - `FeedbackScreen`
  - `InsightGraphScreen`

- `app/src/main/java/com/dailylog/ui/screens/RecommendationRatingDialog.kt`
  - 메인 방에서 띄우는 임시 추천 평가 팝업

### 캘린더

- `app/src/main/java/com/dailylog/ui/screens/CustomCalendarScreen.kt`
  - 현재 메인 라우팅에서 실제 사용하는 캘린더 화면
  - 월 이동, 날짜 선택, 일정 생성/삭제, 일기 연결

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - `CalendarScreen`
  - `AddCalendarEventDialog`
  - `AddCalendarEventDialogContent`
  - 공용/기본형 캘린더 UI와 팝업 구현

- `app/src/main/java/com/dailylog/ui/CalendarPopupPreview.kt`
  - 캘린더 팝업 프리뷰 분리 파일

### 프로필

- `app/src/main/java/com/dailylog/ui/screens/CustomProfileScreen.kt`
  - 프로필 메인 화면
  - 대표 감정, 연속 작성일, 주/월 그래프, 필터 토글

- `app/src/main/java/com/dailylog/ui/screens/CustomProfileEditScreen.kt`
  - 프로필 수정 화면
  - 이름/직업/지역 수정
  - 비밀번호 변경

- `app/src/main/java/com/dailylog/ui/ProfileModels.kt`
  - 프로필 대시보드/그래프 모델

## 상태 / 비즈니스 로직

- `app/src/main/java/com/dailylog/ui/ViewModels.kt`
  - `AuthViewModel`
  - `OnboardingViewModel`
  - `ProfileViewModel`
  - `CheckinViewModel`
  - `PrevDayCheckViewModel`
  - `DiaryViewModel`
  - `FeedbackViewModel`
  - `InsightViewModel`
  - `CalendarViewModel`

- `app/src/main/java/com/dailylog/ui/ViewModelFactories.kt`
  - 위 ViewModel들의 Factory 모음

## 데이터 / 저장 / 동기화

### 원격 API / 세션

- `app/src/main/java/com/dailylog/data/remote/api/ApiService.kt`
  - 서버 API 정의

- `app/src/main/java/com/dailylog/data/remote/api/RetrofitProvider.kt`
  - Retrofit / OkHttp 클라이언트 제공

- `app/src/main/java/com/dailylog/data/remote/dto/Dtos.kt`
  - 요청 / 응답 DTO

- `app/src/main/java/com/dailylog/data/remote/SessionStore.kt`
  - 단말 내 토큰/세션 저장

### Repository 계층

- `app/src/main/java/com/dailylog/data/repository/AuthRepository.kt`
  - 로그인, 회원가입, 온보딩 저장, 세션 반영

- `app/src/main/java/com/dailylog/data/repository/SessionRepository.kt`
  - 세션 저장소 래핑 및 API 클라이언트 갱신

- `app/src/main/java/com/dailylog/data/repository/CheckinRepository.kt`
  - 체크인 세션 시작, 다음 질문, 답변 제출, 일기 생성, 전날 할 일 조회

- `app/src/main/java/com/dailylog/data/repository/DiaryRepository.kt`
  - 오늘 일기, 최신 일기, 단건 조회, 수정, 보관, 사진 업로드/삭제

- `app/src/main/java/com/dailylog/data/repository/CalendarRepository.kt`
  - 월/일 캘린더 조회, 일정 생성/수정/삭제, 공휴일 정보 처리

- `app/src/main/java/com/dailylog/data/repository/ProfileRepository.kt`
  - 프로필 조회, 수정, 비밀번호 변경, 탈퇴

- `app/src/main/java/com/dailylog/data/repository/ProfileGraphRepository.kt`
  - 프로필 주간/월간 그래프에 필요한 달력 데이터 로드

- `app/src/main/java/com/dailylog/data/repository/FeedbackRepository.kt`
  - 추천 항목 선택, 평점, 완료 처리

- `app/src/main/java/com/dailylog/data/repository/InsightRepository.kt`
  - 6축 웰니스 인사이트 그래프 조회

### 로컬 / 디바이스 / 오프라인

- `app/src/main/java/com/dailylog/data/device/CalendarProviderStore.kt`
  - 안드로이드 캘린더 프로바이더 연동

- `app/src/main/java/com/dailylog/data/local/LocalRagStore.kt`
  - 로컬 저장 기반 보조 데이터 처리

- `app/src/main/java/com/dailylog/data/worker/AppDatabase.kt`
  - Room DB 정의

- `app/src/main/java/com/dailylog/data/worker/OfflineQueue.kt`
  - 오프라인 작업 큐

## 음성 유틸

- `app/src/main/java/com/dailylog/util/SttTtsManager.kt`
  - `SttManager`
  - `TtsManager`
  - 체크인과 일기 화면에서 사용하는 음성 입력/읽기 유틸

## 리소스 기준으로 자주 찾는 것

### 공통 / 인증

- `app/src/main/res/drawable/login_background2.png`
- `app/src/main/res/drawable/signup1_bg_table.png`
- `app/src/main/res/drawable/signup1_page_sheet.png`
- `app/src/main/res/drawable/signup1_line.png`
- `app/src/main/res/drawable/wood_left.png`
- `app/src/main/res/drawable/wood_right.png`
- `app/src/main/res/font/memoment_kkukkukk.ttf`
- `app/src/main/res/font/cormorant_garamond_variable.ttf`

### 메인 방

- `app/src/main/res/drawable/room_background.png`
- `app/src/main/res/drawable/wall_calendar.png`
- `app/src/main/res/drawable/window_culten.png`
- `app/src/main/res/drawable/moonlit_garden_background.png`
- `app/src/main/res/drawable/cat.png`
- `app/src/main/res/drawable/wood_table.png`
- `app/src/main/res/drawable/diary.png`
- `app/src/main/res/drawable/circular_sofa.png`
- `app/src/main/res/drawable/profile_menu_icon.png`
- `app/src/main/res/drawable/tutorial_menu_icon.png`
- `app/src/main/res/drawable/exit_button.png`

### 캘린더

- `app/src/main/res/drawable/calendar_background.png`
- `app/src/main/res/drawable/calendar_schedule_card.png`
- `app/src/main/res/drawable/calendar_add_event_popup_background.png`
- `app/src/main/res/drawable/calendar_event_popup_paper.png`
- `app/src/main/res/drawable/calendar_grid_five_rows.png`
- `app/src/main/res/drawable/calendar_grid_six_rows.png`
- `app/src/main/res/drawable/calendar_add_button.png`
- `app/src/main/res/drawable/calendar_speech_bubble.png`
- `app/src/main/res/drawable/calendar_nav_arrow.png`
- `app/src/main/res/drawable/paw_stamp.png`

### 프로필 / 감정

- `app/src/main/res/drawable/profile_edit_page_one.png`
- `app/src/main/res/drawable/profile_edit_page_two.png`
- `app/src/main/res/drawable/profile_edit_back_button.png`
- `app/src/main/res/drawable/profile_settings_reference.png`
- `app/src/main/res/drawable/emotion_happy.png`
- `app/src/main/res/drawable/emotion_sad.png`
- `app/src/main/res/drawable/emotion_fearful.png`
- `app/src/main/res/drawable/emotion_angry.png`
- `app/src/main/res/drawable/emotion_disgust.png`
- `app/src/main/res/drawable/emotion_surprised.png`

### 일기 / 결과 / 그래프

- `app/src/main/res/drawable/diary_write_background.png`
- `app/src/main/res/drawable/diary_question_box.png`
- `app/src/main/res/drawable/diary_book_open.png`
- `app/src/main/res/drawable/diary_result_background.png`
- `app/src/main/res/drawable/diary_graph_popup_paper.png`
- `app/src/main/res/drawable/diary_more_collapsed_button.png`
- `app/src/main/res/drawable/diary_edit_button.png`
- `app/src/main/res/drawable/diary_save_button.png`
- `app/src/main/res/drawable/diary_share_button.png`
- `app/src/main/res/drawable/diary_photo_button.png`
- `app/src/main/res/drawable/diary_graph_button.png`
- `app/src/main/res/drawable/diary_home_button.png`
- `app/src/main/res/drawable/diary_calendar_button.png`
- `app/src/main/res/drawable/hexagon_chart_frame.png`
- `app/src/main/res/drawable/star_full.png`
- `app/src/main/res/drawable/star_half.png`
- `app/src/main/res/drawable/star_empty.png`
- `app/src/main/res/drawable/lightbrownbox.png`

## XML / 권한 관련

- `app/src/main/AndroidManifest.xml`
  - 앱 권한 선언
  - `FileProvider` 등록

- `app/src/main/res/xml/file_paths.xml`
  - 카메라 첨부 파일 공유 경로

- `app/src/main/res/xml/network_security_config.xml`
  - 네트워크 보안 설정

## 빌드 관련 메모

- `app/build.gradle.kts`
  - `compileSdk = 35`
  - `targetSdk = 35`
  - `minSdk = 26`
  - Java / Kotlin 17
  - Compose 활성화
  - `buildConfig` 활성화
  - debug/release 별 `API_BASE_URL` 분기
  - `kapt` 기반 Room compiler 사용

- 주요 라이브러리
  - Compose BOM
  - Lifecycle Compose
  - Retrofit + Jackson
  - OkHttp + logging-interceptor
  - Room
  - WorkManager
  - AndroidX Security Crypto

## 유지보수 시 먼저 볼 순서

1. `MainActivity.kt`에서 현재 진입 화면과 실제 라우팅 확인
2. 해당 기능의 `ViewModels.kt` 상태 흐름 확인
3. 연결된 `data/repository/*`에서 API/로컬 처리 확인
4. 개별 화면은 `ui/screens/` 또는 `ui/Screens.kt`에서 확인
5. 인증 전용 공통 UI는 `ui/components/AuthUi.kt` 확인
6. 이미지/폰트 문제는 `res/drawable`, `res/font` 확인

## 참고 메모

- 현재 앱 시작 화면은 여전히 테스트용 `DEV_HUB`
- `local.properties`는 현재 수정된 상태이지만 구조 문서에는 반영 대상이 아님
- `Screens.kt`는 단일 파일 안에 공용 화면, 다이얼로그, 프리뷰가 많이 모여 있으므로 실제 수정 시 검색으로 바로 찾는 편이 빠름
- `CustomAuthFlow.kt`, `SignupStep*Screen.kt` 계열은 파일은 존재하지만 현재 메인 라우팅 기준 핵심 엔트리와는 분리되어 있으니 수정 전 사용 경로를 먼저 확인할 것

## 유지보수 때 자주 안 보는 경로

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`

위 폴더들은 대부분 캐시와 빌드 산출물입니다.
