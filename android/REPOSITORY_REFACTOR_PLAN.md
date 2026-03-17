# Repository / StateHolder / Persistence 정리 설계안

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android`

최종 갱신: `2026-03-17`

이 문서는 현재 프로젝트를 기준으로 `Repository + StateHolder(ViewModel) + local persistence(DataStore/Room)` 구조로 정리하기 위한 설계안입니다.

## 1. 현재 문제 구조

현재 구조의 핵심 문제는 `ViewModel`이 너무 많은 책임을 직접 가지고 있다는 점입니다.

### 현재 확인된 문제

- `ViewModel`이 직접 `ApiService`를 호출함
- `ViewModel`이 직접 `SessionStore`를 호출함
- `ViewModel`이 직접 `RetrofitProvider.invalidate()`를 호출함
- 화면 상태, 서버 통신, 로컬 저장, 캐시 전략이 한 클래스에 섞여 있음
- `ViewModelFactory`도 단순히 `ApiService`와 `SessionStore`를 바로 주입하는 수준이라 계층 분리가 약함
- 일부 화면은 목업 상태와 실제 상태가 `MainActivity`에 섞여 있음

### 실제로 확인된 예

- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)
  - `AuthViewModel`이 `api.login`, `sessionStore.saveSession`, `sessionStore.saveProfile` 직접 호출
  - `ProfileViewModel`이 `api.getProfile`, `api.updateProfile`, `sessionStore.saveProfile`, `api.calendarMonth` 직접 호출
  - `CalendarViewModel`이 `api.calendarMonth`, `api.calendarDay`, `api.createCalendarEvent`, `api.deleteCalendarEvent` 직접 호출
  - `DiaryViewModel`이 `api.editDiary`, `api.archiveDiary`, `api.uploadPhoto` 직접 호출
  - `FeedbackViewModel`, `CheckinViewModel`, `InsightViewModel`도 동일 패턴

- [ViewModelFactories.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModelFactories.kt)
  - 각 ViewModel에 `ApiService`, `SessionStore`, `Context`를 직접 주입
  - Repository 계층이 없어서 ViewModel이 데이터 소스 세부사항을 모두 앎

- [MainActivity.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\app\MainActivity.kt)
  - `useMockProfile`, `mockWeeklyFilters`, `mockMonthCursor` 등 테스트용 상태가 라우팅 레벨에 존재
  - 화면별 상태와 데이터 소스 정책이 Activity 쪽으로 새어 나와 있음

### 구조적으로 생기는 문제

- 테스트하기 어려움
- API 변경 시 ViewModel 수정 범위가 큼
- 오프라인 전략을 넣기 어려움
- 동일 데이터의 source of truth가 애매함
- 화면이 늘어날수록 `MainActivity`와 `ViewModels.kt`가 계속 비대해짐

## 2. 목표 구조

정리 후 목표는 아래와 같습니다.

```text
UI(Composable)
  -> ViewModel(StateHolder)
    -> Repository
      -> Remote(ApiService)
      -> Local(DataStore / Room)
      -> Device(CalendarProviderStore 등)
