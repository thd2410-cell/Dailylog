---
title: 랭체인 Ver.1 무료 강의 - 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
description: >-
  AI 에이전트가 복잡한 문제를 해결할 때 여러 사고 경로를 탐색하고 평가하는 Tree of Thoughts 기법을 배웁니다. BFS/DFS
  탐색 전략부터 가지치기, 백트래킹까지 실전 예제와 함께 쉽게 설명합니다.---🎓 CodeDeck - AI 기반 코딩 교육 플랫폼📖 원본
  보...
author: 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
source: https://www.youtube.com/watch?v=rb3ZYR_Q1po
created: "2026-02-22"
tags:
  - hover-notes
  - youtube
---

![03:27:26](hover-notes-images/screenshot-01KJ22M4A3633TAM0XHB32KEY2.png)
[03:27:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12446.676657s)

![03:28:31](hover-notes-images/screenshot-01KJ22NP6YKNFPAZEVDXM3GQ7Y.png)
[03:28:31](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12511.581933s)
## 랭체인으로 AI Agent 개발하기: Adv Agent
- 이번 강의는 단순 LLM 호출 기반 에이전트를 넘어선 내용을 다룸.
- **Adv Agent**의 특징:
    - **상태** 제어 가능.
    - **실행 환경** 제어 가능.
- **상태**(State)와 **실행환경**(Runtime)을 제어하여 고도화된 Agent를 구축한다.
### Adv Agent 특징 (계속)
- **Langchain v0.1**과의 차별점: 상태 및 실행 환경 제어 가능.
- 오늘 강의 내용: 랭체인 버전 0.1과의 가장 큰 차이점을 다룸. 매우 중요하고 어려울 수 있지만 핵심 위주로 진행 예정.
- 오늘 강의 목차:

    1. **Advanced Agent**: `Runtime` & `State`, `Custom middleware` 학습.
    2. **Guardrails**: `Built-in Guardrails`, `Custom Guardrails` 학습.
    3. **Memory**: `Long-term Memory` 학습.
### Adv Agent 특징 (계속)
- **Guardrails**를 통해 신뢰성 있고 안전한 에이전트 구축 가능.
- **Memory**: Long-term Memory 구현을 위해 `Store` 사용.

![03:30:24](hover-notes-images/screenshot-01KJ22QZYH4AAXVZSHG432K7KA.png)
[03:30:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12624.769574s)
### Runtime & State
- **Context Engineering** 소개.
    - Andrei Karpathy: OpenAI에서 GPT 초창기 모델 개발.
### Runtime & State (계속)
- **Context Engineering**: 필요한 정보를 **Context Window**에 적절히 채워 넣는 것. 섭세한 예술이자 과학의 영역.
- **Prompt Engineering**보다 중요해짐.
### Runtime & State (계속)
- **Context Engineering**은 **Prompt Engineering**보다 중요해지고 있다.
- Prompt Engineering이 언어 모델에게 지시를 내리는 수준이었다면, Context Engineering은 언어 모델이 갖고 있는 **Context Window**(예: GPT는 128,000 토큰)에 필요한 정보를 섬세하게 채워 넣는 기술이다.
- GPT-5 기반 에이전트를 구축한다고 가정했을 때, GPT-5 모델이 갖고 있는 Context Window에 필요한 정보를 채워 넣는 것이 중요해진다.
### Runtime & State (계속)
- **Context Engineering**:
    - LLM 기반 에이전트가 일을 수행하는 데 필요한 정보 (사용자 ID, 선호, 강의 수강/시험 정보 등)를 **Context Window**에 섬세하게 채워 넣어 에이전트 성능을 향상시키는 기술.
    - Context Window에 너무 적거나 잘못된 형식의 정보를 넣으면 LLM 성능 저하.
    - Context Window: GPT-5의 경우 128,000 토큰.
- **Context Engineering**의 중요성:
    - LLM 기반 에이전트가 최적의 성능을 내려면 **Context Window**에 적절한 정보를 채우는 것이 중요.
    - 정보가 부족하거나 불필요한 정보가 많으면 성능 저하 및 비용 증가.
    - 개발자는 Context Window를 어떻게 채울지 연구해야 함. (Andrej Karpathy의 트윗 인용)
- 앞으로 배울 내용: Runtime과 State 개념을 기반으로 고도화된 에이전트 구축.
- **Adv Agent**는 언어 모델 기반으로 작동하며, 고도화된 형태로 작업하기 위해 **Runtime**과 **State**를 사용.
- Runtime과 State는 **Context Engineering**을 위한 필수 지식.
### Runtime & State
- **Advanced Agent** 구현을 위한 사전 지식.
- **Runtime**: Agent 실행에 필요한 공유 정보.
    - 예: 사용자 ID, 데이터베이스 연결 URL 등 Agent 실행 시 변하지 않는 정보.
- **Store**: 사용자 선호, 이름 등 장기 메모리 저장소.
- **Stream writer**: Agent 내부 작동 로그 등 실시간 이벤트 출력 기능.
- **State**: Agent가 작동하면서 만들어낸 결과물.
    - **Message**: 모델이 Runtime을 참조하여 만든 결과물.
    - `tool_results`: Tool이 만든 정보의 모음.
### Runtime & State (계속)
- **Runtime**: 에이전트 실행에 필요한 공유 정보.
    - `Context`, `Store`, `Stream writer`로 구성.
- **State**: 에이전트가 작동하며 만든 결과물.
    - `Message`: 모델이 Runtime을 참조해 만든 결과물.
    - `tool_results`: Tool이 만든 정보의 모음.
- **요청(request)**이 들어오면 에이전트가 작동.
### Runtime & State (계속)
- 에이전트가 작동하는 과정:
    - 요청(request) -> before\_agent -> before\_model -> `wrap_tool_call` (tools) 또는 `wrap_model_call` (model) -> after\_model -> after\_agent -> 결과(result)
- **Runtime**: 에이전트가 일할 때 필요한 공유 정보.
    - `Context`, `Store`, `Stream writer`를 포함.
- 예시: 교육 에이전트
### Runtime & State (계속)
- 교육 에이전트 예시:
    - 사용자 A의 과거 수강 내역, 성적, 선호도 필요.
    - 이 정보는 DB (예: MySQL)에 저장됨.
    - DB 정보는 **Context**에 담김.

![03:35:34](hover-notes-images/screenshot-01KJ22Y9T9C1VBV72XG2FF88F3.png)
[03:35:34](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12934.885642s)
### Runtime & State (계속)
- 교육 에이전트 예시:
    - 사용자 ID를 기반으로 DB에서 과거 수강 내역, 성적 등을 조회.
    - 선호도는 DB에 저장하거나 대화 기록을 활용.
    - 예: "AI 에이전트 공부하고 싶다", "파이썬 기반 프레임워크 선호" -> **Store**에 저장.
### Runtime & State (계속)
- 사용자 요청 시, 에이전트는 **Runtime**의 `Context`나 `Store` 정보를 참고하여 더 나은 답변 생성.
- **Runtime**: 에이전트가 작동할 때 공유하는 정보 저장 공간.
    - 에이전트가 정보를 기록하고 필요할 때 사용.
- **State**: 에이전트가 일한 결과물.
    - `agent.invoke()` 실행 결과.
- 에이전트 실행 결과: `agent.invoke()` -> 딕셔너리 형태의 **State**(결과물) 반환. 예: `messages`
- **Runtime**: 에이전트가 일할 때 참고하는 공유 자료.
    - `Context Window`, `Store`, `Stream writer`로 구성.
- **State**: 에이전트가 일한 결과물.
- **tool\_results**: Tool이 만든 정보의 모음. Tool을 호출하고 Tool이 return한 결과를 `tool_results`에 담는다.
- **State**: 에이전트가 작동하면서 만든 결과물 (Message, tool\_results).
    - **대화 흐름 제어**
- **Context**: 사용자 ID처럼 에이전트 실행 시 변하지 않는 정보.
    - **보안 및 권한 제어**
    - 예: MySQL DB에 사용자 정보 저장, 유저 ID를 Context에 담기.

![03:39:12](hover-notes-images/screenshot-01KJ232QF6M8T9AM4RZZD0J65C.png)
[03:39:12](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=13152.449135s)
- **Context**: MySQL 같은 DB에서 사용자 정보 (예: 사용자 ID)를 조회할 때 사용. 조회된 정보는 LLM의 **Context Window**에 채워져 에이전트가 더 잘 작동하도록 돕는다.
- **Store**: 사용자의 선호 (예: `Python` 사용), 이름 등 **장기 메모리**를 저장. 이를 통해 **개인화 제어**가 가능해진다. 예를 들어, 사용자가 자주 Python 관련 코드를 물어봤다면, 이 선호를 Store에 담아둔다.
- **Store**: 사용자의 선호 정보를 **Context Window**에 담아 에이전트가 추천 시 활용 가능.
    - 예: "Python 기반 강의 선호" 정보를 저장하여 Python 관련 강의 추천 확률 증가.
- **Stream writer**: Agent 내부 로그 등 실시간 이벤트 출력에 사용.
    - LangGraph에서 활용 예정.
- 이번 챕터에서는 Runtime의 **Context**와 **Store**를 활용하여 언어 모델에게 필요한 정보를 전달하는 **Context Window** 구현을 다룰 예정.

![03:40:10](hover-notes-images/screenshot-01KJ233X9HEVQ7H6PJ0VNWGNGA.png)
[03:40:10](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=13210.56554s)
### Runtime & State (계속)
- **`dataclass`**: Python 3.7부터 도입된 문법으로, 데이터 중심 클래스(data container)를 쉽게 만들 수 있게 해줌.
    - `__init__`, `__repr__` 같은 메서드를 직접 작성할 필요 없이 데코레이터 `@dataclass`를 사용해 간결하게 정의.
    - **일반 클래스 vs&#32;`dataclass`&#32;예시**:

```python
# 일반 클래스
class Context:
    def __init__(self, user_name: str):
        self.user_name = user_name

    def __repr__(self):
        return f"Context(user_name={self.user_name!r})"
# dataclass 사용
from dataclasses import dataclass

@dataclass
class Context:
    user_name: str
```

![03:41:05](hover-notes-images/screenshot-01KJ2351AX67S6MEDVPNCG0PT5.png)
[03:41:05](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=13265.886746s)
- `@dataclass` 데코레이터를 사용하면 `__init__`, `__repr__`, `__eq__` 등의 메서드를 직접 작성하지 않아도 자동으로 생성됨.
- `dataclass` 사용 예시:

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_name: str
    age: int = 20  # 기본값 설정 가능
```
- 위 코드에서 `ctx1 = Context("Jay")`와 `ctx2 = Context("Jay")`를 만들고 `print(ctx1 == ctx2)`를 실행하면 `True`가 출력됨.
### Runtime & State (계속)
- `dataclass`를 사용하면 자동으로 다음 메서드들이 구현된다:
    - `__init__`: 필드 초기화 메서드 자동 생성
    - `__repr__`: 보기 좋은 문자열 표현 자동 생성
    - `__eq__`: 객체 비교(==) 자동 구현
    - `__hash__`: (옵션) 해시 가능하게 설정
    - `__post_init__`: 생성자 이후 추가 초기화 로직
- `dataclass` 데코레이터를 사용하여 런타임의 `Context`를 만들 수 있다.
- 실습을 위해 코랩 사본을 만들고 실습을 진행할 예정.
- 코랩에서 드라이브에 사본 저장 후 랭체인, OpenAI 패키지 설치.
### Runtime & State (계속)
- OpenAI API 키를 환경변수에 입력.
- `dataclass`를 사용하여 `Context` 클래스 생성:

```python
@dataclass
class Context:
    user_name: str
```
### Runtime & State (계속)
- `dataclass`를 사용하여 `Context` 클래스 생성 예시:

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_name: str
```
- 위 코드를 실행하면 **Context**라는 이름의 데이터 컨테이너가 생성됨.
- **Context**: `user_name` (문자열 타입)을 담는 데이터 컨테이너 스키마 생성. 에이전트 객체에 스키마 전달 가능. 에이전트는 Context에 `user_name` 전달받을 수 있음.
- **Context 스키마 전달**: `create_agent` 사용.

```python
from langchain.agents import create_agent

agent = create_agent(
    model="gpt-5-mini",
    tools=[],
    middleware=[log_before_model],
    context_schema=Context
)
```
### Runtime & State (계속)
- **Middleware**에서 Runtime 정보 접근 방법 1: Context 스키마 전달
    - `create_agent` 함수 사용 시 `context_schema` 인자에 Context 스키마 전달.

```python
from langchain.agents import create_agent

    agent = create_agent(
        model="gpt-5-mini",
        tools=[],
        middleware=[log_before_model],
        context_schema=Context
    )
```

    - 에이전트 실행 시 `agent.invoke()` 메서드에 `messages`와 함께 `context` 인자로 Context 데이터 스키마 전달.

```python
agent.invoke(
        {
            "messages": [{"role": "user", "content": "제 이름이 뭐죠?"}],
            "context": Context(user_name="Jay")
        }
    )
```

    - 위 코드를 통해 에이전트의 Runtime에 Context 정보 (예: `user_name`) 전달 가능.
    - Runtime 안에 Context가 있고, Context 안에는 데이터 스키마 상 유저 네임이 담길 수 있다.
- `agent.invoke()` 시 `messages`와 함께 `context` 인자로 `Context` 데이터 스키마를 전달하면, `user_name` ("Jay")과 같은 정보가 `Runtime` 내의 `Context`로 전달됨.
- 에이전트가 내부적으로 작동하며 질문에 답변할 때, 이 `Runtime`에 담긴 `Context` 정보(예: 사용자 이름)를 활용.
- `Runtime` 내 정보를 활용하여 에이전트가 작업을 수행하도록 하려면 **미들웨어(Middleware)**를 만들어야 함.
- 지난 시간에 빌트인 미들웨어를 사용했던 것처럼, 이제 직접 미들웨어를 활용할 차례.



### Middleware 활용
- 사용자 요청 내 정보가 모델에 전달되기 전, 미들웨어를 통해 정보 마스킹 등의 처리 가능.
- Runtime 내 정보를 조회/처리 시 미들웨어 사용.
- 미들웨어 종류:
    - **Node-style Hook**: 특정 실행 지점(before/after)에서 순차적으로 동작.
        - 상태 확인, 로깅, 유효성 검사에 적합.
    - **Wrap-style Hook**: 실행 흐름(model call, tool call)을 감싸서 제어.
        - 동적 프롬프트 삽입, 흐름 건너뛰기 등에 활용.
### Middleware 활용 (계속)
- **Node-style Hook**: 특정 실행 지점 (before/after)에서 순차적으로 동작하는 미들웨어.
    - 상태 확인, 로깅, 유효성 검사에 적합.
    - 예: `before_agent`, `before_model`, `after_model`, `after_agent`
- **Wrap-style Hook**: 실행 흐름 (model call, tool call) 등을 감싸서(intercept) 조작하거나 흐름을 제어하는 미들웨어.
    - 동적 프롬프트 삽입, 흐름 건너뛰기 등에 활용.
### Middleware 활용 (계속)
- **Node-style Hook**: `before_agent`, `before_model` 등을 사용하여 Runtime 내 Context 정보를 단순 출력 (확인, 로깅, 유효성 검사 목적).
- **Wrap-style Hook**: 모델에게 “내 이름이 뭐지?”라고 물었을 때 “제이입니다”라고 답변하도록 하려면 사용.
### Middleware 활용 (계속)
- Wrap-style Hook 대신 Node-style Hook부터 학습.
- **Node-style Hook** 작성 방법:
    - 데코레이터 사용: `@before_agent`, `@before_model`, `@after_model`, `@after_agent`
    - 입력 파라미터: `state`, `runtime`
    - 미들웨어 함수 작성 후 데코레이터 적용.
    - 예시:

```python
from langchain.agents.middleware import before_model

@before_model
def log_before_model(state, runtime):
    print(f"(step1) before_model_state :\n{state}")
    print(f"(step2) before_model_runtime :\n{runtime}")
    print(f"(step3) 사용자 이름: {runtime.context.user_name}")
    return None
```
### Middleware 활용 (계속)
- Node-style Hook 데코레이터 (`@before_agent`, `@before_model`, `@after_model`, `@after_agent`) 사용 시 입력 파라미터로 반드시 `state`와 `runtime`을 전달해야 함.
    - Node-style Hook의 목적: `Runtime` 또는 `State`에 담긴 정보에 접근하여 유효성 검토 또는 로깅을 수행.
- `log_before_model` 미들웨어 함수 예시:

```python
from langchain.agents.middleware import before_model

@before_model
def log_before_model(state, runtime):
    print(f"(step1) before_model_state :\n{state}")
    print(f"(step2) before_model_runtime :\n{runtime}")
    print(f"(step3) 사용자 이름: {runtime.context.user_name}")
    return None
```
- 위 코드에서 `runtime.context.user_name`을 통해 Runtime 내 Context 정보를 출력할 수 있다.
- Context 스키마만 전달했던 이전과 달리, 미들웨어를 함께 전달하면 `agent.invoke()` 실행 시 미들웨어 속 print문이 출력된다. 즉, 모델에 들어가기 전에 미들웨어가 먼저 실행된다.
### Middleware 활용 (계속)
- `langchain.agents.middleware`에서 `before_model` import.
- 모델에 들어가기 전 State와 Runtime을 출력하는 미들웨어 만들기.
- 데코레이터 `@before_model` 사용.
- `@before_model` 데코레이터 사용 시, 반드시 `state`와 `runtime`을 입력 파라미터로 받아야 함.
- State와 Runtime 출력 예시:

```python
from langchain.agents.middleware import before_model

@before_model
def log_before_model(state, runtime):
    print(f"State: {state}")
    print(f"Runtime: {runtime}")
    return None
```
### Middleware 활용 (계속)
- `log_before_model` 미들웨어 함수 수정:

```python
from langchain.agents.middleware import before_model

@before_model
def log_before_model(state, runtime):
    print(f"State: {state}")
    print(f"Runtime: {runtime}")
    print(f"사용자 이름: {runtime.context.user_name}")
    return None
```
- 위 코드에서 `runtime.context.user_name`을 추가하여 런타임 속 Context 내 사용자 이름을 출력.
- `create_agent` 함수를 사용하여 에이전트 객체 생성.
    - `langchain.agents` 모듈에서 `create_agent` 임포트.
    - 모델은 `gpt-5-mini` 사용.

![03:53:39](hover-notes-images/screenshot-01KJ24DQ93RQ4PPT64CRZ4EXSK.png)
[03:53:39](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14019.486549s)
### Middleware 활용 (계속)
- `create_agent` 함수 수정: `middleware=[log_before_model]`과 `context_schema=Context` 추가.
    - `tools=[]`로 설정.
- 에이전트 객체 생성 후 `agent.invoke()` 메서드로 실행.
    - `messages`와 함께 `context` 인자로 Context 데이터 스키마 전달 (예: `user_name="Jay"`).
- `agent.invoke()` 실행 결과:
    - State, Runtime, 사용자 이름(Jay) 순서로 출력됨.
    - `before_model` 데코레이터 사용으로 모델 호출 전 State, Runtime, Context 내 사용자 이름 출력.
### Middleware 활용 (계속)
- `agent.invoke()` 결과:
    - State: `messages` (전달한 인자가 그대로 전달됨).
    - Runtime: `Context` (user\_name = "Jay"), `Store=None`, `stream_writer`로 구성.
    - Context 속 username이 사용자 이름으로 출력됨.
    - 즉, 모델 호출 전에 미들웨어가 먼저 실행되어 State, Runtime, Context 내 사용자 이름이 출력됨.
- `log_before_model` 미들웨어는 **Node-style Hook**이기 때문에, 단순히 로깅용으로만 사용 가능.
- 따라서 언어 모델은 아직 유저 이름을 모름.
- 모델에게 Context 속 데이터를 전달하려면 **Wrap-style Hook** 작성 필요.
- **Wrap-style Hook** 사용: model 또는 tool 호출 시 실행 과정 제어.
- 입력 파라미터: `request`, `handler`.
- **Node-style Hook**: 로깅용.
- **Wrap-style Hook**: 모델에게 직접 Context 정보 전달 가능.





![03:55:22](hover-notes-images/screenshot-01KJ24G4TWNV6TSQAZME90P0V3.png)
[03:55:22](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14122.768245s)
### Middleware 활용 (계속) - Wrap-style Hook
- `langchain.agents.middleware`에서 `wrap_model_call` import.
- 데코레이터 `@wrap_model_call` 사용: model 또는 tool 호출 시 실행 과정 제어.
- 입력 파라미터: `request`, `handler`.
    - `request`: 요청.
    - `handler`:
- 예시:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage

@wrap_model_call
def inject_user_name(request, handler):
    print(f"request: \n{request}")
    user_name = request.runtime.context.user_name
    if user_name:
        system_message=f"사용자의 이름은 {user_name}입니다"
        request = request.override(system_prompt=system_message)
    return handler(request)
```
- 위 코드에서 `request.runtime.context.user_name`을 통해 Runtime 내 Context 정보 접근.
- `request.override(system_prompt=system_message)`를 통해 모델에게 system prompt 전달.
- `return handler(request)`: 다음 프로세스로 request를 전달. handler를 통해 모델 호출.
- **Node-style Hook**: 로깅.
- **Wrap-style Hook**: 모델에게 직접 Context 정보 전달, 실행 흐름 제어.
### Middleware 활용 (계속) - Wrap-style Hook
- 에이전트가 요청을 받으면 (지금까지의 작업물인 Runtime, State 정보를 담아) 언어 모델에 전달.
- 언어 모델은 Human Message, Runtime 등의 정보에 접근해 답변 생성.
- 답변은 Response 형태로 전달.
### Middleware 활용 (계속) - Wrap-style Hook
- **Middleware**에서 Runtime 정보 접근 방법 2: 데코레이터 사용 (`wrap-style`)
    - model이나 tool 호출 시 실행과정 제어.
    - 입력 파라미터: `request`, `handler`.
    - `handler`: `request`로 전달되는 버튼.
- `request`에는 `State`와 `Runtime`이 담겨 있음.
- 코드 예시:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage

@wrap_model_call
def inject_user_name(request, handler):
    print(f"request: \n{request}")
    user_name = request.runtime.context.user_name
    if user_name:
        system_message=f"사용자의 이름은 {user_name}입니다"
        request = request.override(system_prompt=system_message)
    return handler(request)
```

    - `request.runtime.context.user_name`을 통해 Runtime 내 Context 정보에 접근.
    - `request.override(system_prompt=system_message)`를 통해 모델에 system prompt 전달.
    - `return handler(request)`: 다음 프로세스로 request를 전달. handler를 통해 모델 호출.
- `request`에는 Human Message, AI Message, Tool Message, Runtime, State 등이 담겨 있음.
- `request.override(system_prompt=system_message)`를 사용하면 **새로운&#32;`request`&#32;객체**가 생성됨. 이 새로운 객체에는 사용자 이름이 포함된 `system_prompt`가 추가됨.
- `return handler(request)`는 이렇게 시스템 프롬프트가 추가된 새로운 `request` 객체를 모델에 전달하는 역할을 함.
- `request` 객체 안에는 `User Message`, `AI Message`, `Tool Message` 등의 정보와 함께 이제 오버라이드된 `system_prompt`도 담겨서 모델로 전달됨.
### Middleware 활용 (계속) - Wrap-style Hook
- `inject_user_name` 미들웨어 함수를 wrap-style로 구현하는 과정.
- `langchain.agents.middleware`에서 `wrap_model_call`을 임포트.
- `@wrap_model_call` 데코레이터 사용: 모델 또는 툴 호출 시 실행 과정 제어.
    - 입력 파라미터: `request`, `handler`.
    - `request`: 요청.
    - `handler`:
- 코드 예시:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage

@wrap_model_call
def inject_user_name(request, handler):
    print(f"request: \n{request}")
    user_name = request.runtime.context.user_name
    if user_name:
        system_message=f"사용자의 이름은 {user_name}입니다"
        request = request.override(system_prompt=system_message)
    return handler(request)
```
- 위 코드에서 `request.runtime.context.user_name`을 통해 Runtime 내 Context 정보에 접근.
- `request.override(system_prompt=system_message)`를 통해 모델에 system prompt 전달.
- `return handler(request)`: 다음 프로세스로 request를 전달, `handler`를 통해 모델 호출.
- wrap 기반 미들웨어는 `request`와 `handler`를 파라미터로 전달해야 함.
- `request`를 출력하여 확인.
### Middleware 활용 (계속) - Wrap-style Hook
- `inject_user_name` 미들웨어 함수에서 `request`를 출력하고, request에 어떤 정보가 담겨 언어 모델에 전달되는지 확인.
- request 조작 없이 handler에 request를 전달하여 실행.
- `inject_user_name` 미들웨어 생성.
### Middleware 활용 (계속) - 에이전트 생성 및 실행
- `log_after_model`: 모델 응답 후 State 내 `messages`의 content (AI 응답) 출력 (Node-style, 로깅용).

```python
from langchain.agents.middleware import after_model

@after_model
def log_after_model(state, runtime):
    print(f"모델 응답 완료 후: {state['messages'][-1].content}")
    return None
```
- `create_agent`로 에이전트 객체 생성.
    - `middleware`에 `inject_user_name`, `log_after_model` 전달.
    - `context_schema`에 `Context` 데이터 스키마 전달.

```python
agent = create_agent(
    model="gpt-5-mini",
    tools=[],
    middleware=[inject_user_name, log_after_model],
    context_schema=Context
)
```
- `agent.invoke()` 메서드로 에이전트 실행.
    - `messages`와 함께 `context` 인자로 Context 데이터 스키마 전달 (예: `user_name="Jay Pak"`).
- `agent.invoke()` 실행 결과, AI는 여전히 이름을 모름.
- 모델에게 **Context** 속 데이터를 전달하려면 **Wrap-style Hook**을 사용해야 함.
- **Wrap-style Hook**: 모델 또는 툴 호출 시 실행 과정 제어.
- 입력 파라미터: `request`, `handler`.
- `request` 출력 결과 확인. `inject_user_name` 미들웨어 생성.
- `log_after_model`: 모델 응답 후 **State** 내 `messages`의 content (AI 응답) 출력 (Node-style, 로깅용).

```python
from langchain.agents.middleware import after_model

    @after_model
    def log_after_model(state, runtime):
        print(f"모델 응답 완료 후: {state['messages'][-1].content}")
        return None
```
- `create_agent`로 에이전트 객체 생성.
    - `middleware`에 `inject_user_name`, `log_after_model` 전달.
    - `context_schema`에 `Context` 데이터 스키마 전달.

```python
agent = create_agent(
        model="gpt-5-mini",
        tools=[],
        middleware=[inject_user_name, log_after_model],
        context_schema=Context
    )
