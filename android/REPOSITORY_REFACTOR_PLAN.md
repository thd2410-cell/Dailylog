# Repository / StateHolder / Persistence 현황 및 다음 정리 포인트

기준 경로: `C:\Users\SSAFY\Desktop\S14P21C108\android`

최종 갱신: `2026-03-23`

이 문서는 예전의 "Repository 도입 전 설계안"을 현재 구현 상태에 맞춰 갱신한 문서다.

## 1. 현재 구조 요약

현재 앱은 이미 아래 흐름을 사용한다.

```text
Composable
  -> ViewModel
    -> Repository
      -> ApiService / SessionStore / Device / Room
```

즉 Repository 계층은 도입 완료 상태이며, 주요 ViewModel Factory도 Repository 기반으로 바뀌어 있다.

현재 존재하는 Repository:

- `SessionRepository`
- `AuthRepository`
- `CalendarRepository`
- `CheckinRepository`
- `DiaryRepository`
- `FeedbackRepository`
- `InsightRepository`
- `ProfileRepository`
- `ProfileGraphRepository`

## 2. 현재 잘 정리된 점

### ViewModel 직접 API 호출 축소

`MainActivity`의 `rememberAppDependencies()`에서 Repository를 조립하고, ViewModel Factory는 이를 주입받아 사용한다.

의미:

- ViewModel이 `ApiService` 세부 구현을 덜 알게 됨
- 테스트 대역 주입 지점이 생김
- 화면과 데이터 계층 분리가 이전보다 명확해짐

### 세션 접근 경로 정리

- 실제 저장은 `SessionStore`
- 상위 사용 지점은 `SessionRepository`

이 구조 덕분에 로그인, 로그아웃, 프로필 닉네임 저장 같은 동작이 한 계층을 거쳐 흐른다.

### 도메인별 책임 구분

- 인증: `AuthRepository`
- 캘린더: `CalendarRepository`
- 일기: `DiaryRepository`
- 추천 평가: `FeedbackRepository`
- 프로필: `ProfileRepository`
- 그래프: `ProfileGraphRepository`

## 3. 아직 남아 있는 구조적 이슈

### `MainActivity`가 여전히 두껍다

현재 `MainActivity.kt`는 아래 책임을 함께 가진다.

- 세션 기반 초기 라우팅
- Repository 조립
- 화면 전환
- 추천 평가 게이트 정책
- 홈 상태 메시지 관리
- 일부 화면 간 연결 로직

즉 "Activity가 라우터 역할"을 넘어 화면 정책 조정자 역할까지 일부 맡고 있다.

### 화면 정책이 Activity에 모여 있음

예:

- 오늘 일기 작성 여부 검사
- 추천 평가 대기 여부 검사
- 홈에서 일기 작성으로 들어갈지, 팝업을 먼저 띄울지 결정

이런 정책은 장기적으로 홈 전용 coordinator ViewModel 또는 별도 state holder로 옮길 여지가 있다.

### 로컬 저장 전략은 아직 얇다

현재 Room은 존재하지만 활용 범위가 제한적이다.

- `AppDatabase`
- `OfflineQueue`
- `RagEntry*`

향후 오프라인 캐시를 늘리려면 캘린더/일기/프로필 일부에 대한 명시적 로컬 source of truth가 더 필요하다.

## 4. 현재 기준 추천 정리 방향

### 1순위: `MainActivity` 슬림화

목표:

- 의존성 조립 유지
- 화면 정책 분리
- 홈 게이트 로직과 화면 전환 조건 단순화

후보 분리:

- `HomeCoordinatorViewModel`
- `AppNavigatorState`
- `SessionBootstrapper`

### 2순위: 세션/부트스트랩 분리

현재 초기 화면 결정은 `sessionStore.token()`을 직접 보고 있다.

장기적으로는:

- 세션 유효성
- 자동 로그인 복구
- 온보딩 필요 여부

를 한 곳에서 판단하는 부트스트랩 계층으로 빼는 편이 낫다.

### 3순위: 캘린더/일기 로컬 캐시 강화

후보:

- 월별 캘린더 캐시
- 날짜별 이벤트 캐시
- 최근 일기 캐시
- 일기 임시 저장

이 영역은 Room 확장 포인트다.

### 4순위: 결과 타입과 에러 처리 규칙 통일

도메인별 Repository가 늘어난 만큼 반환 타입과 실패 처리 방식도 통일하는 편이 좋다.

예:

- `Result<T>`
- 공통 UI 에러 모델
- 인증 만료 처리 규칙

## 5. 지금 구조를 유지하면서 볼 체크포인트

### Repository 경계

- ViewModel이 `ApiService`를 직접 알지 않는지
- 세션 저장을 `SessionStore`에 직접 쓰는 우회 경로가 늘지 않는지

### Activity 경계

- `MainActivity`에 특정 화면 전용 임시 상태가 과도하게 늘지 않는지
- 추천/일기/캘린더 정책이 Activity에 계속 쌓이지 않는지

### Persistence 경계

- 오프라인 처리가 필요한 데이터가 메모리 상태에만 머물지 않는지
- Room과 SessionStore의 책임이 겹치지 않는지

## 6. 현실적인 다음 작업 순서

1. `MainActivity`의 홈 관련 정책을 별도 state holder로 분리
2. 세션 부트스트랩 로직 분리
3. 캘린더 월/일 캐시를 Room으로 확장
4. 일기 임시 저장 또는 최근 일기 캐시 추가
5. Repository 반환 타입과 공통 에러 처리 정리

## 7. 완료 기준

정리 완료로 볼 수 있는 기준:

- `MainActivity`가 화면 정책보다 라우팅과 의존성 조립에 집중함
- 홈 진입 정책이 별도 상태 보유 계층으로 이동함
- 주요 원격 데이터에 대한 로컬 캐시 전략이 문서화됨
- Repository 간 에러 처리 패턴이 통일됨

## 8. 한 줄 요약

이 프로젝트는 "Repository 도입 전" 단계는 이미 지났고, 지금의 핵심 과제는 Repository 추가 자체가 아니라 `MainActivity` 슬림화와 로컬 캐시 전략 보강이다.