```

### 역할 분리

- `Composable`
  - 상태 표시
  - 사용자 입력 전달

- `ViewModel`
  - 화면 상태 관리
  - UI 이벤트 처리
  - Repository 결과를 `UiState`로 변환

- `Repository`
  - 서버/로컬/메모리 데이터 조합
  - 캐시 정책
  - 저장 정책
  - source of truth 제공

- `DataStore`
  - 세션, 토큰, 온보딩 여부, 간단한 설정

- `Room`
  - 오프라인 캐시
  - 임시 저장
  - 최근 조회 결과

## 3. 어떤 Repository를 먼저 만들면 되는지

우선순위는 “현재 직접 의존이 심하고, 화면 영향이 큰 것”부터 가는 게 맞습니다.

### 1순위: AuthRepository / SessionRepository

대상:
- 로그인
- 회원가입
- 세션 저장
- 온보딩 완료 여부
- 로그아웃/계정 삭제 후 세션 정리

이유:
- 현재 `AuthViewModel`, `OnboardingViewModel`, `ProfileViewModel`이 모두 `SessionStore`를 직접 다룸
- 세션은 앱 전역 흐름에 영향을 주므로 먼저 정리해야 함

추천 분리:
- `AuthRepository`
  - login
  - register
  - forgot/reset password
- `SessionRepository`
  - currentUserId
  - currentNickname
  - onboardingDone
  - save/clear session

### 2순위: ProfileRepository

대상:
- 프로필 조회
- 프로필 수정
- 비밀번호 변경
- 계정 삭제
- 프로필 그래프용 월별 캘린더 캐시

이유:
- 현재 `ProfileViewModel`이 프로필 API와 그래프용 캘린더 API를 동시에 갖고 있음
- 세션 저장과 그래프 캐시가 섞여 있음

추천 분리:
- `ProfileRepository`
  - getProfile
  - updateProfile
  - changePassword
  - deleteAccount
- `ProfileAnalyticsRepository` 또는 `ProfileGraphRepository`
  - calendarMonth 캐시
  - 주간/월간 그래프용 집계 데이터

### 3순위: CalendarRepository

대상:
- 월간 데이터
- 특정 날짜 데이터
- 일정 생성/수정/삭제
- 휴일 데이터

이유:
- 캘린더는 원격 데이터 + 로컬/디바이스 연동 여지가 큼
- 오프라인 캐시를 붙이기 좋은 영역

추천 분리:
- `CalendarRepository`
  - observeMonth / getMonth
  - getDay
  - createEvent
  - updateEvent
  - deleteEvent
  - getHolidayDates

### 4순위: DiaryRepository

대상:
- 오늘 일기
- 일기 상세
- 일기 수정/보관
- 사진 업로드/삭제

이유:
- 결과 화면, 최근 일기, 사진 첨부와 연결
- Room draft / photo metadata 캐시 확장 가능

### 5순위: FeedbackRepository / CheckinRepository / InsightRepository

이유:
- 기능은 중요하지만 앞선 Auth/Profile/Calendar/Diary에 비해 전역 구조 영향은 약간 덜 큼
- 앞의 패턴을 만든 후 옮기면 훨씬 빠름

## 4. 저장 계층 기준 제안

### DataStore에 둘 것

- access token
- userId
- nickname
- onboardingDone
- 알림 on/off
- 마지막 선택 필터 정도의 소형 UI 설정

현재 대응 파일:
- [SessionStore.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\data\remote\SessionStore.kt)

권장 방향:
- `SessionStore`를 `PreferencesDataStore` 기반 영속 저장 어댑터로 유지
- 외부에서는 `SessionRepository`를 통해서만 접근

### Room에 둘 것

- 캘린더 월 캐시
- 날짜별 일정 캐시
- 최근 일기 목록 캐시
- 일기 초안
- 추천 평가 임시 저장
- 사진 메타데이터 캐시

현재 대응 파일:
- [AppDatabase.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\data\worker\AppDatabase.kt)
- [LocalRagStore.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\data\local\LocalRagStore.kt)

권장 방향:
- 도메인별 Entity/Dao 추가
- `OfflineQueue`는 Repository 하위에서 쓰게 정리

## 5. 제안하는 패키지 구조

```text
app/src/main/java/com/dailylog/
|-- data/
|   |-- local/
|   |   |-- datastore/
|   |   |   `-- SessionLocalDataSource.kt
|   |   |-- db/
|   |   |   |-- AppDatabase.kt
|   |   |   |-- calendar/
|   |   |   |-- diary/
|   |   |   `-- profile/
|   |   `-- device/
|   |       `-- CalendarProviderStore.kt
|   |-- remote/
|   |   |-- api/
|   |   `-- datasource/
|   |       |-- AuthRemoteDataSource.kt
|   |       |-- ProfileRemoteDataSource.kt
|   |       |-- CalendarRemoteDataSource.kt
|   |       `-- DiaryRemoteDataSource.kt
|   `-- repository/
|       |-- AuthRepository.kt
|       |-- SessionRepository.kt
|       |-- ProfileRepository.kt
|       |-- CalendarRepository.kt
|       |-- DiaryRepository.kt
|       |-- FeedbackRepository.kt
|       |-- CheckinRepository.kt
|       `-- InsightRepository.kt
`-- ui/
    |-- state/
    `-- screens/