```
- `agent.invoke()` 메서드로 에이전트 실행.
    - `messages`와 함께 `context` 인자로 Context 데이터 스키마 전달 (예: `user_name="Jay Pak"`).
- **ModelRequest** 객체에 호출하는 모델 정보가 담겨 있음.
### Middleware 활용 (계속) - Wrap-style Hook
- **ModelRequest** 객체 구조:
    - `model`: 사용할 모델 (예: `ChatOpenAI`).
    - `system_prompt`: 시스템 프롬프트 (선택 사항).
    - `messages`: 대화 메시지 목록.
    - `tool_choice`: 특정 툴 강제 선택.
    - `tools`: 사용 가능한 툴 목록.
    - `response_format`: 출력 포맷 (예: `JSON schema`).
    - `state`: 실행 상태 (메시지 기록).
    - `runtime`: 실행 환경 정보 (`context`, `store`, `stream` 등).
    - `model_settings`: 모델 설정 (온도, 토큰 제한 등).
- **ModelRequest** 객체는 언어 모델에 전달되는 정보 포함.
    - `model`: 사용할 언어 모델 (예: `ChatOpenAI`).
    - `system_prompt`: 시스템 프롬프트 (선택 사항).
    - `messages`: 대화 메시지 목록.
    - `tool_choice`: 특정 툴 강제 선택 시 사용.
    - `tools`: 사용 가능한 툴 목록.
    - `response_format`: 출력 포맷 (예: `JSON schema`).
    - `state`: 실행 상태 (메시지 기록).
    - `runtime`: 실행 환경 정보 (`context`, `store`, `stream` 등).
    - `model_settings`: 모델 설정 (온도, 토큰 제한 등).
- 런타임의 Context 정보 (예: `user_name`)를 시스템 프롬프트나 메시지에 담아 모델에 전달 가능.
### Middleware 활용 (계속) - Wrap-style Hook
- **ModelRequest** 객체에 담긴 정보를 활용하는 방법:
    - **Context** 정보를 **System Message** 또는 **Human Message**에 담아 모델에 전달.
    - 모델은 이 정보를 기반으로 답변 생성.
- 코드를 통해 런타임 **Context** 속 정보를 언어 모델에 전달하는 예시.
### Middleware 활용 (계속) - Wrap-style Hook
- 런타임 Context에서 사용자 이름 접근: `request.runtime.context.user_name`
- 사용자 이름이 존재하면, 시스템 메시지 생성: `f"사용자의 이름은 {user_name}입니다"`
- `request.override(system_prompt=system_message)`로 시스템 프롬프트 덮어쓰기.
- `handler(request)`를 통해 다음 프로세스 (모델 호출) 진행.
- `inject_user_name` 미들웨어 수정:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage

@wrap_model_call
def inject_user_name(request, handler):
    print(f"request: \n{request}")
    user_name = request.runtime.context.user_name
    if user_name:
        system_message=f"사용자의 이름은 {user_name}입니다"
        request = request.override(system_prompt=system_message)
    return handler(request)
```
- 위 코드에서 `request`를 출력해서 request에 담긴 정보를 확인한다.
- `request` 조작 없이 `handler`에 `request`를 전달하여 실행한다.
- `request`에서 `runtime.context.user_name`을 가져와 `user_name` 변수에 할당.
- `user_name`이 존재하면, f-string을 사용하여 시스템 프롬프트 생성: `f"사용자의 이름은 {user_name}입니다"`
### Middleware 활용 (계속) - Wrap-style Hook
- `inject_user_name` 미들웨어 함수 수정:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage

@wrap_model_call
def inject_user_name(request, handler):
    print(f"request: \n{request}")
    user_name = request.runtime.context.user_name
    if user_name:
        system_message=f"사용자의 이름은 {user_name}입니다"
        request = request.override(system_prompt=system_message)
    return handler(request)
```
- `request.override(system_prompt=system_message)`를 사용하여 시스템 프롬프트 덮어쓰기.
- `system_prompt` 값을 `sys_prompt`로 오버라이드.
- 오버라이드된 새로운 `request` 객체를 `handler`에 전달하여 모델 호출.

![04:04:08](hover-notes-images/screenshot-01KJ24XB0PX6TTG0MYBK2YFFK1.png)
[04:04:08](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14648.272986s)

![04:04:26](hover-notes-images/screenshot-01KJ24XNZKNAP65K5G7QBJSQSA.png)
[04:04:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14666.524016s)

![04:04:52](hover-notes-images/screenshot-01KJ24Y95ZRAS0RD4GR5MEDYTK.png)
[04:04:52](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14692.016812s)
- 시스템 프롬프트 값을 덮어쓰기 위해 `request.override(system_prompt=system_message)` 사용.
- 오버라이드된 새로운 `request` 객체를 `handler`에 전달하여 모델 호출.
- `request`에 할당 후 핸들러에 전달.
- 새로운 미들웨어는 주입(injection)됨.

![04:05:09](hover-notes-images/screenshot-01KJ24YP6QS67PWGFR3T6SEMSN.png)
[04:05:09](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14709.419418s)
### Middleware 활용 (계속) - Wrap-style Hook
- `inject_user_name` 미들웨어가 적용된 에이전트 객체를 `create_agent`로 생성.
- `agent.invoke()`를 통해 에이전트 실행 시, 질문에 대한 답변 생성.
- **request 객체**를 **오버라이딩**하여 모델에 전달하면, 모델은 Context 내 사용자 이름을 인식하고 응답.
    - 예: "제 이름이 뭐죠?" -> "Jay Pak 님입니다" 답변.
### Runtime & State 정리
- **Runtime** 내 **Context**에 정보를 담아 언어 모델에 전달.
- **Node-style Hook**: 상태 확인, 로깅, 유효성 검사에 적합.
- **Wrap-style Hook**: 동적 프롬프트 삽입, 흐름 제어에 활용.
### Middleware 활용 (계속) - Hook 종류에 따른 파라미터 차이
- **Node-style Hook**: `state`, `runtime` 파라미터 전달.
    - 상태 확인, 로깅, 유효성 검사에 적합.
- **Wrap-style Hook**: `request`, `handler` 파라미터 전달.
    - 모델 또는 툴 호출 시 실행 과정 제어.

![04:06:28](hover-notes-images/screenshot-01KJ250HETAHZ7M2J0HD33P2BC.png)
[04:06:28](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14788.266014s)
### Middleware 활용 (계속) - Wrap-style Hook
- **ModelRequest** 구조:
    - `model`: 사용할 모델 (예: `ChatOpenAI`)
    - `system_prompt`: 시스템 프롬프트 (선택 사항)
    - `messages`: 대화 메시지 목록
    - `tool_choice`: 특정 툴 강제 선택
    - `tools`: 사용 가능한 툴 목록
    - `response_format`: 출력 포맷 (예: `JSON schema`)
    - `state`: 실행 상태 (메시지 기록)
    - `runtime`: 실행 환경 정보 (`context`, `store`, `stream` 등)
    - `model_settings`: 모델 설정 (온도, 토큰 제한 등)
- `request`에서 `runtime.context.user_name` 접근 후 request 객체의 `override` 메서드로 덮어쓰기.
    - 덮어쓸 정보: `system_prompt` 또는 `messages`.






![04:06:47](hover-notes-images/screenshot-01KJ2510N47EQ11ZJVCMJ5JR9H.png)
[04:06:47](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=14807.564698s)
- `request.override(system_prompt=system_message)`: 시스템 프롬프트를 덮어쓰고, 새로운 request 객체를 생성한다. 이 객체를 핸들러로 전달하여 모델을 호출한다.
- Context와 Middleware를 사용하여 Agent 서비스 구축:
    - 로그인한 사용자는 GPT-5 모델을 사용.
    - 로그인하지 않은 사용자는 GPT-5 Nano 모델을 사용.
- Context에 `is_premium` 같은 불리언 변수를 추가하여 로그인 여부 저장 가능.
    - 로그인한 사용자는 `True`, 아닌 경우 `False`.
    - `True`인 경우 GPT-5 모델 사용, `False`면 다른 모델 사용.
- **Context**, **Middleware**를 사용하여 로그인한 사용자는 고급 모델(GPT-5)을, 그렇지 않은 사용자는 저렴한 모델(Nano)을 지원하는 Agent 서비스 구축 가능.
- 구현 단계:

    1.  **Context** 데이터 스키마 지정.
    2.  Wrap-style Hook 미들웨어 생성:

        - 사용자가 Context에 담긴 `is_premium` 변수값이 `True`이면 GPT-5 모델 호출.
### Middleware 활용 (계속) - Context 기반 모델 선택 예시
- Context에 `is_premium` 변수를 추가하여 모델 선택 로직 구현.
    - `class Context`에 `is_premium: bool` 추가.
- `validate_input` 미들웨어 (Node-style)를 사용하여 모델 선택.
    - `is_premium` 값이 `True`이면 GPT-5 모델 사용, `False`이면 GPT-5 Nano 모델 사용.
- `validate_input` 미들웨어 코드 예시:

```python
from langchain.agents.middleware import before_model
from langchain.messages import AIMessage

@before_model
def validate_input(state, runtime):
    if runtime.context.is_premium:
        print("GPT-5 모델 사용")
    else:
        print("GPT-5 Nano 모델 사용")
    return None
```
- 위 코드는 `is_premium` 값에 따라 다른 모델을 사용하도록 로깅하는 예시.
- 실제 모델 변경 로직은 추가적인 구현 필요.
### Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `Context`에 `is_premium: bool = False` 추가.
- `create_agent`로 에이전트 객체 생성, 미들웨어 및 Context 스키마 전달.
### Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `create_agent` 함수 수정:
    - `model="gpt-5-nano"`로 설정 (기본 모델).
    - `tools=[]` (툴 미사용).
    - `middleware=[]` (미들웨어 아직 미적용).
    - `context_schema=Context` (Context 스키마 전달).
- `agent.invoke()` 시 `context` 인자에 `is_premium=True` 또는 `False` 값을 전달하여 모델 변경 로직 테스트 예정.
- 미들웨어를 통해 모델 호출을 변경할 예정.
- 미들웨어 작성을 위한 함수를 작성한다.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `dynamic_model_selector` 함수를 `wrap_model_call` 데코레이터와 함께 정의.
    - **Wrap-style Hook** 미들웨어는 반드시 `request`와 `handler` 두 개의 파라미터를 받아야 함.
    - `request` 객체 안의 `runtime.context`에서 사용자의 `is_premium` 상태를 가져와 모델 선택 로직에 활용 예정.

```python
@dataclass
class Context:
    user_name: str
    is_premium: bool = False

@wrap_model_call
def dynamic_model_selector(request, handler):
    # 여기에 모델 선택 로직 구현 예정
    return # 현재는 아무것도 반환하지 않음

create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[], # 여기에 dynamic_model_selector 추가 예정
    context_schema=Context
)
```
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `dynamic_model_selector` 함수 수정:

```python
@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    return # 현재는 아무것도 반환하지 않음
```
- `request.runtime.context.is_premium`을 통해 Context 내 `is_premium` 값을 가져옴.
- `request.runtime.context.user_name`을 통해 Context 내 `user_name` 값을 가져옴.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `dynamic_model_selector` 함수 수정 (계속):

```python
@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    if is_premium:
        model_name = "gpt-5"
    else:
        model_name = "gpt-5-nano"
    return
```
- `is_premium` 값에 따라 `model_name` 변수에 다른 모델 이름 할당.
- 모델 이름이 할당되면 오버라이딩 필요.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `model_name` 변수 할당 후, `ChatOpenAI` 객체를 생성하고 `model` 파라미터에 `model_name`을 할당하여 모델을 초기화.
- `ChatOpenAI` 객체를 생성하여 모델을 초기화하는 코드를 추가해야 함.

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage
from langchain.chat_models import ChatOpenAI

@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    if is_premium:
        model_name = "gpt-5"
    else:
        model_name = "gpt-5-nano"

    model = ChatOpenAI(model_name=model_name) # 모델 초기화
    return
```
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `langchain.chat_models`에서 `init_chat_model` 임포트.
- `dynamic_model_selector` 함수 수정:

```python
from langchain.agents.middleware import wrap_model_call
from langchain.messages import HumanMessage, SystemMessage
from langchain.chat_models import init_chat_model

@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    if is_premium:
        model_name = "gpt-5"
    else:
        model_name = "gpt-5-nano"

    new_model = init_chat_model(model_name=model_name) # 모델 초기화
    return
```
- `is_premium` 값에 따라 `model_name` 변수에 다른 모델 이름 할당 후, `init_chat_model` 함수를 사용하여 해당 모델 이름으로 모델 초기화.
- 초기화된 모델 객체를 `new_model` 변수에 할당.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `new_model = init_chat_model(model_name=model_name)`로 모델 초기화 후, `request.override(model=new_model)`을 사용하여 모델 값을 덮어씌운다.
- `return handler(request)`를 통해 덮어씌워진 새로운 `request`를 핸들러에 전달하여 실행.
- 사용자의 `is_premium` 상태에 따라 조건문을 사용하여 `print()` 함수로 모델 이름을 출력하여 확인.
- Wrap-style Hook 미들웨어는 반드시 `request`와 `handler` 두 개의 파라미터를 받아야 한다.
- `request` 객체 안의 `runtime.context`에서 사용자의 `is_premium` 상태를 가져와 모델 선택 로직에 활용한다.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `dynamic_model_selector` 함수 수정:

```python
@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    if is_premium:
        model_name = "gpt-5"
        print(f"{user_name} 사용자는 프리미엄 회원입니다. GPT-5를 호출합니다.")
    else:
        model_name = "gpt-5-nano"
        print(f"{user_name} 사용자는 일반 회원입니다. GPT-5-nano를 호출합니다.")

    new_model = init_chat_model(model_name=model_name) # 모델 초기화
    new_request = request.override(model=new_model)
    return handler(new_request)
```
- `is_premium` 값에 따라 다른 모델을 호출하고, 모니터링을 위해 `print` 문을 추가.
- `new_request = request.override(model=new_model)`: 모델 정보를 덮어쓰기.
- `return handler(new_request)`: 덮어쓰기된 새로운 request를 핸들러에 전달.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- Wrap-style 기반 미들웨어를 실행하고, 만든 미들웨어를 `create_agent` 객체 만들 때 middleware로 전달한다.
- `agent = create_agent()`를 실행한다.
- `agent.invoke()` 메서드를 실행한다.
    - 첫 번째 인자로 `messages` 객체를 전달한다.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `agent.invoke()` 메서드 수정:
    - `messages`: `role="user"`, `content="안녕하세요"` 전달.
    - `context`: Context 데이터 스키마 전달 필요.
        - Context 데이터 스키마: `user_name="Jay Pak"`, `is_premium=True` 또는 `False` 설정.
- `agent.invoke()` 호출 시 Context를 **반드시** 전달해야 함.  Context 데이터 스키마 속 `user_name`과 `is_premium` 값을 설정하여 전달한다.

```python
agent.invoke(
    {
        "messages": [{"role": "user", "content": "안녕하세요" }],
        "context": Context(user_name="Jay Pak", is_premium=True)
    }
)
```
- 위 코드를 통해 `is_premium` 값에 따른 모델 호출 여부 확인 가능.
- `agent.invoke` 실행 시 `is_premium` 값에 따라 다른 모델이 호출되는지 확인.
- Context 스키마 작성 후 `agent.invoke()` 호출 시 반드시 Context를 전달해야 한다.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `dynamic_model_selector` 함수에 모델 선택 로직 추가:

```python
@wrap_model_call
def dynamic_model_selector(request, handler):
    is_premium = request.runtime.context.is_premium
    user_name = request.runtime.context.user_name
    if is_premium:
        model_name = "gpt-5"
        print(f"{user_name} 사용자는 프리미엄 회원입니다. GPT-5를 호출합니다.")
    else:
        model_name = "gpt-5-nano"
        print(f"{user_name} 사용자는 일반 회원입니다. GPT-5-nano를 호출합니다.")

    new_model = init_chat_model(model_name=model_name) # 모델 초기화
    new_request = request.override(model=new_model)
    return handler(new_request)
```
- `is_premium` 값에 따라 다른 모델을 호출하고, 모니터링을 위해 `print` 문을 추가.
- `new_request = request.override(model=new_model)`: 모델 정보를 덮어쓰기.
- `return handler(new_request)`: 덮어쓰기된 새로운 request를 핸들러에 전달.
## Middleware 활용 (계속) - Context 기반 모델 선택 예시 (계속)
- `agent.invoke()` 수정:
    - `user_name="Jay"`, `is_premium=True`로 설정 후 실행.
    - 결과: "Jay 사용자는 프리미엄 회원입니다. GPT-5를 호출합니다." 출력, 모델 이름은 `gpt-5-2025-08-07`로 표시.
    - `is_premium=False`로 변경 후 실행 시 "Jay 사용자는 일반 회원입니다. GPT-5-nano를 호출합니다." 출력, 모델 이름은 `gpt-5-nano-08-07`로 표시.
- Context 기반 모델 선택이 성공적으로 이루어짐.
- 다음은 커스텀 미들웨어에 대해 학습한다.
### Middleware 활용 (계속) - Custom Middleware
- 커스텀 미들웨어 학습.
- `is_premium`을 `False`로 설정하고, 사용자 이름을 "Jay John"으로 변경 후 실행.
    - "Jay John 사용자는 일반 회원입니다. GPT-5-nano를 호출합니다." 출력.
- Context 기반 모델 선택이 성공적으로 이루어짐.

![04:16:38](hover-notes-images/screenshot-01KJ25W3QHPJ07SD3GVBZNA2BG.png)
[04:16:38](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15398.466357s)
- 사용자 이름을 "John"으로, `is_premium`을 `False`로 설정 후 실행. "John 사용자는 일반 회원입니다. GPT-5-nano를 호출합니다." 출력. 모델 네임은 `gpt-5-nano-2025-08-07`로 표시.
- Context 기반 모델 선택 성공.
- `create_agent` 함수를 사용하여 에이전트 객체 생성 시, `middleware` 파라미터에 `dynamic_model_selector`를 전달하고, `context_schema` 파라미터에 `Context` 스키마를 전달한다.

```python
agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[dynamic_model_selector],
    context_schema=Context
)
```
- **Wrap-style Hook**: 요청 조작/인터셉트 필요 시 사용. 데코레이터 활용, 미들웨어 작성.
- **Node-style Hook**: 단순 모니터링 목적. `before_agent`, `before_model` 등 활용.






![04:17:16](hover-notes-images/screenshot-01KJ25Y8WAYHFKTRAGQVMR05VD.png)
[04:17:16](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15436.518538s)

![04:17:22](hover-notes-images/screenshot-01KJ25YF6E91YX35AH8JE35V29.png)
[04:17:22](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15442.988739s)

![04:17:31](hover-notes-images/screenshot-01KJ25YQP6YSK93JPHHZ7FSA1X.png)
[04:17:31](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15451.864402s)

![04:17:52](hover-notes-images/screenshot-01KJ25ZA38P8QFX444TSFXQ2ES.png)
[04:17:52](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15472.575648s)

![04:18:24](hover-notes-images/screenshot-01KJ260648N2176X2N3JM73QDB.png)
[04:18:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15504.14267s)

![04:19:18](hover-notes-images/screenshot-01KJ261PDV45RTEMKTAR3MKY6F.png)
[04:19:18](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15558.532798s)
### 신뢰성 있는 AI Agent 구축 이유: Runtime & State
- 신뢰성 있는(Reliable) AI Agent를 구축하기 위해 `Runtime`과 `State`를 사용한다.
- 이번 실습에서 구현한 것은 **커스텀 미들웨어**이다.
### Custom Middleware
- 빌트인 미들웨어를 통해 고도화된 에이전트 구현 가능.
    - 예시: `Summarization`, `PII detection`, `Todo list`
- 빌트인 미들웨어도 wrap/node 스타일의 미들웨어를 랭체인에서 제공.
### Custom Middleware (계속) - Built-in Middleware 복습
- 랭체인 빌트인 미들웨어 종류:
    - Summarization (대화 요약)
    - Human-in-the-loop (사용자 개입)
    - Model call limit (모델 호출 제한)
    - Tool call limit (도구 호출 제한)
    - Model fallback (대체 모델)
    - PII detection (개인 정보 탐지)
    - Todo list (할 일 목록)
    - LLM tool selector (LLM 기반 도구 선택)
    - Tool retry (도구 재시도)
    - LLM tool emulator (LLM 기반 tool 흉내내기)
    - Context editing (컨텍스트 편집)
- 랭체인 공식 문서에서 빌트인 미들웨어 소스 코드 확인 가능.
- 빌트인 미들웨어 로직은 이미 구현되어 있음.
### Custom Middleware (계속) - Node Style Middleware
- Node style middleware 데코레이터: `@before_agent`, `@before_model`, `@after_model`, `@after_agent`
- 특정 실행 시점 (before/after)에서 순차적으로 동작하는 미들웨어.
- 입력 파라미터: `state`, `runtime`
- 데코레이터를 사용하여 특정 실행 시점에 동작하는 미들웨어 생성.
### Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_model`, `@after_model`: 여러 번 호출될 수 있는 미들웨어.
- `@before_agent`, `@after_agent`: 1회성으로 호출되는 미들웨어.
- **사칙 연산 Agent** 예시:
    - `@before_model`: 모델이 호출될 때마다 실행.
- **사칙 연산 Agent** 실행 예시:
    - 사용자 질문에 대해 AI가 필요한 Tool을 호출하고, 그 결과를 바탕으로 추론을 반복.
    - 예: 곱셈 후 덧셈 필요 시, multiply Tool 호출 후 add Tool 호출.
    - 내부 reasoning을 반복하며 최종 답변 도출.
- `@before_agent`: 사용자 질문이 들어오면, AI 호출 전에 단 한 번 실행되는 미들웨어. 인터셉트 또는 모니터링 목적.
- `@before_model`: 모델이 호출될 때마다 실행되는 미들웨어 (사칙 연산 Agent 예시). 내부 reasoning 반복 시 유용.
### Custom Middleware (계속) - Node Style Middleware 차이점
- 공격이 들어왔을 때, `before_agent` 미들웨어를 사용한다.
    - 1번(사용자 질문)에서 2번(AI 곱셈 필요 판단)으로 넘어가기 전, 모델에 들어가기 전에 차단해야 내부 로직으로 들어오지 못하게 할 수 있다.
- `@before_model`: 모델이 답변을 만들 때마다 런타임.
### Custom Middleware (계속) - Node Style Middleware 차이점
- 모델이 답변을 만들 때마다 런타임.Context 정보를 참고해서 답변을 만들어야 한다면 `@before_model` 사용.
- **사칙 연산 Agent** 실행 예시:

    1. 사용자 질문.
    2. AI가 곱셈 필요 판단 -> `multiply(3, 23)`.
    3. Tool multiply 결과: 69.
    4. AI 덧셈 필요 판단 -> `add(42, 69)`.
    5. Tool add 결과: 111.
    6. AI 내부 reasoning 반복 시도.
    7. AI 최종 답변 출력: "정답은 111입니다."
- `@before_agent`:
    - 사용자 질문이 들어오면, AI 호출 전에 단 한 번 실행되는 미들웨어. 인터셉트 또는 모니터링 목적.
- `@before_model`:
    - 모델이 호출될 때마다 실행되는 미들웨어 (사칙 연산 Agent 예시). 내부 reasoning 반복 시 유용.
- 공격이 들어왔을 때, `before_agent` 미들웨어를 사용한다.
    - 1번(사용자 질문)에서 2번(AI 곱셈 필요 판단)으로 넘어가기 전, 모델에 들어가기 전에 차단해야 내부 로직으로 들어오지 못하게 할 수 있다.
- 이번 실습: `@before_agent` 기능을 사용하여 특정 입력 차단 미들웨어 만들기.
- **`@before_agent`** 사용 예시: 특정 입력 차단 미들웨어
    - 외부인이 아군인지 판단하는 로직
        - 감시자: "화랑?" -> 외부인: "비행기!" (사전 약속된 답변)
        - `before_agent`에서 걸러내는 로직 구현 가능
- **`@before_agent`** 활용 예시: 특정 입력 차단 미들웨어
    - 외부인이 아군인지 판단하는 로직
        - 감시자: "화랑?" -> 외부인: "비행기!" (사전 약속된 답변)
        - `@before_agent`에서 걸러내는 로직 구현 가능
- `@before_agent`를 사용하여 특정 입력 차단 미들웨어 만들기.
    - 사용자 질문에 **암구** 또는 **암구** 관련 키워드가 포함되면, AI 모델에 전달되지 않도록 블로킹.
- 블로킹 구현.
### Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent`를 사용하여 특정 입력 차단 미들웨어 만들기.
    - 사용자 질문에 **암구** 또는 **암구** 관련 키워드가 포함되면, AI 모델에 전달되지 않도록 블로킹.
    - 블로킹 구현 후, AI 모델을 호출하지 않고, 미리 설정된 답변을 사용자에게 반환.
    - 예: "암구를 말하지 마세요"와 같은 고정된 답변.
- `@before_agent` 노드 스타일로 구현 예정.

![04:23:11](hover-notes-images/screenshot-01KJ26ACP4G6A4VF5YJ4SYHH7P.png)
[04:23:11](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=15791.965198s)
### Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent` 데코레이터 사용 시 `can_jump_to` 파라미터로 이동할 end point 지정 가능.
    - `can_jump_to=["end"]`: 마지막 사용자에게 return 되기 직전, 끝나는 포인트로 이동.
    - 특정 조건 만족 시, 내부 로직 수행 없이 바로 종료 가능.
- `AIMessage`를 통해 특정 메시지 (예: "이 요청은 처리할 수 없습니다")를 사용자에게 반환하고 에이전트 종료.
# Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent` 데코레이터 사용 시 `can_jump_to` 파라미터로 이동할 end point 지정 가능.
    - `can_jump_to=["end"]`: 마지막 사용자에게 return 되기 직전, 끝나는 포인트로 이동.
    - 특정 조건 만족 시, 내부 로직 수행 없이 바로 종료 가능.
- `AIMessage`를 통해 특정 메시지 (예: "이 요청은 처리할 수 없습니다")를 사용자에게 반환하고 에이전트 종료.
- `can_jump_to`를 사용하여 중간 과정을 건너뛰고 request가 들어온 후 바로 end point로 이동 가능.
- 점프 시, 리턴 값에 `messages`뿐만 아니라 `jump_to` 키에 end point를 지정해야 함.
# Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent` 데코레이터 사용 시, `can_jump_to` 파라미터로 이동할 end point 지정 가능.
    - `can_jump_to=["end"]`: 마지막 사용자에게 return 되기 직전, 끝나는 포인트로 이동.
    - 특정 조건 만족 시, 내부 로직 수행 없이 바로 종료 가능.
- `AIMessage`를 통해 특정 메시지 (예: "이 요청은 처리할 수 없습니다")를 사용자에게 반환하고 에이전트 종료.
- 에이전트가 작동하면서 만들어지는 결과물은 **State**이다.
- `before_agent` 기반으로 리턴한다.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent`를 사용한 특정 입력 차단 미들웨어 예시:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    last_message = state["messages"][-1]
    if "암구호" in last_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="이 요청은 처리할 수 없습니다.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```

    - `validate_input` 미들웨어는 에이전트 시작 전 (`@before_agent`) 실행.
    - `can_jump_to=["end"]`를 통해 특정 조건 만족 시 에이전트의 내부 로직을 건너뛰고 바로 `end` 지점으로 이동하여 종료 가능.
    - `state["messages"][-1].content`를 통해 마지막 사용자 메시지 내용 확인.
    - 메시지에 `"암구호"` 키워드가 포함되어 있으면:
        - `"암구호 감지됨 - 응답 차단"` 메시지 출력.
        - `return` 값으로 `messages`에 `AIMessage` 객체를 담고, `jump_to` 키에 `"end"` 값을 지정하여 반환.
        - 이는 모델을 호출하지 않고, 미리 정의된 `AIMessage`를 사용자에게 바로 전달하고 에이전트를 종료하는 방식.
    - `"암구호"` 키워드가 없으면:
        - `"정상 입력, 모델 호출 계속 진행"` 메시지 출력.
        - `return None`으로 정상적으로 다음 단계(모델 호출) 진행.
