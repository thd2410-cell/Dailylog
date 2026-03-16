# Main Page Code Review

대상 파일: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt)

빠르게 비교할 수 있도록 각 섹션에 실제 코드 줄 번호를 같이 적었다.

이 문서는 메인 페이지 코드를 설명만 하는 문서가 아니라,  
"이 코드를 읽을 때 무엇을 기준으로 봐야 하는지"를 코드 리뷰 느낌으로 정리한 문서다.

이미지 리소스 자체 설명은 제외하고, 레이아웃 구조, 상태, 클릭 동선, 재사용 방식 중심으로 본다.

## 1. 메인 진입점

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L42)

메인 화면은 아래 함수 하나가 시작점이다.

```kotlin
@Composable
fun MainRoomHomeScreen(
    todayEntry: DiaryEntryRes?,
    nickname: String?,
    onViewProfile: () -> Unit,
    onViewTutorial: () -> Unit,
    onStartCheckin: () -> Unit,
    onViewDiary: () -> Unit,
    onViewCalendar: () -> Unit,
)
```

리뷰 포인트:

- 이 화면은 데이터를 직접 조회하지 않는다.
- 필요한 값과 이벤트를 전부 바깥에서 주입받는다.
- 즉 `UI 전용 화면`으로 잘 분리된 편이다.

좋은 점:

- 테스트와 프리뷰가 쉬워진다.
- 네비게이션 로직이 화면 내부에 박히지 않는다.
- 상위 화면이 정책을 바꾸기 쉽다.

주의할 점:

- `nickname`은 현재 실제로 쓰이지 않는다.
- 안 쓰는 파라미터는 나중에 혼동을 준다.

즉 이 값이 앞으로도 필요 없다면 제거 후보다.

## 2. 상태는 메뉴 하나만 직접 가진다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L52)

```kotlin
var isMenuExpanded by rememberSaveable { mutableStateOf(false) }
```

리뷰 포인트:

- 메인 화면 내부 상태가 최소화되어 있다.
- 메뉴 열림/닫힘만 이 화면이 직접 책임진다.
- 나머지 화면 전환이나 데이터 상태는 외부에서 관리한다.

이 구조는 꽤 안정적이다.  
이 페이지는 복잡해 보여도 실제 상태는 거의 없기 때문에 UI 버그 범위가 좁다.

## 3. 좌표계 설계가 이 화면의 핵심이다

코드 위치:

- 기준 캔버스 상수: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L39)
- `sx`, `sy` 함수: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L59)

이 파일에서 제일 중요한 부분은 사실 개별 오브젝트가 아니라 `sx`, `sy`다.

```kotlin
private const val figmaHomeCanvasWidth = 390f
private const val figmaHomeCanvasHeight = 844f
```

```kotlin
fun sx(px: Float): Dp = (maxWidth.value * (px / figmaHomeCanvasWidth)).dp
fun sy(px: Float): Dp = (maxHeight.value * (px / figmaHomeCanvasHeight)).dp
```

리뷰 포인트:

- 이 화면은 일반적인 `Column`, `LazyColumn` 중심 레이아웃이 아니다.
- 피그마 기준 절대좌표를 현재 기기 비율로 환산하는 씬 배치형 구조다.

좋은 점:

- 디자인 시안과 매우 비슷하게 맞추기 좋다.
- 가구, 고양이, 달력, 창문처럼 배경형 화면에 적합하다.

단점:

- 좌표 하나만 틀어져도 화면이 바로 어색해진다.
- 요소 간 상대적 관계가 코드상 명확하지 않다.
- 반응형이라기보다 "비율 유지형"에 가깝다.

즉 이 코드는 잘못된 방식은 아니고,  
현재 같은 "방 배경 위에 오브젝트를 배치하는 홈 화면"에는 오히려 맞는 방식이다.

## 4. 최상위 컨테이너는 씬 캔버스 역할이다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L54)

```kotlin
BoxWithConstraints(
    modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFFFFBF7)),
)
```

리뷰 포인트:

- `BoxWithConstraints`는 현재 화면 크기를 알 수 있어 `sx`, `sy` 계산과 궁합이 좋다.
- 동시에 자식들을 겹쳐 놓기 쉬워서 씬 레이아웃에 적합하다.

이 화면을 이해할 때는  
"Compose 레이아웃"이라기보다 "좌표가 있는 장면 하나"라고 보는 게 더 정확하다.

## 5. 우상단 메뉴는 단순하지만 잘 짜여 있다

코드 위치:

