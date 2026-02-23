---
title: 06.Tree of Thoughts 에이전트 완벽 가이드 - YouTube
description: >-
  AI 에이전트가 복잡한 문제를 해결할 때 여러 사고 경로를 탐색하고 평가하는 Tree of Thoughts 기법을 배웁니다. BFS/DFS
  탐색 전략부터 가지치기, 백트래킹까지 실전 예제와 함께 쉽게 설명합니다.---🎓 CodeDeck - AI 기반 코딩 교육 플랫폼📖 원본
  보...
author: YouTube
source: https://www.youtube.com/watch?v=Op-6ui4O8o8
created: "2026-02-21"
tags:
  - hover-notes
  - youtube
---

### Tree of Thoughts란?
- AI 에이전트가 복잡한 문제 해결 시, 여러 사고 경로를 트리 구조로 탐색.
- 최적의 해결책을 찾는 방법.
- 체스 선수처럼 여러 수를 미리 생각하는 방식과 유사.
- 여러 가능성을 동시에 탐색.
- 각 경로를 평가하고 비교.
### Chain of Thought의 한계
- 기존 방식은 한 가지 생각의 흐름만 따라가는 **직선적 추론** 방식.
- A -> B -> C 식으로 진행.
- 중간에 실수가 있어도 되돌아가기 어렵다. (**백트래킹 불가**).
- **창의적 대안** 고려 어려움.
### Tree of Thoughts란?
- 각 생각을 노드로 만들고, 파생되는 새로운 생각들을 자식 노드로 추가하여 **트리 구조로 사고 확장**.
- 마치 나뭇가지가 뻗어나가듯이 사고가 확장됨.
### Tree of Thoughts의 장점
- **동시 다발적** 탐색 가능.
- **트리 구조**로 사고 확장.
- 경로 평가 및 선택 가능.
- 여러 옵션 중 최선의 선택 가능.
### `ThoughtNode` 클래스 구현
- 트리의 노드를 표현하는 기본 클래스.
- 각 노드는 생각의 내용, 부모-자식 관계, 평가 점수를 가짐.
- `content`: 실제 생각의 내용.
- `parent`: 어떤 생각에서 파생되었는지 나타냄.
- `children`: 이 생각에서 이어지는 다음 생각들이 담김.
- `score`: 생각의 좋음 정도를 평가하는 점수.
- `add_child` 메서드: 새로운 사고 경로를 추가하는 과정 명확화.
    - 자식 노드 생성, 현재 노드를 부모로 설정 후 children에 추가.
### `ThoughtNode` 클래스 구현 (계속)
- `add_child` 메서드: 새로운 자식 노드를 생성하고 연결.
    - `child = ThoughtNode(child_content, parent=self)`: 새 노드 생성, 부모 노드 설정.
    - `self.children.append(child)`: 자식 노드를 부모의 `children` 리스트에 추가.
### 실전 활용 사례
- 금융 AI 상담 서비스에서 주식 투자 전략 추천 시 활용.
- AI는 여러 투자 전략 (성장주, 배당주, 가치주 등)을 **트리**로 탐색.
- 각 전략에 대한 세부 옵션 재탐색 후 최적 조합 추천.
### 주의사항: 트리 확장 제한
- 모든 가능성 탐색 시 계산 비용 기하급수적 증가.
- 적절한 **깊이 제한** 및 **가지치기** 전략 필수.
- **계산 비용 관리** 중요.
- **노드 평가 기준 명확화** 중요: `score` 계산법 정의 없으면 좋은 경로와 나쁜 경로 구분 불가. # BFS: 너비 우선 탐색
- 모든 가능성을 **공평하게 탐색**하는 방식.
- 같은 깊이의 노드를 먼저 평가하여 **레벨별 탐색** 진행.
- **장점**:
    - 최선의 경로를 놓칠 위험이 적음.
    - 모든 경로에 **공평한 기회** 제공.
- **단점**:
    - **메모리 사용량**이 많을 수 있음.