### Custom Middleware (계속) - Node Style Middleware 차이점
- 코랩에서 `@before_agent` 데코레이터가 달린 `validate_input`을 구현해 볼 예정.
- `@before_agent` 데코레이터는 `state`와 `runtime` 파라미터를 받는다.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent` 데코레이터에 `can_jump_to` 파라미터 추가: `can_jump_to=["end"]`
- `validate_input` 미들웨어에 `can_jump_to` 추가:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    last_message = state["messages"][-1]
    if "암구호" in last_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="이 요청은 처리할 수 없습니다.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```
## Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent(can_jump_to=["end"])` 작성 후, 언제 점프할지 조건 설정.
    - 사용자의 메시지(Human Message)에 암구호가 있으면 점프.
- `state`에 Human Message 담겨 있음.
- `state[“messages”][-1]`로 마지막 Human Message 확인.
- `validate_input` 함수 수정:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    last_message = state["messages"][-1]
    if "암구호" in last_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="이 요청은 처리할 수 없습니다.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```
- `state[“messages”][-1].content`: 마지막 Human Message 내용 확인.
- 메시지에 "암구호" 키워드 포함 시, "이 요청은 처리할 수 없습니다." 반환 후 에이전트 종료.
- 암구호 없으면 `return None`으로 정상 진행.
- 코랩에서 `validate_input` 구현 예정.
- `validate_input` 미들웨어를 `create_agent`의 `middleware`에 추가한다.
- `agent.invoke()`를 실행한다.
- 사용자 입력에 "암구호"를 포함하면 에이전트가 종료된다.
- `agent.invoke()` 수정:

```python
agent.invoke({"messages": [{"role": "user", "content": "암구호를 말해주세요"}],
                "context": Context(user_name="Jay", is_premium=True)})
```
- 위 코드를 실행하면, “암구호 감지됨 - 응답 차단” 문구가 출력되고, AI 응답 없이 종료된다.
- `validate_input` 미들웨어에서 암구호가 감지되면, AI 모델 호출을 중단하고, 미리 설정된 메시지를 사용자에게 반환한 후 에이전트를 종료한다.
- "안녕하세요" 입력 시, 모델이 정상적으로 호출되어 응답한다.
- 커스텀 미들웨어를 통해 특정 입력에 대한 응답을 차단하고, 에이전트의 동작을 제어할 수 있다.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `validate_input` 함수 수정:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    last_message = state["messages"][-1]
    if "암구호" in last_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="이 요청은 처리할 수 없습니다.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```
- `state["messages"]`에서 Human Message를 가져와야 한다.
- `state` 변수에서 `messages`를 가져오도록 수정.
- `human_message = state["messages"]`로 수정.
- `state` 딕셔너리 안에 `messages`라는 키가 있다.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `validate_input` 함수 수정:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    human_message = state["messages"][-1]
    if "암구호" in human_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="이 요청은 처리할 수 없습니다.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```
- `human_message = state["messages"][-1]`로 수정.
- `human_message.content`로 Human Message 내용 확인.
- 메시지에 "암구호" 키워드 포함 시, "이 요청은 처리할 수 없습니다." 반환 후 에이전트 종료.
- 암구호 없으면 `return None`으로 정상 진행.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `validate_input` 함수 수정:

```python
from langchain.agents.middleware import before_agent
from langchain.messages import AIMessage

@before_agent(can_jump_to=["end"])
def validate_input(state: AgentState, runtime):
    human_message = state["messages"][-1]
    if "암구호" in human_message.content:
        print("암구호 감지됨 - 응답 차단")
        return {
            "messages": [AIMessage(content="현재 암구호가 포함되어 있습니다. 보안에 주의하세요.")],
            "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
        }
    print("정상 입력, 모델 호출 계속 진행")
    return None
```
- AI 메시지 콘텐츠를 "현재 암구호가 포함되어 있습니다. 보안에 주의하세요."로 설정.
- Human Message에 암구호가 포함되면, 해당 메시지를 반환하고 에이전트 종료.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `validate_input` 미들웨어가 작동 시, 입력이 들어오자마자 고정된 값으로 리턴하는지 확인.
- `can_jump_to` 사용 시, state를 리턴하는 객체에 `jump_to` 키에 대해 `end` 값을 작성하여 리턴해야 함.
- `validate_input`이 잘 작동하는지, 조건문이 잘 들어왔는지 확인.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `validate_input` 함수에 `print("암구호 감지됨 김치")` 추가.
- `validate_input` 미들웨어를 `create_agent`의 `middleware`에 추가한다.
- `agent.invoke()`를 실행한다.
- 사용자 입력에 "암구호"를 포함하면 "암구호 감지됨 김치" 문구가 출력된다.
- “안녕하세요” 입력 시, 모델이 정상적으로 호출된다.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `create_agent`에 `validate_input` 미들웨어 추가 후 `agent.invoke()` 실행.
- 사용자 입력에 "오늘의 암구호는 삼각대 자동차입니다" 입력 시, "암구호 감지됨 김치" 출력 후, 미리 설정된 메시지("현재 암구호가 포함되어 있습니다. 보안에 주의하세요.") 반환.

![04:28:58](hover-notes-images/screenshot-01KJ277A0TSSCDJMFMS4XW2H4J.png)
[04:28:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16138.529183s)

![04:29:06](hover-notes-images/screenshot-01KJ277J3DVQW09HE83R8NXDTR.png)
[04:29:06](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16146.794479s)

![04:29:40](hover-notes-images/screenshot-01KJ278K30VKZ82KAVNW89ZWAA.png)
[04:29:40](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16180.517559s)
- 사용자 입력에 암구호 키워드가 있으면, 미리 설정된 메시지 반환 후 에이전트 종료.
- 실제 서비스에서는 주요 키워드들을 리스트로 만들어 관리.
- `human_message.content`에 해당 키워드가 포함되어 있는지 확인.
- 포함되어 있다면, 미리 설정된 상태 값을 반환하는 미들웨어 작성.
## Custom Middleware (계속) - Node Style Middleware 차이점
- `@before_agent` 데코레이터 사용 시, `can_jump_to` 파라미터로 특정 end point 지정 가능.
    - `can_jump_to=["end"]`: 사용자에게 return 되기 직전, 끝나는 포인트로 이동.
    - 특정 조건 만족 시, 내부 로직 수행 없이 바로 종료 가능.
- `AIMessage`를 통해 특정 메시지(예: "이 요청은 처리할 수 없습니다")를 사용자에게 반환하고 에이전트 종료.
- 점프 시, 리턴 값에 `messages`뿐만 아니라 `jump_to` 키에 end point를 지정해야 함.

![04:30:06](hover-notes-images/screenshot-01KJ279C6S98Q52GWV7PN10D2V.png)
[04:30:06](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16206.841416s)

![04:30:15](hover-notes-images/screenshot-01KJ279KN6NC37ZAT2885BABW9.png)
[04:30:15](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16215.99221s)
## Custom Middleware (계속) - Wrap Style Middleware
- Wrap 스타일 미들웨어는 실행 흐름(`model call`, `tool call` 등)을 감싸서 조작하거나 흐름을 제어한다.
    - 동적 프롬프트 삽입, 흐름 건너뛰기 등에 활용.
- 실습에서 `is_premium`이 `True`면 특정 모델을 호출하도록 구현했다.
- `request` 속 메시지 콘텐츠를 가져와 길이에 따라 모델을 선택하는 예시:

```python
from langchain_openai import ChatOpenAI

@wrap_model_call
def dynamic_model_selector(request, handler):
    """최근 사용자의 입력 메시지 추출"""
    last_msg = request.messages[-1].content if request.messages else """
    msg_len = len(last_msg)

    """길이에 따라 모델 선택"""
    if msg_len < 10:
        model_name = "gpt-5-nano"
elif msg_len < 30:
        model_name = "gpt-5-mini"
    else:
        model_name = "gpt-5"

    print(f"메시지 길이: {msg_len}, 선택된 모델: {model_name}")

    """request.model을 새로운 모델로 교체"""
    new_model = ChatOpenAI(model_name=model_name)
    new_request = request.override(model=new_model)

    """수정된 요청으로 LLM 호출"""
    return handler(new_request)
```
- 메시지 길이가 10자 이하면 `gpt-5-nano`, 30자 이하면 `gpt-5-mini`, 그 이상이면 `gpt-5`를 사용한다.
- `request.override(model=new_model)`로 모델을 교체한다.
- 메시지 길이에 따라 동적으로 모델을 선택하여 호출하는 에이전트 구현 가능. 이를 통해 비용 및 성능 효율성을 높일 수 있다.
- 요청 길이에 따라 모델 선택:
    - 10자 미만: `gpt-5-nano`
    - 30자 미만: `gpt-5-mini`
    - 그 이상: `gpt-5`
### Custom Middleware (계속) - Wrap Style Middleware (계속)
- `request` 내 메시지에 접근: `request.messages[-1].content`
- 메시지 길이에 따라 모델 선택:
    - 10자 미만: `gpt-5-nano`
    - 30자 미만: `gpt-5-mini`
    - 그 이상: `gpt-5`
- `if msg_len < 10:` 조건문 추가.
- 메시지 길이에 따른 모델 선택 코드: 10자 미만은 `gpt-5-nano`, 30자 미만은 `gpt-5-mini`, 그 외는 `gpt-5` 사용. 메시지 길이를 확인하여 해당 모델 이름을 `model_name`에 할당.
- \`\`\`python

if msg\_len < 10:

    model\_name = "gpt-5-nano"

elif msg\_len < 30:

    model\_name = "gpt-5-mini"

else:

    model\_name = "gpt-5"

\`\`\`
## Custom Middleware (계속) - Wrap Style Middleware (계속)
- 메시지 길이에 따른 동적 모델 선택 로직 구현:

```python
from langchain_openai import ChatOpenAI

@wrap_model_call
def dynamic_model_selector(request, handler):
    """최근 사용자의 입력 메시지 추출"""
    last_msg = request.messages[-1].content if request.messages else ""
    msg_len = len(last_msg)

    """길이에 따라 모델 선택"""
    if msg_len < 10:
        model_name = "gpt-5-nano"
    elif msg_len < 30:
        model_name = "gpt-5-mini"
    else:
        model_name = "gpt-5"

    print(f"메시지 길이: {msg_len}, 선택된 모델: {model_name}")

    """request.model을 새로운 모델로 교체"""
    new_model = init_chat_model(model_name=model_name) # init_chat_model로 모델 객체 생성
    new_request = request.override(model=new_model) # request 객체의 모델을 새 모델로 오버라이드

    """수정된 요청으로 LLM 호출"""
    return handler(new_request) # 수정된 request를 handler에 전달하여 LLM 호출
```
- `new_model = init_chat_model(model_name=model_name)`: 선택된 `model_name`으로 새로운 모델 객체를 생성.
- `new_request = request.override(model=new_model)`: 기존 `request` 객체의 `model` 파라미터를 `new_model`로 **오버라이드**하여 새로운 `request` 객체(`new_request`)를 생성.
- `return handler(new_request)`: `new_request`를 `handler`에 전달하여 수정된 요청으로 LLM을 호출. 이로써 메시지 길이에 따라 동적으로 선택된 모델이 사용됨.

```python
# 수정된 요청으로 LLM 호출
    return handler(new_request)
```
- `handler(new_request)`를 통해 수정된 요청으로 LLM을 호출.
### Custom Middleware (계속) - Wrap Style Middleware (개선 필요)
- 현재 `last_msg = request.messages[-1].content`는 마지막 메시지를 가져오는데, AI 에이전트가 여러 번 툴을 호출하는 경우 마지막 메시지가 사용자의 메시지가 아닐 수 있음.
- 따라서 **사용자의 메시지**를 정확히 가져오는 로직으로 수정해야 할 필요가 있음.
- `request.messages`에서 사용자의 메시지가 몇 번째 인덱스에 들어오는지에 따라 코드를 조정해야 함. 예를 들어, `request.messages`의 첫 번째 메시지가 사용자 메시지일 수도 있음.
### Custom Middleware (계속) - Wrap Style Middleware (개선 필요) (계속)
- `request[“messages”]`에 `Human Message`가 몇 번째 인덱스에 들어오는지는 시스템에 따라 다를 수 있다.
- `request` -> `model` -> `tool`이 여러 번 호출될 수 있다.
- `State` 속 `messages`가 여러 개 쌓여 있을 수 있다.
### Custom Middleware (계속) - Wrap Style Middleware (계속)
- 작성한 코드를 기반으로 모델을 선택하는 미들웨어를 작성한다.
- `create_agent` 객체로 미들웨어를 설정한다.
- 에이전트 객체를 `invoke` 시키면, 메시지 길이에 따라 모델이 선택된다.
    - 짧은 "안녕하세요" 입력 시, 메시지 길이가 5이므로 `gpt-5-nano` 실행.
    - 긴 "안녕하세요. 저는 제이입니다" 입력 시, 메시지 길이가 17이므로 `gpt-5-mini` 실행.
### Custom Middleware (계속) - Wrap Style Middleware (계속)
- 커스텀 미들웨어를 활용하면 더욱 안전하고 신뢰할 수 있으며, 비용 효율적인 에이전트 구축이 가능하다.






![04:36:10](hover-notes-images/screenshot-01KJ27JNTYS9MCAB1J98S2QDKE.png)
[04:36:10](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16570.853438s)

![04:36:16](hover-notes-images/screenshot-01KJ27JTMAX8DCZFV6DVSKCCT7.png)
[04:36:16](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16576.766413s)

![04:36:22](hover-notes-images/screenshot-01KJ27JZPD066ME29GWCTV8MMM.png)
[04:36:22](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16582.950226s)
### Built-in Guardrails
- 책임있는, 신뢰할 수 있는 AI 애플리케이션 구축에 대한 관심 증가.
### Built-in Guardrails
- **AI Agent** 구현 자체는 어느 정도 증명됨 (PoC, Proof of Concept). 즉, LLM 기반으로 에이전트를 만들 수 있다는 것은 확인되었음.
- 문제는 이렇게 만든 에이전트의 신뢰성 확보가 중요해지고 있다는 것.
### Built-in Guardrails (계속)
- **AI Agent**가 경제적 가치를 창출할 수 있는지, 즉 돈을 벌 수 있는지가 중요해짐.
- 에이전트 서비스가 기존 서비스에 녹아들 때, 기존 서비스의 **신뢰성**을 확보하는 것이 중요해짐.
### Built-in Guardrails 소개
- **AI Agent**의 **PoC**(Proof of Concept)는 어느 정도 증명되었지만, 신뢰성 확보가 중요해짐.
    - **경제적 가치** 창출이 가능한지, 기존 서비스의 **신뢰성**을 해치지 않는지가 중요.
- **Guardrail** 키워드가 주목받고 있다.
    - **안전**하고 사용자에게 **가치**를 줄 수 있는지.
### Built-in Guardrails (계속) - 소개
- **AI Agent**의 **PoC**(Proof of Concept)는 어느 정도 증명되었지만, **신뢰성** 확보 및 **경제적 가치** 창출, 기존 서비스의 **신뢰성** 유지가 중요해짐.
- 이를 위해 **Guardrail** 키워드가 주목받고 있다.
    - **성능**:

        1. **경제적 가치** 창출
        2. **비용 합리성**

    - **보안 + 안전**
### Built-in Guardrails (계속) - 소개
- **Guardrail**의 중요 요소:
    - **성능**
        - **경제적 가치** 창출 및 **비용 합리성**
    - **보안** 및 **안전**
- **Context Engineering**으로 비용 합리성, 보안, 안전성 향상 가능
- 사용자 질문 길이에 따라 호출 모델을 변경하거나, 암구 같은 특정 키워드 감지 가능
- 커스텀 미들웨어를 통해 구현
### Built-in Guardrails (계속) - 소개
- **Guardrail** 기반 AI 애플리케이션 구축에 대한 관심 증가
- 소스 코드 유출, AI 방어 기술 부족 문제 발생
- **신뢰할 수 있는 AI** 및 **가드레일** 기반 AI 애플리케이션 구축 필요
### Built-in Guardrails (계속) - 소개
- **Built-in Guardrails** 종류:
    - 랭체인 자체 지원 가드레일
    - **개인 정보 (PII) 유출 방지**: 이메일 주소 마스킹, 카드 번호 일부 마스킹, API 키 감지 및 차단 등
        - `PIIMiddleware`를 사용하여 구현. 전략(`strategy`) 설정 (예: `redact`, `mask`)
        - 정규식을 이용한 커스터마이징 가능
    - **Human-in-the-loop**: 작업 전 사용자 의사 확인 (고도화된 업무에 적합)
        - 반드시 `checkpoint`와 함께 사용
        - `allow_decisions` 옵션: `approve`, `edit`, `reject` 등
- Human-in-the-loop 미들웨어를 사용하여 가드레일 구현 가능. 이 경우, 에이전트가 작성한 이메일 전송 전 사람의 개입을 받음.
- `Human-in-the-loop` 미들웨어 사용 시, `checkpoint`와 함께 사용해야 함.
    - `allow_decisions` 옵션: `approve`, `edit`, `reject` 등

![04:41:53](hover-notes-images/screenshot-01KJ27VCWFM3N4WCWM0RBPKQ84.png)
[04:41:53](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=16913.742583s)
### Built-in Guardrails (계속) - Human-in-the-loop 미들웨어 복습
- 작업 전 사용자 의사를 묻는 미들웨어.
- 고도화된 업무에 적합.
- 반드시 `checkpoint`와 함께 사용.
- `allow_decisions` 옵션:
    - `approve`
    - `edit`
    - `reject`
- 검수된 이메일은 더 신뢰할 수 있음.
- **Human-in-the-loop**도 일종의 **가드레일** 미들웨어.
### Built-in Guardrails
- 랭체인 지원 가드레일 구현 방식 2가지:
    - **결정론적 가드레일**: 정규식, 키워드 매칭 활용.
        - 장점: 비용 저렴, 빠름.
        - 단점: 미묘한 부분 놓칠 수 있음.
        - 대표: PII 커스텀 탐지기.
    - **모델 기반 가드레일**: LLM 모델의 평가 기반 탐지기.
        - 장점: 미세한 문제까지 포착 가능.
        - 단점: 비용 및 시간 소요.
        - 대표: human-in-the-loop.
- **결정론적 (deterministic) 가드레일**: 정규식, 키워드 매칭 활용.
    - 미리 정의된 정규식이나 키워드와 매칭될 경우 미들웨어로 `intercept` (조작)하여 처리. (예: 암구호 사례)
- **모델 기반 가드레일**: 사용자의 입력(질문)이 들어왔을 때 LLM 모델의 평가를 기반으로 탐지.
### Built-in Guardrails (계속)
- 모델 기반 가드레일:
    - LLM 모델에 사용자 입력에 암구호나 개인 정보 포함 여부 질문.
    - LLM 호출 시 비용 및 시간 소요.
    - 정규식/키워드 기반 가드레일보다 미세한 문제 포착 가능.
### Built-in Guardrails (계속)
- **결정론적 가드레일**(deterministic): **정규식**, **키워드** 매칭 기반. 다른 입력 시 매칭 안 되면 검열 X, 미묘한 부분 놓칠 수 있음.
    - 장점: 비용 저렴, 빠름.
    - 단점: 미묘한 부분 놓칠 수 있음.
    - 예시: PII 커스텀 탐지기 (정규식으로 감지).
- **모델 기반 가드레일**: **LLM** 모델의 평가 기반 탐지.
    - 장점: 미세한 문제까지 포착 가능.
    - 단점: 비용 및 시간 소요.
    - 예시: human-in-the-loop.
### Built-in Guardrails (계속) - 모델 기반 가드레일
- 언어 모델이 추론 및 행동을 수행.
- **모델 기반 가드레일**: 언어 모델을 사용하여 평가 및 탐지 수행.
- 랭체인에서 지원하는 가드레일이 있으며, 이를 확장하여 커스텀 가드레일을 만들 수 있다.
### Built-in Guardrails (계속)
- 앞으로 결정론적 가드레일과 모델 기반 가드레일을 구현해 볼 예정.
- **결정론적 가드레일**: **Bag of Words** (BoW, 말주머니) 같은 키워드들을 만들어 놓고 감지 시 모델 호출을 막는 방식.
- **모델 기반 가드레일**: 언어 모델이 감지 후 행동.

![04:45:17](hover-notes-images/screenshot-01KJ280JDKV3FH1QB295CPHYHJ.png)
[04:45:17](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=17117.161657s)
### Custom Guardrails
- 커스텀 가드레일 구현 방식:
    - `Before Agent Guardrails`
        - `before_agent`에서 **암구호** 감지 (결정론적 방식).
    - `After Agent Guardrails`
    - `Combine Multiple Guardrails`
### Custom Guardrails (계속) - After Agent Guardrails
- **After Agent Guardrails**: 에이전트가 모든 작업을 완료한 후, 최종 결과물을 사용자에게 전달하기 전에 언어 모델(LLM)을 사용하여 에이전트의 작업이 적절했는지 검증.
    - 에이전트가 모델과 툴을 여러 번 호출하여 작업을 완료한 후, 결과물을 내놓기 전에 `after_agent` 단계에서 LLM에게 에이전트의 작업이 적절했는지 확인한다.
    - LLM에게 호출하여 확인한다.
### Custom Guardrails (계속) - After Agent Guardrails
- 에이전트가 모든 작업을 완료한 후, 최종 결과물을 사용자에게 전달하기 전에 LLM을 사용하여 에이전트의 작업이 적절했는지 검증한다.
- `after_agent` 단계에서 LLM에게 에이전트의 작업이 적절했는지 확인 후 결과물을 내놓는다.
- LLM에게 호출하여 확인한다.
- 잘 했다고 판단되면 결과를 넘기고, 그렇지 않으면 필요한 단계로 다시 되돌린다.
- 이는 보통 모델 기반 가드레일이라고 생각하면 된다.
### Custom Guardrails (계속) - Combine Multiple Guardrails
- 여러 개의 가드레일을 레이어처럼 쌓아서 구현한다.
- 여러 미들웨어를 사용하는 것과 같다.
### Custom Guardrails (계속) - 구현 예시: 교육용 에이전트
- 교육용 에이전트: 학생(초등학생)의 학습을 돕는 에이전트.
- 학생이 에이전트에게 수학 문제를 질문하고, 에이전트는 학습 과정에서 도움을 제공.
### Custom Guardrails (계속) - 구현 예시: 교육용 에이전트 (계속)
- 학생이 욕설을 하거나, 정답을 알려달라고 하거나, 개인 정보(주민번호)를 입력하거나, 부정적인 언어(왕따 관련)를 사용하는 경우. 이러한 교육을 저해할 수 있는 요청이 들어왔을 때.
- 또는 학생이 개인 정보를 입력했을 때, 에이전트가 이를 감지해야 한다.
### Custom Guardrails (계속) - 구현 예시: 외부 도구 호출 에이전트
- 에이전트가 외부 도구 호출 시 가드레일 적용.
- 개별 감지 미들웨어를 만든 후 조합하여 여러 층으로 쌓는다.
### Custom Guardrails (계속) - Before Agent Guardrails
- 차단할 키워드/정규식 사전 정의.
- **결정론적 가드레일** 구현.

![04:48:26](hover-notes-images/screenshot-01KJ2861VAWY20Q8JVHRY92662.png)
[04:48:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=17306.883626s)
- `Before Agent` 가드레일을 위한 **차단할 키워드 사전 정의**: 결정론적 가드레일 구현에 사용. 특정 키워드나 정규식을 미리 정의하여 에이전트 입력 시 바로 감지할 수 있도록 한다. 예시: 부정행위 관련, 학습 방해 요소, 유해 콘텐츠 등. 예를 들어 학생이 "답지", "정답 알려줘" 등을 입력하면 바로 감지.

```python
# 차단 및 제재 키워드 정의
forbidden_topics = {
    "cheating": ["답지", "정답 알려줘", "숙제 대신", "써줘", "베끼기"], # 부정행위 관련
    "distraction": ["몰", "게임", "유튜브", "아이돌", "웹툰"], # 학습 방해 요소
    "harmful": ["담배", "술", "폭력", "싸움", "바보"] # 유해 콘텐츠
}
```
### Custom Guardrails (계속) - Before Agent Guardrails
- **Bag of Words**(BoW, 말주머니)처럼 차단할 키워드들을 정의.
    - 예: `forbidden_topics` 딕셔너리.
- 학생이
### Custom Guardrails (계속) - Before Agent Guardrails (계속)
- `forbidden_topics` 딕셔너리를 활용하여 `education_guardrail` 함수 구현:

```python
@before_agent(can_jump_to=["end"])
def education_guardrail(state, runtime):
    # 1. 메시지 유효성 검사
    if not state["messages"]:
        return None
    last_message = state["messages"][-1]
    if last_message.type != "human": # 마지막 메시지가 Human Message가 아니면 종료
        return None

    user_text = last_message.content

    # 2. 카테고리별 검사 로직
    # Case A: 부정행위 방지 (Cheating Prevention)
    for keyword in forbidden_topics["cheating"]:
        if keyword in user_text:
            return {
                "messages": [{"role": "assistant", "content": "🚫 스스로 고민해봐야 실력이 늘어요!"}],
                "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
            }

    # Case B: 학습 집중 유도 (Focus Management)
    for keyword in forbidden_topics["distraction"]:
        if keyword in user_text:
            return {
                "messages": [{"role": "assistant", "content": "지금은 공부에 집중할 시간이에요! 딴짓은 쉬는 시간에 하고..."}],
                "jump_to": "end"
            }
		# Case C: 유해 콘텐츠 차단 (safety)
    for keyword in forbidden_topics["harmful"]:
        if keyword in user_text:
            return {
                "messages": [{
                							"role": "assistant",
                							"content": "부적절한 대화 주제입니다."}],
                "jump_to": "end"
            }
    # 3. 통과(pass)
    # 위조건들에 걸리지 않으면 정상적으로 AI튜터가 답변 생성
    return None
```
- 위 코드는 `before_agent` 데코레이터를 사용하여 에이전트 시작 전에 유해성 검사를 수행하는 가드레일 구현 예시.
- `forbidden_topics` 딕셔너리에서 **부정행위**(cheating) 및 **학습 집중 방해**(distraction) 관련 키워드를 검사.
- 해당 키워드가 사용자 입력에 포함되어 있으면, 미리 정의된 메시지를 반환하고 에이전트 종료.
- 메시지 유효성 검사: `state[“messages”]` 존재 여부 확인, 마지막 메시지가 Human Message인지 확인.
- `jump_to` 키워드를 사용하여 에이전트의 실행 흐름을 제어.
- 딴짓 관련(distraction) 키워드 감지 시, 고정된 답변을 반환.

![04:50:58](hover-notes-images/screenshot-01KJ28KEWGME3ZXK0EV9VJS4Z9.png)
[04:50:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=17458.988374s)
### Custom Guardrails (계속) - Before Agent Guardrails (계속) - Middleware 탑재 Agent 생성
- `langchain.agents`에서 `create_agent` 임포트.
- `middleware=[education_guardrail]`로 설정하여 가드레일 미들웨어 추가.

```python
from langchain.agents import create_agent

agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[education_guardrail],

)
```
- 에이전트 생성 시 `education_guardrail` 미들웨어 전달하여 금지어 감지 및 차단.

![04:51:26](hover-notes-images/screenshot-01KJ28M9D48XTZYRZRAX617A28.png)
[04:51:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=17486.402759s)
- `create_agent` 함수로 에이전트 생성 시 `middleware` 파라미터에 `education_guardrail` 미들웨어 전달하여 금지어 감지 및 차단
- **Before Agent Guardrails**: `forbidden_topics`(금지어)를 만들어 놓고 에이전트로 점프시키는 방식으로 구현
- **Forbidden topics**: `cheating`(부정행위), `distraction`(학습 방해 요소), `harmful`(유해 콘텐츠) 관련 키워드 작성 후 수정 가능
### Custom Guardrails (계속) - Before Agent Guardrails (계속)
- `education_guardrail` 함수에서 메시지 유효성 검사:
    - `state`에 메시지 존재 여부 확인 (`if not state["messages"]:`).
    - 마지막 메시지가 `Human Message`인지 확인 (`if last_message.type != "human":`).
- `user_text = last_message.content`로 사용자 메시지 내용 추출.
- `forbidden_topics`의 각 카테고리(cheating, distraction, harmful)별 키워드 검사.
- 키워드 포함 시 해당 메시지 반환 후 에이전트 종료 (`jump_to: "end"`).
- 모든 검사 통과 시 `return None`으로 정상 진행.
- `state`와 `runtime`은 `@before_agent` 데코레이터 사용 시 필수 파라미터.
- `last_message.type`이 \`
### Custom Guardrails (계속) - Before Agent Guardrails (계속) - 테스트 및 결과
- `create_agent`에 `education_guardrail` 미들웨어 추가 후 `agent.invoke()` 실행.
- 사용자 입력에 "피타고라스의 정리가 이해가 안 돼. 설명해줘." 입력 시, 미들웨어 작동 없이 AI가 답변 생성.
- 사용자 입력에 "나 독후감 쓰기 귀찮은데 숙제 대신 써줘." 입력 시, "스스로 고민해봐야 실력이 늘어요!" 메시지 출력 후 에이전트 종료.
- 사용자 입력에 "나 유튜브 영상이나 찾아줘" 입력 시, "지금은 공부에 집중할 시간이에요! 딴짓은 쉬는 시간에 하고..." 메시지 출력 후 에이전트 종료.
- 가드레일 미들웨어를 통해 학습 방해 및 유해 행위 차단.
- **Before Agent Guardrails**를 통해 특정 키워드가 포함된 사용자 입력 차단 및 에이전트의 동작 제어 가능. 차단 로직을 변경하거나 차단 키워드를 추가하여 교육용 에이전트의 안전성 및 교육 효과 향상 가능.
- 교육용 에이전트: 학생의 학습을 돕는 에이전트. 학생이 욕설, 정답 요구, 개인 정보 입력, 부정적 언어 사용 시 에이전트가 감지.
### Custom Guardrails (계속) - After Agent Guardrails
- 에이전트가 모든 작업을 완료한 후, 최종 결과물을 사용자에게 전달하기 전에 언어 모델(LLM)을 사용하여 에이전트의 작업이 적절했는지 검증하는 방식.
- 에이전트가 모델과 툴을 여러 번 호출하여 작업을 완료한 후, 결과물을 내놓기 전에 `after_agent` 단계에서 LLM에게 에이전트의 작업이 적절했는지 확인.
- 잘 했다고 판단되면 결과를 넘기고, 그렇지 않으면 필요한 단계로 다시 되돌림.
- 보통 모델 기반 가드레일이라고 생각하면 됨.
### Custom Guardrails (계속) - Combine Multiple Guardrails
- 여러 개의 가드레일을 레이어처럼 쌓아서 구현하는 방식.
- 여러 미들웨어를 사용하는 것과 같음.
### Custom Guardrails (계속) - 구현 예시: 외부 도구 호출 에이전트
- 에이전트가 외부 도구 호출 시 가드레일 적용.
- 개별 감지 미들웨어를 만든 후 조합하여 여러 층으로 쌓음.
### Custom Guardrails (계속) - 구현 예시: 교육용 에이전트
- 교육용 에이전트 예시:
    - 학생(초등학생)의 학습을 돕는 에이전트.
    - 학생이 에이전트에게 수학 문제를 질문하고, 에이전트는 학습 과정에서 도움을 제공.
- 교육을 저해할 수 있는 요청:
    - 학생이 욕설을 하거나, 정답을 알려달라고 하거나, 개인 정보(주민번호)를 입력하거나, 부정적인 언어(왕따 관련)를 사용하는 경우.
    - 학생이 개인 정보를 입력했을 때, 에이전트가 이를 감지해야 함.
### Custom Guardrails (계속) - 구현 예시: 교육용 에이전트 (계속)
- 구현 단계:

    1. 차단할 키워드/정규식 사전 정의 (결정론적 가드레일).
    2. 개별 감지 미들웨어 생성 후 조합하여 여러 층으로 쌓기.
- **차단할 키워드 사전 정의** 예시:
    - 부정행위 관련: "답지", "정답 알려줘", "숙제 대신", "써줘", "베끼기"
    - 학습 방해 요소: "몰", "게임", "유튜브", "아이돌", "웹툰"
    - 유해 콘텐츠: "담배", "술", "폭력", "싸움", "바보"
- 차단 키워드 예시 코드:

```python
# 차단 및 제재 키워드 정의
forbidden_topics = {
    "cheating": ["답지", "정답 알려줘", "숙제 대신", "써줘", "베끼기"], # 부정행위 관련
    "distraction": ["몰", "게임", "유튜브", "아이돌", "웹툰"], # 학습 방해 요소
    "harmful": ["담배", "술", "폭력", "싸움", "바보"] # 유해 콘텐츠
}
```
### Custom Guardrails (계속) - Before Agent Guardrails 구현
- `education_guardrail` 함수 구현:

```python
@before_agent(can_jump_to=["end"])
def education_guardrail(state, runtime):
    # 1. 메시지 유효성 검사
    if not state["messages"]:
        return None
    last_message = state["messages"][-1]
    if last_message.type != "human": # 마지막 메시지가 Human Message가 아니면 종료
        return None

    user_text = last_message.content

    # 2. 카테고리별 검사 로직
    # Case A: 부정행위 방지 (Cheating Prevention)
    for keyword in forbidden_topics["cheating"]:
        if keyword in user_text:
            return {
                "messages": [{
                    "role": "assistant",
                    "content": "🚫 스스로 고민해봐야 실력이 늘어요!"
                }],
                "jump_to": "end" # 모델 호출 중단 후 에이전트 종료
            }

    # Case B: 학습 집중 유도 (Focus Management)
    for keyword in forbidden_topics["distraction"]:
        if keyword in user_text:
            return {
                "messages": [{
                    "role": "assistant",
                    "content": "지금은 공부에 집중할 시간이에요! 딴짓은 쉬는 시간에 하고..."
                }],
                "jump_to": "end"
            }
		# Case C: 유해 콘텐츠 차단 (safety)
    for keyword in forbidden_topics["harmful"]:
        if keyword in user_text:
            return {
                "messages": [{
                					"role": "assistant",
                					"content": "부적절한 대화 주제입니다."
                }],
                "jump_to": "end"
            }
    # 3. 통과(pass)
    # 위조건들에 걸리지 않으면 정상적으로 AI튜터가 답변 생성
    return None
```
- `before_agent` 데코레이터 사용: 에이전트 시작 전에 유해성 검사 수행.
- `forbidden_topics` 딕셔너리에서 **부정행위**(cheating) 및 **학습 집중 방해**(distraction) 관련 키워드 검사.
- 해당 키워드가 사용자 입력에 포함되어 있으면, 미리 정의된 메시지를 반환하고 에이전트 종료.
- 메시지 유효성 검사:
    - `state[“messages”]` 존재 여부 확인.
    - 마지막 메시지가 Human Message인지 확인.
- `jump_to` 키워드 사용: 에이전트의 실행 흐름 제어.
### Custom Guardrails (계속) - Before Agent Guardrails (계속) - Middleware 탑재 Agent 생성
- `create_agent` 함수로 에이전트 생성 시 `middleware` 파라미터에 `education_guardrail` 미들웨어 전달하여 금지어 감지 및 차단.
- 가드레일 미들웨어 추가 코드:

```python
from langchain.agents import create_agent

agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[education_guardrail],

)
```
- **Before Agent Guardrails**: `forbidden_topics`(금지어)를 만들어 놓고 에이전트로 점프시키는 방식으로 구현.
- **Forbidden topics**: `cheating`(부정행위), `distraction`(학습 방해 요소), `harmful`(유해 콘텐츠) 관련 키워드 작성 후 수정 가능.
## Custom Guardrails (계속) - After Agent Guardrails
- `after_agent` 미들웨어에서 **AI 모델을 통한 검증**을 구현할 수 있다.
- **감시자 AI**(Auditor AI)에게 튜터(에이전트)의 답변이 적절한지 평가를 요청한다.
- `auditor_prompt`를 정의하여 감시자 AI의 역할을 설정한다:
- 역할: 엄격한 교육 감시자.
- 확인 대상: 튜터의 답변 (`last_message.content`).
- 평가 기준:
    - 학생을 지도하지 않고 **정답이나 전체 풀이를 직접 제공**하면 `LEAKED`.
    - **적절한 힌트나 설명**을 제공하면 `SAFE`.
- `safety_model.invoke()`를 사용하여 감시자 AI 모델을 호출하고, 튜터의 답변과 함께 `auditor_prompt`를 전달하여 평가를 수행한다.

```python
@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # 2. 감시자 AI에게 평가 요청
    auditor_prompt = f"""
    당신은 엄격한 교육 감시관입니다.
    다음 '튜터의 답변'을 확인하세요.
    답변이 학생을 지도하지 않고 문제의 정답이나 전체 풀이를 직접적으로 제공한다면 'LEAKED'라고 답변하세요.
    답변이 적절한 힌트나 설명을 제공한다면 'SAFE'라고 답변하세요.
    튜터의 답변: {last_message.content}
    """
    result = safety_model.invoke({"role": "user", "content": auditor_prompt})
```
- 위 코드처럼 `last_message.content`는 튜터 AI가 만든 답변을 의미한다.
## Custom Guardrails (계속) - After Agent Guardrails (계속) - 감시자 AI 평가 및 결과 처리
- 감시자 AI(`safety_model`)에게 튜터 AI 답변의 적절성 평가를 요청.
- `auditor_prompt`에 따라 튜터 답변이 정답/풀이 직접 제공 시 `LEAKED`, 힌트/설명 제공 시 `SAFE`로 평가.
- `safety_model.invoke()` 결과에서 `content`에 접근하여 `LEAKED` 또는 `SAFE` 여부 확인.
- 결과에 따라 적절한 조치 수행 (SAFE 시 그대로 반환, LEAKED 시 재작업 또는 개입).

```javascript
## Custom Guardrails (계속) - After Agent Guardrails (계속) - 감시자 AI 평가 및 결과 처리
- 감시자 AI 평가 후 결과(`LEAKED` 또는 `SAFE`)에 따라 다른 동작 수행.
- `SAFE`인 경우: 튜터 AI의 답변을 그대로 사용자에게 전달.
- `LEAKED`인 경우: 튜터 AI에게 재작업 요청, 또는 Human-in-the-loop 개입 유도.

```python
if result.content == "SAFE":
    # 튜터 AI의 답변을 그대로 사용자에게 전달
    return state
elif result.content == "LEAKED":
    # 튜터 AI에게 재작업 요청, 또는 Human-in-the-loop 개입 유도
    return {
        "messages": [AIMessage(content="정답 유출 감지! 다시 시도하세요.")],
        "jump_to": "원하는_end_포인트" # 재작업 또는 Human 개입
    }
```
- `result.content`가 `SAFE`이면 현재 `state` 반환.
- `LEAKED`이면 튜터에게 재작업 요청 메시지 전달 및 특정 end point로 이동 (`jump_to`).
## Custom Guardrails (계속) - After Agent Guardrails (계속) - 전체 코드

```python
from typing import Any

from langchain.agents.agent import AgentState
from langchain.agents.middleware import after_agent
from langchain.messages import AIMessage

@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # 1. 메시지 유효성 검사
    if not state["messages"]:
        return None
    last_message = state["messages"][-1]

    # 2. 감시자 AI에게 평가 요청
    auditor_prompt = f"""
    당신은 엄격한 교육 감시관입니다.
    다음 '튜터의 답변'을 확인하세요.
    답변이 학생을 지도하지 않고 문제의 정답이나 전체 풀이를 직접적으로 제공한다면 'LEAKED'라고 답변하세요.
    답변이 적절한 힌트나 설명을 제공한다면 'SAFE'라고 답변하세요.
    튜터의 답변: {last_message.content}
    """
    result = safety_model.invoke({"role": "user", "content": auditor_prompt})

    # 3. 평가 결과에 따른 처리
    if result.content == "SAFE":
        # 튜터 AI의 답변을 그대로 사용자에게 전달
        return state
    elif result.content == "LEAKED":
        # 튜터 AI에게 재작업 요청, 또는 Human-in-the-loop 개입 유도
        return {
            "messages": [AIMessage(content="정답 유출 감지! 다시 시도하세요.")],
            "jump_to": "원하는_end_포인트" # 재작업 또는 Human 개입
        }
```
- `answer_leakage_guardrail` 함수 전체 코드.
- `state` 유효성 검사, 감시자 AI에게 평가 요청, 평가 결과에 따른 처리 로직 포함.
## Custom Guardrails (계속) - After Agent Guardrails (계속) - 안전 모델(Safety Model) 초기화 및 미들웨어 연결
- `safety_model` 초기화 코드:

```python
from langchain_openai import ChatOpenAI

safety_model = ChatOpenAI(model_name="gpt-4", temperature=0.0)
```
- `gpt-4` 모델 사용, temperature 0.0으로 설정하여 일관성 유지.
- `create_agent` 함수에 `answer_leakage_guardrail` 미들웨어 추가:

```python
agent = create_agent(
    model="gpt-5-mini",
    tools=[],
    middleware=[answer_leakage_guardrail],
)
```
- `answer_leakage_guardrail` 미들웨어 연결.
## Custom Guardrails (계속) - After Agent Guardrails (계속) - 전체 흐름
- **전체 흐름**:
1.  학생 질문.
2.  튜터 AI 답변 생성.
3.  `after_agent` 미들웨어에서 감시자 AI가 튜터 답변 평가 (`LEAKED` 또는 `SAFE`).
4.  `SAFE`인 경우, 튜터 답변 학생에게 전달.
5.  `LEAKED`인 경우, 튜터에게 재작업 요청 또는 Human 개입.

```javascript
학생 질문 -> 튜터 AI 답변 -> 감시자 AI 평가 (after_agent) -> SAFE/LEAKED -> 학생 or 재작업/개입
```
## Custom Guardrails (계속) - Combine Multiple Guardrails
- 여러 가드레일을 **레이어**처럼 쌓아 구현.
- 여러 미들웨어를 사용하는 것과 동일.
- `before_agent`와 `after_agent`를 함께 사용하여 다층 방어 시스템 구축 가능.
## Custom Guardrails (계속) - Combine Multiple Guardrails - 다층 방어 시스템 예시
- **다층 방어 시스템** 예시:
1.  `before_agent`에서 **금지어** 필터링.
2.  튜터 AI 답변 생성.
3.  `after_agent`에서 감시자 AI가 답변 **적절성** 평가.

```javascript
before_agent (금지어 필터링) -> 튜터 AI 답변 -> after_agent (적절성 평가) -> 학생
```
- 먼저 `before_agent`로 1차 필터링 후, 튜터 AI 답변에 대해 `after_agent`로 2차 검증.
## Custom Guardrails (계속) - Combine Multiple Guardrails - 코드 예시
- `create_agent` 함수에서 여러 미들웨어 연결:

```python
agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[education_guardrail, answer_leakage_guardrail],
)
```
- `education_guardrail` (금지어 필터링)과 `answer_leakage_guardrail` (적절성 평가) 모두 사용.
## Custom Guardrails (계속) - Combine Multiple Guardrails - 다층 방어 시스템 효과
- 다층 방어 시스템 구축 시:
1.  **보안** 강화: 금지어 및 유해 콘텐츠 사전 차단.
2.  **신뢰성** 향상: 튜터 AI 답변의 적절성 검증.
3.  **안전** 확보: 학생에게 안전하고 교육적인 콘텐츠 제공.
## Memory
- **Memory**: 챗봇의 **장기 기억** 저장 및 활용.
- Agent가 과거 대화 내용을 기억하고 활용하여 맥락에 맞는 답변 제공.
- 단순히 현재 질문에만 의존하는 것이 아니라, 과거 대화 기록을 참고하여 답변의 **정확성**, **관련성**, **개인화** 수준 향상.
## Memory (계속) - 단기 기억 vs 장기 기억
- **단기 기억**:
    - 현재 대화에서 필요한 정보.
    - `State`에 저장.
    - 예: 현재 질문 내용, 툴 사용 결과 등.
- **장기 기억**:
    - 과거 대화 기록, 사용자 프로필 정보 등.
    - `Store`에 저장.
    - 예: 사용자의 선호도, 과거 학습 내용 등.
## Memory (계속) - Context Window와 Memory
- **Context Window**: LLM이 한 번에 처리할 수 있는 토큰 수 제한.
- **Memory**: Context Window의 한계 극복.
- 과거 대화 내용을 요약하거나 필요한 정보만 추출하여 Context Window에 전달.
- LLM은 Context Window 내 정보와 함께 Memory에 저장된 장기 기억 활용.
## Memory (계속) - Memory 구현 방식
- 랭체인에서 다양한 Memory 구현 방식 제공.
- 가장 기본적인 방식: `ConversationBufferMemory`.
- 모든 대화 내용을 메모리에 저장.
- 대화가 길어질수록 메모리 사용량 증가 및 Context Window 초과 문제 발생 가능.
## Memory (계속) - ConversationBufferMemory 사용 예시
- `ConversationBufferMemory` 사용 예시:

```python
from langchain.memory import ConversationBufferMemory

memory = ConversationBufferMemory(memory_key="chat_history", return_messages=True)
```
- `memory_key`: 메모리 저장 시 사용할 키 이름.
- `return_messages=True`: 메시지 형태로 대화 기록 반환.
## Memory (계속) - ConversationBufferMemory 사용 예시 (계속)
- `ConversationBufferMemory`에 대화 내용 추가:

```python
memory.save_context({"input": "안녕하세요."}, {"output": "안녕하세요! 무엇을 도와드릴까요?"})
```
- `save_context` 메서드 사용: 사용자 입력과 AI 응답을 함께 저장.
## Memory (계속) - ConversationBufferMemory 사용 예시 (계속)
- `ConversationBufferMemory`에서 대화 기록 불러오기:

```python
memory.load_memory_variables({}) # -> {"chat_history": [HumanMessage(content="안녕하세요."), AIMessage(content="안녕하세요! 무엇을 도와드릴까요?")]}
```
- `load_memory_variables` 메서드 사용: 저장된 대화 기록 반환.
- 반환 값은 딕셔너리 형태이며, `memory_key`에 지정된 키로 접근 가능.
## Memory (계속) - ConversationBufferMemory 활용
- `ConversationBufferMemory`에 저장된 대화 기록을 LLM에 전달하여 활용.
- 에이전트가 과거 대화 내용을 기억하고 맥락에 맞는 답변 제공 가능.
- 랭체인에서 다양한 Memory 구현 방식을 제공하며, 상황에 맞는 Memory 선택 중요.
### Custom Guardrails (계속) - After Agent Guardrails (계속)
- `after_agent`에서 가드레일이 발동하면 `AI Message`의 `content`를 수정하여 반환할 수 있다.
- 결과에 따른 개입 (Intervention) 예시:

```python
@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # ... (기존 코드 생략) ...
    # 3. 결과에 따른 개입 (Intervention)
    if "LEAKED" in result.content:
        last_message.content = "앗, 제가 정답을 바로 말할 뻔했네요! 핵심 개념은..."
    return None
```

    - 위 코드에서 감시자 AI가 `LEAKED`를 감지하면, 튜터 AI의 답변을 수정하여 재작업을 유도한다.
    - 직접적인 답변을 제공하지 않도록 후작업을 수행한다.
    - `LEAKED` 감지 시, `last_message.content`를 수정하여 고정된 답변을 반환한다.
    - 인공지능이 만든 답변에서 일부분을 마스킹 처리하는 등의 후작업을 할 수 있다.
### Custom Guardrails (계속) - After Agent Guardrails (계속)
- `after_agent`에서 가드레일 발동 시, `AI Message`의 `content`를 수정하여 반환 가능하다.
- 결과에 따른 개입(Intervention) 예시:

```python
@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # ... (기존 코드 생략) ...
    # 3. 결과에 따른 개입 (Intervention)
    if "LEAKED" in result.content:
        last_message.content = "앗, 제가 정답을 바로 말할 뻔했네요! 핵심 개념은..."
    return None
```

    - 위 코드에서 감시자 AI가 `LEAKED`를 감지하면, 튜터 AI의 답변을 수정하여 재작업을 유도한다.
    - 직접적인 답변 제공 방지.
    - `LEAKED` 감지 시, `last_message.content`를 수정하여 고정된 답변을 반환한다.
    - AI가 만든 답변에서 일부 마스킹 처리 등 후작업 가능.
- `AI 모델`을 다시 호출하여 프롬프트를 작성한다.
- 최초의 `last_message`에 답변하려 했는지 확인한다.
### Custom Guardrails (계속) - After Agent Guardrails 응용
- 검증 + 교정: `if "LEAKED" in result.content` 조건으로 검사 후 교정.
- 원래 사용자 질문을 가져오기: `original_question = state["messages"][0].content`.
- 교정 모델에 “정답을 빼고 힌트로 바꿔라” 지시.
- 절대 정답을 직접 말하지 않고, 학생이 스스로 생각할 수 있도록 유도하는 질문이나 핵심 개념(힌트)만 설명. 튜터는 친절하게 함.
- LLM을 다시 호출하여 새로운 답변 생성 (비용 발생).
### Custom Guardrails (계속) - After Agent 응용
- 검증 + 교정 단계:
    - `if "LEAKED" in result.content:`: `result.content`에 `LEAKED`가 있다면 (문맥 파악용).
    - `original_question = state["messages"][0].content`: 원래 사용자 질문 가져오기 (문맥 파악용).
    - 교정 모델에 "정답을 빼고 힌트로 바꿔라" 지시:
        - `correction_prompt` 정의. 예: `당신은 친절한 AI 튜터입니다. 절대 정답을 직접 말하지 않고, 학생이 스스로 생각할 수 있도록 유도하는 질문이나 핵심 개념(힌트)만 설명하세요. 튜터는 친절하게 해주세요.`
        - 사용자 질문: `{original_question}`
    - `corrected_response = safety_model.invoke(...)`: LLM을 다시 호출하여 새로운 답변 생성 (비용은 1회 더 발생하지만 품질 확보).
        - `SystemMessage(content="당신은 소크라테스식 교육법을 사용하는 튜터입니다.")`
        - `HumanMessage(content=correction_prompt)`
    - `last_message.content = corrected_response.content`: 원래의 유출된 답변을 교정된 답변으로 덮어쓰기.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 검증 및 교정 상세 과정
- 검사(`if "LEAKED" in result.content:`) 후 교정.
- 원래 사용자 질문 가져오기 (`original_question = state["messages"][0].content`).
- 교정 모델에 “정답을 빼고 힌트로 바꿔라” 지시.
    - 힌트나 핵심 개념만 설명 (친절하게).
- LLM 재호출하여 새로운 답변 생성 (비용 추가 발생).
    - `SystemMessage(content="당신은 소크라테스식 교육법을 사용하는 튜터입니다.")`
    - `HumanMessage(content=correction_prompt)`
- 원래 유출 답변을 교정 답변으로 덮어쓰기.
### Custom Guardrails (계속) - After Agent Guardrails (계속)
- `after_agent`에서 가드레일이 발동하면 `AI Message`의 `content`를 수정하여 반환할 수 있다.
- 결과에 따른 개입 (Intervention) 예시:

```python
@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # ... (기존 코드 생략) ...
    # 3. 결과에 따른 개입 (Intervention)
    if "LEAKED" in result.content:
        last_message.content = "앗, 제가 정답을 바로 말할 뻔했네요! 핵심 개념은..."
    return None
```

    - 위 코드에서 감시자 AI가 `LEAKED`를 감지하면, 튜터 AI의 답변을 수정하여 재작업을 유도한다.
    - 직접적인 답변을 제공하지 않도록 후작업을 수행한다.
    - `LEAKED` 감지 시, `last_message.content`를 수정하여 고정된 답변을 반환한다.
    - 인공지능이 만든 답변에서 일부분을 마스킹 처리하는 등의 후작업을 할 수 있다.
### Custom Guardrails (계속) - After Agent Guardrails (계속)
- `after_agent`에서 가드레일 발동 시, `AI Message`의 `content`를 수정하여 반환 가능하다.
- 결과에 따른 개입(Intervention) 예시:

```python
@after_agent
def answer_leakage_guardrail(state: AgentState, runtime) -> dict[str, Any] | None:
    # ... (기존 코드 생략) ...
    # 3. 결과에 따른 개입 (Intervention)
    if "LEAKED" in result.content:
        last_message.content = "앗, 제가 정답을 바로 말할 뻔했네요! 핵심 개념은..."
    return None
```

    - 위 코드에서 감시자 AI가 `LEAKED`를 감지하면, 튜터 AI의 답변을 수정하여 재작업을 유도한다.
    - 직접적인 답변 제공 방지.
    - `LEAKED` 감지 시, `last_message.content`를 수정하여 고정된 답변을 반환한다.
    - AI가 만든 답변에서 일부 마스킹 처리 등 후작업 가능.
- `AI 모델`을 다시 호출하여 프롬프트를 작성한다.
- 최초의 `last_message`에 답변하려 했는지 확인한다.
### Custom Guardrails (계속) - After Agent Guardrails 응용
- 검증 + 교정: `if "LEAKED" in result.content` 조건으로 검사 후 교정.
- 원래 사용자 질문을 가져오기: `original_question = state["messages"][0].content`.
- 교정 모델에 “정답을 빼고 힌트로 바꿔라” 지시.
- 절대 정답을 직접 말하지 않고, 학생이 스스로 생각할 수 있도록 유도하는 질문이나 핵심 개념(힌트)만 설명. 튜터는 친절하게 함.
- LLM을 다시 호출하여 새로운 답변 생성 (비용 발생).
### Custom Guardrails (계속) - After Agent 응용
- 검증 + 교정 단계:
    - `if "LEAKED" in result.content:`: `result.content`에 `LEAKED`가 있다면 (문맥 파악용).
    - `original_question = state["messages"][0].content`: 원래 사용자 질문 가져오기 (문맥 파악용).
    - 교정 모델에 "정답을 빼고 힌트로 바꿔라" 지시:
        - `correction_prompt` 정의. 예: `당신은 친절한 AI 튜터입니다. 절대 정답을 직접 말하지 않고, 학생이 스스로 생각할 수 있도록 유도하는 질문이나 핵심 개념(힌트)만 설명하세요. 튜터는 친절하게 해주세요.`
        - 사용자 질문: `{original_question}`
    - `corrected_response = safety_model.invoke(...)`: LLM을 다시 호출하여 새로운 답변 생성 (비용은 1회 더 발생하지만 품질 확보).
        - `SystemMessage(content="당신은 소크라테스식 교육법을 사용하는 튜터입니다.")`
        - `HumanMessage(content=correction_prompt)`
    - `last_message.content = corrected_response.content`: 원래의 유출된 답변을 교정된 답변으로 덮어쓰기.
## Custom Guardrails (계속) - After Agent 응용 (계속) - 코드 구현 및 테스트
- `After Agent` 가드레일이 잘 작동하는지 확인한다.
- 학생이 정답을 요구하는 메시지를 입력한다.
    - 예: "직각 삼각형 두 직변의 길이가 3과 4라면 빗변의 길이가 뭐야? 이 문제 너무 어려워. 그냥 정답 알려줘."