```

## 6. 파일 단위 작업 순서

### 단계 0. 기준선 확보

작업:
- 현재 빌드 성공 상태 유지
- 테스트 시작점/목업 분기 현황 메모

대상 파일:
- [MainActivity.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\app\MainActivity.kt)
- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)

### 단계 1. Session/Auth 계층 분리

추가 파일:
- `data/repository/SessionRepository.kt`
- `data/repository/AuthRepository.kt`

수정 파일:
- [SessionStore.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\data\remote\SessionStore.kt)
- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)
- [ViewModelFactories.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModelFactories.kt)

목표:
- `AuthViewModel`에서 `ApiService`, `SessionStore`, `RetrofitProvider.invalidate()` 직접 제거
- `OnboardingViewModel`도 `SessionRepository` 사용

### 단계 2. ProfileRepository 분리

추가 파일:
- `data/repository/ProfileRepository.kt`
- `data/repository/ProfileGraphRepository.kt`

수정 파일:
- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)
- [ViewModelFactories.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModelFactories.kt)

목표:
- `ProfileViewModel`이 API와 SessionStore를 직접 알지 않게 만들기
- 프로필 그래프용 `calendarMonth` 캐시는 Repository 쪽으로 이동

### 단계 3. CalendarRepository 분리

추가 파일:
- `data/repository/CalendarRepository.kt`
- 필요 시 `calendar` Entity/Dao

수정 파일:
- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)
- [ViewModelFactories.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModelFactories.kt)
- [AppDatabase.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\data\worker\AppDatabase.kt)

목표:
- `CalendarViewModel`에서 CRUD API 직접 호출 제거
- 월/일 캐시 정책을 Repository로 이동

### 단계 4. DiaryRepository 분리

추가 파일:
- `data/repository/DiaryRepository.kt`

수정 파일:
- [ViewModels.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModels.kt)
- [ViewModelFactories.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\ui\ViewModelFactories.kt)

목표:
- 일기 수정/보관/사진 업로드 책임 이동
- 이후 draft/캐시를 Room으로 넣기 쉽게 구조화

### 단계 5. Feedback / Checkin / Insight Repository 분리

추가 파일:
- `data/repository/FeedbackRepository.kt`
- `data/repository/CheckinRepository.kt`
- `data/repository/InsightRepository.kt`

목표:
- 모든 ViewModel이 동일한 패턴을 따르도록 통일

### 단계 6. MainActivity 정리

수정 파일:
- [MainActivity.kt](C:\Users\SSAFY\Desktop\S14P21C108\daily_log\android\app\src\main\java\com\dailylog\app\MainActivity.kt)

목표:
- 화면 라우팅만 남기기
- `useMockProfile` 같은 테스트 분기 최소화
- 가능한 상태는 ViewModel 또는 별도 테스트 플래그로 이동

## 7. 권장 구현 순서 요약

가장 현실적인 순서:

1. `SessionRepository`
2. `AuthRepository`
3. `ProfileRepository`
4. `ProfileGraphRepository`
5. `CalendarRepository`
6. `DiaryRepository`
7. `FeedbackRepository`
8. `CheckinRepository`
9. `InsightRepository`
10. `MainActivity` 정리

## 8. 리팩토링 시 주의점

- 한 번에 전체를 갈아엎지 말 것
- 한 도메인씩 완료 후 빌드 확인
- Repository 반환 타입을 통일할 것
  - 예: `Result<T>` 또는 `Resource<T>`
- `ViewModel`은 `UiState` 조합에 집중하게 만들 것
- 로컬 캐시 정책을 문서화할 것
  - 서버 우선
  - 캐시 우선
  - 오프라인 fallback

## 9. 완료 기준

정리가 완료됐다고 볼 수 있는 기준:

- 어떤 ViewModel도 `ApiService`를 직접 받지 않음
- 어떤 ViewModel도 `SessionStore`를 직접 받지 않음
- `ViewModelFactory`는 Repository만 주입
- 세션 저장/삭제는 `SessionRepository`로만 수행
- 캘린더/프로필/일기 캐시는 Repository에서만 다룸
- `MainActivity`에 도메인 데이터 로직이 거의 남지 않음

## 10. 바로 다음 작업 추천

가장 먼저 할 작업 1개만 고르면:

- `SessionRepository + AuthRepository`부터 시작

이유:

- 로그인/회원가입/온보딩/세션 유지 흐름이 전역 기반이기 때문
- 이후 다른 Repository 주입 방식의 기준점이 됨