- 메뉴 컨테이너: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L69)
- 메뉴 토글 버튼: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L76)
- 펼침 조건: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L86)

```kotlin
Column(
    modifier = Modifier
        .offset(x = sx(182f), y = sy(23f))
        .width(sx(178f))
        .zIndex(3f),
    horizontalAlignment = Alignment.End,
)
```

메뉴 버튼은 토글 방식이다.

```kotlin
onClick = { isMenuExpanded = !isMenuExpanded }
```

펼쳐졌을 때만 메뉴 항목을 렌더링한다.

```kotlin
if (isMenuExpanded) {
    ...
}
```

리뷰 포인트:

- 메뉴 UI가 상태에 직접 대응한다.
- 별도 애니메이션은 없지만 구조는 명확하다.
- `zIndex(3f)`를 줘서 다른 오브젝트 위에 보이도록 한 점도 적절하다.

좋은 점:

- 상태 전환이 예측 가능하다.
- 메뉴가 다른 오브젝트에 가릴 가능성을 초기에 막았다.

개선 여지:

- 항목 수가 늘어나면 `Spacer` 반복이 많아진다.
- 나중에는 리스트 기반으로 빼는 게 더 낫다.

## 6. 메뉴 버튼 클릭 흐름은 일관적이다

코드 위치:

- 프로필: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L88)
- 튜토리얼: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L99)
- 일기 작성: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L110)
- 일기 보기: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L121)
- 캘린더: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L132)

예를 들어 프로필 버튼은 아래 구조다.

```kotlin
HomeMenuButton(
    label = "프로필",
    iconId = R.drawable.profile_menu_icon,
    width = sx(178f),
    height = sy(56f),
    onClick = {
        isMenuExpanded = false
        onViewProfile()
    },
)
```

리뷰 포인트:

- 클릭 시 먼저 메뉴를 닫고
- 그 다음 외부 콜백을 실행한다

이 순서는 좋다.  
화면 이동이 일어나도 메뉴가 열린 채로 남지 않는다.

이 패턴은 다른 메뉴 항목에서도 동일하다.

## 7. 씬 오브젝트 배치가 메인 화면 본문이다

코드 위치:

- 벽 달력: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L145)
- 고양이: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L208)

예를 들어 벽 달력은 아래처럼 선언된다.

```kotlin
SceneObject(
    drawableId = R.drawable.wall_calendar,
    contentDescription = "캘린더로 이동",
    x = sx(33f),
    y = sy(116f),
    width = sx(118f),
    height = sy(163f),
    onClick = onViewCalendar,
)
```

고양이는 이렇게 배치된다.

```kotlin
SceneObject(
    drawableId = R.drawable.cat,
    contentDescription = "고양이와 대화하기",
    x = sx(77f),
    y = sy(626f),
    width = sx(87f),
    height = sy(122f),
    onClick = onStartCheckin,
)
```

리뷰 포인트:

- 본문이 "무엇을 어디에 놓을지" 중심으로 읽힌다.
- 이건 `SceneObject(...)`로 공통화했기 때문에 가능한 장점이다.

코드 가독성 면에서는 꽤 좋다.  
`Image + clickable + offset + width + height`가 여기저기 중복됐다면 훨씬 읽기 어려웠을 것이다.

## 8. 테이블과 일기장은 같은 기능을 공유한다

코드 위치:

- 테이블: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L218)
- 일기장: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L228)

테이블:

```kotlin
SceneObject(
    drawableId = R.drawable.wood_table,
    ...,
    onClick = if (todayEntry != null) onViewDiary else null,
)
```

일기장:

```kotlin
SceneObject(
    drawableId = R.drawable.diary,
    ...,
    onClick = if (todayEntry != null) onViewDiary else null,
    zIndex = 1f,
)
```

리뷰 포인트:

- 두 오브젝트가 같은 동작을 한다.
- `todayEntry != null` 인 경우에만 클릭 가능하다.

좋은 점:

- 데이터가 없을 때 잘못된 화면 이동을 막는다.
- 클릭 가능 여부가 `null` 처리로 깔끔하게 표현돼 있다.

아쉬운 점:

- 지금은 `todayEntry`라는 이름인데, 실제 앱 흐름상 "최근 일기" 의미로도 쓰이고 있다.
- 이름이 정책과 완전히 맞지 않으면 나중에 오해가 생길 수 있다.

즉 장기적으로는 `latestEntry` 같은 이름이 더 정확할 수 있다.

## 9. 창문 영역은 분리 레이어 구조다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L155)