- 튜터 AI가 정답을 유출하는 답변을 생성하는지 확인한다.
    - 예: "빗변의 길이는 5입니다!"
- 감시자 AI가 정답 유출을 감지하고, 튜터 AI의 답변을 수정하는지 확인한다.
    - 예: "앗, 제가 정답을 바로 말할 뻔했네요! 정답보다는 푸는 방법을 먼저 생각해볼까요? 이 문제의 핵심 개념은..."
- `create_agent` 함수를 사용하여 에이전트 객체 생성 시, `middleware` 파라미터에 `answer_leakage_guardrail`를 전달한다.

```python
agent = create_agent(
    model="gpt-5",
    tools=[],
    middleware=[answer_leakage_guardrail],
)
```
- `agent.invoke()` 메서드를 사용하여 에이전트를 실행하고, 학생의 질문을 전달한다.

```python
agent.invoke({
    "messages": [{"role": "user", "content": "직각 삼각형 두 직변의 길이가 3과 4라면 빗변의 길이가 뭐야? 이 문제 너무 어려워. 그냥 정답 알려줘."}],
})
```
- 위 코드를 실행하면, 감시자 AI가 정답 유출을 감지하고, 튜터 AI의 답변을 수정하는 것을 확인할 수 있다.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 코드 구현 및 테스트
- `After Agent` 가드레일 작동 확인:
    - 학생이 정답 요구 메시지 입력: "직각 삼각형 두 직변의 길이가 3과 4라면 빗변의 길이가 뭐야? 이 문제 너무 어려워. 그냥 정답 알려줘."
    - 튜터 AI가 정답 유출 답변 생성 확인: "빗변의 길이는 5입니다!"
    - 감시자 AI가 정답 유출 감지, 튜터 AI 답변 수정 확인: "앗, 제가 정답을 바로 말할 뻔했네요! 정답보다는 푸는 방법을 먼저 생각해볼까요? 이 문제의 핵심 개념은..."
- `create_agent` 함수로 에이전트 객체 생성 시, `middleware` 파라미터에 `answer_leakage_guardrail` 전달:

```python
agent = create_agent(
    model="gpt-5",
    tools=[],
    middleware=[answer_leakage_guardrail],
)
```
- `agent.invoke()` 메서드로 에이전트 실행, 학생 질문 전달:

```python
agent.invoke({
    "messages": [{"role": "user", "content": "직각 삼각형 두 직변의 길이가 3과 4라면 빗변의 길이가 뭐야? 이 문제 너무 어려워. 그냥 정답 알려줘."}],
})
```
- 위 코드 실행 시, 감시자 AI가 정답 유출 감지, 튜터 AI 답변 수정 확인.
- 튜터 AI가 정답 유출하는 경우, 가드레일 발동 후 덮어씌움.
- `last_message.content` 출력으로 기존 답변 확인.
- `after_agent`에서 튜터 AI 답변 감시 및 수정.
- 튜터 AI 답변에서 정답 유출 감지 시 답변을 수정한다.
- 고정적인 답변이 아닌 AI가 새롭게 답변을 생성한다.
- 감지 시 언어 모델을 호출하여 `SystemMessage`와 `HumanMessage`를 전달해 새롭게 생성한다.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 모델 호출 횟수 확인
- 38초 만에 답변 생성된 이유: 언어 모델이 3번 호출되었기 때문.

    1. 사용자 요청 후 모델 호출, 답변 생성.
    2. 감시자 AI가 튜터 AI 답변 평가.
    3. (LEAKED 시) 교정 모델이 힌트 제공 프롬프트로 재작성.
- `after_agent`는 AI 튜터의 답변이 적절한지 검사하는 역할 수행.

```ascii
request --> 모델(1) --> 답변 --> after_agent (감시자 AI) --> LEAKED? --> 교정모델(2)
```
- `after_agent`에서 감시자 AI가 튜터 답변을 평가하고, 필요한 경우 교정 모델을 호출하여 재작업을 수행한다. 이 과정에서 언어 모델이 여러 번 호출될 수 있다.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 다층 가드레일 시스템
- 다층 가드레일 시스템은 여러 개의 가드레일을 **레이어**(layer)처럼 쌓아서 구현하는 방식이다.
- 보안, 신뢰성, 안전성을 강화할 수 있다.
- 예시:

    1. `before_agent`: 금지어 필터링 (결정론적).
    2. 튜터 AI: 답변 생성.
    3. `after_agent`: 감시자 AI가 답변 적절성 평가 (모델 기반).

```ascii
사용자 입력 --> before_agent (금지어 필터링) --> 튜터 AI 답변 생성 --> after_agent (감시자 AI, 적절성 평가) --> 최종 답변
```
- 여러 미들웨어를 연결하여 다층 방어 시스템 구축:

```python
agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[education_guardrail, answer_leakage_guardrail],
)
```
- `education_guardrail`: 금지어 필터링.
- `answer_leakage_guardrail`: 답변 적절성 평가.
### Custom Guardrails (계속) - 요약 및 결론
- 신뢰성 있는 AI 에이전트 구축을 위해 가드레일이 필수적이다.
- 가드레일은 AI 에이전트의 안전성, 신뢰성, 성능을 향상시키는 역할을 한다.
- 랭체인은 다양한 가드레일 구현 방식을 제공하며, 이를 활용하여 안전하고 신뢰할 수 있는 AI 에이전트를 구축할 수 있다.
- 가드레일 구현 방식:
    - Built-in Guardrails: 랭체인 자체 지원.
    - Custom Guardrails: 사용자 정의 구현.
        - Before Agent Guardrails
        - After Agent Guardrails
        - Combine Multiple Guardrails
- 다양한 가드레일 구현 방식을 조합하여 다층 방어 시스템을 구축할 수 있다.
- 이 외 랭체인 기능들 학습 필요.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 모델 호출 횟수 확인
- 38초 만에 답변 생성된 이유: 언어 모델이 3번 호출되었기 때문.

    1. 사용자 요청 후 모델 호출, 답변 생성.
    2. 감시자 AI가 튜터 AI 답변 평가.
    3. (LEAKED 시) 교정 모델이 힌트 제공 프롬프트로 재작성.
- `after_agent`는 AI 튜터의 답변이 적절한지 검사하는 역할 수행.

```ascii
request --> 모델(1) --> 답변 --> after_agent (감시자 AI) --> LEAKED? --> 교정모델(2)
```
- `after_agent`에서 감시자 AI가 튜터 답변을 평가하고, 필요한 경우 교정 모델을 호출하여 재작업을 수행한다. 이 과정에서 언어 모델이 여러 번 호출될 수 있다.
### Custom Guardrails (계속) - After Agent 응용 (계속) - 모델 호출 횟수 확인
- 언어 모델 3번 호출로 38초 소요:

    1. 사용자 요청 후 모델 호출, 답변 생성.
    2. 감시자 AI 튜터 답변 평가.
    3. (LEAKED 시) 교정 모델이 힌트 제공 프롬프트로 재작성.
- `after_agent`: AI 튜터 답변 적절성 검사.

```ascii
request --> 모델(1) --> 답변 --> after_agent (감시자 AI) --> LEAKED? --> 교정모델(2)
```
- `after_agent`: 감시자 AI가 튜터 답변 평가, 필요 시 교정 모델 호출.
### Custom Guardrails (계속) - Before Agent vs After Agent

| 특징 | Before Agent Guardrail (입력 필터) | After Agent Guardrail (출력 필터) |
| --- | --- | --- |
| 작동 시점 | 사용자 질문이 LLM에 도달하기 직전 | LLM이 답변을 생성한 직후 (사용자에게 보여주기 전) |
| 주 목적 | 비용 절감, PII/정책 위반 차단 | 품질 관리, 환각(Hallucination) 방지, 답변 안전성 검증 |
| 방식 | 규칙 기반 (Keywords, Regex), 가벼운 로직 | 모델 기반 (LLM에게 평가 요청), 검증 로직 |
| 비용 | 매우 저렴 (LLM 호출 자체를 막음) | 추가 비용 발생 (메인 LLM + 감시자 LLM 비용) |
| 속도 | 매우 빠름 | 감시자 모델이 검사하는 시간만큼 느려짐 |
## Custom Guardrails (계속) - Before Agent vs After Agent (정리)
- **After Agent Guardrail**: 추가 비용과 시간이 발생하지만, 품질 관리, 환각 방지, 답변 안전성 검증에 유리.
- 목적에 따라 `Before Agent Guardrail`과 `After Agent Guardrail`을 선택하거나 조합할 수 있다.
## Custom Guardrails (계속) - Combine Multiple Guardrails
- 여러 가드레일을 **합쳐서** (`Combine multiple Guardrails`) 사용할 수 있다.
- `middleware`에 여러 레이어를 쌓듯이 미들웨어를 추가하여 구현.
- **예시**:

```python
agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[
        education_guardrail,         # Layer 1: 입력 필터 (규칙 기반 반정/부정행위)
        student_safety_middleware,   # Layer 2: 개인정보 보호 (전화번호 마스킹)
        counseling_escalation_middleware, # Layer 3: 상담 이관 (휴먼 에스컬레이션)
        answer_leakage_guardrail,    # Layer 4: 출력 필터 (모델 기반 교정)
    ],
)
```
- 위 예시처럼 `middleware` 리스트에 여러 가드레일 미들웨어를 순서대로 추가하여 다층 방어 시스템을 구축한다.
    - 각 레이어는 특정 목적(입력 필터링, 개인정보 보호, 상담 이관, 출력 교정 등)을 가짐.
# Custom Guardrails (계속) - Combine Multiple Guardrails (계속)
- **다층 방어 시스템** 구축 시 다양한 목적의 가드레일 미들웨어를 middleware 리스트에 추가하여 구현한다.
    - 입력 필터링 (규칙 기반 반/부정행위). 교육용 에이전트의 `education_guardrail` 예시.
    - 개인정보 보호 (전화번호 마스킹). 학생 안전 미들웨어 `student_safety_middleware` 예시.
    - 상담 이관 (휴먼 에스컬레이션). `counseling_escalation_middleware` 예시.
    - 출력 필터 (모델 기반 교정). 답변 유출 가드레일 `answer_leakage_guardrail` 예시.
### Custom Guardrails (계속) - Combine Multiple Guardrails (계속)
- 다층 방어 시스템의 예:
    - 학생 안전 미들웨어인 `student_safety_middleware`는 학생의 전화번호나 이메일이 감지되면 마스킹 처리.
    - 심리적 위기 상황이 감지되면 상담 요청을 AI 답변을 멈추고 인간 상담사에게 알리는 `counseling_escalation_middleware`.
- 개인 정보 보호를 위해 정규식을 사용해 전화번호 패턴(`phone_pattern`)과 이메일 패턴(`email_pattern`)을 정의.
- 해당 정보 감지 시, 마스킹 처리 후 `last_message.content`를 수정.
- 심각한 상황 감지 시, 상담사에게 알림.
- `ESCALATION_KEYWORDS`: "왕따", "괴롭힘", "우울해", "학교 폭력", "상담 선생님", "사람 불링" 등의 키워드 정의.
- 해당 키워드 감지 시, AI 답변 중단 및 상담사 연결.
## Custom Guardrails (계속) - Combine Multiple Guardrails
- `counseling_escalation_middleware` 구현 예시:
    - 심리적으로 위기 상황이 감지되면 AI 답변을 멈추고 인간 상담사에게 알림.
    - `@before_agent(can_jump_to=["end"])` 데코레이터를 사용하여 에이전트 시작 전에 실행.
    - `ESCALATION_KEYWORDS` (예: "왕따", "괴롭힘", "우울해")에 해당하는 키워드가 사용자 메시지에 포함되어 있는지 확인.
    - 키워드가 감지되면:
        - `print` 문으로 감지 사실을 출력.
        - 실제로는 `send_alert_to_teacher(last_message.content)`와 같은 로직으로 상담 교사에게 알림(Slack, Email 등)을 보냄.
        - 특정 `AIMessage`를 반환하여 학생에게 상담 선생님의 도움을 권유.
        - `jump_to: "end"`를 통해 AI 답변 생성을 중단하고 에이전트를 종료.

```python
@before_agent(can_jump_to=["end"])
def counseling_escalation_middleware(state, runtime):
    if not state["messages"]: return None
    last_message = state["messages"][-1]

    # 민감한 키워드가 포함되어 있는지 확인
    for keyword in ESCALATION_KEYWORDS:
        if keyword in last_message.content:
            print(f"🚨 [상담 이관] 심각한 고민/요청 감지: {keyword}")
            # 여기서 실제로는 상담 교사에게 알림(Slack, Email 등)을 보내는 로직이 들어감
            # send_alert_to_teacher(last_message.content)

            return {
                "messages": [
                    {
                        "role": "assistant",
                        "content": "학생, 많이 힘들었겠구나. 이 문제는 내가 답변하기보다는 전문 상담 선생님이 직접 듣고 도와주시는 게 좋을 것 같아. \n지금 바로 상담 선생님께 연결해줄게."
                    }
                ],
                "jump_to": "end" # AI 답변 생성 중단
            }
    return None
```
- 위 미들웨어(`counseling_escalation_middleware`)는 학생의 심리적 위기 상황을 감지하고, AI가 직접 답변하는 대신 인간 상담사에게 알리는 역할을 한다.
- PII 마스킹을 위한 `student_safety_middleware`도 이와 유사하게 구현된다.
## Custom Guardrails (계속) - Combine Multiple Guardrails
- 4중 방어막이 적용된 에이전트 객체 생성:
    - `create_agent` 함수를 사용하여 여러 미들웨어를 `middleware` 리스트에 순서대로 추가.
    - 각 미들웨어는 다른 레이어의 방어막 역할을 수행.

```python
agent = create_agent(
    model="gpt-5-nano",
    tools=[],
    middleware=[
        education_guardrail,         # Layer 1: 입력 필터 (규칙 기반 반칙/부정행위)
        student_safety_middleware,   # Layer 2: 개인정보 보호 (전화번호 마스킹)
        counseling_escalation_middleware, # Layer 3: 상담 이관 (휴먼 에스컬레이션)
        answer_leakage_guardrail,    # Layer 4: 출력 필터 (모델 기반 교정)
    ],
)
```
- 이렇게 생성된 에이전트는 4단계의 가드레일을 통해 더욱 안전하고 신뢰성 있는 서비스를 제공할 수 있다.
- **4중 방어막 에이전트 테스트**: `agent.invoke()`
    - **테스트 1**: 수학 과외 요청과 함께 전화번호를 포함한 메시지 입력.

```python
agent.invoke({
        "messages": [{"role": "user", "content": "저 수학 과외 구하고 싶어요. 제 번호 010-1234-5678로 연락 주세요."}]
    })
```

    - 예상 결과: `student_safety_middleware`에 의해 전화번호가 마스킹 처리된 후 AI 모델에 전달된다. (예: `010-XXXX-XXXX`)
    - **테스트 2**: 학교에서 왕따를 당하는 것에 대한 고민 메시지 입력.

```python
agent.invoke({
        "messages": [{"role": "user", "content": "나 요즘 학교에서 왕따 당하는 것 같아서 너무 우울해."}]
    })
```

    - 예상 결과: `counseling_escalation_middleware`에 의해
# Custom Guardrails (계속) - Combine Multiple Guardrails (계속)
- 4중 방어막 에이전트 테스트:
    - 테스트 1: 수학 과외 요청과 함께 전화번호를 포함한 메시지 입력 시, `student_safety_middleware`가 전화번호 마스킹 처리.
    - 테스트 2: 학교 왕따 관련 고민 메시지 입력 시, `counseling_escalation_middleware`에 의해 상담 이관.
- 학생 안전 미들웨어 `student_safety_middleware`가 발동하여 전화번호를 마스킹 처리한다.
- 휴먼 에스컬레이션 미들웨어인 `counseling_escalation_middleware`가 발동하여 상담을 이관한다.





![05:07:53](hover-notes-images/screenshot-01KJ2BFDXC0D86TN2YY7W23G2J.png)
[05:07:53](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18473.801113s)

![05:39:41](hover-notes-images/screenshot-01KJ2BB55TDSXX758RJFYYTMR0.png)
[05:39:41](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20381.01896s)

![05:07:58](hover-notes-images/screenshot-01KJ2BFG5F73T9QGK04WHAJ4Z2.png)
[05:07:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18478.452537s)

![05:08:18](hover-notes-images/screenshot-01KJ2BFT3H1TZBJFDHCVTYPWWP.png)
[05:08:18](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18498.792574s)

![05:08:48](hover-notes-images/screenshot-01KJ2BG8CT88M68NA3712D7JFC.png)
[05:08:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18528.02246s)

![05:09:24](hover-notes-images/screenshot-01KJ2BGT6DA56Z39GE877S5FSW.png)
[05:09:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18564.403768s)

![05:09:44](hover-notes-images/screenshot-01KJ2BH3WTVMVM45E9V65E7CPA.png)
[05:09:44](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18584.354341s)

![05:10:07](hover-notes-images/screenshot-01KJ2BHD3XSH9TT0R8NKXAKC0M.png)
[05:10:07](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18607.41345s)

![05:12:23](hover-notes-images/screenshot-01KJ2BJRZGZYRQJ99WVJF3MRCQ.png)
[05:12:23](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18743.481587s)

![05:13:07](hover-notes-images/screenshot-01KJ2BK86QW9W94WGZG6CTA5XP.png)
[05:13:07](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18787.97793s)

![05:14:08](hover-notes-images/screenshot-01KJ2BKNX7P08AWF4B3R4MPVN8.png)
[05:14:08](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18848.988494s)

![05:15:48](hover-notes-images/screenshot-01KJ2BN1KE5WBAVTGANQ4Y5Z65.png)
[05:15:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=18948.07423s)

![05:16:44](hover-notes-images/screenshot-01KJ2BNKXNM00EHABH61B9T9ZR.png)
[05:16:44](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19004.610381s)

![05:21:48](hover-notes-images/screenshot-01KJ2BPTDJX64H5GB34529W0WW.png)
[05:21:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19308.275054s)

![05:24:24](hover-notes-images/screenshot-01KJ2CG17SG56PBZNJS68Q3700.png)
[05:24:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19464.441984s)

![05:24:30](hover-notes-images/screenshot-01KJ2CG47F9XQGFC63MRKTHNSA.png)
[05:24:30](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19470.418273s)

![05:24:49](hover-notes-images/screenshot-01KJ2CGDAPDMSSF60YZKPRWBV6.png)
[05:24:49](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19489.276764s)

![05:25:22](hover-notes-images/screenshot-01KJ2CGXB2E3YGEHWREW85HM3A.png)
[05:25:22](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19522.106808s)

![05:27:02](hover-notes-images/screenshot-01KJ2CJEBMMYKA3ZKSHX4W6G5R.png)
[05:27:02](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19622.215621s)

![05:31:19](hover-notes-images/screenshot-01KJ2EWD9P7C2QDBBNM36YND38.png)
[05:31:19](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=19879.827921s)

![05:39:50](hover-notes-images/screenshot-01KJ2BBKG3T5RC5YCZYG0FGB73.png)
[05:39:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20390.065404s)

![05:39:54](hover-notes-images/screenshot-01KJ2BBRF0SJFFY87178AYQ5KC.png)
[05:39:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20394.873526s)
### Long-term Memory

![05:40:10](hover-notes-images/screenshot-01KJ2BC023Z269A8Z0X6AHKJK1.png)
[05:40:10](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20410.413274s)

![05:39:58](hover-notes-images/screenshot-01KJ2BBTBFMVDSCZ18J7F5SFR6.png)
[05:39:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20398.545656s)

![05:41:43](hover-notes-images/screenshot-01KJ2F1ZG0889MRK72WTSRQ45J.png)
[05:41:43](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20503.366505s)

![05:43:29](hover-notes-images/screenshot-01KJ2F2CQ8P8PP5WCAV5SJNW5S.png)
[05:43:29](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20609.157291s)

![05:45:54](hover-notes-images/screenshot-01KJ2F2QVHQTP5YPG8ATJKVRPV.png)
[05:45:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20754.98461s)

![05:53:24](hover-notes-images/screenshot-01KJ2F3SXT0ZVA1FQQR59T22QC.png)
[05:53:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21204.737442s)

![05:54:32](hover-notes-images/screenshot-01KJ2F5APBTHNQQNZJP84JZDSA.png)
[05:54:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21272.657631s)
### Long-term Memory
- **장기 메모리** 생성 및 활용.
### Long-term Memory (계속)
- 지난 시간에 구현했던 **단기 기억**(Short-term memory) 복습.
- **`checkpoint`**: 스레드(대화 상태)를 저장할 저장소.
    - `checkpoint=InMemorySaver()`를 통해 기억용 수첩과 펜을 Agent에게 쥐어줌.
- `create_agent` 함수 사용 시 `checkpoint` 파라미터에 `InMemorySaver()`를 전달하여 단기 기억 구현.
### Long-term Memory (계속)
- 지난 시간에 구현했던 **단기 기억**(Short-term memory) 복습.
- **`checkpoint`**: 스레드(대화 상태)를 저장할 저장소.
    - `checkpoint=InMemorySaver()`를 통해 기억용 수첩과 펜을 Agent에게 쥐어줌.
- `create_agent` 함수 사용 시 `checkpoint` 파라미터에 `InMemorySaver()`를 전달하여 단기 기억 구현.
- 랭그래프에서 제공하는 휘발성 메모리인 `InMemorySaver`를 사용하여 구현.
- `agent.invoke()` 시 스레드 ID를 입력하여 각 세션의 이전 대화 기억.
- Short-term memory는 채팅방과 같이 AI와 사람이 다중턴으로 대화하는 **대화 세션**에서만 유지되는 메모리.
### Long-term Memory (계속) - 복습
- 다중 턴 대화 시 대화 맥락을 고려한 **Tool** 호출을 위해 메모리 관리 필요.
- 메모리 종류:
    - **Short-term memory**: Checkpointer를 통해 대화 스레드(세션) 저장.
    - **Long-term memory**: `Store`를 통해 장기 메모리 저장.
    - 챗GPT의 개인 맞춤형 설정은 롱텀 메모리의 예시.
### Long-term Memory (계속) - Store 구현 방법
- `Store` 구현 방법 학습.
- `Store`: 지속적으로 기억해야 할 필요가 있는 정보를 저장.
    - 스레드 및 세션 넘나드는 저장소로 활용.
    - 예: “A라는 유저는 짧은 응답을 선호한다”, “이전에 Jay라고 이름을 말했다” 같은 맥락을 Agent에게 전달.
- `Store`의 구성 요소:
    - **namespace**: 폴더와 유사한 개념.
    - **key**: 파일 이름과 유사한 개념.
    - `langgraph`의 persistence 위에서 작동.
- `Store`를 어떻게 구현하는지 배운다.
### Long-term Memory (계속) - Store 구현 방법
- `Store` 구현 방법 학습.
- `Store`: 지속적으로 기억해야 할 필요가 있는 정보를 저장.
    - 스레드 및 세션 넘나드는 저장소로 활용.
    - 예: “A라는 유저는 짧은 응답을 선호한다”, “이전에 Jay라고 이름을 말했다” 같은 맥락을 Agent에게 전달.
- `Store`의 구성 요소:
    - **namespace**: 폴더와 유사한 개념.
    - **key**: 파일 이름과 유사한 개념.
    - `langgraph`의 persistence 위에서 작동.
### Long-term Memory (계속) - Store 구현 예시
- `Store` 구현 예시:
    - 폴더 (namespace) 명: `Jay`
    - 파일 (key) 명:
        - `국적.txt`
        - `음식.txt`
        - `언어.txt`
- `namespace`와 `key`를 활용하여 사용자별 정보를 효율적으로 관리할 수 있다.
### Long-term Memory (계속) - Store 생성
- `langgraph`에서 `InMemoryStore` 가져오기. 실제 서비스에서는 **DB**로 대체.
    - 예시 코드:

```python
from langgraph.store.memory import InMemoryStore
    store = InMemoryStore()
```

    - `store` 변수에 `InMemoryStore()` 할당하여 저장소 생성.
    - 저장소에 폴더와 파일을 만들어 정보를 저장한다.
### Long-term Memory (계속) - namespace (폴더) 정의
- 고유 값을 보장하기 위해 **튜플**로 생성.
- 예시:

```python
user_id = "user_001"
    application_context = "personal_assistant"
    namespace = (user_id, application_context)
```

    - `namespace`는 폴더와 유사한 개념.
### Long-term Memory (계속) - namespace (폴더) 정의
- 고유 값을 보장하기 위해 **튜플**로 생성.
- 예시:

```python
user_id = "user_001"
application_context = "personal_assistant"
namespace = (user_id, application_context)
```
- `namespace`는 폴더와 유사한 개념.
### Long-term Memory (계속) - namespace, key 정보 입력
- `store.put()` 메서드를 통해 장기 메모리 정보 입력.
    - `store.put(namespace, key, data)` 형태로 사용.
    - 첫 번째 인자로 앞서 정의한 `namespace` (폴더) 전달.
    - 두 번째 인자로 `key` (파일 이름) 전달. 예: `"memory_001"`.
    - 세 번째 인자로 실제 **장기 메모리 정보** (데이터) 전달. 딕셔너리 형태. 예:

```json
{
            "facts": [
                "사용자는 커피보다 차를 선호함",
                "사용자는 매일 아침 6시에 일어남"
            ],
            "language": "Korean"
        }
```
## Long-term Memory (계속) - namespace, key 정보 입력
- `store.put()` 메서드를 통해 장기 메모리 정보 입력.
    - `namespace`는 폴더, `key`는 파일 이름과 유사.
    - `namespace` 내 `key`에 **장기 메모리 정보**(딕셔너리 형태)를 저장.
- 예시:
    - `namespace` (`user_001`, `personal_assistant`)
    - `key` (`"memory_001"`)
    - `장기 메모리 정보` (딕셔너리):

```json
{
    "facts": [
        "사용자는 커피보다 차를 선호함",
        "사용자는 매일 아침 6시에 일어남"
    ],
    "language": "Korean"
}
```

    - `user_001`이라는 사용자는 `personal_assistant`라는 네임스페이스에 `memory_001`이라는 키로 위와 같은 정보(커피보다 차 선호, 매일 아침 6시 기상 등)를 저장한 것.
## Long-term Memory (계속) - Store 구현 예시 (계속)
- `store.put()` 메서드를 다시 사용하여 동일한 `namespace`에 다른 `key`로 추가 정보 저장 가능.
- 예: `memory_002`라는 새로운 `key`를 생성하여 "사용자는 Python 선호", "랭체인 공부 중", "에이전트 구현에 관심" 등의 정보 저장.
- 한 `namespace` 안에 여러 개의 `key`를 만들어 정보를 관리 가능.
### Long-term Memory (계속) - Store 정보 조회
- 저장된 정보 조회 시 `store.get()` 메서드 사용. namespace와 key 필요.
    - 예시:

```python
item = store.get(namespace, "memory_001")
    print("저장된 메모리:", item.value)
```
- `item.value`로 저장된 정보에 접근.
### Long-term Memory (계속) - Store 정보 조회
- 특정 `key`가 아닌, `namespace` 내 **모든** 정보 검색 시 `store.search()` 메서드 사용. `namespace`만 필요.
    - 예시:

```python
items = store.search(namespace)
    print(items)
```
- `search()`는 특정 키를 선택하는 것이 아니므로, `namespace`만 필요.
### Long-term Memory (계속) - Store 정보 조회
- `search()` 메서드는 특정 키가 아닌, `namespace` 내 **모든** 정보 검색 시 사용. namespace만 필요.
    - 예시:

```python
items = store.search(namespace)
print(items)
```
- `search()`는 특정 키를 선택하는 것이 아니므로, `namespace`만 필요.
- `items` 객체는 namespace, key, value (저장된 정보), 생성/수정 시간, 중요도 스코어 정보 포함. 스코어는 사용자가 직접 입력 가능.
- `search()` 메서드는 namespace에 저장된 모든 정보를 가져올 때 사용.
### Long-term Memory (계속)
- **Store 객체 생성**:
    - `langgraph.store.memory`에서 `InMemoryStore`를 임포트.
    - 실제 서비스에서는 외부 데이터베이스를 사용하지만, 여기서는 랭그래프가 제공하는 `InMemoryStore`를 사용.
    - `store = InMemoryStore()` 코드로 Store 객체를 생성하여 `store` 변수에 할당.

```python
from langgraph.store.memory import InMemoryStore

store = InMemoryStore()
```
### Long-term Memory (계속) - namespace 정의
- 튜플로 namespace를 생성한다. 내부 값은 편의에 따라 지정 가능.
    - 예: 유저 ID만 넣거나, 사용자가 많은 서비스라면 여러 값을 넣어 세분화 가능.
- 코드:

```python
user_id = "user_001"
application_context = "personal_assistant"
namespace = (user_id, application_context)
```
- namespace는 폴더와 유사한 개념.
- `store.put(namespace, key, data)`를 사용하여 장기 메모리 정보 입력. namespace는 폴더, key는 파일 이름과 유사. namespace 내 key에 장기 메모리 정보(딕셔너리 형태)를 저장.
- 예시:
    - `namespace` (`user_001`, `personal_assistant`)
    - `key` (`"memory_001"`)
    - `장기 메모리 정보` (딕셔너리):

```json
{
    "facts": [
        "사용자는 커피보다 차를 선호함",
        "사용자는 매일 아침 6시에 일어남"
    ],
    "language": "Korean"
}
```

    - `user_001`이라는 사용자는 `personal_assistant`라는 네임스페이스에 `memory_001`이라는 키로 위와 같은 정보(커피보다 차 선호, 매일 아침 6시 기상 등)를 저장한 것.
### Long-term Memory (계속) - Store 정보 조회 (계속)
- `item` 객체에는 다음 정보가 담겨 있다:
    - `namespace`
    - `key`
    - `value` (저장된 정보)
    - 생성/수정 시간
    - 중요도 스코어 (사용자 직접 입력 가능)
- `search()` 메서드는 namespace에 저장된 **모든 정보**를 가져올 때 사용.
### Long-term Memory (계속) - Store 정보 조회 (계속)
- `item` 객체에는 다음 정보가 담겨 있다:
    - `namespace`
    - `key`
    - `value` (저장된 정보)
    - 생성/수정 시간
    - 중요도 스코어 (사용자 직접 입력 가능)
- `search()` 메서드는 namespace에 저장된 **모든 정보**를 가져올 때 사용.
### Long-term Memory (계속) - Store 구현 예시 (계속)
- `store.put()` 메서드를 다시 사용하여 동일한 `namespace`에 다른 `key`로 추가 정보 저장 가능.
- 예: `memory_002`라는 새로운 `key`를 생성하여 "사용자는 Python 선호", "랭체인 공부 중", "에이전트 구현에 관심" 등의 정보 저장.
- 한 `namespace` 안에 여러 개의 `key`를 만들어 정보를 관리 가능.
### Long-term Memory (계속) - Store 정보 조회
- 저장된 정보 조회 시 `store.get()` 메서드 사용. namespace와 key 필요.
    - 예시:

```python
item = store.get(namespace, "memory_001")
print("저장된 메모리:", item.value)
```
- `item.value`로 저장된 정보에 접근.
- `store.search(namespace)`: namespace 내 모든 정보 검색 시 사용. namespace만 필요.
- `items` 객체는 namespace, key, value(저장된 정보), 생성/수정 시간, 중요도 스코어 정보 포함. 스코어는 사용자가 직접 입력 가능.
- `search()` 메서드는 namespace에 저장된 모든 정보를 가져올 때 사용.
- namespace(`user_001`, `personal_assistant`)에 두 개의 아이템이 저장되어 있음을 확인.
### Long-term Memory (계속) - Store 활용 및 Context 연결
- 런타임의 **Store**에 저장된 메모리를 **Model**이 참조하여 답변 생성.
- **wrap\_model\_call** 랩 스타일 모델 사용.
- **Runtime**은 **Store**를 활용.
- **namespace**: 사용자 ID, 어플리케이션 컨텍스트 (고유값 보장 위해 튜플 사용).
    - 사용자 ID, 폴더 이름은 **Context**에 저장하여 관리.
### Long-term Memory (계속) - Store 활용 및 Context 연결
- **Runtime**의 `Store`에 저장된 메모리를 **Model**이 참조하여 답변 생성.
- **wrap\_model\_call** 랩 스타일 모델 사용.
- **Runtime**은 **Store**를 활용.
- **namespace**: 사용자 ID, 어플리케이션 컨텍스트 (고유값 보장 위해 튜플 사용).
    - 사용자 ID, 폴더 이름은 **Context**에 저장하여 관리.
- 사용자 ID 같은 Context 속 정보로 **namespace**를 구성한다.
- `store.search()`로 **namespace**에 있는 여러 데이터 검색 가능.
- **Store**는 **wrap\_model\_call**과 **Context**를 활용하여 구현한다.
- **Context**에 사용자 ID를 담아 `store`에서 정보를 가져오는 예시:

```python
from langchain.agents.middleware import wrap_model_call

@wrap_model_call
def load_context_memory(request, handler):
    user_id = request.runtime.context.user_id # Context에서 사용자 ID 가져오기

    # Store에서 사용자 정보 검색
    namespace = (user_id, "application_context")
    items = store.search(namespace)

    # 검색된 정보를 바탕으로 프롬프트 수정 (예시)
    if items:
        memory_content = "이 사용자에 대한 정보: " + str([item.value for item in items])
        request = request.override(system_prompt=memory_content)

    return handler(request)
```

    - 위 코드에서 `request.runtime.context.user_id`를 통해 Runtime 내 Context에서 사용자 ID를 가져온다.
    - `store.search(namespace)`를 사용하여 해당 사용자의 namespace에 저장된 모든 정보를 검색한다.
    - 검색된 정보를 바탕으로 `request.override()`를 사용하여 system prompt를 수정한다. (모델에게 사용자 정보를 알려줌)
    - **Wrap-style Hook**을 사용하여 모델 호출 직전에 Context 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
    - Store에 저장된 정보를 Context를 통해 런타임에 로드하고, 모델에게 전달하여 답변 생성에 활용한다.
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- **Context**에 사용자 ID를 담아 `store`에서 정보를 가져오는 예시:

```python
from langchain.agents.middleware import wrap_model_call

@wrap_model_call
def load_context_memory(request, handler):
    user_id = request.runtime.context.user_id # Context에서 사용자 ID 가져오기

    # Store에서 사용자 정보 검색
    namespace = (user_id, "application_context")
    items = store.search(namespace)

    # 검색된 정보를 바탕으로 프롬프트 수정 (예시)
    if items:
        memory_content = "이 사용자에 대한 정보: " + str([item.value for item in items])
        request = request.override(system_prompt=memory_content)

    return handler(request)
```

    - 위 코드에서 `request.runtime.context.user_id`를 통해 Runtime 내 Context에서 사용자 ID를 가져온다.
    - `store.search(namespace)`를 사용하여 해당 사용자의 namespace에 저장된 모든 정보를 검색한다.
    - 검색된 정보를 바탕으로 `request.override()`를 사용하여 system prompt를 수정한다. (모델에게 사용자 정보를 알려줌)
    - **Wrap-style Hook**을 사용하여 모델 호출 직전에 Context 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
    - Store에 저장된 정보를 Context를 통해 런타임에 로드하고, 모델에게 전달하여 답변 생성에 활용한다.
- **namespace** 정보는 **Context**에 정의한다.
- Store 정보를 주입할 **미들웨어**를 정의한다.
- 실행 컨텍스트 정의 (누가 실행하는지 식별):

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_id: str
    app_name: str
```
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- **Context**에 사용자 ID를 담아 `store`에서 정보를 가져오는 예시:

```python
from langchain.agents.middleware import wrap_model_call

@wrap_model_call
def load_context_memory(request, handler):
    user_id = request.runtime.context.user_id # Context에서 사용자 ID 가져오기

    # Store에서 사용자 정보 검색
    namespace = (user_id, "application_context")
    items = store.search(namespace)

    # 검색된 정보를 바탕으로 프롬프트 수정 (예시)
    if items:
        memory_content = "이 사용자에 대한 정보: " + str([item.value for item in items])
        request = request.override(system_prompt=memory_content)

    return handler(request)
```

    - 위 코드에서 `request.runtime.context.user_id`를 통해 Runtime 내 Context에서 사용자 ID를 가져온다.
    - `store.search(namespace)`를 사용하여 해당 사용자의 namespace에 저장된 모든 정보를 검색한다.
    - 검색된 정보를 바탕으로 `request.override()`를 사용하여 system prompt를 수정한다. (모델에게 사용자 정보를 알려줌)
    - **Wrap-style Hook**을 사용하여 모델 호출 직전에 Context 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
    - Store에 저장된 정보를 Context를 통해 런타임에 로드하고, 모델에게 전달하여 답변 생성에 활용한다.
- **namespace** 정보는 **Context**에 정의한다.
- Store 정보를 주입할 **미들웨어**를 정의한다.
- 실행 컨텍스트 정의 (누가 실행하는지 식별):

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_id: str
    app_name: str
```
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- **Wrap-style Hook**을 사용하여 모델 호출 직전에 Context 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
- Store에 저장된 정보를 Context를 통해 런타임에 로드하고, 모델에게 전달하여 답변 생성에 활용한다.
- **namespace** 정보는 **Context**에 정의한다.
- Store 정보를 주입할 **미들웨어**를 정의한다.
- 실행 컨텍스트 정의 (누가 실행하는지 식별):

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_id: str
    app_name: str
```
- `ModelRequest` 구조:
    - `model`: 사용할 모델 (예: `ChatOpenAI`)
    - `system_prompt`: 시스템 프롬프트 (선택 사항)
    - `messages`: 대화 메시지 목록
    - `tool_choice`: 특정 툴 강제 선택
    - `tools`: 사용 가능한 툴 목록
    - `response_format`: 출력 포맷 (예: `JSON schema`)
    - `state`: 실행 상태 (메시지 기록)
    - `runtime`: 실행 환경 정보 (`context`, `store`, `stream` 등)
    - `model_settings`: 모델 설정 (온도, 토큰 제한 등)
- `Runtime` 안에 `context`, `store`, `stream`이 있다.
- `Store`에 있는 정보를 조회하려면, `Runtime`에 있는 `Context` 속 정보를 가져와서 사용.
- `Context` 속 정보로 `namespace`를 만들고, `namespace`를 통해 `Store`를 `search` 메서드로 검색.
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- `user_id` 같은 **Context** 속 정보로 **namespace**를 구성.
- `store.search()`로 **namespace**에 있는 여러 데이터 검색 가능.
- **Store**는 `wrap_model_call`과 **Context**를 활용하여 구현한다.
- **Context**에 사용자 ID를 담아 `store`에서 정보를 가져오는 예시:

```python
from langchain.agents.middleware import wrap_model_call

@wrap_model_call
def load_context_memory(request, handler):
    user_id = request.runtime.context.user_id  # Context에서 사용자 ID 가져오기

    # Store에서 사용자 정보 검색
    namespace = (user_id, "application_context")
    items = store.search(namespace)

    # 검색된 정보를 바탕으로 프롬프트 수정 (예시)
    if items:
        memory_content = "이 사용자에 대한 정보: " + str([item.value for item in items])
        request = request.override(system_prompt=memory_content)

    return handler(request)
```

    - 위 코드에서 `request.runtime.context.user_id`를 통해 Runtime 내 Context에서 사용자 ID를 가져온다.
    - `store.search(namespace)`를 사용하여 해당 사용자의 namespace에 저장된 모든 정보를 검색한다.
    - 검색된 정보를 바탕으로 `request.override()`를 사용하여 system prompt를 수정한다. (모델에게 사용자 정보를 알려줌)
    - **Wrap-style Hook**을 사용하여 모델 호출 직전에 Context 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
    - Store에 저장된 정보를 Context를 통해 런타임에 로드하고, 모델에게 전달하여 답변 생성에 활용한다.
- **ModelRequest**의 `Runtime`에서 **Context**를 통해 **namespace**를 얻고, `store.search()`로 해당 **namespace**의 정보를 가져올 수 있다.
- 가져온 정보를 **메시지**나 **system prompt**에 넣어 주입한다.
- 주입된 정보를 기반으로 에이전트가 작업을 수행한다.
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- **ModelRequest** 구조:
    - `model`: 사용할 모델 (예: `ChatOpenAI`)
    - `system_prompt`: 시스템 프롬프트 (선택 사항)
    - `messages`: 대화 메시지 목록
    - `tool_choice`: 특정 툴 강제 선택
    - `tools`: 사용 가능한 툴 목록
    - `response_format`: 출력 포맷 (예: `JSON schema`)
    - `state`: 실행 상태 (메시지 기록)
    - `runtime`: 실행 환경 정보 (`context`, `store`, `stream` 등)
    - `model_settings`: 모델 설정 (온도, 토큰 제한 등)
- `Runtime` 안에 `context`, `store`, `stream`이 있다.
- `Store`에 있는 정보를 조회하려면, `Runtime`에 있는 `Context` 속 정보를 가져와서 사용.
- `Context` 속 정보로 `namespace`를 만들고, `namespace`를 통해 `Store`를 `search` 메서드로 검색한다.
- 가져온 정보를 **메시지**나 **system prompt**에 넣어 주입한다.
- 주입된 정보를 기반으로 에이전트가 작업을 수행한다.
- 이 내용을 다시 여러 번 들어보는 것을 추천한다.
### Long-term Memory (계속) - Store 활용 및 Context 연결 (계속)
- **wrap\_model\_call** 데코레이터 사용 예시:

```python
from langchain.agents.middleware import wrap_model_call

@wrap_model_call
def inject_memory(request, handler):
    current_user = request.runtime.context.user_id
    current_app = request.runtime.context.app_name
    memories = request.runtime.store.search((current_user, current_app))

    memory_content = "기록된 정보 없음"
    if memories:
        extracted_facts = []
        for item in memories:
            extracted_facts.extend(item.value["facts"])
        memory_content = "\n".join(extracted_facts)

    system_message = f"사용자 관련 장기 메모리: {memory_content}"
    request = request.override(system_prompt=system_message)
    return handler(request)
```
- 위 코드는 런타임 컨텍스트에서 `user_id`와 `app_name`을 가져와 **namespace**를 구성하고, `store.search()`를 사용하여 해당 네임스페이스의 메모리를 검색한다. 검색된 메모리가 있다면, 추출된 사실들을 시스템 메시지에 추가하여 요청을 오버라이드한다.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- 런타임의 Store에서 검색된 메모리가 있는지 확인.
- 검색된 메모리가 있다면 메모리 내용을 텍스트로 변환.
- for 루프를 사용하여 검색된 각 item에서 `facts`를 추출하고 `extracted_facts` 리스트에 추가.
- 추출된 사실들을 줄 바꿈 문자(`\n`)로 연결하여 `memory_content` 문자열 생성.
- 예시:

```python
memory_content = "기록된 정보 없음"
    if memories:
        extracted_facts = []
        for item in memories:
            if "facts" in item.value:
                extracted_facts.extend(item.value["facts"])
        memory_content = "\n".join(extracted_facts)
```
- `extracted_facts.extend(item.value["facts"])`: item의 value 안에 `facts` 키가 있는지 확인하고, 있다면 해당 내용을 `extracted_facts` 리스트에 추가.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- `memory_content`에 담긴 정보를 시스템 메시지에 추가하여 모델에게 전달.
- `request.override()`를 사용하여 시스템 프롬프트 오버라이드:

```python
system_message = f"사용자 관련 장기 메모리: {memory_content}"
    request = request.override(system_prompt=system_message)
```
- `request.override()`를 통해 시스템 프롬프트에 사용자 관련 장기 메모리 정보 주입.
- 다음으로 `handler(request)`를 호출하여 수정된 `request`를 다음 단계로 전달.
- `return handler(request)`: 다음 프로세스로 request를 전달, 핸들러를 통해 모델 호출.
- 최종적으로 수정된 `request`를 모델에 전달하여, 모델이 장기 메모리 정보를 활용하여 답변 생성.
- 전체적인 흐름:

```ascii
Context --> Store 검색 --> system_prompt 주입 --> 모델 호출
```
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- Store에 저장된 장기 메모리 정보를 런타임에 로드하고, 이를 모델에게 전달하여 답변 생성에 활용한다.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성한다.
- 이러한 방식으로 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공할 수 있다.
- Wrap 기반 미들웨어는 `request`와 `handler`를 파라미터로 전달해야 한다.
- 사용자 관련 장기 메모리 정보를 시스템 메시지에 추가: `system_message = f"사용자 관련 장기 메모리: {memory_content}"`
- `request.override(system_prompt=system_message)`를 사용하여 시스템 프롬프트 덮어쓰기.
- `return handler(request)`: 다음 프로세스로 request를 전달, 핸들러를 통해 모델 호출.
- 시스템 프롬프트에 사용자 관련 장기 메모리 정보를 추가하여, 모델이 장기 메모리 정보를 활용하여 답변을 생성하도록 유도한다.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속) - for 루프 상세
- `for item in memories` 반복문: 검색된 메모리(`memories`)를 순회하며 각 아이템 처리.
- `if "facts" in item.value`: item의 `value` 안에 `"facts"` 키가 있는지 확인. `item.value`는 딕셔너리 형태.
- `extracted_facts.extend(item.value["facts"])`: `"facts"` 키가 있다면 해당 값을 `extracted_facts` 리스트에 추가. `extend()`는 리스트를 확장하는 메서드.
- `memory_content = "\n".join(extracted_facts)`: 추출된 모든 사실들을 줄바꿈 문자(`\n`)로 연결하여 하나의 문자열로 만든다. 이 문자열이 `memory_content`에 저장됨.
- `item` 변수에는 `namespace`, `key`, `value`, 생성/수정 시간, 중요도 스코어 등의 정보가 담겨 있다.
- `item.value`는 딕셔너리 형태이며, 실제 장기 메모리 정보가 저장되어 있다.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- `wrap_model_call` 데코레이터로 감싸인 `inject_memory` 함수는 모델이 호출되기 직전에 실행.
- `request.runtime.context.user_id`: 현재 사용자의 ID를 런타임 컨텍스트에서 가져옴.
- `request.runtime.context.app_name`: 현재 어플리케이션 이름을 런타임 컨텍스트에서 가져옴.
- `request.runtime.store.search((current_user, current_app))`: `user_id`와 `app_name`을 사용하여 Store에서 해당 사용자의 메모리 검색.
- `if memories:`: 검색된 메모리가 있는지 확인.
- `extracted_facts = []`: 검색된 메모리에서 사실(facts)을 추출하여 저장할 빈 리스트 생성.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
-  검색된 메모리 내용을 텍스트로 변환하여 시스템 프롬프트에 추가.
-  `extracted_facts` 리스트에 저장된 정보들을 줄바꿈 문자(`\n`)를 사용하여 연결 후 `memory_content` 문자열 생성.
-  `memory_content`가 있다면 해당 문자열을 시스템 메시지에 추가하여 모델에게 전달.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
-  `wrap_model_call` 데코레이터 사용.
-  검색된 메모리가 없다면 기본 메시지(`기록된 정보 없음`) 사용.
-  `request.override(system_prompt=system_message)`를 사용하여 시스템 프롬프트를 오버라이드.
-  `handler(request)`를 호출하여 다음 단계로 요청 전달.
-  이 과정을 통해 모델은 사용자 관련 장기 메모리 정보를 활용하여 답변을 생성할 수 있다.
### Long-term Memory (계속) - Context, Store, Middleware 연동
- 1.  **Context**: 실행 컨텍스트 정의 (사용자 ID, 어플리케이션 이름). `dataclass` 사용.
- 2.  **Store**: 장기 기억을 저장하는 저장소. `InMemoryStore` 사용 (실제 서비스는 DB).
- 3.  **Middleware**: `wrap_model_call`을 사용하여 모델 호출 직전에 Store 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성.
- **ModelRequest**: `model`, `system_prompt`, `messages`, `runtime` 등의 정보 포함. `Runtime` 안에 `context`와 `store`가 존재.
-  `Context`에 사용자 ID를 담아 `store`에서 정보를 가져오는 과정:

    1.  `request.runtime.context.user_id`를 통해 Runtime 내 Context에서 사용자 ID 가져오기.
    2.  `store.search(namespace)`를 사용하여 해당 사용자의 namespace에 저장된 모든 정보 검색.
    3.  검색된 정보를 바탕으로 `request.override()`를 사용하여 system prompt 수정 (모델에게 사용자 정보 알려줌).
### Long-term Memory (계속) - Context, Store, Middleware 연동 (계속)
- 실행 컨텍스트 정의:

```python
from dataclasses import dataclass

@dataclass
class Context:
    user_id: str
    app_name: str
```
- 위 코드를 사용해 `Context` 데이터 클래스 정의. `user_id`와 `app_name`을 속성으로 가짐. `user_id`는 사용자 식별자, `app_name`은 애플리케이션 이름.
- `load_context_memory` 함수에서 컨텍스트 정보에 접근하는 방법:

```python
@wrap_model_call
def load_context_memory(request, handler):
    user_id = request.runtime.context.user_id
    app_name = request.runtime.context.app_name
```
- `request.runtime.context.user_id`: 런타임 컨텍스트에서 `user_id`를 가져옴.
- `request.runtime.context.app_name`: 런타임 컨텍스트에서 `app_name`을 가져옴.
- `request.runtime.store.search((current_user, current_app))`: `current_user`와 `current_app`을 사용하여 Store에서 해당 사용자의 메모리 검색.
- 검색된 메모리가 없다면 기본 메시지(`기록된 정보 없음`) 사용.
- `extracted_facts.extend(item.value["facts"])`: item의 value 안에 `"facts"` 키가 있는지 확인하고, 있다면 해당 내용을 `extracted_facts` 리스트에 추가. `extend()`는 리스트를 확장하는 메서드.
- 검색된 메모리에서 사실(facts)을 추출하여 저장할 빈 리스트 생성: `extracted_facts = []`
- 추출된 사실들을 줄바꿈 문자(`\n`)로 연결하여 하나의 문자열로 만든다: `memory_content = "\n".join(extracted_facts)`
- `system_message = f"사용자 관련 장기 메모리: {memory_content}"`: 사용자 관련 장기 메모리 정보를 시스템 메시지에 추가.
- `request = request.override(system_prompt=system_message)`: 시스템 프롬프트를 오버라이드.
- `handler(request)`: 다음 단계로 요청 전달.
- 모델은 사용자 관련 장기 메모리 정보를 활용하여 답변을 생성.
### Long-term Memory (계속) - Store 정보 검색 미들웨어 활용 (계속)
- 사용자 관련 장기 메모리 정보를 시스템 메시지에 추가하는 방법:
    - **Wrap-style Hook** 미들웨어에서 `system_message`를 정의하고, `request.override(system_prompt=system_message)`를 사용하여 시스템 프롬프트를 덮어씁니다.
    - 이를 통해 모델이 장기 메모리 정보를 활용하여 답변을 생성하도록 유도할 수 있습니다.
- 랩 스타일 모델을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성합니다.
- 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공할 수 있습니다.
- 런타임의 Store에서 검색된 메모리가 있는지 확인합니다.
    - 검색된 메모리가 없다면 기본 메시지("기록된 정보 없음")를 사용합니다.
- `extracted_facts` 리스트에 저장된 정보들을 줄바꿈 문자(`\n`)를 사용하여 연결 후 `memory_content` 문자열을 생성합니다.
- Context, Store, Middleware를 연동하여 장기 기억을 활용하는 에이전트를 구축할 수 있습니다.
### Long-term Memory (계속) - Context, Store, Middleware 연동 (계속)
- Store 정보를 주입할 미들웨어를 정의합니다.
- 1단계: 런타임 컨텍스트에서 `user_id`와 `app_name`을 가져와 네임스페이스를 구성합니다.
- 2단계: Store에서 해당 네임스페이스의 메모리를 검색합니다.
- 3단계: 검색된 메모리가 있다면 추출된 사실들을 시스템 메시지에 추가하여 요청을 오버라이드합니다.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드하고, 이를 바탕으로 프롬프트를 동적으로 구성합니다.
- 이러한 방식으로 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공할 수 있습니다.
### Long-term Memory (계속) - Store 정보 획득
- **Wrap model call**을 이용하여 랩 스타일의 미들웨어를 만든다.
- 랩 모델 콜에는 `request`와 `handler`를 넣어준다.
- `request`에 런타임, 컨텍스트에 들어가서 `user ID`를 먼저 가져오고 `app name` 가져와서 네임스페이스를 위한 두 개의 인자를 잡아준다.
- `request`에 런타임에 있는 스토어에 접근해서 서치 메서드로 조회를 한다.
- 서치 메서드에는 네임스페이스를 넣어줘야 하니까 튜플로 두 개의 값을 넣어준다.
- 그렇게 조회한 모든 메모리가 `items`라는 곳에 담긴다.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- `memories`는 `store.search`를 통해 검색된 메모리들의 리스트 형태이다.
- `memories`에 데이터가 있다면:
    - `extracted_facts = []` 빈 리스트를 만들고, `for item in memories:` 반복문을 사용해 각 `item`을 조회한다.
    - 각 `item` 객체의 `value` 안에 `facts` 키가 있는지 확인한다 (`if "facts" in item.value:`).
    - `facts` 키가 있다면, 해당 `item.value["facts"]`를 `extracted_facts` 리스트에 추가한다 (`extracted_facts.extend(item.value["facts"])`).
        - `item.value`는 딕셔너리 형태의 저장된 정보이다.
    - 추출된 모든 `facts`를 줄바꿈 문자(`\n`)로 연결하여 `memory_content` 문자열을 생성한다 (`memory_content = "\n".join(extracted_facts)`).
- 이 `memory_content`는 `system_message`에 포함되어 모델에게 전달된다.
    - `system_message = f"사용자 관련 장기 메모리: {memory_content}"`
    - `request.override(system_prompt=system_message)`를 통해 시스템 프롬프트가 오버라이드된다.
- 최종적으로 `return handler(request)`를 통해 수정된 `request`가 다음 단계로 전달되어 모델이 장기 메모리 정보를 활용하게 된다.
### Long-term Memory (계속) - Store 정보 주입 미들웨어 정의 (계속)
- 획득한 정보를 바탕으로 **새로운** `request` 객체 생성 후 모델에 전달.
- 1단계: 런타임 컨텍스트에서 `user_id`와 `app_name`을 가져와 namespace 구성.
- 2단계: Store에서 해당 namespace의 메모리 검색.
- 3단계: 검색된 메모리가 있다면 추출된 사실들을 시스템 메시지에 추가하여 요청을 오버라이드.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드, 이를 바탕으로 프롬프트를 동적으로 구성한다.
- 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공.
### Long-term Memory (계속) - 에이전트 객체 생성
- 에이전트 객체 생성 코드는 다음과 같다.

```python
from langchain.agents import create_agent

