# `apps/mobile` 폴더 구조

`apps/mobile`는 Android Compose 앱 모듈입니다. 아래에는 실제 개발에 의미 있는 소스 구조와, 현재 함께 생성되어 있는 빌드/IDE 보조 폴더를 구분해서 정리했습니다.

## 주요 소스 구조

```text
apps/mobile/
├─ app/
│  ├─ build.gradle.kts
│  ├─ proguard-rules.pro
│  └─ src/
│     └─ main/
│        ├─ AndroidManifest.xml
│        ├─ java/
│        │  └─ com/
│        │     └─ dailylog/
│        │        └─ mobile/
│        │           ├─ MainActivity.kt
│        │           ├─ data/
│        │           │  ├─ ApiClient.kt
│        │           │  ├─ AuthRepository.kt
│        │           │  └─ CheckinRepository.kt
│        │           ├─ navigation/
│        │           │  └─ AppDestination.kt
│        │           └─ ui/
│        │              ├─ components/
│        │              │  └─ AuthUi.kt
│        │              └─ screens/
│        │                 ├─ LoginScreen.kt
│        │                 ├─ SignupStep1Screen.kt
│        │                 └─ SignupStep2Screen.kt
│        └─ res/
│           ├─ drawable/
│           │  ├─ login_background.png
│           │  ├─ signup1_bg_table.png
│           │  ├─ signup1_line.png
│           │  ├─ signup1_nav_btn.png
│           │  ├─ signup1_page_sheet.png
│           │  ├─ signup1_paw.png
│           │  ├─ signup1_pencil.png
│           │  ├─ signup1_progress_bg.png
│           │  ├─ signup2_next.png
│           │  ├─ signup2_prev.png
│           │  └─ signup2_progress.png
│           ├─ font/
│           │  ├─ cormorant_garamond_variable.ttf
│           │  ├─ gowun_batang_regular.ttf
│           │  ├─ memoment_kkukkukk.ttf
│           │  └─ preahvihear_regular.ttf
│           └─ values/
│              └─ strings.xml
├─ gradle/
│  ├─ gradle-daemon-jvm.properties
│  └─ wrapper/
│     └─ gradle-wrapper.properties
├─ build.gradle.kts
├─ gradle.properties
├─ gradlew
├─ gradlew.bat
├─ local.properties
├─ README.md
└─ settings.gradle.kts
```

## 폴더별 역할

### `app`

실제 안드로이드 애플리케이션 모듈입니다.

- `app/build.gradle.kts`
  - 앱 모듈 빌드 설정
- `app/proguard-rules.pro`
  - 난독화/최적화 규칙
- `app/src/main`
  - 앱 실행에 필요한 메인 소스셋

### `app/src/main/java/com/dailylog/mobile`

Kotlin 애플리케이션 코드가 위치합니다.

- `MainActivity.kt`
  - 앱 진입 액티비티
  - `NavHost` 기반 화면 연결
  - 현재 `CheckinScreen`, `ResultScreen`, 앱 상태/흐름 제어 로직 포함
- `data/`
  - 네트워크/API 연동과 데이터 접근 계층
  - `ApiClient.kt`: API 호출 클라이언트
  - `AuthRepository.kt`: 인증 관련 데이터 처리
  - `CheckinRepository.kt`: 체크인 관련 데이터 처리
- `navigation/`
  - 화면 경로 정의
  - `AppDestination.kt`: 로그인, 회원가입, 체크인, 결과 화면 라우트
- `ui/components/`
  - 인증 화면 공통 입력창, 버튼, 폰트/색상 정의
  - `AuthUi.kt`: `FigmaInputField`, `FigmaActionButton`, `SignupLineField` 등 공통 UI
- `ui/screens/`
  - 화면별 Compose 파일
  - `LoginScreen.kt`: 로그인 화면
  - `SignupStep1Screen.kt`: 회원가입 1단계 화면
  - `SignupStep2Screen.kt`: 회원가입 2단계 화면

### `app/src/main/res`

안드로이드 리소스 폴더입니다.

- `drawable/`
  - 로그인/회원가입 화면에 사용하는 이미지 에셋
- `font/`
  - 앱에서 사용하는 커스텀 폰트
  - 현재 포함 폰트:
  - `cormorant_garamond_variable.ttf`
  - `gowun_batang_regular.ttf`
  - `preahvihear_regular.ttf`
  - `memoment_kkukkukk.ttf`
- `values/strings.xml`
  - 문자열 리소스

### `gradle`

Gradle Wrapper 및 JVM 관련 설정 폴더입니다.

- `wrapper/gradle-wrapper.properties`
  - 프로젝트에서 사용할 Gradle 버전 설정
- 현재 `gradle-wrapper.jar`는 없는 상태이므로 wrapper 실행 복구가 필요함
- `gradle-daemon-jvm.properties`
  - Gradle 실행 JVM 설정

## 함께 존재하는 생성/보조 폴더

현재 `apps/mobile` 안에는 아래와 같은 자동 생성 폴더도 존재합니다.

```text
apps/mobile/
├─ .gradle/
├─ .idea/
├─ .kotlin/
└─ app/build/
```

각 폴더 의미:

- `.gradle/`
  - Gradle 캐시 및 빌드 상태 정보
- `.idea/`
  - Android Studio/IntelliJ 프로젝트 설정
- `.kotlin/`
  - Kotlin 관련 캐시
- `app/build/`
  - APK, 중간 산출물, 컴파일 결과 등 빌드 출력물

이 폴더들은 보통 소스 자체보다는 개발 환경이나 빌드 과정에서 자동 생성되는 영역입니다.

## 현재 코드 흐름 요약

- `ui/screens`
  - 로그인/회원가입 화면 UI 담당
- `ui/components`
  - 인증 화면 공통 UI 담당
- `navigation`
  - 화면 라우트 이름 정의
- `MainActivity.kt`
  - 상태 보관
  - 화면 전환
  - 로그인/회원가입/체크인 흐름 제어
- `data`
  - 서버 통신 및 응답 변환 담당

## 요약

`apps/mobile`의 핵심은 다음 두 축입니다.

- `app/src/main/java`: 앱 동작 코드
- `app/src/main/res`: 화면 리소스

그리고 나머지 `gradle`, `build.gradle.kts`, `settings.gradle.kts`, `gradlew*`는 이 앱을 빌드하고 실행하기 위한 프로젝트 설정 파일들입니다.
