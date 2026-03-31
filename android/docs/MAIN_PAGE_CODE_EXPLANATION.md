# Main Page Code Explanation

대상 파일: `C:\Users\SSAFY\Desktop\S14P21C108\android\app\src\main\java\com\dailylog\ui\screens\MainRoomHomeScreen.kt`

최종 갱신: `2026-03-31`

이 문서는 현재 메인 방 홈 화면 코드가 어떤 상태를 받고, 무엇을 직접 처리하며, 어디까지가 상위 계층 책임인지 빠르게 파악하기 위한 설명 문서다. 최근 dead screen 정리 이후 홈은 더 이상 `CHECKIN` 또는 `FEEDBACK` 페이지로 이동하지 않고, `DiaryWriteScreen`과 `RecommendationRatingDialog`가 실제 사용자 플로우를 담당한다.

## 1. 시작점

메인 홈 화면 진입 함수:

- `MainRoomHomeScreen(...)`
- 선언 위치: `MainRoomHomeScreen.kt`

현재 홈 화면은 데이터를 직접 로드하지 않는다. 상위 `MainActivity.kt`의 `MainContent(...)`에서 상태와 콜백을 주입받는다.

주입받는 핵심 값:

- `todayEntry`
- `calendarMonth`
- `calendarEntries`
- `holidayDates`

주입받는 핵심 액션:

- `onViewProfile`
- `onViewTutorial`
- `onOpenTempPage`
- `onOpenRecommendationRating`
- `onStartCheckIn`
- `onViewDiary`
- `onPrevCalendarMonth`
- `onNextCalendarMonth`
- `onViewCalendar`

주의할 점:

- 현재 파일 안에서는 `onOpenTempPage`, `onOpenRecommendationRating`는 실제로 사용되지 않는다.
- `todayEntry`는 `hasTodayEntry` 계산에만 참여하고, 그 계산 결과도 아직 UI 분기에는 연결되지 않았다.
- `onStartCheckIn`이라는 이름은 남아 있지만 실제로는 별도 `CHECKIN` 화면이 아니라 일기 작성 게이트로 연결된다.

## 2. 홈 화면이 직접 가지는 상태

현재 파일이 직접 관리하는 상태는 3가지다.

- `isMenuExpanded`
  - 우상단 메뉴 열림/닫힘
- `hintTriggerCount`
  - 힌트 애니메이션 재생 트리거
- `isHintActive`
  - 클릭 가능한 오브젝트에 펄스 애니메이션을 줄지 여부

즉 홈 화면은 비즈니스 상태보다 장면 상호작용 상태를 가진다.

실제 정책은 상위 `MainActivity.kt`에 있다.

- 오늘 이미 일기를 작성했는지
- 이전 추천 평가가 남아 있는지
- 홈에서 일기 작성으로 바로 갈지, 평가 팝업을 먼저 띄울지
- 최근 일기장을 바로 열 수 있는지

## 3. 좌표 기반 씬 레이아웃

핵심 상수:

- `figmaHomeCanvasWidth = 390f`
- `figmaHomeCanvasHeight = 844f`

핵심 함수:

- `sx(px)`
- `sy(px)`

이 화면은 리스트형 UI가 아니라 피그마 좌표를 화면 비율에 맞춰 환산하는 장면형 레이아웃이다.

배치되는 주요 오브젝트:

- 방 배경
- 상단 앱명/날짜
- 우상단 메뉴 발바닥 버튼
- 벽 달력
- 러그
- 화분
- 고양이
- 테이블
- 일기장

## 4. 상단 정보 영역

좌상단 텍스트는 아래 두 줄이다.

- `"DailyLog"`
- `currentOperationalDateKst()`를 `yyyy.MM.dd` 형식처럼 바꾼 문자열

즉 자정 경계 처리 기준은 단순 기기 로컬 시간이 아니라 앱의 운영 날짜 규칙에 맞춰진다.

## 5. 우상단 메뉴 구조

메뉴 토글 버튼은 `paw_button` 이미지다.

현재 메뉴 항목:

- 프로필
- 튜토리얼
- 일기 작성
- 일기장
- 캘린더

예전 코드에 있던 아래 항목은 현재 홈 메뉴에서 제거됐다.

- 임시페이지
- 추천

메뉴 항목은 `HomeMenuButton(...)`으로 공통 렌더링한다.

## 6. 현재 홈 오브젝트별 실제 동선

현재 홈 화면에서 사용자가 직접 상호작용하는 핵심 오브젝트는 아래와 같다.

- 발바닥 버튼
  - 메뉴 열기/닫기
- 벽 달력
  - 월 이동
  - 캘린더 화면 진입
- 고양이
  - `onStartCheckIn`
  - 실제로는 홈에서 `DiaryWriteScreen` 진입 게이트로 연결됨
