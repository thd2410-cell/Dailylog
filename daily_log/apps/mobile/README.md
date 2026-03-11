# mobile

DailyLog Android 앱(Compose) 개발환경 골격입니다.

## 요구 환경

- Android Studio (최신 안정 버전)
- Android SDK 35
- JDK 17+

## 시작 방법

1. Android Studio에서 `apps/mobile` 폴더를 Open
2. Gradle Sync 실행
3. 에뮬레이터/디바이스 선택 후 Run

CLI 빌드 확인:

```powershell
.\gradlew.bat assembleDebug
```

## 참고

- 현재는 환경 부팅 목적의 최소 Compose 화면만 포함
- 기능 구현은 `app/src/main/java/com/dailylog/mobile`부터 진행