![00:04:35](hover-notes-images/screenshot-01KJ05KS71BWZ6JNM5N1WR9TH0.png)
[00:04:35](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=275.717463s)
- **BFS (너비 우선 탐색)**: 모든 가능성을 공평하게 탐색, 같은 깊이의 노드를 먼저 평가. 최적 경로를 놓칠 위험이 적음.
- 장점:
    - 레벨별 탐색.
    - 모든 경로에 공평한 기회 제공.
- 단점: 메모리 사용량 많음.
- 같은 레벨의 모든 노드를 큐에 저장해야 함.
- **BFS 탐색 구현**: `collections`의 `deque` 사용.
- `bfs_explore(root, max_depth=3)` 함수:
    - `queue = deque([(root, 0)])`: 루트 노드와 깊이 0으로 시작.
    - `best_nodes = []`: 최적 노드 저장 리스트.
    - `while queue` 루프: 큐가 빌 때까지 탐색.
    - `node, depth = queue.popleft()`: 큐에서 노드와 깊이를 꺼냄.
    - `if depth >= max_depth`: 최대 깊이에 도달 시 `best_nodes`에 추가 후 다음으로 진행.
    - `children = generate_next_thoughts(node)`: 현재 노드에서 새로운 생각(자식 노드) 생성.
- BFS 탐색 구현:
    - 각 자식 노드를 평가하고 점수 부여 후 큐에 추가.
    - `best_nodes` 중에서 가장 높은 점수를 가진 노드 선택 후 반환.
- **DFS (깊이 우선 탐색)**:
    - 하나의 경로를 끝까지 탐색하는 방식.
    - 너비가 아닌 **깊이 중심** 탐색.
    - **장점**:
        - **메모리 효율적**: 현재 경로의 노드만 저장.
        - 빠른 해답 발견 가능.
    - **단점**: 지역 최적해에 빠질 위험.

![00:05:59](hover-notes-images/screenshot-01KJ05NG1H6KPQN65AX8Y7HDB2.png)
[00:05:59](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=359.94177s)
### DFS (깊이 우선 탐색) (계속)
- 하나의 경로를 끝까지 파고들어 빠르게 해답을 찾음.
- **메모리 효율적**이지만, **지역 최적해**에 빠질 위험이 있음.
- 깊이 중심 탐색.
- 빠른 해답 발견 가능.
- 처음 발견한 경로가 최선이 아닐 수 있음.
- 재귀 함수로 구현.
- 최대 깊이에 도달하면 현재 노드와 점수를 반환.
- 그렇지 않으면 현재 노드에서 새로운 생각들을 생성.
- 각 자식 노드를 평가하고 점수를 부여.
- 재귀적으로 더 깊이 탐색: `dfs_explore` 재호출, 깊이를 1 증가.
- 결과 점수가 현재 최고 점수보다 높으면 업데이트.
- 모든 자식 노드를 탐색한 후 최고 점수의 노드를 반환.
### DFS (깊이 우선 탐색) 구현 (계속)
- 재귀 호출을 통해 깊이 우선 탐색 진행.
- 메모리 효율적, 최적 경로를 놓칠 수 있음.

```python
def dfs_explore(node, depth=0, max_depth=3, best_score=0):
    if depth >= max_depth:
        return node, node.score

    children = generate_next_thoughts(node)
    best_node = node

    for child in children:
        child.score = evaluate_thought(child)
        node.children.append(child)

        result_node, result_score = dfs_explore(
            child, depth + 1, max_depth, best_score
        )
```
### BFS vs DFS 선택 기준
- **BFS**: 창의성이 필요한 문제, 복잡한 문제에 적합. 모든 가능성을 공평하게 고려.
- **DFS**: 빠른 결정이 필요한 경우, 실시간 응답에 적합.
- **하이브리드 접근**: BFS로 넓게 탐색 후, DFS로 깊이 탐색.
### Pruning (가지치기)
- 점수가 낮은 경로는 조기에 제거하여 계산 비용 절감.
- 임계값 설정으로 효율적인 탐색 가능.