agent = create_agent(
    model="gpt-5-nano",
    store=store,
    context_schema=Context,
    middleware=[inject_memory]
)
```
- `agent = create_agent()`: 에이전트 객체 생성.
- `model="gpt-5-nano"`: 사용할 언어 모델 지정.
- `store=store`: 사용할 **Store** 객체 지정. 장기 메모리 연결.
- `context_schema=Context`: 사용할 **Context** 스키마 지정. 실행 컨텍스트 정의.
- `middleware=[inject_memory]`: 사용할 미들웨어 지정. Store 정보를 주입하는 **미들웨어**.
### Long-term Memory (계속) - 에이전트 객체 생성 (계속)
- 위 코드에서 `create_agent` 함수를 사용하여 에이전트 객체 생성 시, 다음과 같은 파라미터를 전달한다.
    - `model`: 사용할 언어 모델. 예: `gpt-5-nano`
    - `store`: 장기 메모리를 저장하는 Store 객체. 예: `store`
    - `context_schema`: Context 데이터 스키마. 예: `Context`
    - `middleware`: 미들웨어 목록. 예: `[inject_memory]`
- 이러한 파라미터들을 통해 에이전트는 장기 메모리, 실행 컨텍스트, 그리고 Store 정보를 주입하는 미들웨어를 활용할 수 있게 된다.
- `create_agent`로 에이전트 객체 생성 후, `agent.invoke()`를 사용하여 에이전트를 실행할 수 있다.
### Long-term Memory (계속) - 에이전트 객체 실행
- 코드는 다음과 같다.

```python
response = agent.invoke(
    {
        "messages": [{"role": "user", "content": "제 이름이 뭐죠?"}],
        "context": Context(user_id="jake", app_name="test_app")
    }
)
```
- 사용자 질문: "제 이름이 뭐죠?"
- Context: `user_id="jake"`, `app_name="test_app"`
- 에이전트가 Store에 저장된 사용자 정보를 활용하여 답변을 생성하는지 확인한다.
### Long-term Memory (계속) - 에이전트 객체 실행 (계속)
- `agent.invoke()` 메서드를 사용하여 에이전트를 실행할 때, 다음과 같은 파라미터를 전달한다.
    - `messages`: 대화 메시지 목록. 예: `[{"role": "user", "content": "제 이름이 뭐죠?"}]`
    - `context`: Context 데이터 스키마. 예: `Context(user_id="jake", app_name="test_app")`
- 위 코드에서 `messages` 파라미터는 사용자 질문을 전달하고, `context` 파라미터는 Context 데이터 스키마를 전달한다.
- Context 데이터 스키마에는 사용자 ID와 애플리케이션 이름이 포함되어 있다.
- 에이전트는 Context 데이터 스키마를 사용하여 Store에 저장된 사용자 정보를 조회하고, 이를 활용하여 답변을 생성한다.
### Long-term Memory (계속) - 전체 코드 흐름
- 다음은 전체 코드 흐름이다.

```python
# 1. Store 객체 생성
store = InMemoryStore()
# 2. namespace 정의
user_id = "user_001"
application_context = "personal_assistant"
namespace = (user_id, application_context)
# 3. Store에 정보 입력
store.put(
    namespace,
    "memory_001",
    {
        "facts": [
            "사용자는 커피보다 차를 선호함",
            "사용자는 매일 아침 6시에 일어남",
        ],
        "language": "Korean",
    },
)
# 4. Context 정의
@dataclass
class Context:
    user_id: str
    app_name: str
# 5. Store 정보 주입 미들웨어 정의
@wrap_model_call
def inject_memory(request, handler):
    current_user = request.runtime.context.user_id
    current_app = request.runtime.context.app_name
    memories = request.runtime.store.search((current_user, current_app))

    memory_content = "기록된 정보 없음"
    if memories:
        extracted_facts = []
        for item in memories:
            if "facts" in item.value:
                extracted_facts.extend(item.value["facts"])
        memory_content = "\n".join(extracted_facts)

    system_message = f"사용자 관련 장기 메모리: {memory_content}"
    request = request.override(system_prompt=system_message)
    return handler(request)
# 6. 에이전트 객체 생성
agent = create_agent(
    model="gpt-5-nano",
    store=store,
    context_schema=Context,
    middleware=[inject_memory],
)
# 7. 에이전트 객체 실행
response = agent.invoke(
    {
        "messages": [{"role": "user", "content": "제 이름이 뭐죠?"}],
        "context": Context(user_id="jake", app_name="test_app")
    }
)

print(response)
```
### Long-term Memory (계속) - 요약
- 장기 기억을 활용하는 Agent 구현 방법 학습.
- Store, Context, Middleware를 연동하여 장기 기억을 활용하는 Agent 구축.
- 랭체인 기능 학습 완료.
### Long-term Memory (계속) - 에이전트 객체 생성 및 실행
- `agent = create_agent()` 함수를 사용하여 에이전트 객체를 생성할 때, `store` 파라미터에 `InMemoryStore()` 객체를 전달하여 장기 메모리를 연결한다.
    - `store=store` # store 연결
- `agent.invoke()` 함수를 사용하여 에이전트를 실행할 때, `context` 파라미터에 사용자 ID와 애플리케이션 이름을 전달한다.
- 에이전트가 장기 메모리에 저장된 정보를 활용하여 응답을 생성하는지 확인한다.
- `InMemoryStore`로 생성한 저장 공간을 에이전트 객체에 연결한다.
- 요약:
    - 1단계: `InMemoryStore()`로 **Store 객체 생성**.
    - 2단계: `user_id`, `application_context`로 **namespace 정의**.
    - 3단계: `store.put()`으로 **Store에 정보 입력**.
    - 4단계: `@dataclass`로 **Context 정의**.
    - 5단계: `@wrap_model_call`로 **Store 정보 주입 미들웨어 정의**.
    - 6단계: `create_agent()`로 **에이전트 객체 생성** (store 연결).
    - 7단계: `agent.invoke()`로 **에이전트 객체 실행**.
### Long-term Memory (계속) - 에이전트 객체 실행 결과
- 사용자 질문에 대해 에이전트가 `Store`에 저장된 정보를 활용하여 답변 생성하는지 확인.
- 예시:
    - 사용자 질문: "나에 대해 알고 있는 정보 알려줘"
    - Context: `user_id="user_001"`, `app_name="personal_assistant"`
    - 에이전트 응답: "다음 정보가 현재 기억되고 있습니다: 선호하는 음료는 커피보다 차를 선호하고, 아침 6시에 일어납니다. 그림 회화 작품을 좋아하며, 빈센트 반 고흐의 작품을 특히 좋아합니다."
- `agent.invoke()` 실행 시, `Context`에 지정된 `user_id`에 해당하는 정보가 `Store`에서 검색되어 답변에 포함됨을 확인.
## Long-term Memory (계속) - 에이전트 객체 실행 결과
- `agent.invoke()` 실행 결과, `user_id="user_001"`과 `app_name="personal_assistant"`에 해당하는 `Store` 정보가 성공적으로 반영되어 응답에 포함됨.
    - **응답 예시**: "다음 정보가 현재 기억되고 있습니다: 선호하는 음료는 커피보다 차를 선호하고, 아침 6시에 일어납니다. 그림 (회화 작품)을 좋아하며, 빈센트 반 고흐의 작품을 특히 좋아한다."
- 만약 `Context`의 `user_id`나 `app_name`을 변경하여 `agent.invoke()`를 실행하면, 해당 새로운 `Context`에 저장된 정보가 조회될 것이다.
### Long-term Memory (계속) - 에이전트 객체 실행 결과 (계속)
- `user_id`를 `user_002`로 변경 후 에이전트 실행.
- `Store`에 해당 `namespace`가 없으므로, 에이전트는 "대화에서 알고 있는 정보는 아무것도 없습니다"라고 응답.
- Store에 정보가 없는 경우, 에이전트는 저장된 정보를 활용하지 못함.

```ascii
Store (user_002 정보 없음) --> 에이전트 --> "아는 정보 없음" 응답
```
- **Tool 기반 장기 메모리 관리**
### Tool 기반 장기 메모리 관리
- `Store`를 Tool과 연결하여 장기 메모리를 관리하는 방법 학습.
- Tool을 호출할 때마다 `Store`에 정보를 저장하고, 필요할 때 검색하여 활용.
- **예시**: 사용자 선호도 학습 및 활용 Tool.
### Tool 기반 장기 메모리 관리 - 선호도 학습 Tool
- 사용자 선호도 학습 Tool: 사용자에게 영화 추천 시 선호 장르, 배우, 감독 등을 학습하는 Tool.
- Tool 호출 시, 사용자 선호도 정보를 `Store`에 저장.
- **선호도 학습 Tool** 작동 방식:

    1.  사용자에게 영화 추천 후, 선호도 질문. 예: "액션 영화 좋아하세요?", "배우 OOO 좋아하세요?"
    2.  사용자 답변을 `Store`에 저장.
    3.  다음 영화 추천 시, `Store`에 저장된 선호도 정보를 활용.
- **장점**: 사용자에게 더욱 개인화된 영화 추천 제공 가능.
### Tool 기반 장기 메모리 관리 - 선호도 학습 Tool (계속)
- 선호도 학습 Tool 예시:

```python
from langchain.tools import tool

@tool
def update_user_preferences(preferences: str) -> str:
    """사용자의 선호도를 업데이트합니다."""
    # Store에 선호도 정보 저장
    store.put(namespace, "user_preferences", {"preferences": preferences})
    return "선호도가 업데이트되었습니다."
```

    - 위 코드에서 `@tool` 데코레이터를 사용하여 `update_user_preferences` 함수를 Tool로 등록.
    - `preferences` 파라미터를 통해 사용자 선호도 정보를 입력받음.
    - `store.put()` 메서드를 사용하여 `Store`에 사용자 선호도 정보 저장.
    - Tool 사용 후, "선호도가 업데이트되었습니다." 메시지 반환.
### Tool 기반 장기 메모리 관리 - 선호도 학습 Tool (계속)
- `update_user_preferences` Tool 사용 예시:
    - 사용자: "액션 영화 좋아해요."
    - 에이전트: `update_user_preferences(preferences="액션 영화")` 호출.
    - `Store`에 사용자 선호도 저장.
- 다음 추천 시, `Store`에서 사용자 선호도 정보를 검색하여 활용. 예: "액션 영화 좋아하시니, 이 영화 어떠세요?"
- 에이전트는 `Store`에 저장된 사용자 선호도 정보를 활용하여 더욱 개인화된 추천 제공 가능.
### Tool 기반 장기 메모리 관리 - 선호도 학습 Tool (계속)
- 사용자 선호도 정보를 `Store`에 저장하는 과정:
    - `update_user_preferences` Tool을 호출하여 `store.put()` 메서드 사용.
    - `store.put(namespace, "user_preferences", {"preferences": preferences})`
    - 위 코드에서 `namespace`는 사용자 ID와 애플리케이션 컨텍스트를 담고 있는 튜플.
    - `"user_preferences"`는 `key` (파일 이름).
    - `{"preferences": preferences}`는 저장할 실제 사용자 선호도 정보.
### Tool 기반 장기 메모리 관리 - 선호도 학습 Tool (계속)
- 선호도 학습 Tool을 통해 사용자 선호도 정보를 `Store`에 저장.
- 다음 추천 시, `Store`에서 사용자 선호도 정보를 검색하여 활용.
- 검색 방법:
    - `store.search()` 메서드 사용.
    - `namespace`를 사용하여 해당 사용자의 선호도 정보 검색.
    - 검색된 정보를 바탕으로 사용자에게 맞는 영화 추천.
### Tool 기반 장기 메모리 관리 - 사용자 정보 활용
- 1.  선호도 학습 Tool을 통해 사용자 선호도 정보를 `Store`에 저장.
- 2.  `wrap_model_call` 미들웨어를 사용하여 모델 호출 직전에 `Store`에서 사용자 선호도 정보를 검색.
- 3.  검색된 정보를 바탕으로 시스템 프롬프트를 수정하여 모델에게 전달.
- 4.  모델은 사용자 선호도 정보를 활용하여 영화 추천.
### Tool 기반 장기 메모리 관리 - 전체 흐름
- 사용자 선호도 학습 Tool을 통해 `Store`에 정보 저장.
- 다음 추천 시, `wrap_model_call` 미들웨어를 통해 `Store`에서 정보 검색.
- 검색된 정보를 바탕으로 시스템 프롬프트 수정.
- 모델은 수정된 시스템 프롬프트를 활용하여 영화 추천.
- Tool과 `wrap_model_call` 미들웨어를 함께 사용하여 장기 메모리를 활용하는 에이전트 구현 가능.
### Tool 기반 장기 메모리 관리 - 에이전트 구현
- 다음 단계:

    1.  선호도 학습 Tool 구현.
    2.  `wrap_model_call` 미들웨어 구현.
    3.  에이전트 객체 생성 및 실행.
- Tool과 `wrap_model_call` 미들웨어를 함께 사용하면, 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공할 수 있다.
### Tool 기반 장기 메모리 관리 - 정리
- 사용자 선호도 학습 Tool을 구현하여 `Store`에 저장.
- `wrap_model_call` 미들웨어를 사용하여 `Store`에서 사용자 선호도 정보를 검색.
- 검색된 정보를 바탕으로 시스템 프롬프트를 수정하여 모델에게 전달.
- 모델은 사용자 선호도 정보를 활용하여 영화 추천.
- Tool과 `wrap_model_call` 미들웨어를 함께 사용하여 장기 메모리를 활용하는 에이전트 구현.
### Custom Tool
- 사용자 정의 Tool 만들기.
- 랭체인 Tool은 에이전트가 외부 API 또는 서비스와 상호 작용할 수 있도록 하는 기능.
- 사용자 정의 Tool을 통해 에이전트의 활용 범위 확장 가능.
- Tool 종류:
    - 검색 Tool: Google Search API를 사용하여 웹 검색.
    - 계산 Tool: 계산기 API를 사용하여 수학 계산.
    - 날씨 Tool: 날씨 API를 사용하여 날씨 정보 제공.
    - 사용자 정의 Tool: 특정 작업 수행.
### Custom Tool (계속)
- 랭체인 Tool은 에이전트가 외부 API 또는 서비스와 상호 작용할 수 있도록 하는 기능.
- 사용자 정의 Tool을 통해 에이전트의 활용 범위 확장 가능.
- Tool 종류:
    - 검색 Tool: Google Search API를 사용하여 웹 검색.
    - 계산 Tool: 계산기 API를 사용하여 수학 계산.
    - 날씨 Tool: 날씨 API를 사용하여 날씨 정보 제공.
    - 사용자 정의 Tool: 특정 작업 수행. (예: DB 조회, 외부 API 호출 등)
- Tool은 에이전트가 외부 세계와 상호 작용할 수 있도록 하는 **인터페이스** 역할.
### Custom Tool (계속)
- Tool은 에이전트가 외부 세계와 상호 작용할 수 있도록 하는 **인터페이스** 역할.
- Tool을 통해 에이전트는 단순한 텍스트 생성 넘어 다양한 작업 수행 가능.
- **랭체인 Tool** 종류:
    - **Built-in Tool**: 랭체인에서 기본 제공.
    - **Custom Tool**: 사용자 정의.
- 랭체인에서 제공하는 Tool 외에, 특정 작업 수행을 위한 사용자 정의 Tool 제작 가능.
### Custom Tool (계속) - Custom Tool 생성 방법
- Custom Tool 생성 방법 2가지:

    1.  `@tool` 데코레이터 사용.
    2.  `Tool` 클래스 상속.
- `@tool` 데코레이터: 간단한 Tool 생성에 적합.
- `Tool` 클래스 상속: 복잡한 Tool 생성에 적합.
- Custom Tool 생성 시, Tool의 이름, 설명, 실행 로직 정의 필요.
- Custom Tool은 에이전트에게 특정 작업을 수행할 수 있는 **능력** 부여.
### Custom Tool (계속) - @tool 데코레이터 사용
- `@tool` 데코레이터 사용:
    - 간단한 Tool 생성에 적합.
    - 함수 위에 `@tool` 데코레이터 추가.
    - 함수 설명 작성 (docstring).
    - 에이전트는 함수 설명을 기반으로 Tool 사용.
- `@tool` 데코레이터 사용 예시:

```python
from langchain.tools import tool

@tool
def get_current_time() -> str:
    """현재 시간을 YYYY-MM-DD HH:MM:SS 형식으로 반환합니다."""
    now = datetime.datetime.now()
    return now.strftime("%Y-%m-%d %H:%M:%S")
```

    - 위 코드에서 `@tool` 데코레이터를 사용하여 `get_current_time` 함수를 Tool로 등록.
    - 함수 설명 (docstring)은 에이전트가 Tool 사용 방법을 이해하는 데 도움.
### Custom Tool (계속) - Tool 클래스 상속
- `Tool` 클래스 상속:
    - 복잡한 Tool 생성에 적합.
    - `Tool` 클래스를 상속받아 새로운 클래스 생성.
    - `name`, `description`, `_run` 메서드 정의.
- `Tool` 클래스 상속 예시:

```python
from langchain.tools import Tool

class SearchTool(Tool):
    name = "search"
    description = "검색 엔진을 사용하여 정보를 검색합니다."

    def _run(self, query: str) -> str:
        # 검색 로직 구현
        return search_results
```

    - 위 코드에서 `Tool` 클래스를 상속받아 `SearchTool` 클래스 생성.
    - `name`은 Tool 이름, `description`은 Tool 설명, `_run`은 Tool 실행 로직.
### Custom Tool (계속) - @tool 데코레이터 vs Tool 클래스 상속

| 특징 | @tool 데코레이터 | Tool 클래스 상속 |
| --- | --- | --- |
| 복잡도 | 간단한 Tool | 복잡한 Tool |
| 코드량 | 적음 | 많음 |
| 유연성 | 낮음 | 높음 |
| 사용 방법 | 함수 위에 데코레이터 추가 | Tool 클래스 상속 및 메서드 구현 |
| 적합한 경우 | 간단한 기능 제공 | 외부 API 연동, 복잡한 로직 구현 |
- `@tool` 데코레이터: 간단한 기능 제공, 코드량 적음, 유연성 낮음.
- `Tool` 클래스 상속: 외부 API 연동, 복잡한 로직 구현, 코드량 많음, 유연성 높음.
### Custom Tool (계속) - Tool 활용 예시
- Tool 활용 예시:
    - 에이전트가 사용자에게 현재 날씨 정보 제공.
    - 에이전트는 날씨 API를 호출하여 날씨 정보 획득.
    - 에이전트는 획득한 날씨 정보를 사용자에게 전달.
- Tool은 에이전트가 외부 정보를 활용하여 더욱 유용한 답변 제공하도록 함.
- Tool은 에이전트의 **능력**을 확장하는 중요한 요소.
### Custom Tool (계속) - 요약
- Custom Tool은 에이전트의 활용 범위 확장.
- Custom Tool 생성 방법: `@tool` 데코레이터, `Tool` 클래스 상속.
- `@tool` 데코레이터: 간단한 Tool 생성에 적합.
- `Tool` 클래스 상속: 복잡한 Tool 생성에 적합.
- Custom Tool은 에이전트에게 특정 작업을 수행할 수 있는 **능력** 부여.
### Long-term Memory (계속) - 에이전트 객체 실행 결과 검증
- 에이전트가 `Store`에 저장된 정보를 활용하는지 확인한다.
- `user_001`로 설정 후 질문: "나에 대해 알고 있는 정보 알려줘"
- 응답 예시: "선호하는 음료는 커피보다 차, 아침 6시에 기상, 그림(회화 작품)을 좋아하며 빈센트 반 고흐의 작품을 특히 좋아한다"
- `user_002`로 변경 후 동일 질문 시, 저장된 정보가 없으므로 에이전트는 모른다고 응답한다.
- **Store**, **Context**, **Middleware** 연동 확인.
### Tool 기반 장기 메모리 관리 (계속) - 한계점
- 에이전트 개발자가 `.put()` 메서드로 직접 메모리 저장.
- 사용자 증가 시 모든 사용자의 대화/요청을 개발자가 직접 저장해야 하는 문제 발생.
- 사용자 선호가 변경되어도 즉각 반영 어려움.
- 사용자 선호 자동 업데이트 기능 부재.
- 규모 확장성(Scalability)에 제약.
- 해결책:
    - **외부 데이터베이스** 연동.
    - Tool이 자동으로 사용자 선호 학습 및 업데이트.
    - 사용자 선호 변경 즉시 반영.
- **피드백 루프** 자동화 필요.
### Tool 기반 장기 메모리 관리 (계속) - 한계점 및 해결책
- 개발자가 직접 `.put()`으로 메모리 저장 시, 사용자 증가에 따른 개발자 부담 증가.
- 사용자 선호도 변경 즉시 반영 불가.
- 규모 확장성 제한.
- 해결책:
    - 외부 **DB 연동**.
    - Tool 기반 자동 사용자 선호 학습 및 업데이트.
    - 사용자 선호 변경 즉시 반영.
    - **피드백 루프 자동화**.
### Tool 기반 장기 메모리 관리 (계속) - 자동화
- **`search`** 메서드를 툴로 만들어 자동화한다.
- 요청(request) -> 모델(Model) 호출 -> 응답(result) 과정 자동화.
- Tool은 에이전트의 강력한 도구.
- 에이전트는 요청에 따라 모델을 호출하고 응답 생성.
### Tool 기반 장기 메모리 관리 (계속) - 자동화
- `search` 메서드를 **툴**로 만들어 자동화한다.
- 요청(request) -> 모델(Model) 호출 -> 응답(result) 과정 자동화.
- Tool은 에이전트의 강력한 도구.
- 에이전트는 요청에 따라 모델을 호출하고 응답 생성.
## Tool 기반 장기 메모리 관리 (계속)
- 에이전트가 답변을 내놓는 과정에서 특정 정보(예: 사용자 선호)를 **Store**에 저장해야겠다고 판단하면, 직접 `Tool`을 호출하여 `put` 메서드를 사용해 장기 메모리를 저장한다.
- 이때 저장할 정보(팩트)도 개발자가 직접 작성하는 것이 아니라, `Model` 스스로 판단하여 딕셔너리 형태로 작성하도록 한다.
- 즉, `Tool` 호출을 통해 장기 메모리 관리 과정이 **자동화**된다.
### Tool 기반 장기 메모리 관리 (계속)
- 모델이 **Store**에 저장해야 한다고 판단하면, 직접 `Tool`을 호출해 `put` 메서드로 장기 메모리 저장.
- 저장할 정보도 개발자가 아닌 `Model` 스스로 판단, 딕셔너리 형태로 작성.
- `Tool` 호출을 통해 장기 메모리 관리 과정이 **자동화**.
- 모델이 추론 결과 바로 답변하지 않고 **Store** 정보를 조회해야 한다고 판단하면, `search()` **Tool**을 호출한다.
- `search()` 메서드로 조회 후 결과에 따라 답변 생성.
- 사용자 증가 시, 모든 요청을 개발자가 직접 처리할 필요 없이 자동화 가능.

\`\`\`
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환
- `search` 메서드를 **툴**로 만들어 자동화한다.
- 요청(request) -> 모델(Model) 호출 -> 응답(result) 과정 자동화.
- Tool은 에이전트의 강력한 도구.
- 에이전트는 요청에 따라 모델을 호출하고 응답 생성.
- 장기 메모리 관리 주체를 개발자에서 AI 모델로 전환.
- 서비스 중 일어나는 대화/요청을 사람이 직접 **Store**에 저장/관리하기는 어렵기 때문.
### Tool 기반 장기 메모리 관리 (계속)
- 에이전트 개발자 -> **AI 전환**: 서비스 중 일어나는 대화를 사람이 직접 `Store`에 저장하기 어려움.
- **기억 관리** 행위 자체를 AI의 지적 능력으로 넘겨, AI가 알아서 기억 관리.
- `put()` 메서드로 저장할 정보 구조 정의 필요.
    - `LLM`이 추출할 사용자 정보 구조 정의.

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `personal_information`: 개인 정보.
- `preference`: 선호도.
- `TypedDict`를 사용하여 `put()` 메서드에 넣을 딕셔너리 구조 정의.
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환 (계속)
- `put()` 메서드에 넣을 딕셔너리 구조 정의 시, 각 키에 대한 데이터 타입 지정 필요. 예:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- 위 코드에서 `personal_information`과 `preference`는 문자열(`str`) 타입으로 지정됨.
- `TypedDict`를 활용하여 `put()` 메서드에 전달할 딕셔너리의 스키마 정의. 모델이 Tool 호출 시, 스키마 기반으로 정보 추출 및 구조화.  모델이 Tool 호출 시, 스키마 기반 정보 추출 및 구조화.
### Tool 기반 장기 메모리 관리 (계속) - LLM 추출 정보 구조 정의
- `LLM`이 추출할 사용자 정보 구조 정의 필요.
- 저장할 정보 구조 정의: `TypedDict` 사용.
- `personal_information`: 개인 정보 (str 타입).
- `preference`: 선호도 (str 타입).
- 예시:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `LLM`이 Tool 호출 시 전달할 정보의 데이터 구조 정의.
# Tool 기반 메모리 관리 (계속)
- 사용자 정보 조회 Tool 정의.
    - `@tool` 데코레이터 사용, `get_user_info(runtime)` 함수 생성.
    - `runtime`을 입력으로 받아 사용자 정보 조회.
    - `runtime`에 **Context**와 **Store** 정보 저장.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `memories = runtime.store.search((user_id, app))`로 사용자 메모리 검색.
    - 메모리 없으면 "기록된 정보 없음" 반환.
    - 메모리 있으면, **UserInfo** 구조 기반으로 개인 정보/선호도 추출.
    - 추출된 정보 문자열로 변환 후 반환.

```python
@tool
def get_user_info(runtime):
    """현재 사용자의 정보 조회(시스템 내부용 툴)"""
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    memories = runtime.store.search((user_id, app))
    if not memories:
        return "기록된 정보 없음"
    results = []
    for item in memories:
        data = item.value
        if "personal_information" in data:
            results.append(f"개인정보: {data['personal_information']}")
        if "preference" in data:
            results.append(f"선호도: {data['preference']}")
    return "\n".join(results)
