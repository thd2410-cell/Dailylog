# Android Maintenance Structure

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android`

생성 시점: `2026-03-13`

이 문서는 전체 트리가 아니라, 실제 유지보수와 화면 추가 때 자주 보는 구조만 정리한 문서입니다.

## 자주 보는 최상위 파일

```text
android/
|-- app/
|-- gradle/
|-- build.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- local.properties
`-- settings.gradle.kts
```

## 실제 작업용 구조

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
            |   |       |-- LoginScreen.kt
            |   |       |-- ForgotPasswordScreen.kt
            |   |       |-- SignupStep1Screen.kt
            |   |       |-- SignupStep2Screen.kt
            |   |       `-- SignupStep3Screen.kt
            |   `-- util/
            |       `-- SttTtsManager.kt
            `-- res/
                |-- drawable/
                |-- font/
                |-- values/
                |   |-- strings.xml
                |   `-- themes.xml
                `-- xml/
                    `-- network_security_config.xml
```

## 어디를 수정하면 되는지

### 1. 새 화면 추가

- `app/src/main/java/com/dailylog/ui/screens/`
  - 새 Compose 화면 파일을 추가하는 위치
- `app/src/main/java/com/dailylog/ui/Screens.kt`
  - 화면 라우트, 화면 전환 정의를 확인할 위치
- `app/src/main/java/com/dailylog/ui/CustomAuthFlow.kt`
  - 인증 흐름 안에서 화면 이동을 연결할 가능성이 있는 위치
- `app/src/main/java/com/dailylog/app/MainActivity.kt`
  - 네비게이션 시작점 또는 앱 진입 흐름 확인용

### 2. 화면 상태/비즈니스 로직 수정

- `app/src/main/java/com/dailylog/ui/ViewModels.kt`
  - 화면별 상태와 로직이 모여 있을 가능성이 높은 파일
- `app/src/main/java/com/dailylog/ui/ViewModelFactories.kt`
  - ViewModel 생성 의존성 연결 위치

### 3. 공통 UI 수정

- `app/src/main/java/com/dailylog/ui/components/AuthUi.kt`
  - 로그인/회원가입 계열 공통 입력 UI 수정 위치

### 4. API 연동 수정

- `app/src/main/java/com/dailylog/data/remote/api/ApiService.kt`
  - API 인터페이스 정의
- `app/src/main/java/com/dailylog/data/remote/api/RetrofitProvider.kt`
  - Retrofit 설정, base URL, converter, client 확인 위치
- `app/src/main/java/com/dailylog/data/remote/dto/Dtos.kt`
  - 요청/응답 DTO 수정 위치
- `app/src/main/java/com/dailylog/data/remote/SessionStore.kt`
  - 세션/토큰/로그인 상태 저장 관련 위치

### 5. 로컬 저장/오프라인 처리 수정

- `app/src/main/java/com/dailylog/data/worker/AppDatabase.kt`
  - Room DB 정의
- `app/src/main/java/com/dailylog/data/worker/OfflineQueue.kt`
  - 오프라인 큐 처리
- `app/src/main/java/com/dailylog/data/local/LocalRagStore.kt`
  - 로컬 데이터 저장 로직

### 6. 리소스 수정

- `app/src/main/res/drawable/`
  - 이미지 리소스 추가/교체
- `app/src/main/res/font/`
  - 폰트 리소스
- `app/src/main/res/values/strings.xml`
  - 문자열 리소스
- `app/src/main/res/values/themes.xml`
  - 테마/스타일
- `app/src/main/res/xml/network_security_config.xml`
  - 네트워크 보안 설정

## 실무 기준으로 자주 안 보는 구조

- `.gradle/`, `.kotlin/`, `build/`, `app/build/`
  - 빌드 산출물과 캐시
- `.idea/`, `app/.idea/`
  - Android Studio 설정 파일

## 화면 추가 시 최소 확인 순서

1. `ui/screens/`에 화면 파일 추가
2. `Screens.kt`에 라우트 또는 화면 연결 추가
3. 필요하면 `ViewModels.kt`와 `ViewModelFactories.kt` 수정
4. 필요한 API/DTO가 있으면 `data/remote/` 하위 수정
5. 이미지/문자열이 필요하면 `res/` 하위 추가