![00:07:42](hover-notes-images/screenshot-01KJ05QK1ZNK3G5XRREZYCBK02.png)
[00:07:42](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=462.880895s)
### Pruning (가지치기) (계속)
- 낮은 점수 경로를 조기에 제거하여 계산 비용 절감.
- 임계값 설정으로 효율적인 탐색 가능.
- 모든 노드를 끝까지 탐색하는 것은 비효율적.
- 명백히 나쁜 경로는 일찍 잘라내는 것이 좋음.
- 임계값을 설정하여 그 이하의 점수를 가진 노드는 제거.
- 탐색 공간을 크게 줄일 수 있음.
### Pruning 구현
- `prune_tree(node, threshold=0.5)` 함수:
    - 노드와 임계값을 받음.
    - 현재 노드의 자식 노드들을 필터링.
    - 리스트 컴프리헨션을 사용, 점수가 임계값 이상인 자식만 남김.
    - 점수가 0.5 미만인 노드는 제거.
### Pruning 구현 (계속)
- 재귀적으로 하위 트리도 가지치기: `prune_tree(child, threshold)`.
- 품질 점수를 기준으로 유망하지 않은 경로 조기 제거, 탐색 공간 효율화.
### Backtracking: 되돌아가기
- 막다른 길 도달 시, 이전 분기점으로 돌아가 다른 경로 시도.
- **미로 탈출** 상황 연상: 한 길 막히면 마지막 갈림길로 회귀.
- **실수 복구** 핵심 메커니즘.
### Backtracking 구현
- 목표 조건 만족 시 성공, 최대 깊이 도달 시 실패.
- 모든 자식 노드 시도 후, 성공하면 즉시 반환.

![00:08:49](hover-notes-images/screenshot-01KJ05RYJZ9PS311YF0DBBMMPT.png)
[00:08:49](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=529.728488s)
### Backtracking 구현 (계속)
- `backtracking_search(node, goal_test, depth=0, max_depth=5)` 함수:
    - 인자: 현재 `node`, 목표 확인 함수 `goal_test`, 현재 깊이 `depth`, 최대 깊이 `max_depth`.
    - 목표 조건 만족 시 `node` 반환 (성공).
    - 최대 깊이 도달 시 `None` 반환 (실패).
    - 모든 자식 노드에 대해 재귀적으로 `backtracking_search` 호출.
    - 자식 노드 탐색 성공 시 즉시 결과 반환.
    - 모든 자식 노드 탐색 실패 시 `None` 반환.
- 백트래킹은 실패한 경로를 만나면 이전 분기점으로 돌아가 다른 옵션을 시도, 목표를 찾을 때까지 반복.
- 함수 종료 시 자동으로 이전 분기점으로 복귀.

![00:10:01](hover-notes-images/screenshot-01KJ05TDKE4AR52AN5CQJ15N1K.png)
[00:10:01](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=601.938056s)
### ToT 에이전트 설계 실습
- Tree of Thoughts 에이전트 구현.
- 4단계 구성:
    - 문제 분석
    - 다중 경로 생성
    - 평가 및 선택
    - 문제 분석 후 루트 노드 생성.
    - BFS/DFS로 다중 경로 생성.
    - 각 경로 평가 후 가지치기.
    - 최고 점수 경로 선택, 최종 답변 생성.
### `TreeOfThoughtsAgent` 클래스
- `__init__`: LLM과 최대 깊이(`max_depth`)를 인자로 받음.
- `solve` 메서드: 핵심.
    - 루트 노드 생성 (`ThoughtNode(problem)`).
    - BFS로 트리 탐색 (`self.bfs_explore(root)`).
    - 가지치기 (`prune_tree(root, threshold=0.6)`).
    - 최종 답변 생성 (`self.generate_final_answer(best_node)`).
### `TreeOfThoughtsAgent` 클래스 (계속)
- `solve` 메서드:
    - 1단계: 루트 노드 생성 (`ThoughtNode(problem)`). 문제 분석 후 시작점 설정.
    - 2단계: **BFS**로 트리 탐색 (`self.bfs_explore(root)`).  최고 점수 노드 찾기.
    - 3단계: **가지치기** (`prune_tree(root, threshold=0.6)`). 임계값 이하 노드 제거.
    - 4단계: 최종 답변 생성 (`self.generate_final_answer(best_node)`).  최고 노드 내용 기반.
