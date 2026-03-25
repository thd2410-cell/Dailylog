# Main Page Code Explanation

대상 파일: `C:\Users\SSAFY\Desktop\S14P21C108\android\app\src\main\java\com\dailylog\ui\screens\MainRoomHomeScreen.kt`

최종 갱신: `2026-03-23`

이 문서는 현재 메인 방 홈 화면 코드를 읽을 때 어디를 기준으로 봐야 하는지 정리한 설명 문서다.

## 1. 시작점

메인 화면 시작 함수:

- `MainRoomHomeScreen(...)`
- 선언 위치: `MainRoomHomeScreen.kt:67`

현재 파라미터는 아래 성격으로 나뉜다.

- 데이터
  - `todayEntry`
  - `calendarMonth`
  - `calendarEntries`
  - `holidayDates`
- 화면 이동/행동
  - `onViewProfile`
  - `onViewTutorial`
  - `onOpenTempPage`
  - `onOpenRecommendationRating`
  - `onStartCheckIn`
  - `onViewDiary`
  - `onViewCalendar`

즉 이 화면은 데이터를 직접 로드하지 않고, 상위에서 주입받은 상태와 콜백만 사용한다.

## 2. 내부 상태는 메뉴 열림 여부 하나다

핵심 상태:

- `var isMenuExpanded by rememberSaveable { mutableStateOf(false) }`
- 위치: `MainRoomHomeScreen.kt:80`

이 화면이 직접 책임지는 상태는 우상단 메뉴 열림/닫힘뿐이다. 나머지 화면 이동 조건과 서버 상태는 `MainActivity`와 ViewModel 계층이 가진다.

## 3. 좌표 기반 장면 레이아웃

핵심 상수:

- `figmaHomeCanvasWidth = 390f`
- `figmaHomeCanvasHeight = 844f`

핵심 함수:

- `sx(px)`
- `sy(px)`

현재 메인 방 화면은 일반적인 리스트형 레이아웃이 아니라 피그마 기준 좌표를 현재 화면 비율로 환산하는 장면 배치형 구조다. 배경, 벽 달력, 고양이, 테이블, 일기장을 하나의 씬처럼 올려놓는 방식이다.

이 구조의 장점:

- 시안 재현이 쉽다.
- 오브젝트 배치 의도가 코드에 직접 드러난다.

주의점:

- 숫자 튜닝이 잦다.
- 작은 위치 변경도 실제 화면 체감이 크다.

## 4. 화면의 실제 상단 정보

좌상단에는 앱명과 오늘 날짜를 노출한다.

- `"DailyLog"`
- `LocalDate.now()` 기반 날짜 문자열

관련 위치:

- 상단 텍스트 블록: `MainRoomHomeScreen.kt:92`

## 5. 우상단 메뉴 구조

메뉴 버튼 자체는 `paw_button` 이미지 오브젝트다.

- 메뉴 토글 오브젝트: `MainRoomHomeScreen.kt:120`
- 메뉴 항목 렌더링 시작: `MainRoomHomeScreen.kt:131`

현재 메뉴 항목:

- 프로필
- 튜토리얼
- 임시페이지
- 추천
- 일기 작성
- 일기장
- 캘린더

렌더링은 `HomeMenuButton(...)` 공통 컴포넌트로 처리한다.

- 정의 위치: `MainRoomHomeScreen.kt:480`

## 6. 메뉴 액션에서 봐야 할 점

현재 메뉴는 단순 화면 이동 메뉴가 아니라 홈의 실제 동선 집합이다.

- `프로필` -> 프로필 화면 이동
- `튜토리얼` -> 메인 튜토리얼 이동
- `임시페이지` -> Dev Hub 이동
- `추천` -> 추천 평가 게이트 또는 일기 작성 진입과 연결
- `일기 작성` -> 체크인/일기 작성 진입
- `일기장` -> 최근 일기 보기
- `캘린더` -> 캘린더 진입

주의할 점:

- 홈 화면 자체는 메뉴의 정책을 모른다.
- 실제 추천 평가 대기 처리와 "오늘 이미 작성함" 검사는 `MainActivity.kt`의 `openDiaryWriteWithRatingGate`에서 처리한다.

관련 위치:

- `MainActivity.kt:538`

## 7. 홈 화면 본문 오브젝트

본문은 크게 네 덩어리다.

- `MainWallCalendar(...)`
- 꽃 화분 이미지
- 고양이 오브젝트
- 테이블과 일기장 오브젝트

주요 위치:

- 벽 달력: `MainRoomHomeScreen.kt:205`
- 고양이: `MainRoomHomeScreen.kt:236`
- 테이블: `MainRoomHomeScreen.kt:247`
- 일기장: `MainRoomHomeScreen.kt:257`

현재 고양이 클릭은 `onOpenRecommendationRating`으로 연결되어 있다. 즉 단순 장식이 아니라 추천 평가 게이트와 결합된 핵심 진입점이다.

## 8. 벽 달력은 단순 이미지가 아니다

벽 달력은 `MainWallCalendar(...)`가 별도 처리한다.

- 정의 위치: `MainRoomHomeScreen.kt:271`

역할:

- 월 표시
- 오늘 날짜 하이라이트
- 날짜별 엔트리 존재 여부 반영
- 공휴일 색상 처리
- 전체 달력 클릭 시 캘린더 화면으로 이동

즉 홈 화면의 벽 달력은 "캘린더 요약 위젯"에 가깝다.

## 9. 재사용 유틸 두 개가 핵심이다

### `HomeMenuButton`

- 위치: `MainRoomHomeScreen.kt:480`
- 역할: 메뉴 배경, 아이콘, 텍스트, 클릭 처리 공통화

### `SceneObject`

- 위치: `MainRoomHomeScreen.kt:532`
- 역할:
  - 위치 지정
  - 크기 지정
  - 클릭 가능 여부 처리
  - z-index 처리

이 두 컴포넌트 덕분에 메인 화면 본문은 "무엇을 어디에 놓을지" 중심으로 읽힌다.

## 10. 현재 구조에서 눈여겨볼 포인트

- `todayEntry`는 홈 함수 시그니처에 남아 있지만 현재 파일 내부에서는 직접 쓰이지 않는다.
- 최근 일기 존재 여부 판단과 메시지 처리는 상위 `MainActivity` 쪽에 가깝다.
- 메뉴 항목 중 `임시페이지`는 아직 Dev Hub 연결이므로 배포 전 정리 대상이다.

## 11. 유지보수할 때 먼저 볼 순서

1. 메뉴 동선 문제
   - `MainRoomHomeScreen.kt`
   - `MainActivity.kt`
2. 배치 문제
   - `sx`, `sy`
   - 각 `SceneObject` 좌표
3. 홈 달력 표시 문제
   - `MainWallCalendar`
   - `HomeCalendarGrid`
4. 클릭/겹침 문제
   - `zIndex`
   - `onClick` 연결

## 12. 한 줄 요약

현재 메인 방 홈 화면은 "단순 홈 UI"보다 "오브젝트 기반 인터랙티브 씬"으로 이해하는 편이 맞다. 실제 비즈니스 규칙은 상위 `MainActivity`에 있고, 이 파일은 그 규칙을 시각적 장면과 클릭 가능한 오브젝트로 표현하는 역할에 집중한다.