```
- `if not memories:` 메모리 없을 시 “기록된 정보 없음” 반환.
- 지정 데이터 구조(`UserInfo`)에 맞춰 데이터 필드 확인.
- 사용 가능한 키 사용, 문자열 변환.
- 개인 정보, 선호도 문자열 추가 후 반환.
- 사용자 ID, 앱 이름으로 네임스페이스 내 모든 메모리 검색.
- 획득한 사용자 정보를 바탕으로 문자열 생성, 반환.
- `runtime`에서 사용자 ID, 앱 이름 획득 후 메모리 검색.
- `search()` 결과를 바탕으로 사용자 정보를 문자열로 반환하는 Tool 구현.
- 지정 데이터 구조(User Info)에 맞춰 데이터 필드 확인. 사용 가능한 키 사용, 문자열 변환.
- `get_user_info` Tool을 통해 사용자 정보를 조회할 수 있다. 사용자 ID와 앱 이름을 기반으로 네임스페이스에서 메모리를 검색하고, 검색된 정보를 문자열 형태로 반환한다.
- Tool 기반 메모리 관리 자동화.
- 서비스 운영 중 발생하는 사용자 데이터 적재를 자동화하는 것이 목표. 사람이 직접 데이터를 넣는 것이 아니라, 에이전트가 데이터를 적재하도록 한다.
- 1단계: 사용자 정보 저장 Tool 정의.
- 2단계: 사용자 정보 저장 Tool을 호출하는 에이전트 구현.
### Tool 기반 장기 메모리 관리 (계속) - 사용자 정보 조회 Tool 정의 (계속)
- 획득한 정보를 바탕으로 **새로운** `request` 객체 생성 후 모델에 전달.
- 1단계: 런타임 컨텍스트에서 `user_id`와 `app_name`을 가져와 namespace 구성.
- 2단계: Store에서 해당 namespace의 메모리 검색.
- 3단계: 검색된 메모리가 있다면 추출된 사실들을 시스템 메시지에 추가하여 요청을 오버라이드.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드, 이를 바탕으로 프롬프트를 동적으로 구성한다.
- 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공한다.
- 장기 메모리 관리 주체를 개발자에서 AI 모델로 전환한다.
- 서비스 중 일어나는 대화/요청을 사람이 직접 **Store**에 저장/관리하기는 어렵기 때문.
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환 (계속)
- 에이전트 개발자 -> **AI 전환**: 서비스 중 일어나는 대화를 사람이 직접 `Store`에 저장하기 어려움.
- **기억 관리** 행위 자체를 AI의 지적 능력으로 넘겨, AI가 알아서 기억 관리.
- `put()` 메서드로 저장할 정보 구조 정의 필요.
    - `LLM`이 추출할 사용자 정보 구조 정의.

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `personal_information`: 개인 정보.
- `preference`: 선호도.
- `TypedDict`를 사용하여 `put()` 메서드에 넣을 딕셔너리 구조 정의.
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환 (계속)
- `put()` 메서드에 넣을 딕셔너리 구조 정의 시, 각 키에 대한 데이터 타입 지정 필요. 예:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- 위 코드에서 `personal_information`과 `preference`는 문자열(`str`) 타입으로 지정됨.
- `TypedDict`를 활용하여 `put()` 메서드에 전달할 딕셔너리의 스키마 정의. 모델이 Tool 호출 시, 스키마 기반으로 정보 추출 및 구조화.  모델이 Tool 호출 시, 스키마 기반 정보 추출 및 구조화.
### Tool 기반 장기 메모리 관리 (계속) - LLM 추출 정보 구조 정의
- `LLM`이 추출할 사용자 정보 구조 정의 필요.
- 저장할 정보 구조 정의: `TypedDict` 사용.
- `personal_information`: 개인 정보 (str 타입).
- `preference`: 선호도 (str 타입).
- 예시:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `LLM`이 Tool 호출 시 전달할 정보의 데이터 구조 정의.
### Tool 기반 메모리 관리 (계속)
- 사용자 정보 조회 Tool 정의.
    - `@tool` 데코레이터 사용, `get_user_info(runtime)` 함수 생성.
    - `runtime`을 입력으로 받아 사용자 정보 조회.
    - `runtime`에 **Context**와 **Store** 정보 저장.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `memories = runtime.store.search((user_id, app))`로 사용자 메모리 검색.
    - 메모리 없으면 "기록된 정보 없음" 반환.
    - 메모리 있으면, **UserInfo** 구조 기반으로 개인 정보/선호도 추출.
    - 추출된 정보 문자열로 변환 후 반환.

```python
@tool
def get_user_info(runtime):
    """현재 사용자의 정보 조회(시스템 내부용 툴)"""
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    memories = runtime.store.search((user_id, app))
    if not memories:
        return "기록된 정보 없음"
    results = []
    for item in memories:
        data = item.value
        if "personal_information" in data:
            results.append(f"개인정보: {data['personal_information']}")
        if "preference" in data:
            results.append(f"선호도: {data['preference']}")
    return "\n".join(results)
```
- `if not memories:` 메모리 없을 시 “기록된 정보 없음” 반환.
- 지정 데이터 구조(`UserInfo`)에 맞춰 데이터 필드 확인.
- 사용 가능한 키 사용, 문자열 변환.
- 개인 정보, 선호도 문자열 추가 후 반환.
- 사용자 ID, 앱 이름으로 네임스페이스 내 모든 메모리 검색.
- 획득한 사용자 정보를 바탕으로 문자열 생성, 반환.
- `runtime`에서 사용자 ID, 앱 이름 획득 후 메모리 검색.
- `search()` 결과를 바탕으로 사용자 정보를 문자열로 반환하는 Tool 구현.
- 지정 데이터 구조(User Info)에 맞춰 데이터 필드 확인. 사용 가능한 키 사용, 문자열 변환.
- `get_user_info` Tool을 통해 사용자 정보를 조회할 수 있다. 사용자 ID와 앱 이름을 기반으로 네임스페이스에서 메모리를 검색하고, 검색된 정보를 문자열 형태로 반환한다.
- Tool 기반 메모리 관리 자동화.
- 서비스 운영 중 발생하는 사용자 데이터 적재를 자동화하는 것이 목표. 사람이 직접 데이터를 넣는 것이 아니라, 에이전트가 데이터를 적재하도록 한다.
- 1단계: 사용자 정보 저장 Tool 정의.
- 2단계: 사용자 정보 저장 Tool을 호출하는 에이전트 구현.

![05:42:50](hover-notes-images/screenshot-01KJ2B2QZVE23GGV00NYT1NGQP.png)
[05:42:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20570.609092s)
### Tool 기반 메모리 관리 (계속) - 사용자 정보 조회 Tool 정의 (계속)
- 획득한 정보를 바탕으로 **새로운** `request` 객체 생성 후 모델에 전달.
- 1단계: 런타임 컨텍스트에서 `user_id`와 `app_name`을 가져와 namespace 구성.
- 2단계: Store에서 해당 namespace의 메모리 검색.
- 3단계: 검색된 메모리가 있다면 추출된 사실들을 시스템 메시지에 추가하여 요청을 오버라이드.
- 랩 스타일 훅을 사용하여 모델 호출 직전에 컨텍스트 정보를 로드, 이를 바탕으로 프롬프트를 동적으로 구성한다.
- 에이전트는 과거 대화 기록 및 사용자 정보를 바탕으로 더욱 맥락에 맞는 답변을 제공한다.
- 장기 메모리 관리 주체를 개발자에서 AI 모델로 전환한다.
- 서비스 중 일어나는 대화/요청을 사람이 직접 **Store**에 저장/관리하기는 어렵기 때문.
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환 (계속)
- 에이전트 개발자 -> **AI 전환**: 서비스 중 일어나는 대화를 사람이 직접 `Store`에 저장하기 어려움.
- **기억 관리** 행위 자체를 AI의 지적 능력으로 넘겨, AI가 알아서 기억 관리.
- `put()` 메서드로 저장할 정보 구조 정의 필요.
    - `LLM`이 추출할 사용자 정보 구조 정의.

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `personal_information`: 개인 정보.
- `preference`: 선호도.
- `TypedDict`를 사용하여 `put()` 메서드에 넣을 딕셔너리 구조 정의.
### Tool 기반 장기 메모리 관리 (계속) - 자동화 및 AI 전환 (계속)
- `put()` 메서드에 넣을 딕셔너리 구조 정의 시, 각 키에 대한 데이터 타입 지정 필요. 예:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- 위 코드에서 `personal_information`과 `preference`는 문자열(`str`) 타입으로 지정됨.
- `TypedDict`를 활용하여 `put()` 메서드에 전달할 딕셔너리의 스키마 정의. 모델이 Tool 호출 시, 스키마 기반으로 정보 추출 및 구조화.  모델이 Tool 호출 시, 스키마 기반 정보 추출 및 구조화.
### Tool 기반 장기 메모리 관리 (계속) - LLM 추출 정보 구조 정의
- `LLM`이 추출할 사용자 정보 구조 정의 필요.
- 저장할 정보 구조 정의: `TypedDict` 사용.
- `personal_information`: 개인 정보 (str 타입).
- `preference`: 선호도 (str 타입).
- 예시:

```python
from typing import TypedDict

class UserInfo(TypedDict):
    personal_information: str
    preference: str
```
- `LLM`이 Tool 호출 시 전달할 정보의 데이터 구조 정의.
### Tool 기반 메모리 관리 (계속)
- 사용자 정보 조회 Tool 정의.
    - `@tool` 데코레이터 사용, `get_user_info(runtime)` 함수 생성.
    - `runtime`을 입력으로 받아 사용자 정보 조회.
    - `runtime`에 **Context**와 **Store** 정보 저장.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `memories = runtime.store.search((user_id, app))`로 사용자 메모리 검색.
    - 메모리 없으면 "기록된 정보 없음" 반환.
    - 메모리 있으면, **UserInfo** 구조 기반으로 개인 정보/선호도 추출.
    - 추출된 정보 문자열로 변환 후 반환.

```python
@tool
def get_user_info(runtime):
    """현재 사용자의 정보 조회(시스템 내부용 툴)"""
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    memories = runtime.store.search((user_id, app))
    if not memories:
        return "기록된 정보 없음"
    results = []
    for item in memories:
        data = item.value
        if "personal_information" in data:
            results.append(f"개인정보: {data['personal_information']}")
        if "preference" in data:
            results.append(f"선호도: {data['preference']}")
    return "\n".join(results)
```
- `if not memories:` 메모리 없을 시 “기록된 정보 없음” 반환.
- 지정 데이터 구조(`UserInfo`)에 맞춰 데이터 필드 확인.
- 사용 가능한 키 사용, 문자열 변환.
- 개인 정보, 선호도 문자열 추가 후 반환.
- 사용자 ID, 앱 이름으로 네임스페이스 내 모든 메모리 검색.
- 획득한 사용자 정보를 바탕으로 문자열 생성, 반환.
- `runtime`에서 사용자 ID, 앱 이름 획득 후 메모리 검색.
- `search()` 결과를 바탕으로 사용자 정보를 문자열로 반환하는 Tool 구현.
- 지정 데이터 구조(User Info)에 맞춰 데이터 필드 확인. 사용 가능한 키 사용, 문자열 변환.
- `get_user_info` Tool을 통해 사용자 정보를 조회할 수 있다. 사용자 ID와 앱 이름을 기반으로 네임스페이스에서 메모리를 검색하고, 검색된 정보를 문자열 형태로 반환한다.
- Tool 기반 메모리 관리 자동화.
- 서비스 운영 중 발생하는 사용자 데이터 적재를 자동화하는 것이 목표. 사람이 직접 데이터를 넣는 것이 아니라, 에이전트가 데이터를 적재하도록 한다.
- 1단계: 사용자 정보 저장 Tool 정의.
- 2단계: 사용자 정보 저장 Tool을 호출하는 에이전트 구현.

![05:43:30](hover-notes-images/screenshot-01KJ2B3R7EFFQTGTXV766YQM97.png)
[05:43:30](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20610.21932s)
# Tool 기반 메모리 관리 (계속)
- 사용자 정보 저장 Tool 정의.
    - `@tool` 데코레이터 사용, `save_user_info(user_info, runtime)` 함수 생성.
    - `user_info`: 저장할 사용자 정보, `runtime`: 실행 환경.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `memory_key = str(uuid.uuid4())`로 고유한 메모리 키 생성 (UUID 활용).
    - `store.put(namespace, memory_key, user_info)`로 사용자 정보를 Store에 저장.
    - 저장 성공 메시지 반환: `f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"`

```python
import uuid
from langchain.tools import tool

@tool
def save_user_info(user_info: UserInfo, runtime) -> str:
    """사용자의 정보를 저장하거나 업데이트합니다."""
    # 1. 실행 컨텍스트에서 user_id 가져오기
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    store = runtime.store

    # 2. Store에 데이터 저장 (put(namespace, key, value))
    memory_key = str(uuid.uuid4())
    store.put((user_id, app), memory_key, user_info)
    return f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"
```
- `uuid.uuid4()`: Store의 key를 매번 다르게 지정하기 위해 사용. 고유한 문자열 생성.
- `save_user_info` Tool은 사용자 정보를 저장하거나 업데이트하는 데 사용된다. 사용자 ID, 앱 이름, 사용자 정보를 입력받아 Store에 저장하고, 저장 성공 메시지를 반환한다.
- 사용자 정보 저장 Tool 정의 후, 에이전트가 Tool을 호출하도록 구현해야 한다.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의 (계속)
- 사용자 정보 저장 Tool은 `uuid`를 사용하여 Store의 key를 매번 다르게 지정한다.
- `save_user_info` Tool은 사용자 정보를 저장하거나 업데이트하는 데 사용된다.
- 사용자 ID, 앱 이름, 사용자 정보를 입력받아 Store에 저장하고, 저장 성공 메시지 반환.
### Tool 기반 메모리 관리 (계속) - 에이전트 구현 및 Tool 연결
- 에이전트가 사용자 정보 저장 Tool을 호출하도록 구현한다.
- 사용자 정보 저장 Tool(`save_user_info`)과 사용자 정보 조회 Tool(`get_user_info`)을 에이전트에 연결한다.
- 에이전트가 사용자 정보를 저장하고 조회할 수 있도록 Tool을 연결한다.  `tools=[save_user_info, get_user_info]`
- 사용자 발화 기반으로 저장, 조회 툴을 호출하는 에이전트를 만든다.
### Tool 기반 메모리 관리 (계속) - 에이전트 구현 및 Tool 연결
- 코드는 다음과 같다.

```python
from langchain.agents import create_agent

agent = create_agent(
    model=model,
    tools=[save_user_info, get_user_info],
    context_schema=Context,
    store=store,
    middleware=[]
)
```
- 에이전트 객체 생성 시, `tools` 파라미터에 `save_user_info`와 `get_user_info` Tool을 리스트 형태로 전달하여 에이전트에 연결한다.
- 이렇게 하면 에이전트는 사용자 발화에 따라 필요한 Tool을 호출하여 사용자 정보를 저장하거나 조회할 수 있다.
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 실행 및 테스트
- 에이전트 객체 실행 및 테스트:
    - 사용자 발화 예시:

        -
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의
- `Store`의 key를 매번 다르게 지정하기 위해 `uuid` 활용.
- `save_user_info` Tool 정의:
    - `@tool` 데코레이터 사용.
    - `runtime`을 입력으로 받음.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `store = runtime.store`로 Store 객체 획득.
    - `memory_key = str(uuid.uuid4())`로 고유한 `key` 생성 (UUID 활용).
    - `store.put(user_id, app, memory_key, user_info)`로 사용자 정보 저장.
    - f"정보가 안전하게 저장되었습니다. (ID: `{memory_key}`)" 반환.

```python
import uuid

@tool
def save_user_info(user_info: UserInfo, runtime) -> str:
    """사용자의 정보를 저장하거나 업데이트"""
    # 1. 실행 컨텍스트에서 user_id 가져오기
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    store = runtime.store

    # 2. Store에 데이터 저장 (put namespace, key, value)
    memory_key = str(uuid.uuid4())
    store.put(user_id, app, memory_key, user_info)
    return f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"
```
- `UUID` (Universally Unique Identifier): 128비트 고유 식별자 생성.
- `import uuid`: `uuid` 모듈 임포트.
- `uuid.uuid4()`: 랜덤 UUID 생성.
- `str(uuid.uuid4())`: 생성된 UUID를 문자열로 변환.
- `save_user_info` Tool은 사용자 정보를 런타임 컨텍스트에서 가져와 Store에 저장하고, 저장된 정보의 ID를 반환한다.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의 (계속)
- `store.put()` 메서드 인자:
    - `namespace` 대신 `user_id`와 `app`을 개별 인자로 전달.
    - `key`는 `memory_key` (UUID).
    - `value`는 저장할 사용자 정보인 `user_info`.
- 고유한 `key` 생성을 위해 `uuid` 활용 (중복 방지).
- 사용자 정보를 안전하게 저장하고, 저장된 정보의 ID를 반환하는 Tool.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 실행
- 1단계: `save_user_info` Tool을 에이전트에 연결.
- 2단계: 에이전트 실행, 사용자 정보 저장 요청.
- 3단계: 에이전트는 `save_user_info` Tool을 호출하여 사용자 정보 저장.
- 4단계: Tool은 사용자 정보를 `Store`에 저장하고, 저장된 정보의 ID를 반환.
- 5단계: 에이전트는 사용자에게 저장 결과를 알림.
### Tool 기반 메모리 관리 (계속) - Tool 연결 및 실행 예시
- 1단계: Tool 정의.
- 2단계: Tool을 에이전트에 연결.
- 3단계: 에이전트 실행, Tool 호출.
- Tool 연결 코드: (tools에 추가)\`\`\`python

 tools = [get\_user\_info, save\_user\_info]

```javascript
- 사용자 질문 예시:
```
# Tool 기반 메모리 관리 (계속)
- 사용자 정보 저장 Tool 정의
    - `@tool` 데코레이터 사용, `save_user_info(user_info, runtime)` 함수 생성.
    - `user_info`: 저장할 사용자 정보, `runtime`: 실행 환경.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `memory_key = str(uuid.uuid4())`로 고유한 메모리 키 생성 (UUID 활용).
    - `store.put(namespace, memory_key, user_info)`로 사용자 정보를 Store에 저장.
    - 저장 성공 메시지 반환: `f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"`

```python
import uuid
from langchain.tools import tool

@tool
def save_user_info(user_info: UserInfo, runtime) -> str:
    """사용자의 정보를 저장하거나 업데이트합니다."""
    # 1. 실행 컨텍스트에서 user_id 가져오기
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    store = runtime.store

    # 2. Store에 데이터 저장 (put(namespace, key, value))
    memory_key = str(uuid.uuid4())
    store.put((user_id, app), memory_key, user_info)
    return f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"
```
- `uuid.uuid4()`: Store의 key를 매번 다르게 지정하기 위해 사용. 고유한 문자열 생성.
- `save_user_info` Tool은 사용자 정보를 저장하거나 업데이트하는 데 사용된다. 사용자 ID, 앱 이름, 사용자 정보를 입력받아 Store에 저장하고, 저장 성공 메시지를 반환한다.
- 사용자 정보 저장 Tool 정의 후, 에이전트가 Tool을 호출하도록 구현해야 한다.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의 (계속)
- 사용자 정보 저장 Tool은 `uuid`를 사용하여 Store의 key를 매번 다르게 지정한다.
- `save_user_info` Tool은 사용자 정보를 저장하거나 업데이트하는 데 사용된다.
- 사용자 ID, 앱 이름, 사용자 정보를 입력받아 Store에 저장하고, 저장 성공 메시지 반환.
### Tool 기반 메모리 관리 (계속) - 에이전트 구현 및 Tool 연결
- 에이전트가 사용자 정보 저장 Tool을 호출하도록 구현한다.
- 사용자 정보 저장 Tool(`save_user_info`)과 사용자 정보 조회 Tool(`get_user_info`)을 에이전트에 연결한다.
- 에이전트가 사용자 정보를 저장하고 조회할 수 있도록 Tool을 연결한다.  `tools=[save_user_info, get_user_info]`
- 사용자 발화 기반으로 저장, 조회 툴을 호출하는 에이전트를 만든다.
### Tool 기반 메모리 관리 (계속) - 에이전트 구현 및 Tool 연결
- 코드는 다음과 같다.

```python
from langchain.agents import create_agent

agent = create_agent(
    model=model,
    tools=[save_user_info, get_user_info],
    context_schema=Context,
    store=store,
    middleware=[]
)
```
- 에이전트 객체 생성 시, `tools` 파라미터에 `save_user_info`와 `get_user_info` Tool을 리스트 형태로 전달하여 에이전트에 연결한다.
- 이렇게 하면 에이전트는 사용자 발화에 따라 필요한 Tool을 호출하여 사용자 정보를 저장하거나 조회할 수 있다.
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 실행 및 테스트
- 에이전트 객체 실행 및 테스트:
    - 사용자 발화 예시:

        -
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의
- `Store`의 key를 매번 다르게 지정하기 위해 `uuid` 활용.
- `save_user_info` Tool 정의:
    - `@tool` 데코레이터 사용.
    - `runtime`을 입력으로 받음.
    - `user_id = runtime.context.user_id`로 사용자 ID 획득.
    - `app = runtime.context.app_name`으로 앱 이름 획득.
    - `store = runtime.store`로 Store 객체 획득.
    - `memory_key = str(uuid.uuid4())`로 고유한 `key` 생성 (UUID 활용).
    - `store.put(user_id, app, memory_key, user_info)`로 사용자 정보 저장.
    - f"정보가 안전하게 저장되었습니다. (ID: `{memory_key}`)" 반환.

```python
import uuid

@tool
def save_user_info(user_info: UserInfo, runtime) -> str:
    """사용자의 정보를 저장하거나 업데이트"""
    # 1. 실행 컨텍스트에서 user_id 가져오기
    user_id = runtime.context.user_id
    app = runtime.context.app_name
    store = runtime.store

    # 2. Store에 데이터 저장 (put namespace, key, value)
    memory_key = str(uuid.uuid4())
    store.put(user_id, app, memory_key, user_info)
    return f"정보가 안전하게 저장되었습니다. (ID: {memory_key})"
```
- `UUID` (Universally Unique Identifier): 128비트 고유 식별자 생성.
- `import uuid`: `uuid` 모듈 임포트.
- `uuid.uuid4()`: 랜덤 UUID 생성.
- `str(uuid.uuid4())`: 생성된 UUID를 문자열로 변환.
- `save_user_info` Tool은 사용자 정보를 런타임 컨텍스트에서 가져와 Store에 저장하고, 저장된 정보의 ID를 반환한다.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 정의 (계속)
- `store.put()` 메서드 인자:
    - `namespace` 대신 `user_id`와 `app`을 개별 인자로 전달.
    - `key`는 `memory_key` (UUID).
    - `value`는 저장할 사용자 정보인 `user_info`.
- 고유한 `key` 생성을 위해 `uuid` 활용 (중복 방지).
- 사용자 정보를 안전하게 저장하고, 저장된 정보의 ID를 반환하는 Tool.
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 실행
- 1단계: `save_user_info` Tool을 에이전트에 연결.
- 2단계: 에이전트 실행, 사용자 정보 저장 요청.
- 3단계: 에이전트는 `save_user_info` Tool을 호출하여 사용자 정보 저장.
- 4단계: Tool은 사용자 정보를 `Store`에 저장하고, 저장된 정보의 ID를 반환.
- 5단계: 에이전트는 사용자에게 저장 결과를 알림.
### Tool 기반 메모리 관리 (계속) - Tool 연결 및 실행 예시
- 1단계: Tool 정의.
- 2단계: Tool을 에이전트에 연결.
- 3단계: 에이전트 실행, Tool 호출.
- Tool 연결 코드: (tools에 추가)\`\`\`python

 tools = [get\_user\_info, save\_user\_info]

```javascript
- 사용자 질문 예시:
```
### Tool 기반 메모리 관리 (계속) - 사용자 정보 저장 Tool 실행
- 1단계: `save_user_info` Tool을 에이전트에 연결.
- 2단계: 에이전트 실행, 사용자 정보 저장 요청.
- 3단계: 에이전트는 `save_user_info` Tool을 호출하여 사용자 정보 저장.
- 4단계: Tool은 사용자 정보를 `Store`에 저장하고, 저장된 정보의 ID를 반환.
- 5단계: 에이전트는 사용자에게 저장 결과를 알림.
### Tool 기반 메모리 관리 (계속) - Tool 연결 및 실행 예시
- 1단계: Tool 정의.
- 2단계: Tool을 에이전트에 연결.
- 3단계: 에이전트 실행, Tool 호출.
- Tool 연결 코드: (tools에 추가)

```python
tools = [get_user_info, save_user_info]
```
- 사용자 질문 예시:

```javascript
저에 대한 정보를 저장해 주세요. 개인 정보는 홍길동이고, 선호도는 액션 영화입니다.
```
- 에이전트 응답 예시:

```javascript
정보가 안전하게 저장되었습니다. (ID: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)
```
- `save_user_info` Tool은 사용자 정보를 `Store`에 저장하고 저장 성공 메시지를 반환한다.
-  `store.put()` 메서드: `namespace`, `key`, `value` 인자 전달 필요.
- Tool 호출 시, 언어 모델이 `UserInfo`를 참조하여 정보를 작성하도록 `UserInfo` 작성 필요.

![05:46:05](hover-notes-images/screenshot-01KJ2B7Y6SX5Z8KFN5Q6PNE9A2.png)
[05:46:05](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=20765.04308s)
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 생성
- 에이전트 객체 생성 코드는 다음과 같다.

```python
from langchain.agents import create_agent

agent = create_agent(
    model="gpt-5-nano",
    tools=[save_user_info, get_user_info],
    context_schema=Context,
    store=store,
    middleware=[]
)
```
- `agent = create_agent()`: 에이전트 객체 생성.
- `model="gpt-5-nano"`: 사용할 언어 모델 지정.
- `tools=[save_user_info, get_user_info]`: 사용할 **Tool** 객체 지정. 에이전트에 연결. 사용자 발화 기반으로 저장, 조회 툴을 호출하는 에이전트.
- `store=store`: 사용할 **Store** 객체 지정. 장기 메모리 연결.
- `context_schema=Context`: 사용할 **Context** 스키마 지정. 실행 컨텍스트 정의.
- `middleware=[]`: 사용할 미들웨어 지정.
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 실행 및 테스트
- 에이전트 객체 실행 및 테스트:
    - 사용자 발화 예시:
        - "저에 대한 정보를 저장해 주세요. 개인 정보는 홍길동이고, 선호도는 액션 영화입니다."
        - “내 이름이 뭐지?”
        - “내 선호도는?”
- `agent.invoke`를 사용해서 사용자 발화를 에이전트에 전달, 에이전트가 적절한 Tool을 호출하여 정보를 저장/조회하는지 확인.
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 실행 및 테스트
- 에이전트 객체 실행 및 테스트:
    - 사용자 발화 예시:
        - "내 이름은 홍길동이고, 액션 영화를 좋아해."
        - 에이전트: `save_user_info` Tool 호출, 사용자 정보 저장.
    - 사용자 발화 예시:
        - "내 정보 알려줘."
        - 에이전트: `get_user_info` Tool 호출, 사용자 정보 검색 후 응답.
- 사용자 발화에 따라 `save_user_info`, `get_user_info` Tool 호출 여부 결정.
- Tool을 호출하는 에이전트 구현.
- 에이전트가 사용자 정보 저장/조회 요청을 이해하고, 적절한 Tool을 호출하는지 확인.
### Tool 기반 메모리 관리 (계속) - 에이전트 객체 실행 및 테스트
- 에이전트가 사용자 발화에 따라 `save_user_info`, `get_user_info` Tool을 호출하는지 확인한다.
- 사용자에게 "저에 대한 정보를 저장해 주세요. 개인 정보는 홍길동이고, 선호도는 액션 영화입니다."와 같이 요청하면, 에이전트는 `save_user_info` Tool을 호출하여 사용자 정보를 저장해야 한다.
- 저장된 사용자 정보를 확인하기 위해, 사용자에게 "저에 대해 알고 있는 정보 알려줘"와 같이 요청하면, 에이전트는 `get_user_info` Tool을 호출하여 사용자 정보를 검색하고 응답해야 한다.
- 사용자 발화에 따라 적절한 Tool을 호출하는지 확인한다.
- Tool 기반 메모리 관리 자동화 검증.
- 사용자 발화에 따라 모델이 Tool을 호출하는지 검증한다.
### Custom Tool
- 사용자 정의 Tool 만들기.
- 랭체인 Tool은 에이전트가 외부 API 또는 서비스와 상호 작용할 수 있도록 하는 기능.
- 사용자 정의 Tool을 통해 에이전트의 활용 범위 확장 가능.
- Tool 종류:
    - 검색 Tool: Google Search API를 사용하여 웹 검색.
    - 계산 Tool: 계산기 API를 사용하여 수학 계산.
    - 날씨 Tool: 날씨 API를 사용하여 날씨 정보 제공.
    - 사용자 정의 Tool: 특정 작업 수행.