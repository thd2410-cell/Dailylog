# Repository / StateHolder / Persistence 현황 및 다음 정리 포인트

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\android`

최종 갱신: `2026-03-31`

이 문서는 예전의 "Repository 도입 계획" 문서를 현재 구현 상태에 맞게 다시 정리한 문서다. 지금의 핵심 과제는 Repository를 새로 도입하는 것이 아니라, 이미 도입된 구조를 어디까지 더 분리할지 판단하는 데 있다. 최근 dead screen 정리로 `OnboardingViewModel`, `CheckinViewModel`, 전용 `FeedbackScreen`은 제거됐고, 현재 실제 플로우는 `DiaryWriteScreen`과 `RecommendationRatingDialog` 중심으로 수렴했다.

## 1. 현재 구조 요약

현재 앱의 기본 흐름은 아래와 같다.

```text
Composable
  -> ViewModel
    -> Repository
      -> ApiService / SessionStore / Room / Device API
```

즉 Repository 계층은 이미 도입 완료 상태다.

현재 존재하는 Repository:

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

## 2. 현재 잘 정리된 점

### ViewModel의 역할 분리는 이미 상당 부분 진행됨

주요 화면 상태는 `ui/ViewModels.kt`에 분리되어 있다.

- 인증: `AuthViewModel`
- 일기 작성: `DiaryWriteViewModel`
- 일기 조회/수정: `DiaryViewModel`
- 캘린더: `CalendarViewModel`
- 피드백 상태: `FeedbackViewModel`
- 프로필: `ProfileViewModel`
- 인사이트: `InsightViewModel`

즉 dead page 제거 이후에도 화면 상태는 기능 단위 ViewModel로 유지되고 있다.

### Repository 경계가 기능별로 비교적 명확함

현재 기능 분리는 아래처럼 나뉜다.

- 인증/세션
- 질문 세션/일기 생성
- 일기 조회/수정/사진
- 캘린더/일정
- 추천 평가
- 프로필/프로필 그래프
- 알림 설정

### 로컬 저장도 일부는 실제 기능에 들어와 있음

Room 사용 영역:

- `OfflineEventEntity`
- `RagEntryEntity`
- `NotificationSettingsEntity`

특히 알림 설정은 문서상 계획 단계가 아니라 실제 저장/조회/재스케줄까지 연결돼 있다.

연결 지점:

- `NotificationSettingsRepository`
- `AppDatabase`
- `DiaryReminderScheduler`
- `DiaryReminderReceiver`
- `DiaryReminderBootReceiver`

### 세션 저장은 별도 경로로 정리돼 있음

- 실제 저장: `SessionStore`
- 상위 사용 경로: `SessionRepository`

## 3. 최근 구조 변화가 의미하는 것

### 죽은 화면을 남겨두는 방식에서 실제 플로우 기준 구조로 정리됨

최근 제거된 항목:

- `AppScreen.SPLASH`
- `AppScreen.ONBOARDING`
- `AppScreen.CHECKIN`
- `AppScreen.FEEDBACK`
- `OnboardingViewModel`
- `CheckinViewModel`
- 전용 `FeedbackScreen`

이 변화로 현재 사용자가 실제로 밟는 경로와 코드 구조가 더 일치하게 됐다.

### 피드백 도메인은 "페이지"가 아니라 "상태 + 팝업"으로 남아 있음

`FeedbackViewModel`은 삭제되지 않았다.

현재 역할:

- 전일 추천 평가가 남아 있는지 확인
- 대기 중 추천 ID 보관
- `RecommendationRatingDialog` 제출 처리

즉 피드백은 독립 화면 도메인보다 홈 진입 정책의 일부로 재배치된 상태다.

### 체크인 도메인은 이름보다 쓰기 플로우 쪽이 실제 사용자 경험의 중심임

`CheckinRepository`는 남아 있지만, 사용자는 더 이상 별도 `CHECKIN` 화면으로 가지 않는다.

현재 실제 플로우:

- 홈 진입
- `MainActivity`의 홈 게이트 판단
- `DiaryWriteViewModel.prepareFromHome(...)`
- `DiaryWriteScreen`
- `DiaryResultScreen`

즉 도메인 이름은 `Checkin`이지만 UI는 `DiaryWrite` 중심이다.

## 4. 현재 구조의 핵심 병목

### `MainActivity`가 여전히 너무 많은 정책을 가진다

현재 `MainActivity.kt`는 아래 역할을 동시에 가진다.

- 권한 상태 추적
- 권한 요청 시퀀스 제어
- 화면 라우팅
- Repository 수동 조립
- ViewModel Factory 제공
- 튜토리얼 노출 여부 저장
- 홈에서 일기 작성 진입 게이트
- 추천 평가 대기 여부 확인
- 최근 일기 열기
- 일기 결과/캘린더/프로필 전이 처리
- 알림 설정 저장 후 스케줄 반영

즉 Activity가 단순 호스트가 아니라 앱 오케스트레이터와 정책 조정자 역할까지 수행 중이다.

### 홈 관련 정책이 Activity에 몰려 있다

대표적으로 아래 정책이 `MainActivity.kt`에 있다.

- 오늘 이미 일기를 썼는지 확인
- 이전 추천 평가가 남아 있는지 확인
- 마이크 권한이 없을 때 차단
- 쓰기 화면 진입 전 기존 세션 재개/초기화 판단
- 최근 일기 열기

현재 핵심 함수:

- `shouldPromptPendingRecommendation`
- `requestDiaryWriteOpen`
- `openDiaryWriteFromHome`
- `openDiaryFromHome`

### DI 부재로 조립 책임이 상위에 고정돼 있다

`rememberAppDependencies()`가 Repository와 매니저를 전부 조립하고 있다.

이 구조의 장점:

- 구현이 단순하다.
- 의존성 흐름이 한 파일에 모여 있다.

단점:

- `MainActivity`가 구조 변경의 중심이 된다.
- 화면/정책/조립 책임이 한곳에 쌓인다.
- 테스트 대역 교체 지점이 Activity 중심으로 고정된다.

### Persistence 전략은 도메인별 편차가 크다

현재 로컬 저장은 일부 영역에만 깊게 적용돼 있다.

상태:

- 알림 설정: Room 기반, 실제 동작 중
- 캘린더/일기: 원격 중심, 화면 메모리 상태 의존이 큼
- 오프라인 큐: 기반은 있으나 앱 핵심 흐름 전반을 받치지는 않음

## 5. 현재 기준으로 가장 현실적인 정리 방향

### 1순위: `MainActivity`에서 홈 정책 분리

가장 먼저 손댈 가치가 큰 부분은 홈 동선 정책이다.

현재 후보 책임:

- 일기 작성 진입 게이트
- 추천 평가 선행 여부 판단
- 최근 일기 열기
- 홈 상태 메시지 관리

분리 후보:

- `HomeCoordinator`
- `HomeCoordinatorViewModel`
- `HomeNavigationState`

### 2순위: 앱 부트스트랩과 라우팅 상태 분리

현재 초기 진입과 전환 로딩 판단이 `MainActivity.kt`에 직접 들어 있다.

후보 책임:

- 초기 세션 기반 시작 화면 결정
- 튜토리얼 노출 여부 판단
- `TRANSITION_LOADING` 전이 정책
- 로그인 이후 홈/튜토리얼 분기

분리 후보:

- `AppBootstrapper`
- `AppNavigatorState`
- `SessionLaunchResolver`

### 3순위: 알림/권한/설정 저장 흐름의 경계 명확화

현재 알림 기능은 구현되어 있지만, 흐름이 여러 층에 걸쳐 있다.

- 권한 게이트: `MainActivity`
- 저장: `NotificationSettingsRepository`
- 예약: `DiaryReminderScheduler`
- 부팅 복구: `DiaryReminderBootReceiver`

후보:

- 알림 설정 저장 use-case 객체
- `NotificationSettingsCoordinator`

### 4순위: 캘린더/일기의 로컬 캐시 전략 확정

향후 검토 후보:

- 월별 캘린더 캐시
- 날짜별 일정 캐시
- 최근 일기 캐시
- 일기 작성 임시 저장

다만 지금 당장 구조상 가장 급한 문제는 데이터 캐시보다 상위 정책 집중도에 더 가깝다.

## 6. 당장 리팩터링하지 않는 편이 나은 것

### Repository를 더 잘게 나누는 작업

현재 Repository 수는 이미 충분히 분리돼 있다.

### ViewModel을 무조건 더 쪼개는 작업

`ui/ViewModels.kt` 파일 자체는 길지만, 클래스 책임은 이미 기능별로 나뉘어 있다.

### Room을 전면 source of truth로 바꾸는 작업

먼저 필요한 것은:

- 어디를 캐시할지 결정
- 어떤 화면이 오프라인 대응 대상인지 결정
- 동기화 실패 규칙 정리

## 7. 지금 구조를 유지하면서 볼 체크포인트

### Repository 경계 체크

- ViewModel이 `ApiService`를 직접 참조하지 않는지
- 세션 저장을 `SessionStore`에 직접 우회하는 경로가 늘지 않는지
- 알림 설정 저장이 Repository 바깥에서 중복 구현되지 않는지

### Activity 경계 체크

- 특정 화면 전용 임시 상태가 `MainActivity`에 계속 쌓이지 않는지
- 홈/프로필/캘린더 정책이 Activity 안에서 섞여 커지지 않는지
- 권한 처리와 화면 정책이 한 함수에 과하게 결합되지 않는지

### Persistence 경계 체크

- 사용자 설정과 핵심 데이터의 저장 전략이 혼재되지 않는지
- 로컬 캐시가 생길 때 만료/동기화 규칙이 함께 정의되는지
- `OfflineQueue`가 실제 사용자 기능 흐름과 연결되는지

## 8. 현실적인 다음 작업 순서

1. 홈 동선 정책을 `MainActivity` 밖의 coordinator/state holder로 분리
2. 앱 시작/전환 라우팅 상태를 별도 navigator 계층으로 정리
3. 알림 설정 저장 + 스케줄 반영 흐름의 책임 위치를 문서화
4. 캘린더 월/일 캐시 필요성 검토
5. 일기 임시 저장 또는 최근 일기 캐시 필요성 검토
6. 공통 에러 처리 규칙과 결과 타입 통일 여부 판단

## 9. 완료 기준

정리 완료로 볼 수 있는 기준:

- `MainActivity`가 시스템 호스트와 화면 엔트리 역할에 더 집중한다.
- 홈 진입 정책이 별도 상태 보유 계층으로 이동한다.
- 추천 평가 팝업 트리거와 일기 작성 진입 정책의 결합이 Activity 바깥으로 빠진다.
- 알림 설정 저장과 예약 책임 경계가 명확해진다.
- 로컬 캐시가 필요한 도메인과 아닌 도메인이 문서상 구분된다.

## 10. 한 줄 요약

이 프로젝트는 Repository 도입 단계는 이미 끝났고, 지금의 핵심 과제는 `MainActivity`에 몰린 정책과 조립 책임을 줄이면서, 현재 실제 사용자 플로우인 `DiaryWriteScreen` 중심 구조에 맞게 상태 보유 계층을 재배치하는 것이다.
