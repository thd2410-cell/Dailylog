# Android Project Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android`

최종 갱신: `2026-03-17`

이 문서는 전체 트리를 모두 나열하는 대신, 실제 유지보수할 때 바로 찾아야 하는 파일과 최근 기준 화면 구성을 정리한 문서입니다.

## 최상위 구조

```text
android/
|-- app/
|-- gradle/
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- local.properties
|-- PROJECT_STRUCTURE.md
`-- settings.gradle.kts
```

## 실제 작업 구조

```text
android/
`-- app/
    |-- build.gradle.kts
    |-- proguard-rules.pro
    `-- src/
        `-- main/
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
            |   |   |   |-- AppBodyFamily.kt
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
            |       |-- SttManager.kt
            |       `-- TtsManager.kt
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

## 앱 시작점 / 화면 연결

- `app/src/main/java/com/dailylog/app/MainActivity.kt`
  - 현재 임시 시작 화면은 `DEV_HUB`
  - `AppScreen` 라우팅 관리
  - 메인 방, 튜토리얼, 캘린더, 프로필, 일기 결과, 개인정보 수정 연결
  - 임시 추천 평가 팝업 `RecommendationRatingDialog`도 여기서 제어

- `app/src/main/java/com/dailylog/ui/CustomAuthFlow.kt`
  - 로그인/회원가입/비밀번호 찾기 흐름용 조합 화면

## 현재 기준 주요 화면

### 메인 방 / 튜토리얼

- `app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt`
  - 메인 방 화면
  - 우상단 메뉴 확장 버튼
  - 캘린더, 고양이, 일기장 클릭 동작
  - `추천 평가하기`, `임시 페이지` 진입 메뉴 포함

- `app/src/main/java/com/dailylog/ui/screens/MainRoomTutorialScreen.kt`
  - 메인 방 튜토리얼 오버레이
  - 반투명 오버레이 + 강조 요소 + 설명 박스
  - 좌우 화면 터치로 이전/다음 페이지 이동

### 프로필

- `app/src/main/java/com/dailylog/ui/screens/CustomProfileScreen.kt`
  - 프로필 메인 화면
  - 최근 7일 대표 감정 이모지
  - 연속 작성일
  - 주간 막대 그래프 / 월간 꺾은선 그래프
  - 12개 감정 필터, 최대 3개 선택

- `app/src/main/java/com/dailylog/ui/screens/CustomProfileEditScreen.kt`
  - 개인정보 수정 2페이지 화면
  - 이름/직업/지역
  - 비밀번호 변경
  - 관심사 / 사용목적 / 알람 시간 팝업

- `app/src/main/java/com/dailylog/ui/ProfileModels.kt`
  - 프로필 그래프/필터 화면 모델

### 달력

- `app/src/main/java/com/dailylog/ui/screens/CustomCalendarScreen.kt`
  - 커스텀 달력 메인 화면
  - 5주/6주 내부 그리드 처리
  - 일정 카드 / 하단 대화풍 안내 / 일정 추가 버튼

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 공용 `CalendarScreen`
  - `AddCalendarEventDialog`
  - `AddCalendarEventDialogContent`

- `app/src/main/java/com/dailylog/ui/CalendarPopupPreview.kt`
  - 일정 추가 팝업 전용 프리뷰 파일

### 일기

- `app/src/main/java/com/dailylog/ui/screens/DiaryWriteScreen.kt`
  - 일기 작성 화면

- `app/src/main/java/com/dailylog/ui/screens/DiaryResultScreen.kt`
  - 일기 결과 화면
  - 책 배경, 감정 아이콘, 첨부사진, 그래프 팝업

- `app/src/main/java/com/dailylog/ui/screens/CustomDiaryScreen.kt`
  - 커스텀 일기 상세/결과 계열 화면

- `app/src/main/java/com/dailylog/ui/screens/RecommendationRatingDialog.kt`
  - 추천 활동 평가 팝업
  - 반별 포함 10점 만점
  - 팝업 전용 안정 프리뷰 포함

### 인증 / 회원가입

- `app/src/main/java/com/dailylog/ui/screens/LoginScreen.kt`
- `app/src/main/java/com/dailylog/ui/screens/ForgotPasswordScreen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep1Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep2Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep3Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep4Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep5Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep6Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupCompleteScreen.kt`

### 기타

- `app/src/main/java/com/dailylog/ui/screens/DevHubScreen.kt`
  - 개발용 임시 진입 화면

## 상태 / 비즈니스 로직

- `app/src/main/java/com/dailylog/ui/ViewModels.kt`
  - 화면 상태
  - 프로필 그래프 집계
  - 주/월 이동 및 필터 상태

