# `apps/mobile` 스택 및 라이브러리 정리

이 문서는 `daily_log/apps/mobile` 프로젝트의 현재 Kotlin/Gradle/Android/Compose 버전과 적용된 주요 라이브러리를 정리한 문서입니다.

## 기본 개발 스택

- Kotlin: `2.0.21`
- Kotlin Compose Plugin: `2.0.21`
- Android Gradle Plugin(AGP): `8.13.2`
- Gradle Wrapper: `8.14.4`
- Java Source/Target: `17`
- Kotlin JVM Target: `17`

## Android 설정

- `compileSdk`: `35`
- `targetSdk`: `35`
- `minSdk`: `28`
- `applicationId`: `com.dailylog.mobile`
- `versionCode`: `1`
- `versionName`: `0.1.0`

## Compose 관련 버전

- Compose BOM: `2024.10.01`
- Compose UI: BOM 기준 사용
- Compose UI Tooling Preview: BOM 기준 사용
- Material3: BOM 기준 사용

## 현재 적용된 주요 라이브러리

### Android / Compose

- `androidx.core:core-ktx:1.15.0`
- `androidx.activity:activity-compose:1.9.3`
- `androidx.compose.ui:ui`
- `androidx.compose.ui:ui-tooling-preview`
- `androidx.compose.material3:material3`

### Lifecycle

- `androidx.lifecycle:lifecycle-runtime-ktx:2.8.7`
- `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7`

### Navigation

- `androidx.navigation:navigation-compose:2.8.4`

### Coroutine

- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0`

### Debug / Preview

- `androidx.compose.ui:ui-tooling`
- `androidx.compose.ui:ui-test-manifest`

## 현재 프로젝트 특징

- Jetpack Compose 기반 UI 프로젝트
- Navigation Compose로 화면 이동 처리
- Android 앱 모듈 단일 구조
- Kotlin DSL(`build.gradle.kts`) 사용
- Java 17 / Kotlin 2.0 계열 환경

## 반응형 UI 라이브러리 검토 시 확인할 조건

새 라이브러리를 추가할 때는 아래 기준을 확인하는 것이 좋습니다.

- Kotlin `2.0.21`과 호환되는지
- Compose BOM `2024.10.01`과 충돌하지 않는지
- `minSdk 28` 지원 여부
- AGP `8.13.2` 환경에서 문제 없는지
- Java 17 환경에서 정상 동작하는지

## 관련 파일

- `daily_log/apps/mobile/build.gradle.kts`
- `daily_log/apps/mobile/app/build.gradle.kts`
- `daily_log/apps/mobile/settings.gradle.kts`
- `daily_log/apps/mobile/gradle/wrapper/gradle-wrapper.properties`

## 한 줄 요약

현재 `apps/mobile`은 Kotlin `2.0.21`, AGP `8.13.2`, Gradle `8.14.4`, Java `17`, Compose BOM `2024.10.01` 기반의 Jetpack Compose Android 프로젝트입니다.