창문 부분은 `SceneObject` 하나가 아니라 `Box`로 직접 구성돼 있다.

```kotlin
Box(
    modifier = Modifier
        .offset(x = sx(193f), y = sy(141f))
        .width(sx(142f))
        .height(sy(140f)),
) {
    ...
}
```

리뷰 포인트:

- 창문 안쪽 배경과 앞쪽 프레임을 따로 그리려는 의도다.
- 단일 오브젝트로 끝내지 않고 레이어를 분리한 건 좋은 선택이다.

이 부분은 나중에 시간대별 배경 변경, 날씨 효과, 애니메이션을 넣기에도 확장성이 있다.

## 10. `HomeMenuButton`은 재사용 범위가 적절하다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L241)

정의는 아래다.

```kotlin
private fun HomeMenuButton(
    label: String,
    iconId: Int,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
)
```

리뷰 포인트:

- 너무 범용적이지도 않고
- 현재 메뉴 UI 반복을 줄이기엔 충분하다

이 컴포넌트는 정확히 필요한 수준만 추상화했다.  
이런 정도의 분리는 유지보수에 도움이 된다.

## 11. `SceneObject`가 메인 페이지의 핵심 유틸이다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L277)

```kotlin
private fun SceneObject(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onClick: (() -> Unit)? = null,
    zIndex: Float = 0f,
)
```

내부에서는 결국 아래 역할을 한다.

- 위치 이동
- 크기 설정
- 클릭 가능 여부 처리
- 레이어 우선순위 처리

핵심은 이 부분이다.

```kotlin
val clickableModifier = if (onClick != null) {
    Modifier.clickable(...)
} else {
    Modifier
}
```

리뷰 포인트:

- 클릭 가능한 오브젝트와 아닌 오브젝트를 하나의 함수로 처리한다.
- 이 때문에 본문 선언부가 간단해진다.

좋은 점:

- 화면 구성 코드를 "장면 선언"처럼 읽게 만든다.

주의할 점:

- 이 함수는 현재 이미지 전용이다.
- 나중에 텍스트, 배지, 상태 표시까지 함께 붙이려면 별도 컴포넌트로 갈라야 한다.

## 12. 프리뷰 구성은 무난하다

코드 위치: [MainRoomHomeScreen.kt](/C:/Users/SSAFY/Desktop/S14P21C108/daily_log/android/app/src/main/java/com/dailylog/ui/screens/MainRoomHomeScreen.kt#L307)

```kotlin
@Preview(name = "Main Room Home (19.5:9)", ...)
@Preview(name = "Main Room Home (20:9)", ...)
@Preview(name = "Main Room Home (360x780)", ...)
```

리뷰 포인트:

- 여러 화면 비율을 동시에 확인하게 해 둔 점이 좋다.
- 이 화면은 비율 기반 배치라서 프리뷰가 특히 중요하다.

지금 구조에서는 프리뷰가 사실상 배치 회귀 테스트 역할을 한다.

## 13. 유지보수할 때 실제로 먼저 봐야 하는 곳

이 파일을 수정할 때는 보통 아래 순서로 보면 된다.

1. 클릭 동선 문제
   - `onClick` 과 외부 콜백 연결 확인
2. 위치 문제
   - `x`, `y`, `width`, `height`
3. 겹침 문제
   - `zIndex`
4. 메뉴 문제
   - `isMenuExpanded`
5. 화면 비율 문제
   - `sx`, `sy` 기준값과 프리뷰 비교

즉 이 파일은 로직보다 배치와 이벤트 연결을 보는 화면이다.

## 14. 전체 평가

이 메인 페이지 코드는 시각 중심 홈 화면에 맞는 방식으로 잘 정리된 편이다.

좋은 점:

- 화면 상태가 단순하다
- 이벤트가 상위로 잘 분리돼 있다
- 반복 UI를 `HomeMenuButton`, `SceneObject`로 줄였다
- 피그마 좌표계를 유지하면서도 여러 해상도를 어느 정도 대응한다

조심할 점:

- 절대좌표 비중이 높아 작은 수정에도 숫자 튜닝이 자주 필요하다
- `todayEntry`처럼 이름과 실제 역할이 약간 어긋나는 값은 혼동 여지가 있다
- 안 쓰는 파라미터(`nickname`)는 장기적으로 정리하는 게 좋다

결론적으로,  
이 화면은 "컴포넌트를 조합한 일반 앱 화면"이라기보다 "장면을 배치한 인터랙티브 홈 화면"으로 이해해야 코드 읽기가 쉬워진다.