- `app/src/main/java/com/dailylog/ui/ViewModelFactories.kt`
  - ViewModel 생성 의존성 연결

- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 공용 Compose 화면
  - 공용 차트 / 공용 다이얼로그 / 이전날 확인 / 일정 추가

## 데이터 / 저장 / 동기화

### 원격 API

- `app/src/main/java/com/dailylog/data/remote/api/ApiService.kt`
- `app/src/main/java/com/dailylog/data/remote/api/RetrofitProvider.kt`
- `app/src/main/java/com/dailylog/data/remote/dto/Dtos.kt`
- `app/src/main/java/com/dailylog/data/remote/SessionStore.kt`

### 로컬 / 오프라인

- `app/src/main/java/com/dailylog/data/local/LocalRagStore.kt`
- `app/src/main/java/com/dailylog/data/worker/OfflineQueue.kt`
- `app/src/main/java/com/dailylog/data/worker/AppDatabase.kt`
- `app/src/main/java/com/dailylog/data/device/CalendarProviderStore.kt`

## 리소스 기준으로 자주 찾는 것

### 공통 배경 / 종이 / 팝업

- `app/src/main/res/drawable/wood_table_background.png`
- `app/src/main/res/drawable/calendar_schedule_card.png`
- `app/src/main/res/drawable/calendar_background.png`
- `app/src/main/res/drawable/calendar_add_event_popup_background.png`
- `app/src/main/res/drawable/calendar_event_popup_paper.png`
- `app/src/main/res/drawable/login_background2.png`

### 메인 방 관련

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
- `app/src/main/res/drawable/arrow_down_button.png`
- `app/src/main/res/drawable/arrow_up_button.png`
- `app/src/main/res/drawable/exit_button.png`

### 프로필 관련

- `app/src/main/res/drawable/back_icon1.png`
- `app/src/main/res/drawable/profile_settings_reference.png`
- `app/src/main/res/drawable/calendar_nav_arrow.png`
- `app/src/main/res/drawable/emotion_happy.png`
- `app/src/main/res/drawable/emotion_sad.png`
- `app/src/main/res/drawable/emotion_fearful.png`
- `app/src/main/res/drawable/emotion_angry.png`
- `app/src/main/res/drawable/emotion_disgust.png`
- `app/src/main/res/drawable/emotion_surprised.png`

### 캘린더 관련

- `app/src/main/res/drawable/calendar_back_button.png`
- `app/src/main/res/drawable/calendar_grid_five_rows.png`
- `app/src/main/res/drawable/calendar_grid_six_rows.png`
- `app/src/main/res/drawable/calendar_add_button.png`
- `app/src/main/res/drawable/paw_stamp.png`

### 일기 결과 / 그래프 / 추천 평가

- `app/src/main/res/drawable/diary_book_open.png`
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

## 현재 구조에서 주의할 점

- 앱 시작 화면은 현재 테스트용으로 `DEV_HUB`
- 프로필 화면은 비로그인 상태에서도 목업 데이터로 열리도록 처리됨
- 메인 방의 `추천 평가하기`는 현재 임시 팝업 연결
- 팝업 프리뷰는 `Dialog` 직접 프리뷰보다 `...Content` 분리 방식 사용
- 일부 예전 리소스명은 제거됨
  - `diary_result_background`
  - `diary_graph_popup_paper`
  - 여러 reference 이미지 일부

## XML / 권한 관련

- `app/src/main/AndroidManifest.xml`
  - 권한, `FileProvider` 등록
- `app/src/main/res/xml/file_paths.xml`
  - 카메라 임시 파일 공유 경로
- `app/src/main/res/xml/network_security_config.xml`
  - 네트워크 보안 설정

## 빌드 관련 메모

- 루트 `build.gradle.kts`
  - Kotlin / 플러그인 버전
- `app/build.gradle.kts`
  - Android 앱 모듈 설정
- Room은 현재 `kapt` 사용
- 경고로 남아 있는 항목
  - 일부 deprecated Gradle 옵션
  - Room schema export 미설정
  - 일부 Compose material deprecated API

## 새 화면 추가 시 최소 확인 순서

1. `ui/screens/` 또는 `ui/`에 화면/팝업 파일 추가
2. `MainActivity.kt`에 라우팅 연결
3. 상태가 필요하면 `ViewModels.kt` / `ProfileModels.kt` 등 상태 모델 반영
4. 공용 다이얼로그/차트면 `Screens.kt` 재사용 여부 확인
5. 필요한 drawable/font 추가
6. 프리뷰는 가능하면 `Dialog`가 아닌 content composable 기준으로 추가

## 유지보수 때 자주 안 보는 경로

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`

위 폴더들은 대부분 캐시와 빌드 산출물입니다.