- 일기장
  - `onViewDiary`
  - 최근 일기 화면 진입

반면 아래 오브젝트는 현재 힌트 트리거 역할에 가깝다.

- 배경
- 러그
- 화분
- 테이블
- 상단 텍스트 영역

## 7. 벽 달력은 단순 이미지가 아니다

`MainWallCalendar(...)`는 홈 화면의 핵심 요약 위젯이다.

역할:

- 현재 월 표시
- 이전/다음 달 이동
- 오늘 날짜 강조
- 일기 존재 날짜 반영
- 공휴일 색상 반영
- 전체 클릭 시 캘린더 화면 이동

구현 포인트:

- `HomeCalendarGrid(...)`를 두 번 그린다.
- 첫 번째 레이어는 오늘 하이라이트
- 두 번째 레이어는 날짜 숫자
- 배경 보드는 5주/6주에 따라 다른 drawable을 사용한다.

관련 리소스:

- `image_15`
- `image_16`
- `image_17`
- fallback으로 `wall_calendar`

## 8. 힌트 애니메이션 구조

현재 홈 화면에는 클릭 가능한 요소를 강조하는 펄스 힌트가 있다.

흐름:

- 배경이나 비핵심 오브젝트를 클릭하면 `triggerInteractionHint()` 호출
- `hintTriggerCount` 증가
- `LaunchedEffect`가 5초 동안 `isHintActive = true` 유지
- `pulseHint(...)`가 메뉴 버튼, 달력, 고양이, 일기장 등에 scale 애니메이션 적용

## 9. 상위 계층에서 꼭 같이 봐야 하는 부분

홈 파일만 보면 단순 클릭 화면처럼 보이지만, 실제 정책은 `MainActivity.kt`의 `MainContent(...)`에 있다.

특히 먼저 봐야 하는 함수:

- `openDiaryWriteFromHome`
- `requestDiaryWriteOpen`
- `openDiaryFromHome`
- `shouldPromptPendingRecommendation`

이쪽에서 처리하는 정책:

- 오늘 일기 작성 여부 확인
- 이전 추천 평가가 남아 있는지 확인
- 마이크 권한 게이트
- 일기 작성 세션 재개/초기화 분기
- 최근 일기 로드
- 추천 평가 팝업 노출 여부 결정

즉 홈 화면은 "씬 UI", `MainActivity`는 "동선 정책 조합"에 가깝다.

## 10. 추천 평가 플로우는 페이지가 아니라 팝업이다

예전 구조와 달리 현재는 별도 `FEEDBACK` 화면이 없다.

현재 흐름:

- 홈 진입 또는 일기 작성 진입 시 `FeedbackViewModel` 상태 확인
- 전일 추천 평가가 남아 있으면 `RecommendationRatingDialog` 표시
- 제출 후 필요하면 이어서 `openDiaryWriteFromHome()` 재개

즉 홈 관점에서 추천 평가는 "별도 화면 이동"이 아니라 "진입 전에 끼어드는 팝업 게이트"다.

## 11. 현재 코드에서 눈여겨볼 불일치/개선 포인트

- `todayEntry`는 전달되지만 현재 홈 UI를 바꾸는 데 직접 쓰이지 않는다.
- `hasTodayEntry`는 계산되지만 아직 어떤 오브젝트 상태에도 연결되지 않는다.
- `onOpenTempPage`, `onOpenRecommendationRating` 파라미터는 현재 홈 구현에서 미사용이다.
- 고양이 클릭은 이름상 `CheckIn`이지만 실제로는 일기 작성 진입 게이트와 연결된다.
- 홈 정책은 여전히 `MainActivity.kt`에 많이 남아 있다.

## 12. 유지보수 시 먼저 볼 순서

1. 홈 오브젝트 배치 문제
   - `sx`, `sy`
   - 각 `SceneObject` 좌표와 크기
2. 홈 상호작용 문제
   - `isMenuExpanded`
   - `pulseHint`
   - 각 `onClick`
3. 벽 달력 표시 문제
   - `MainWallCalendar`
   - `HomeCalendarGrid`
4. 실제 동선 문제
   - `MainActivity.kt`의 `openDiaryWriteFromHome`
   - `MainActivity.kt`의 `openDiaryFromHome`
   - `MainActivity.kt`의 `shouldPromptPendingRecommendation`

## 13. 한 줄 요약

현재 메인 홈 화면은 "오브젝트 기반 방 씬 UI"이며, 파일 자체는 배치와 상호작용 힌트에 집중하고, 실제 일기 작성/조회/추천 평가 정책은 상위 `MainActivity.kt`와 `RecommendationRatingDialog` 연결부가 담당한다.