- `bfs_explore` 메서드: BFS 구현과 유사, **LLM 활용**.
    - `generate_thoughts`: 다음 생각 생성.
    - `evaluate`: 각 노드 평가.

![00:11:10](hover-notes-images/screenshot-01KJ05VTHY6JBN6NAAG0EHTJFB.png)
[00:11:10](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=670.977711s)
### `TreeOfThoughtsAgent` 클래스 (계속)
- `bfs_explore` 메서드: LLM 활용하여 다음 생각 생성 및 각 노드 평가.
    - `generate_thoughts`: 다음 생각 생성.
    - `evaluate`: 각 노드 평가.
### 생각 생성 및 평가
- LLM에게 현재 상태에서 가능한 다음 단계들을 생성하도록 함.
- 각 단계를 0\~1 사이 점수로 평가하여 상위 k개만 선택.
- 품질 높은 경로에 집중 가능.
### 생각 생성 및 평가 메서드
- `generate_thoughts(self, node, k=3)`: 노드와 k를 인자로 받음 (k는 생성할 생각의 개수).
    - 프롬프트 생성: 현재 상황 설명, k가지 접근 방법 요청, 각 방법 한 문장 설명 요청.
### 생각 생성 및 평가 메서드 (계속)
- `generate_thoughts(self, node, k=3)`:
    - `prompt` 생성: 현재 상황 설명, k가지 접근 방법 요청, 각 방법 한 문장 설명 요청.
    - `response = self.LLM.generate(prompt)`: LLM 응답 생성.
    - `thoughts = response.split('\n')`: LLM 응답을 줄바꿈 기준으로 분리하여 생각 목록 생성.
    - 각 `thought`에 대해 `ThoughtNode` 생성, 부모 노드 연결.
    - k개의 자식 노드를 반환.
- `evaluate` 메서드: 노드 하나를 받음.
    - 프롬프트에서 접근 방법의 품질을 0\~1 사이로 평가 요청.
    - LLM의 응답을 float로 변환하여 반환.
    - LLM을 활용해 생각 생성 및 평가 자동화.
### 최종 답변 생성
- 가장 높은 점수를 받은 경로를 역추적하여 전체 사고 과정을 재구성.
- LLM에게 최종 답변 요청.

![00:12:26](hover-notes-images/screenshot-01KJ05XBJKQ497DQCWDJ8GNJR6.png)
[00:12:26](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=746.278281s)
### `generate_final_answer` 메서드
- 최고 점수 노드부터 루트까지 경로 역추적.
    - 빈 리스트 `path` 생성.
    - `current`를 `best_node`로 설정.
    - `while` 루프: `current`가 `None`이 아닐 동안 반복.
        - 현재 노드의 `content`를 `path`에 추가.
        - `current`를 부모 노드로 이동.
    - `path`를 뒤집어 루트부터 시작하도록 함.
- 전체 사고 과정을 종합하는 프롬프트 작성.
    - 각 단계를 번호와 함께 나열.
- LLM에게 사고 과정을 바탕으로 최종 답변 작성 요청.

