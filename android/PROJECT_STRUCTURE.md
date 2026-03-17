# Android Project Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android`

최종 갱신: `2026-03-16`

이 문서는 전체 트리를 다 적는 대신, 실제 유지보수할 때 바로 찾게 되는 파일과 폴더만 정리한 문서입니다.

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
            |   |   |-- CustomAuthFlow.kt
            |   |   |-- Screens.kt
            |   |   |-- ViewModelFactories.kt
            |   |   |-- ViewModels.kt
            |   |   |-- components/
            |   |   |   `-- AuthUi.kt
            |   |   `-- screens/
            |   |       |-- CustomCalendarScreen.kt
            |   |       |-- DevHubScreen.kt
            |   |       |-- DiaryResultScreen.kt
            |   |       |-- DiaryWriteScreen.kt
            |   |       |-- ForgotPasswordScreen.kt
            |   |       |-- LoginScreen.kt
            |   |       |-- MainRoomHomeScreen.kt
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

## 화면 기준으로 어디를 보면 되는지

### 1. 앱 시작점 / 화면 연결

- `app/src/main/java/com/dailylog/app/MainActivity.kt`
  - 앱 진입 화면
  - Dev Hub 연결
  - 결과 화면, 달력 화면, 홈 화면 이동 연결
- `app/src/main/java/com/dailylog/ui/CustomAuthFlow.kt`
  - 인증 흐름 전환

### 2. 핵심 커스텀 화면

- `app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt`
  - 메인 방 화면
- `app/src/main/java/com/dailylog/ui/screens/CustomCalendarScreen.kt`
  - 커스텀 달력 화면
  - 배경 달력, 표 오버레이, 오늘 하이라이트 처리
- `app/src/main/java/com/dailylog/ui/screens/DiaryWriteScreen.kt`
  - 일기 작성 화면
  - 질문 플로우, 스킵 횟수, 진행 바
- `app/src/main/java/com/dailylog/ui/screens/DiaryResultScreen.kt`
  - 일기 결과 화면
  - 일기장 본문, 감정 이모지, 더보기 메뉴, 사진 첨부, 그래프 팝업
- `app/src/main/java/com/dailylog/ui/screens/DevHubScreen.kt`
  - 개발용 화면 진입 허브

### 3. 회원가입/인증 화면

- `app/src/main/java/com/dailylog/ui/screens/LoginScreen.kt`
- `app/src/main/java/com/dailylog/ui/screens/ForgotPasswordScreen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep1Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep2Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep3Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep4Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep5Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupStep6Screen.kt`
- `app/src/main/java/com/dailylog/ui/screens/SignupCompleteScreen.kt`

## 상태 / 비즈니스 로직

- `app/src/main/java/com/dailylog/ui/ViewModels.kt`
  - 화면 상태와 주요 액션
  - 캘린더 날짜 열기 같은 화면 제어 로직 포함
- `app/src/main/java/com/dailylog/ui/ViewModelFactories.kt`
  - ViewModel 생성 의존성 연결
- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 공용 Compose 화면/다이얼로그/차트
  - `HexagonRadarChart` 등 공용 UI 포함

## 데이터 / 저장 / 동기화

### 원격 API

- `app/src/main/java/com/dailylog/data/remote/api/ApiService.kt`
- `app/src/main/java/com/dailylog/data/remote/api/RetrofitProvider.kt`
- `app/src/main/java/com/dailylog/data/remote/dto/Dtos.kt`
- `app/src/main/java/com/dailylog/data/remote/SessionStore.kt`

### 로컬 / 오프라인

- `app/src/main/java/com/dailylog/data/local/LocalRagStore.kt`
  - 로컬 엔트리 저장
- `app/src/main/java/com/dailylog/data/worker/OfflineQueue.kt`
  - 오프라인 큐
- `app/src/main/java/com/dailylog/data/worker/AppDatabase.kt`
  - Room DB
- `app/src/main/java/com/dailylog/data/device/CalendarProviderStore.kt`
  - 디바이스 캘린더 연동

## 리소스 기준으로 찾기

### 달력 관련

- `app/src/main/res/drawable/calendar_background.png`
- `app/src/main/res/drawable/calendar_grid_five_rows.png`
- `app/src/main/res/drawable/calendar_grid_six_rows.png`
- `app/src/main/res/drawable/calendar_back_button.png`
- `app/src/main/res/drawable/calendar_nav_arrow.png`
- `app/src/main/res/drawable/paw_stamp.png`

### 일기 작성 관련

- `app/src/main/res/drawable/diary_write_background.png`
- `app/src/main/res/drawable/diary_cat_face.png`
- `app/src/main/res/drawable/diary_question_box.png`

### 일기 결과 관련

- `app/src/main/res/drawable/diary_result_background.png`
- `app/src/main/res/drawable/diary_book_open.png`
- `app/src/main/res/drawable/diary_more_collapsed_button.png`
- `app/src/main/res/drawable/diary_edit_button.png`
- `app/src/main/res/drawable/diary_save_button.png`
- `app/src/main/res/drawable/diary_share_button.png`
- `app/src/main/res/drawable/diary_photo_button.png`
- `app/src/main/res/drawable/diary_graph_button.png`
- `app/src/main/res/drawable/diary_home_button.png`
- `app/src/main/res/drawable/diary_calendar_button.png`
- `app/src/main/res/drawable/diary_graph_popup_paper.png`
- `app/src/main/res/drawable/hexagon_chart_frame.png`

### 감정 이모지 리소스

- `app/src/main/res/drawable/emotion_happy.png`
- `app/src/main/res/drawable/emotion_sad.png`
- `app/src/main/res/drawable/emotion_fearful.png`
- `app/src/main/res/drawable/emotion_angry.png`
- `app/src/main/res/drawable/emotion_disgust.png`
- `app/src/main/res/drawable/emotion_surprised.png`

## XML / 권한 관련

- `app/src/main/AndroidManifest.xml`
  - 권한, `FileProvider` 등록 확인
- `app/src/main/res/xml/file_paths.xml`
  - 카메라 임시 파일 공유 경로
- `app/src/main/res/xml/network_security_config.xml`
  - 네트워크 보안 설정

## 빌드 관련 메모

- 루트 `build.gradle.kts`
  - Kotlin/플러그인 레벨 설정
- `app/build.gradle.kts`
  - Android 앱 모듈 설정
  - Room 현재는 `kapt` 사용
- 최근 Room/Kotlin 호환 이슈 때문에 `ksp`가 아니라 `kapt` 기준으로 맞춰져 있음

## 새 화면 추가 시 최소 확인 순서

1. `ui/screens/`에 화면 파일 추가
2. `MainActivity.kt` 또는 흐름 파일에 진입 경로 연결
3. 상태가 필요하면 `ViewModels.kt`와 `ViewModelFactories.kt` 수정
4. 공용 차트/다이얼로그가 필요하면 `Screens.kt` 재사용 여부 확인
5. 필요한 이미지와 버튼을 `res/drawable/`에 추가
6. 카메라/파일 접근이 있으면 `AndroidManifest.xml`, `file_paths.xml`도 확인

## 유지보수 때 자주 안 보는 경로

- `.gradle/`
- `.kotlin/`
- `build/`
- `app/build/`
- `.idea/`

위 폴더들은 대부분 캐시와 빌드 산출물입니다.