![00:13:30](hover-notes-images/screenshot-01KJ05YN6DKPJM77ZM2J0Q8HS3.png)
[00:13:30](https://www.youtube.com/watch?v=Op-6ui4O8o8&t=810.211321s)
## 최종 답변 생성 메서드 (계속)
- 최고 점수 노드부터 루트까지 경로 역추적 구현:

```python
# 루트까지 경로를 역추적
  path = []
  current = best_node
  while current is not None:
      path.append(current.content)
      current = current.parent
  path.reverse()
```
- 전체 사고 과정을 종합하여 답변 생성 프롬프트 구현:

```python
# 전체 사고 과정을 종합하여 답변 생성
  prompt = f"""
  다음은 문제 해결을 위한 단계별 사고 과정입니다:

  {chr(10).join(f"{i+1}. {step}" for i, step in enumerate(path))}
  """
  # 이 사고 과정을 바탕으로 최종 답변을 생성해줘.
```
### 실습: 게임 플레이 에이전트
- 틱택토 같은 게임에서 **최선의 수**를 찾는 AI 에이전트 구현.
- 각 수를 시뮬레이션하고 승률을 계산하여 최적의 수를 선택.
- Tree of Thoughts를 게임 전략에 적용하는 좋은 예시.
- 핵심 단계:
- 게임 상태 시뮬레이션
- 승률 기반 평가
- 최선의 수 선택
### `GameplayAgent` 클래스
- 게임 플레이 에이전트 클래스 정의.
- `__init__(self, game)`:
- `game` 객체를 인자로 받아 `self.game`에 저장.
- `find_best_move(self, state, depth=3)`:
- 현재 게임 `state`와 탐색 `depth`를 인자로 받음.
- `root = ThoughtNode(state)`: 현재 상태를 루트 노드로 설정.
- `legal_moves = self.game.get_legal_moves(state)`: 현재 상태에서 가능한 모든 수를 가져옴.
- `best_move = None`, `best_score = -float('inf')`: 최적의 수와 점수 초기화.
- `for move in legal_moves` 루프:
    - `new_state = self.game.make_move(state, move)`: 각 수를 두었을 때의 새로운 상태 시뮬레이션.
    - `child = ThoughtNode(new_state, parent=root)`: 새로운 상태를 자식 노드로 생성.
    - (이후 자식 노드 평가 및 최적의 수 선택 로직이 이어질 예정)
- `find_best_move` 메서드 내의 `for move in legal_moves` 루프: 각 가능한 수에 대해 반복.
- `new_state = self.game.make_move(state, move)`: 현재 상태에서 특정 수를 두어 새로운 상태를 시뮬레이션.
- `child = ThoughtNode(new_state, parent=root)`: 새로운 상태를 `ThoughtNode`로 생성, 루트 노드의 자식으로 추가.
- 미니맥스 알고리즘을 사용하여 각 수의 가치를 평가.
- 깊이를 한 단계 줄이고, 상대방 차례이므로 `false`를 전달.
- 결과 점수가 현재 최고 점수보다 높으면 업데이트.
- 모든 수를 평가한 후 최고 점수의 수를 반환.
- Tree of Thoughts와 미니맥스 알고리즘을 결합하여 게임 AI를 구현.
### 실전 적용 팁
- Tree of Thoughts를 효과적으로 사용하려면 문제 특성에 맞는 탐색 전략과 평가 함수를 설계해야 함.
    - 문제 특성 분석
    - 적절한 탐색 전략 선택
    - 효율적인 평가 함수 설계
### 실전 적용 팁 (계속) - 문제 특성 분석

    - 창의성 요구 vs. 빠른 결정 필요 여부 파악.
    - 문제에 맞는 탐색 전략 (BFS, DFS, 하이브리드) 선택.
    - 효율적인 평가 함수 설계: 각 노드의 품질 정확히 평가 필요.
### 성능 최적화
- **캐싱**: 이미 평가한 노드는 캐싱하여 재평가 방지 (해시맵 활용).
- **병렬 탐색**: 다중 경로를 병렬로 탐색 (멀티쓰레딩/멀티프로세싱 활용).
- **조기 종료**: 목표 달성 시 탐색 조기 종료.
### 성능 최적화 (계속)
- **캐싱**: 이미 평가한 노드는 캐싱하여 재평가 방지.
- **병렬 탐색**: 다중 경로를 병렬로 탐색 (멀티쓰레딩/멀티프로세싱 활용).
- **조기 종료**: 목표 달성 시 탐색 조기 종료.
### 실무 활용 분야
- **비즈니스 의사결정 지원**: 여러 전략 시뮬레이션 및 최선 선택.
- **창작 콘텐츠 생성**: 소설, 시나리오, 광고 문구 등 생성 및 평가.
- **자동화된 코드 최적화**: 여러 구현 방법 탐색 후 효율적인 코드 선택.