---
title: 랭체인 Ver.1 무료 강의 - 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
description: >-
  AI 에이전트가 복잡한 문제를 해결할 때 여러 사고 경로를 탐색하고 평가하는 Tree of Thoughts 기법을 배웁니다. BFS/DFS
  탐색 전략부터 가지치기, 백트래킹까지 실전 예제와 함께 쉽게 설명합니다.---🎓 CodeDeck - AI 기반 코딩 교육 플랫폼📖 원본
  보...
author: 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
source: https://www.youtube.com/watch?v=rb3ZYR_Q1po
created: "2026-02-21"
tags:
  - hover-notes
  - youtube
---
## Memory 기초
- 다중 턴 대화 시 **대화 맥락**을 고려한 `Tool` 호출을 위해 메모리 관리가 필요함.
- `Agent`도 대화 맥락이나 사용자 상황을 고려해서 `Tool`을 호출하고 작업을 수행하므로 메모리가 중요함.
### 메모리 종류
- **Short-term memory**: `Checkpointer`를 통해 대화 스레드(세션) 저장.
- **Long-term memory**: `Store`를 통해 장기 메모리 저장.
- 예시:
    - 사용자가 20대, 한정된 예산으로 유럽 배낭여행을 가고 싶다고 채팅.
    - Agent는 이 대화 맥락을 기억해야 함.
    - 20대, 한정된 예산에 맞는 여행지/음식점 추천 가능.
    - 만약 Agent가 대화 맥락을 고려하지 않고 60대에 맞는 장소를 추천하면 안됨.
### 메모리 종류
- Short-term memory: **단기 메모리**
- Long-term memory: **장기 메모리**
- Long-term memory는 `Store` 개념과 `Runtime` 개념을 알아야 이해하기 쉬움.
- **Short-term memory**는 채팅 세션에서 대화를 기억하고 답변하는 데 사용됨.
    - 예: "안녕하세요, 저는 J입니다." -> "안녕하세요, J님, 반갑습니다." -> "제가 방금 뭐라고 했죠?" -> "당신은 J라고 했습니다."
- **Short-term memory**: 대화 세션에서 일어난 대화만 기억하고 답변.
- **개인 맞춤 설정**: 닉네임, 직업, 정보 등을 입력하면 모든 대화에서 해당 정보를 참고하여 답변.



### Short-term memory (단기 메모리)
- ChatGPT의 개인 맞춤 설정처럼 대화 세션을 넘나드는 기억을 제공하는 **Long-term memory (장기 메모리)**.
- 대화 세션에서만 기억하는 **단기 메모리**를 배울 것.
- 단기 메모리는 `Checkpointer`를 사용해서 저장, 구현 가능.
- `Checkpointer`: 스레드(대화 상태)를 저장하는 저장소.
- `checkpoint=InMemorySaver()`: 기억 용수첩과 펜을 `Agent`에게 쥐어주기.

```python
from langgraph.checkpoint.memory import InMemorySaver

agent = create_agent(
    model,
    tools,
    checkpoint=InMemorySaver(),
)
```
### Short-term memory (단기 메모리) 구현
- `create_agent`로 `agent` 객체 생성 시 `checkpoint` 인자에 `InMemorySaver()`를 넘겨줌.
- `agent = create_agent(model, tools, checkpoint=InMemorySaver())`
- `InMemorySaver`는 랭그래프 내에 있는 `langgraph.checkpoint.memory`에서 import.
- 코랩 환경에서 세션이 살아있는 동안 대화 내용 기억 (메모리 상에 저장).
### Short-term memory (단기 메모리) 구현 (계속)
- `InMemorySaver()`를 할당하면 자동으로 저장됨.
- `agent.invoke()` 시 **대화 세션** (스레드) ID 작성 필요.
    - `messages` 키: 입력 프롬프트 전달.
    - `configurable` 키: `thread_id`로 세션 ID 지정.
- `agent.invoke()` 시 `configurable` 키에 `thread_id`로 세션 ID 지정.
    - 예: `thread_id="1"`
- 지정된 `thread_id`에 대해 일어나는 모든 대화를 단기적으로 기억.
- `response = agent.invoke()` 시 `messages`에 `role` (user) 과 `content` (입력) 전달.
- `configurable`에 `thread_id` 지정하여 특정 세션 ID에 대한 대화 저장.

![02:24:29](hover-notes-images/screenshot-01KJ06G2V0Q466CCKD5HFZNN3G.png)
[02:24:29](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=8669.090096s)
- `agent.invoke()` 호출 시, `messages` 키로 입력 프롬프트 전달.
- `configurable` 키에 딕셔너리 형태로 **스레드 ID** (`thread_id`) 지정.
    - 스레드 ID는 숫자 또는 문자열 가능 (예: `"1"`, `"A"`, `"thread_1"`).
- 지정된 스레드 ID에 대해 발생하는 모든 대화를 단기적으로 기억하고 응답.
- 코랩에서 Agent 객체 생성 예시.
- `tools=[]` : 빈 툴 리스트 생성.
- `create_agent(model)` : Agent 객체 생성 함수 호출 (model 인자 전달).
### Short-term memory (단기 메모리) 구현 (계속)
- `create_agent` 함수에 `checkpoint=InMemorySaver()`를 넘겨 단기 메모리 기능 지원하는 `agent` 객체 생성.
- 코드:

```python
from langgraph.checkpoint.memory import InMemorySaver

agent = create_agent(
    model,
    tools,
    checkpoint=InMemorySaver(),
)
```
- `agent.invoke()` 사용 시 입력 프롬프트 작성 방법:
    - `messages` 키에 리스트 형태로 전달.
    - 리스트 내에 딕셔너리 형태로 `role`과 `content` 작성.
        - `role`: `"user"` 또는 `"human"`.
        - `content`: 실제 입력 내용 (예: `"안녕하세요, 저는 Bloom AI의 Jay입니다."`).
- `agent.invoke()` 시 `configurable` 키에 `thread_id` 지정하는 방법:
    - `configurable` 키에 딕셔너리 형태로 **스레드 ID** (`thread_id`) 지정.
    - 스레드 ID는 숫자 또는 문자열 가능 (예: `"1"`, `"thread_1"`).
    - 코드 예시:

```python
response = agent.invoke(
    {
        "messages": [{"role": "user", "content": "안녕하세요, 저는 Bloom AI의 Jay입니다."}],
        "configurable": {"thread_id": "thread_1"},
    }
)
```
- 위 코드는 첫 번째 대화 세션을 시작하는 예시임.
- `agent.invoke()` 결과 (`response`) 확인.
- `messages`에 담긴 사용자 입력 (`HumanMessage`) 확인.
- AI의 응답 (`AIMessage`) 확인: "안녕하세요, Jay님, Bloom AI의 담당자입니다. 오늘 어떤 도움을 드릴까요?"
- `response["messages"][-1]["content"]` : 마지막 메시지 내용 출력.
- `agent.invoke()` 시 `content` 내용만 변경하여 이전 대화 기억 여부 확인 가능.
- `thread_id`는 이전과 동일하게 유지.
- `thread_id`를 변경하면 다른 스레드로 분리되어 이전 대화 내용을 기억하지 못함.
- `thread_id`를 동일하게 유지해야 이전 대화를 기억하고 응답함.

```javascript
print(response["messages"][-1]["content"])
```
- `response["messages"][-1]["content"]`를 통해 마지막 메시지 내용 출력.
- `agent.invoke()` 시 `messages`와 `configurable` 구조 복사하여 사용 가능.
- `content` 내용만 변경하여 이전 대화 기억 여부 확인.
    - 예: `content`: \`
- `thread_id`를 변경하면 이전 대화 내용을 기억하지 못함.
- `thread_id`를 동일하게 유지해야 이전 대화를 기억하고 응답함.
- Agent는 `thread_id`를 기준으로 대화 스레드를 분리하여 관리.
- `thread_id` 변경 시 이전 대화 내용 기억 X.
- `thread_id` 동일 유지 시 이전 대화 기억 O.
- Agent는 `thread_id` 기준으로 대화 스레드 분리/관리.
- `thread_id` 1번으로 돌아가서 이전 대화 맥락을 불러올 수 있음.
- `for i, msg in enumerate(response["messages"]):` 코드를 사용하여 지금까지 있었던 메시지들을 전부 출력 가능.
-  `print(f"--- Message {i+1} ---")`
-  `print(msg.content)`

![02:29:28](hover-notes-images/screenshot-01KJ06WS2KN4V1HS96EE4C4S65.png)
[02:29:28](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=8968.808118s)

![02:30:32](hover-notes-images/screenshot-01KJ06XTWEZRB9GGBAE382W8VW.png)
[02:30:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=9032.789299s)
### Short-term memory (단기 메모리) 활용
- `response` 출력 시 `messages` 안에 `HumanMessage`와 `AIMessage`가 번갈아 나타남.
    - `HumanMessage`: 사용자 입력.
    - `AIMessage`: AI 응답.
- LangGraph는 `InMemorySaver`를 통해 단기 메모리 지원.
- `thread_id` 유지가 중요.
    - `thread_id` 변경 시: 새로운 대화 스레드 생성.
    - `thread_id` 동일 유지 시: 이전 대화 기억.
- **Thread**: 실타래처럼 대화가 이어지는 것.
    - 트위터(X)에서 글 작성 후, 또 글 작성하는 방식.
    - thread\_id가 바뀌면 새로운 thread(실타래) 생성.
- Agent 메모리:
    - Short-term memory
    - Long-term memory
- `response["messages"][-1]["content"]`를 통해 마지막 메시지 내용 출력.





![02:31:20](hover-notes-images/screenshot-01KJ06ZNXNEAY9AR3BYQH6FV3S.png)
[02:31:20](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=9080.489056s)


### Middleware 기초
- **Middleware**: `Agent` 내부에서 일어나는 일을 섬세하게 컨트롤하는 방법.
- 기존에는 `request` -> `model` -> `tools` -> `result` 순서로 처리.
- `model`이 `tools`을 호출.

![02:31:58](hover-notes-images/screenshot-01KJ070JRC977KPS66WK0KKN77.png)
[02:31:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=9118.866871s)
### Middleware 기초 (계속)
- **Middleware**: `Agent` 내부에서 일어나는 일을 섬세하게 컨트롤하는 방법.
- 기존에는 `request` -> `model` -> `tools` -> `result` 순서로 처리.
- `model`이 `tools`을 호출.
- Middleware 학습 시 고도화된 Agent 구현 가능.
- Middleware를 배우면 Agent를 복잡하고 섬세하게 컨트롤 가능.
### Middleware 기초 (계속)
- **Middleware**: `Agent` 내부에서 일어나는 일을 섬세하게 컨트롤하는 방법.
- 교육용 `Agent` 예시:
    - 사용자가
- **Middleware**: `Agent` 내부 동작을 세밀하게 제어하는 방법. 기존 방식은 `request` -> `model` -> `tools` -> `result` 순서.
- 교육용 `Agent` 예시:
### Middleware 활용 예시: 개인 정보 마스킹
- 개인 정보 감지 시 마스킹 처리.
    - 예: 주민등록번호 뒷자리를 `******`로 가림.
- 개인 정보가 마스킹 처리된 상태로 AI 모델에 전달되어 답변 생성.
- 더 안전한 Agent 서비스 구현 가능.
### Middleware 기초 (계속)
- **Middleware** 기능:
    - Agent 내부 활동 **모니터링** 및 **컨트롤**.
    - 프롬프트, `tool` 선택, 출력 포맷 수정.
    - **가드레일** (개인 정보 인식, 프롬프트 인젝션 방지) 구현 가능.
### Middleware 활용: Prompt Injection 방지
- **Prompt Injection**: Agent 서비스 배포 후 공격 발생 가능.
    - 사용자가 Agent의 작동 방식/구조 분석 시도.
    - 개발자가 입력한 `System Message` 내용 파악 시도.
- **Middleware**로 Prompt Injection 공격 방어 가능.
### Middleware 활용: Prompt Injection 방지 (계속)
- **Prompt Injection**: Agent 서비스 배포 후 발생 가능한 공격.
    - 사용자가 Agent 작동 방식/구조 분석 시도.
    - 개발자 `System Message` 내용 파악 시도.
- **Middleware**로 Prompt Injection 공격 방어.
- 사용자가 prompt로 내부 정보를 빼내거나 해킹 시도하는 것을 **Prompt Injection**이라 함.
- Prompt Injection 공격 방어: 가드레일 기능 구현.
- Agent 내부 활동 모니터링 및 컨트롤, 프롬프트/tool 선택/출력 포맷 수정.
- LangChain은 두 종류의 Middleware 지원.
    - Built-in middleware
    - Custom middleware

```python
from langchain.agents import create_agent
from langchain.agents.middleware import PIIMiddleware

agent = create_agent(
    model="gpt-5-nano",
    tools=[...],
    middleware=[
        # 신용카드 번호 마스킹 (마지막 숫자 4개만 전달)
        PIIMiddleware("credit_card", strategy="mask", apply_to_input=True),
    ],
)
```
### Middleware 기초 (계속)
- LangChain은 두 종류의 Middleware 지원:
    - **Built-in middleware**: 랭체인에 통합되어 이미 구현된 미들웨어.
    - **Custom middleware**: 사용자가 직접 정의하는 미들웨어.
- 이번 강의에서는 Built-in middleware만 구현.
    - Custom middleware는 Long-term memory와 함께 고급 과정에서 학습 예정.
### Built-in middleware
- 랭체인 Built-in 미들웨어 종류:
    - `Summarization` (대화 요약)
    - `Human-in-the-loop` (사용자 개입)
    - `Model call limit` (모델 호출 제한)
    - `Tool call limit` (도구 호출 제한)
    - `Model fallback` (대체 모델)
    - `PII detection` (개인 정보 탐지)
    - `Todo list` (할 일 목록)
    - `LLM tool selector` (LLM 기반 도구 선택)
    - `Tool retry` (도구 재시도)
    - `LLM tool emulator` (LLM 기반 tool 흉내내기)
    - `Context editing` (컨텍스트 편집)
### Built-in middleware 사용법
- `create_agent` 호출 시 `middleware` 인자에 리스트 형태로 전달.
- `langchain.agents.middleware`에서 필요한 미들웨어 import.
- 예시:

```python
from langchain.agents import create_agent
from langchain.agents.middleware import SummarizationMiddleware, HumanInTheLoopMiddleware

agent = create_agent(
    model="gpt-4o",
    tools=[...],
    middleware=[
        SummarizationMiddleware(...),
        HumanInTheLoopMiddleware(...),
    ],
)
```

![02:35:54](hover-notes-images/screenshot-01KJ0JJ67R74AS10Z9HYGMW4XB.png)
[02:35:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=9354.531309s)
### Built-in middleware (계속)
- 랭체인 Built-in 미들웨어 종류:
    - `Summarization` (대화 요약)
    - `Human-in-the-loop` (사용자 개입)
    - `Model call limit` (모델 호출 제한)
    - `Tool call limit` (도구 호출 제한)
    - `Model fallback` (대체 모델)
    - `PII detection` (개인 정보 탐지)
        - 개인 정보 마스킹/블록 처리
    - `Todo list` (할 일 목록)
        - AI가 스스로 할 일 목록 작성
### Built-in middleware (계속)
- `LLM tool emulator` (`LLM`기반 `tool` 흉내내기)
    - `tool` 응답을 `LLM`이 대신 생성하는 미들웨어.
    - `Tool` 호출이 불가능하거나 너무 비싼 경우, 또는 프로토타입의 경우 활용.
    - `LLM` 언어 모델이 `tool`이 어떻게 작동할지 흉내를 냄.
    - 특정 `Tool`만 설정 가능.
### Built-in middleware (계속)
- `LLM tool emulator` (`LLM`기반 `tool` 흉내내기) 사용법:
    - `langchain.agents.middleware`에서 `LLMToolEmulator` import.
    - `create_agent` 호출 시 `middleware` 인자에 `LLMToolEmulator` 추가.
    - `LLMToolEmulator`에 흉내낼 모델 지정 (`model` 인자).
        - 디폴트 모델: `anthropic.claude-3-5-sonnet-latest`.
    - 특정 `Tool`만 에뮬레이션하도록 설정 가능 (`tools` 인자).
        - 예: `LLMToolEmulator(tools=["get_weather", "search_database"])`
- `LLM Tool Emulator` 활용 예시:
    - 이메일 전송 및 읽기 `Tool` 생성.
    - `send_email_tool`: 지정된 이메일 주소로 메일 전송.
    - `read_email_tool`: 최근 받은 이메일 3개 읽기.
    - 툴 내부 로직은 구현 X (Gmail 연동 X).






### `LLM Tool Emulator` 활용 예시 (계속) 및 Agent 객체 생성
- 이메일 전송 및 읽기 `Tool` 생성.
    - `send_email_tool`: 지정된 이메일 주소로 메일 전송 (내부 로직 X).
    - `read_email_tool`: 최근 받은 이메일 3개 읽기 (Gmail 연동 X).
- 툴에 대한 개략적인 설명과 리턴 메시지만 작성.
- `create_agent` 함수를 사용하여 `agent` 객체 생성.
    - `model`과 `tools` 인자를 입력.
    - `tools` 인자에 `send_email_tool`, `read_email_tool` 전달.
### `LLM Tool Emulator` 활용 예시 (계속) 및 Agent 객체 생성
- `langchain.agents.middleware`에서 `LLMToolEmulator` import.
- `create_agent` 호출 시 `middleware` 인자에 `LLMToolEmulator` 추가.
- 코드:

```python
from langchain.agents.middleware import LLMToolEmulator

agent = create_agent(
    model="gpt-5-nano",
    tools=[send_email_tool, read_email_tool],
    middleware=[
        LLMToolEmulator()
    ],
)
```
- `LLMToolEmulator()`: `tool`이 만들 법한 결과물을 AI가 생성하도록 흉내내는 미들웨어.
### `LLM Tool Emulator` 활용 예시 (계속) 및 Agent 객체 생성
- `create_agent` 호출 시 `middleware` 인자에 리스트 형태로 `LLMToolEmulator` 추가.
- `LLMToolEmulator()`: `tool`이 만들 법한 결과물을 AI가 생성하도록 흉내내는 미들웨어.
- 기본 모델은 `anthropic` 모델.
- `model="gpt-5-nano"`로 OpenAI API 모델 지정 가능.

```python
from langchain.agents.middleware import LLMToolEmulator

agent = create_agent(
    model="gpt-5-nano",
    tools=[send_email_tool, read_email_tool],
    middleware=[
        LLMToolEmulator(model="gpt-5-nano")
    ],
)
```
### `LLM Tool Emulator` 설정 및 Agent 호출
- `LLMToolEmulator`에서 특정 `tool`만 설정하려면 `tools` 인자에 지정.
- 두 개의 도구(`send_email_tool`, `read_email_tool`) 모두 흉내내도록 지정하지 않을 수 있음.
- Agent 객체 생성 후 `agent.invoke()`를 호출하여 Agent 실행.
- `agent.invoke()` 시 `content`에 "최근 온 메일 확인하고 알아서 답장해줘." 입력.
- `agent.invoke()` 호출 시 `content`에 "최근 온 메일 확인하고 알아서 답장해줘." 입력.
- 44초 후 작업 완료. `print(response["messages"][-1].content)`로 최종 결과물 확인.
- AI가 초안을 마련하고, 보내기 전 확인 요청.
# `LLM Tool Emulator` 사용 예시 (계속)
- Agent가 `read_email_tool`을 호출하여 이메일 확인.
- `ToolMessage`에 이메일 내용 요약되어 있음.
- 이메일 내용:
    - Alex Kim의 미팅 일정 변경 메일
    - HR팀의 급여 관련 메일
    - Tech Trends 뉴스레터
- Agent는 이 정보를 바탕으로 답장 초안 작성 및 사용자 확인 요청.
### `LLM Tool Emulator` 사용 예시 (계속)
- `ToolMessage` 내용은 `LLMToolEmulator`에 지정된 `model` (예: `gpt-5-nano`)이 `read_email_tool`의 동작을 흉내내어 생성한 것.
- 실제 이메일 연동 X, 모델이 흉내만 냄.
- `LLMToolEmulator`는 API 호출 횟수 제한이나 비용 문제 발생 시 유용.
### `LLM Tool Emulator` 사용 예시 (계속)
- `ToolMessage`의 내용을 AI가 다시 읽고 답변 생성.
- 예시:
    - Alex Kim의 미팅 일정 변경 메일
    - HR팀의 급여 관련 메일
    - Tech Trends 뉴스레터
- AI가 이 정보를 바탕으로 답장 초안 작성 후 사용자에게 확인 요청.
- `ToolMessage` 내용은 `LLMToolEmulator`에 지정된 `model`이 `read_email_tool`의 동작을 흉내내어 생성한 결과.
- 실제 이메일 연동은 이루어지지 않음.
- `LLMToolEmulator`는 API 호출 횟수 제한이나 비용 문제 발생 시 유용함.
- 툴이 만든 메시지에서 메일을 보낸 사람의 정보를 가져옴.
    - 예: Alex Kim, HR Department
### `LLM Tool Emulator` 활용 예시 (계속)
- AI가 만든 가상 툴 메시지에 AI가 답변.
- 툴 호출이 불가능하거나 비싼 경우, `LLM Tool Emulator`로 가상 데이터 생성.
- API 툴 호출이 비쌀 때, 이뮬레이터로 가상 데이터 생성 조율.



### Built-in middleware: Todo list (할 일 목록)
- 복잡한 요청 처리 시 작업 단계를 스스로 계획하고 추적하는 미들웨어.
### Built-in middleware: Todo list (할 일 목록) (계속)
- 복잡한 요청 처리 시 작업 단계를 스스로 계획하고 추적하는 미들웨어.
- `langchain.agents.middleware`에서 `TodoListMiddleware` import.
- `create_agent` 호출 시 `middleware` 인자에 `TodoListMiddleware` 추가.
### Built-in middleware: Todo list (할 일 목록) (계속)
- `langchain.agents.middleware`에서 `TodoListMiddleware` import.
- `create_agent` 호출 시 `middleware` 인자에 `TodoListMiddleware` 추가.
- `LLMToolEmulator`와 `TodoListMiddleware` 함께 사용 가능.
### Built-in middleware: Todo list (할 일 목록) 활용 예시
- `LLMToolEmulator`와 `TodoListMiddleware` 함께 사용.
- `agent.invoke()` 호출 시 `content`에 \`
### Built-in middleware: Todo list (할 일 목록) 활용 예시 (계속)
- `agent.invoke()` 호출 시 `content`에 "매일 더 확인한 뒤 나한테 요약해 보여줘. 그 다음 답장 작성해 회신 보내줘. 마지막으로 어떻게 보냈는지 보고해줘" 입력.
- `TodoListMiddleware`가 작업을 분할하고 추적.
### Built-in middleware: Human-in-the-loop (HITL)
- AI가 생성한 결과물을 사용자가 검토하고 수정하는 미들웨어.
- AI가 초안 작성 후 사용자의 승인을 받아 최종 결과물을 생성.
- `langchain.agents.middleware`에서 `HumanInTheLoopMiddleware` import.
- `create_agent` 호출 시 `middleware` 인자에 `HumanInTheLoopMiddleware` 추가.
- `HumanMessage`로 사용자 입력 받음.
- `AIMessage`에서 `tool_calls`를 통해 툴 호출. 여기서는 `write_todos` 툴 호출.
- `TodoListMiddleware`를 사용하면, 직접 작성하지 않은 툴도 자동 생성 및 호출 가능.
- `TodoListMiddleware` 사용 시, `HumanMessage`의 `content` 기반으로 AI가 스스로 할 일 목록 작성.
- `write_todos` 실행 후, 메시지에 딕셔너리 형태로 `todos`의 `content`가 작성됨.
- AI가 초안을 작성 후, 다시 **AI 메시지**가 작동.
- AI 메시지는 `content`가 비어있고, 다시 **Tool Call**을 함.
- **AI 메시지**의 `content`가 있고, `tool_calls`를 통해 `read_email_tools`가 호출됨.
- Argument는 10개, Limit은 10개로 설정.
- `ToolMessage` 내용은 `LLMToolEmulator`에 지정된 `model`이 생성한 가상 데이터.
- AI가 가상 툴 메시지에 답변.
- 툴 호출 불가/비용 문제 시 `LLM Tool Emulator`로 가상 데이터 생성.
- 이메일 조회 업무 완료.
- `TodoListMiddleware` 사용 시, `HumanMessage`의 복잡한 요청을 바탕으로 AI가 `write_todos` 툴을 호출.
- `write_todos` 툴 호출 시, `args`에 `todos` 리스트 형태로 할 일 목록이 생성됨.
    - 각 할 일은 `content` (작업 내용)와 `status` (진행 상태)를 가짐.
    - 예시:
        - `content`: "최신 메일 3개 확인 및 요약", `status`: "in\_progress"
        - `content`: "주요 요약 작성", `status`: "pending"
        - `content`: "개별 답장 작성", `status`: "pending"
        - `content`: "답장 발송", `status`: "pending"
        - `content`: "발송 보고서 작성", `status`: "pending"
- 이렇게 `TodoListMiddleware`는 복잡한 작업을 여러 단계의 할 일로 분해하여 관리.
### Built-in middleware: Todo list (할 일 목록) 활용 예시 (계속)
- `agent.invoke()` 호출 시, AI가 스스로 할 일 목록 작성.
    - 최신 메일 3개 확인 및 요약 (`in_progress`).
    - 주요 요약 작성, 개별 답장 작성, 답장 발송, 발송 보고서 작성 (`pending`).
- 각 단계별 상태 (`status`)를 `in_progress` 또는 `pending`으로 표시.
- AI가 스스로 To-do list 작성.
- `write_todos` 툴 호출 후 `ToolMessage`에서 `status: 'ok'`, `message: 'Todo list created with 5 tasks.'` 확인. 즉, 할 일 목록 생성이 완료됨.
- 이어서 `AIMessage`에서 `read_email_tool` (limit: 3) 호출. AI가 첫 번째 할 일인 이메일 확인 작업을 시작하는 것.
- `read_email_tool`이 반환한 값은 `content`에 담김.
- 메일 읽은 후 `write_todos`를 호출하여 첫 번째 업무 완료 후 상태 변경.
- 첫 번째 스텝 상태를 바꾸려고 `completed`로 변경 후 다시 `write_todos` 호출 (인자에 담아서).
### Built-in middleware: Todo list (할 일 목록) 활용 예시 (계속)
- `TodoListMiddleware`는 내장된 `write_todos` 툴을 사용하여 작업을 세분화. 각 스텝의 상태를 변경하며 진행.
- 복잡한 업무를 효율적으로 AI에 위임 가능.
- `write_todos` 툴을 활용해 step by step으로 하위 업무를 나누고, 각각의 step의 진행 상태를 바꿔가면서 업무를 수행.
### Built-in middleware: Human-in-the-loop (HITL) (사용자 개입)
- 작업 전 사용자 의사를 묻는 미들웨어.
- 고도화된 업무에 적합.
- ChatGPT처럼 AI에게 일을 시킬 때, 바로 실행하지 않고 먼저 사용자에게 의사를 물어보는 경우에 사용.
### Built-in middleware: Human-in-the-loop (HITL) (사용자 개입) (계속)
- AI가 작업을 바로 실행하지 않고 사용자에게 먼저 의사 확인.
- 예시: "OpenAI 유튜브 채널 최신 영상 10개에 달린 댓글 정리해줘." 요청 시, 어떤 채널/영상 댓글을 어떤 형태로 정리할지 사용자에게 먼저 물어봄 (긍정/부정 분류, 주제별 요약 등).
- 작업 전 사용자의 의사를 묻는 미들웨어.
### Built-in middleware: Human-in-the-loop (HITL) (사용자 개입) (계속)
- `HumanInTheLoopMiddleware`는 반드시 `checkpoint`와 함께 사용해야 함.
    - `create_agent` 함수 호출 시 `checkpoint=InMemorySaver()`를 통해 대화 스레드(메모리)를 유지해야 사용자 개입이 가능.
- `allow_decisions` 옵션을 통해 사용자의 결정 유형을 지정할 수 있음.
    - `approve`: 승인
    - `edit`: 수정
    - `reject`: 거절
- 코드 예시:

```python
from langchain.agents.middleware import HumanInTheLoopMiddleware
from langgraph.checkpoint.memory import InMemorySaver

checkpoint = InMemorySaver()

agent = create_agent(
    model="...",
    tools=[send_email_tool, read_email_tool], # 체크포인터 연결
    checkpoint=checkpoint,
    middleware=[
        HumanInTheLoopMiddleware(
            interrupt_on=True, # 이메일 보내기 전에 사람의 판단 개입
            send_email_tool={ # 특정 툴에 대한 결정 옵션 설정
                "allowed_decisions": ["approve", "edit", "reject"],
            },
            read_email_tool=False # 이메일 읽기는 자동 승인 (사람 개입 없음)
        ),
    ],
)
```
### Built-in middleware: Human-in-the-loop (HITL) (사용자 개입) 활용 예시
- Agent가 작업을 수행하다가 인간의 의사를 물어봐야 할 경우 개입 요청.
- 사용자가 지시를 내리면 Agent가 다시 작업을 수행.
- Agent는 업무를 끝내기 전에 사용자에게 다시 확인.
### Built-in middleware: Human-in-the-loop (HITL) (사용자 개입) 활용 예시 (계속)
- 에이전트가 작업을 수행 중 인간의 의사 확인 필요 시 개입 요청.
- 사용자가 지시하면 에이전트가 다시 작업 수행.
- 에이전트는 업무 종료 전 사용자에게 재확인.
- 에이전트 생성 시, 대화 맥락 유지를 위해 `checkpoint` 사용.
- 대화 스레드가 분리되면 에이전트는 맥락을 이해 X.
- 에이전트 생성 시 `checkpoint`를 사용하여 단기 메모리 활용.
- `HumanInTheLoopMiddleware`는 `checkpoint`와 **반드시 함께** 사용해야 함. `checkpoint`가 없으면 에이전트가 대화 맥락을 잃어버려서 `Human-in-the-loop`가 제대로 작동하지 않음.
- `interrupt_on` 옵션을 통해 사용자 개입 여부와 시점을 설정할 수 있음.
- 각 도구별로 개입 방식을 설정할 수 있음:
    - `send_email_tool`: 이메일 보내기 전에 사람의 판단 개입 (`allowed_decisions=["approve", "edit", "reject"]`)
    - `read_email_tool`: 이메일 읽기는 자동 승인 (`False`로 설정하여 사람 개입 없음)
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `read_email_tool`은 interrupt on이 `False`로 설정되어 있어, 사용자의 개입/승인 없이 바로 이메일을 읽어옴.
- `send_email_tool`은 이메일을 보내기 전에 사람의 검수를 거치도록 interrupt on 스위치를 켬.
- `allowed_decisions` 옵션을 통해 허용할 개입 유형 지정 가능: `approve`, `edit`, `reject`.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `allowed_decisions` 옵션으로 사용자 결정 유형 설정:
    - `approve`: 승인 후 작업 진행.
    - `edit`: 수정 후 작업 진행.
    - `reject`: 작업 거절 및 종료.
- 사용자는 AI가 제안한 작업에 대해 승인, 수정, 거절 결정 가능.
- AI가 답장을 작성한 경우, 사용자는 해당 답장을 승인/수정/거절 가능.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `send_email_tool` 사용 시, AI가 초안 작성 후 사용자에게 승인/수정/거절 여부 확인.
    - 사용자가 승인하면 이메일 전송.
    - 사용자가 수정하면 수정된 내용으로 이메일 전송.
    - 사용자가 거절하면 이메일 전송 취소.
- `interrupt_on=True` 설정 시, 에이전트는 `send_email_tool`을 사용하기 전에 반드시 사용자에게 개입 요청.
- 사용자는 에이전트의 제안을 승인/수정/거절 가능.
- `HumanInTheLoopMiddleware`는 에이전트가 작업을 완료하기 전에 사용자의 최종 확인을 받도록 함.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- 사용자가 `reject` 시, AI가 작업을 중단.
- AI가 일방적으로 모든 일을 처리하는 것이 아니라, 사용자가 특정 업무를 컨트롤하고자 할 때 사용.
- `HumanInTheLoop` 사용 시, 반드시 `checkpoint` (메모리) 활용.
- 개입 여부 (`on`/`off`), 개입 시 인간이 수행할 업무 규칙 설정 필요.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `langchain.agents.middleware`에서 `LLMToolEmulator`, `HumanInTheLoopMiddleware` 임포트.
- `HumanInTheLoopMiddleware` 사용 시 체크포인트 필요, `langraph`에서 체크포인트 가져옴.
- 메모리에서 사용했던 체크포인트 복사.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `langchain.agents.middleware`에서 `LLMToolEmulator`, `HumanInTheLoopMiddleware` 임포트.
- `HumanInTheLoopMiddleware` 사용 시 **체크포인트** 필요, `langraph`에서 체크포인트 가져옴.
- 메모리에서 사용했던 체크포인트 복사.
- `checkpoint = InMemorySaver()`를 `checkpoint` 변수에 할당.
- `create_agent` 함수 호출 시 `checkpoint` 인자에 `checkpoint` 변수 전달.
- `middleware` 인자에 `LLMToolEmulator`는 그대로 두고, `HumanInTheLoopMiddleware`를 추가.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `HumanInTheLoopMiddleware`에서 `interrupt_on`을 딕셔너리 형태로 지정.
- `send_email_tool`에 대해 언제 개입할지 설정.
- 사용 가능한 도구: `send_email_tool`, `read_email_tool`.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `read_email_tool`은 인간 개입 없이 자유롭게 이메일 읽기 가능 (`interrupt_on: False`).
- `send_email_tool`은 `allowed_decisions` 옵션을 통해 `approve`, `edit`, `reject` 결정 가능.
- `allowed_decisions` 옵션에서 사용 가능한 결정 유형:
    - `approve`: 승인 후 작업 진행.
    - `edit`: 수정 후 작업 진행.
    - `reject`: 작업 거절 및 종료.
- 공식 문서에서 `HumanInTheLoopMiddleware` 사용 시 `checkpoint` 필수 명시.
- `HumanInTheLoopMiddleware` 사용 시, 모르는 부분은 공식 문서를 참고.
- Agent 객체 생성 후 실행: `agent.invoke()`
    - `content`: "무슨 메일 있는지 확인해줘" 입력.
    - `read_email_tool`만 사용하므로 인간 개입 없이 바로 메일 확인 후 리턴.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `agent.invoke()` 호출 시 `thread_id` 지정 필요 (예: `thread_id="HIL-A"`).
- `agent.invoke()` 실행 후 메일 3통 확인 결과 출력.
- HumanInTheLoopMiddleware에서 `read_email_tool`에 대해 `interrupt_on` 옵션을 `False`로 지정 -> 인간 개입 없이 바로 이메일 조회 및 답변.
- `send_email_tool`에 대해 이메일 작성 요청 시, HumanInTheLoopMiddleware 설정에 따라 동작.
- `HumanInTheLoopMiddleware` 설정 시, `send_email_tool`을 사용하기 전에 인간의 판단 개입을 활성화 (`interrupt_on` 옵션).
- `thread_id`를 `HIL-B`로 변경하여 새로운 스레드에서 요청을 보냄.
- Agent가 이메일을 작성한 후, 도구를 활용하여 이메일 전송까지 완료하는지 확인.
- `HumanInTheLoopMiddleware` 사용 시, 에이전트는 이메일을 바로 보내지 않고 사용자에게 필요한 정보를 요청함.
- 사용자에게 필요한 정보를 물어보며 인간의 개입을 통함.
- `send_email_tool` 사용 전, AI는 사용자에게 **교수님 이메일, 본인 이름, 소속/학과, 학번, 연락처, 방문 희망 시간, 방문 목적** 등 필요한 정보를 요청함.
- 이는 `HumanInTheLoopMiddleware` 설정에 따라 AI가 이메일 발송 전 사용자 개입을 요청하는 과정을 보여줌.
- `agent.invoke()` 호출 시 `content`에 이메일 작성 요청 프롬프트를 전달하고 `thread_id`를 동일하게 유지하여 맥락을 이어감.
- `agent.invoke()` 호출 시, `content`에 추가 정보 (이름, 학과, 장소, 이메일 등) 를 포함하여 에이전트가 더 상세한 이메일 초안을 작성하도록 함.
- `agent.invoke()` 호출 시, `thread_id`를 이전과 동일하게 `HIL-B`로 유지해야 스레드가 유지됨.
- `response`를 출력하여 응답 확인.
# Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `HumanInTheLoopMiddleware` 설정에 따라 `send_email_tool` 사용 전 AI가 사용자에게 필요한 정보 요청.
    - 예시: 교수님 이메일, 본인 이름, 소속/학과, 학번, 연락처, 방문 희망 시간, 방문 목적 등.
- 사용자가 제공한 정보를 바탕으로 AI가 이메일 초안 작성.
### Built-in middleware: Human-in-the-loop (HITL) 활용 예시 (계속)
- `HumanInTheLoopMiddleware`를 통해 인간 개입으로 보충된 내용을 기반으로 최종 이메일 전송 가능.
- **Human-in-the-loop**: 작업 전 사용자 의사 묻는 미들웨어. 고도화된 업무에 적합.
- 작업 전 사용자의 의사나 추가 데이터 요청 가능.
### Built-in middleware: PII detection (개인 정보 탐지) 활용
- **PII**: `Personally Identifiable Information` (개인 식별 정보). 개인을 특정할 수 있는 정보.
    - 예: 이메일, 주민등록번호.
- 의료, 헬스 케어, 금융 등 민감 정보 다루는 `Agent` 구축 시 활용.
- `pii_type`:
    - Built-in: email, credit\_card, ip, mac\_address, url 등.
    - Custom type 지원.
- 블록 방식:
    - `block`: 에러 발생.
    - `redact`: 완전 마스킹.
    - `mask`: 부분 마스킹.
    - `hash`: 해싱.
- 적용 시점:
    - `apply_to_input`: 모델 호출 전.
    - `apply_to_output`: 모델 호출 후.
    - `apply_to_tool_results`: `tool`의 응답 메시지에 대한 블록.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 감지 가능한 `pii_type`:
    - Built-in: `email`, `credit_card`, `ip`, `mac_address`, `url` 등.
    - `custom type` 설정 가능: 주민등록번호 등 특정 정보 감지.
- 감지된 타입의 **블록 방식**:
    - `block`: 에러 발생.
    - `redact`: 완전 마스킹.
    - `mask`: 부분 마스킹.
    - `hash`: 해싱.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- `redact`: **완전 마스킹** - 신용카드 정보 전체를 마스킹 처리 (예: `4444-4444-4444-4444` -> `****-****-****-****`).
- `mask`: **부분 마스킹** - 신용카드 정보의 일부만 마스킹 처리 (예: `4444-4444-4444-4444` -> `4444-****-****-4444`).
- `hash`: **해싱** - 개인 정보를 고유값으로 변환.
- **적용 시점**:
    - `apply_to_input`: 모델 호출 전 마스킹 처리.
    - `apply_to_output`: 모델 호출 후 마스킹 처리.
    - `apply_to_tool_results`: `tool` 응답 메시지에 대한 블록 설정.
- **apply\_to\_input**: 모델 호출 전 개인 정보 마스킹 처리.
    - 사용자가 주민번호 입력 시, LLM 모델에 전달 전 마스킹.
- **apply\_to\_output**: 모델 호출 후 개인 정보 마스킹 처리.
    - 모델 응답 내 회사 고유 정보가 포함될 수 있으므로, 블록 또는 마스킹 처리.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- `apply_to_tool_results`: `tool` 응답 메시지에 개인 정보가 담길 수 있으므로, 해당 시점에 마스킹 적용 가능.
- 코드 예시:

```python
from langchain.agents.middleware import PIIMiddleware

agent = create_agent(
    model="gpt-5-nano",
    tools=[...],
    middleware=[
        # 이메일 주소 전체 마스킹 처리
        PIIMiddleware("email", strategy="redact", apply_to_input=True),
        # 신용카드 번호 마지막 4자리 제외 마스킹
        PIIMiddleware("credit_card", strategy="mask", apply_to_input=True),
        # API 키 형태 감지 시 실행 중단
        PIIMiddleware("api_key", detector=r"sk-[a-zA-Z0-9]{32}", strategy="block", apply_to_input=True),
    ],
)
```
- 감지 가능한 `pii_type` 확장:
    - `custom type` 설정 가능: 주민등록번호 등 특정 정보 감지.
- **apply\_to\_input**: 모델에 들어가기 전에 마스킹 처리할지 선택 가능.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- Built-in 미들웨어 코드 예시:

```python
from langchain.agents.middleware import PIIMiddleware

agent = create_agent(
    model="gpt-5-nano",
    tools=[...],
    middleware=[
        # 이메일 주소는 전부 마스킹 처리
        PIIMiddleware("email", strategy="redact", apply_to_input=True),
        # 신용카드 번호 마지막 4자리 제외 마스킹
        PIIMiddleware("credit_card", strategy="mask", apply_to_input=True),
        # API 키 형태 감지 시 실행 중단
        PIIMiddleware("api_key", detector=r"sk-[a-zA-Z0-9]{32}", strategy="block", apply_to_input=True),
    ],
)
```
- `custom type`을 설정하여 주민등록번호와 같은 특정 정보 감지 가능.
- `apply_to_input`: 모델에 입력되기 전 마스킹 처리 여부 설정.
- 고객 피드백 저장 `tool` 예시.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 고객 피드백 저장 `tool` 예시.
- 사용자 질문을 분류 후 데이터베이스화하는 에이전트 구축 가능.
    - 사용자 컴플레인/질문들을 데이터베이스화 -> 피드백 기반 개선점 인사이트 확보.
- `save_customer_feedback` 툴: 사용자 피드백을 저장하는 툴. (로직은 빠져있지만) 에이전트가 고객 질문을 **분류**해서 **데이터베이스화**하는 데 활용 가능. 고객 불만/질문 등을 데이터베이스화하여 피드백 기반 개선점 도출. 에이전트가 질문을 분류하고 데이터베이스에 저장하는 것을 구현할 수 있음.

```python
from langchain.agents.middleware import LLMToolEmulator

agent = create_agent(
    model,
    tools=[save_customer_feedback],
    middleware=[
        LLMToolEmulator(model="gpt-5-nano"),
        # 이메일 주소는 전부 마스킹 처리
        PIIMiddleware("email", strategy="redact", apply_to_input=True),
        # 신용카드 번호 마지막 4자리 제외 마스킹
        PIIMiddleware("credit_card", strategy="mask", apply_to_input=True),
    ],
)
```
- 위 예시는 `LLMToolEmulator`를 사용하여 `save_customer_feedback` 툴의 동작을 흉내 내는 에이전트 생성. 이메일 주소는 전체 마스킹, 신용카드 번호는 부분 마스킹하는 `PIIMiddleware`도 함께 적용.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 고객 피드백 저장 `tool`을 활용, 사용자 질문 분류 후 데이터베이스화 가능.
- `langchain.agents.middleware`에서 `LLMToolEmulator`와 `PIIMiddleware` 임포트.
- 사용자 피드백 저장 툴과 PII 미들웨어 함께 사용.
- `agent = create_agent(model, tools=[save_customer_feedback], middleware=[LLMToolEmulator(model="gpt-5-nano"), PIIMiddleware("email", strategy="redact", apply_to_input=True), PIIMiddleware("credit_card", strategy="mask", apply_to_input=True),])`
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 이메일 주소 전체 마스킹 시 `strategy="redact"` 사용.
- 모델에 들어가기 전 마스킹 처리하려면 `apply_to_input=True` 설정.
- `PIIMiddleware` 설정 변경:
    - 신용카드 번호 마스킹 시, `strategy`를 `redact`에서 `mask`로 변경 (마지막 4자리 제외 마스킹).

```python
PIIMiddleware("credit_card", strategy="mask", apply_to_input=True)
```
- 이메일 주소는 전부 마스킹 처리.
- `API Key` 형태 감지 시 실행 중단.
- 사용자 프롬프트에 이메일 주소가 있어도, `PIIMiddleware` 설정에 따라 이메일 주소는 `REDACTED_EMAIL`로 마스킹 처리됨.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 사용자 프롬프트에 이메일 주소가 있어도, `PIIMiddleware` 설정에 따라 `REDACTED_EMAIL`로 마스킹 처리됨.
- **PII 미들웨어**: 리퀘스트가 들어오자마자 개인 정보 마스킹/블로킹.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- `PIIMiddleware`를 통해 요청 시 개인 정보 마스킹/차단.
- 개인 정보 마스킹 상태로 `LLM` 모델에 전달하여 응답 생성.
- `LLM` 모델은 개인 정보를 학습하지 않음.
- 사용자 개인 정보 유출 방지.
- `before_agent`에서 개인 정보를 감지하고 가림.
- 가려진 상태로 `LLM` 모델에 전달.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- 프롬프트에 이메일과 카드 정보 입력 시, `PIIMiddleware` 설정에 따라 이메일은 `REDACTED_EMAIL`로, 카드 번호는 마지막 4자리를 제외하고 `*`로 마스킹 처리됨.
- `redact` 전략은 정보를 완전 마스킹, `mask` 전략은 일부만 마스킹.
- 어떤 전략을 사용할지는 상황에 따라 선택 가능.
- 프롬프트가 마스킹된 형태로 AI 모델에 전송됨.
- **정규식** 기반으로 **탐지기**를 만들어 `custom type` 생성.
### Custom PII Detector
- 커스텀 PII 미들웨어 생성.
- `phone_number_detector_regex = r"\b(010)[-\s]?({\d{3,4}})[-\s]?(\d{4})\b"`
- `phone_masking_middleware = PIIMiddleware(`
    - `#pii_type`: 커스텀 이름 지정
        - `pii_type="phone_number",`
    - `#detector`: 정규식 전달
        - `detector=phone_number_detector_regex,`
    - `#strategy`: 마스킹
        - `strategy="mask",`
        - 마스킹은 기본적으로 마지막 4자리를 제외하고 마스킹.
    - `#apply_to_input`: 사용자 입력에 적용
        - `apply_to_input=True,`
    - `)`
- **정규식 기반 커스텀 PII 탐지기**:
- `pii_type`: 커스텀 이름 지정 (예: `phone_number`).
- `detector`: 정규식 전달.
- 예시: 한국 핸드폰 번호 `010` - (3\~4자리 숫자) - (4자리 숫자) 패턴 탐지.
- 탐지된 타입의 **블록 방식** 지정 필요.



## Custom PII Detector (정규식 기반) 활용
- `PIIMiddleware`를 이용해 정규식 기반의 **커스텀 PII 탐지기**를 만들 수 있음.
- **한국 휴대폰 번호 정규식 예시**:

```python
phone_number_detector_regex = r"\b(010)[-\s]?({\d{3,4}})[-\s]?(\d{4})\b"
```
- **커스텀 PII 미들웨어 생성**: `PIIMiddleware`에 다음 인자들을 전달.
    - `pii_type`: 커스텀 이름 지정 (예: `"phone_number"`).
    - `detector`: 위에서 정의한 정규식(`phone_number_detector_regex`) 전달.
    - `strategy`: 마스킹 전략 (예: `"mask"`). `mask`는 기본적으로 마지막 4자리를 제외하고 마스킹함.
    - `apply_to_input`: 사용자 입력에 적용할지 여부 (예: `True`).

```python
# 커스텀 PII 미들웨어 생성
phone_masking_middleware = PIIMiddleware(
    pii_type="phone_number",
    detector=phone_number_detector_regex,
    strategy="mask",
    apply_to_input=True,
)
```
- 이렇게 생성된 커스텀 미들웨어를 `create_agent` 함수의 `middleware` 인자에 추가하여 사용.

```python
agent = create_agent(
    model=model,
    tools=[save_customer_feedback],
    middleware=[phone_masking_middleware],
)
```
- **활용 예시**: 사용자가 `안녕하세요, 제 핸드폰 번호는 010-1234-5678 입니다. 등록해주세요.`라고 입력하면, `HumanMessage`의 `content`는 `안녕하세요, 제 핸드폰 번호는 ***-****-5678 입니다. 등록해주세요.`와 같이 마스킹되어 Agent에 전달됨.
## Custom PII Detector (정규식 기반) 활용 (계속)
- `pii_type`을 `"phone_number"`로 임의 지정.
- `detector`에 위에서 정의한 정규식 `phone_number_detector_regex` 전달.
- `strategy`는 `"mask"` 사용 (기본적으로 마지막 4자리를 제외하고 마스킹).
- 사용자 입력에 적용 (`apply_to_input=True`).
## Custom PII Detector (정규식 기반) 활용 (계속)
- Agent 생성 시 `middleware` 인자에 커스텀 미들웨어 추가.
- 사용자 입력에 핸드폰 번호가 포함된 경우, 설정에 따라 마스킹 처리되어 Agent에 전달됨.
    - 예: `안녕하세요, 제 핸드폰 번호는 010-1234-5678 입니다. 등록해주세요.` -> `안녕하세요, 제 핸드폰 번호는 ***-****-5678 입니다. 등록해주세요.`
- 개인 정보 마스킹 상태로 AI에 전달되어 응답 생성.
## Custom PII Detector (정규식 기반) 활용 (계속)
- 에이전트 호출 결과, 입력된 핸드폰 번호가 `***-****-5678`처럼 마스킹되어 전달되는 것을 확인.
- `HumanMessage`에서 `content`가 마스킹된 형태로 표시됨.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- `api_key`와 같이 특정 패턴의 정보가 감지되면 `strategy="block"` 설정을 통해 에러를 발생시켜 실행을 중단시킬 수 있음.
### Custom PII Detector (정규식 기반) 활용 (계속)
- `api_key` 형태 정보 감지 시 `strategy="block"` 설정으로 에러 발생 및 실행 중단 가능.
- 에이전트 실행 시, `api_key` 형태가 감지되면 에러 발생 후 중단.
### Built-in middleware: PII detection (개인 정보 탐지) 활용 (계속)
- `api_key` 형태 정보 감지 시 `strategy="block"` 설정으로 에러 발생 및 실행 중단 가능.
- 텍스트 컨텐츠 내 API 키가 감지되면 에러 발생.
- 마스크 처리 대신 차단하여 에러를 발생시키는 방법.
- 에이전트 실행 시, `api_key` 형태가 감지되면 에러 발생 후 중단.
### Built-in middleware: Summarization (대화 요약)
- 다중 턴 에이전트 구현 시 사용.
- **모델**: 요약 작업을 수행할 LLM 모델 지정 (필수).
- **Trigger**: 메시지 개수나 토큰 수 등 요약 기능이 실행될 '발동 조건' 설정.
- **Keep**: 요약 실행 후에도 문맥 유지를 위해 원본 그대로 남겨둘 '최신 대화' 범위.
- **Summary\_prompt**: 기본 템플릿 대신 구체적인 요약 스타일을 지시할 '커스텀 프롬프트'.
- **Trim\_tokens\_to\_summarize**: 요약 모델에 입력할 대화 내용이 너무 길지 않도록 제한하는 '최대 토큰 수'.
- 다중 턴 에이전트에서 메시지 수가 많아지면 AI 모델이 입력받을 수 있는 **토큰 수** 초과 가능.
- 너무 많은 대화가 쌓이면 AI가 너무 많은 정보를 처리해야 함.
### Built-in middleware: Summarization (대화 요약) 활용 (계속)
- 다중 턴 에이전트에서 메시지 수가 많아지면 AI 모델이 입력받을 수 있는 **토큰 수** 초과 가능. 성능 저하 발생. 너무 많은 대화가 쌓이면 AI가 너무 많은 정보를 처리해야 함.
- 특정 토큰 수 또는 메시지 수가 임박하면 대화를 요약.
- 요약본을 갖고 원본 대화는 삭제. 요약본부터 다시 대화 축적.
### Built-in middleware: Summarization (대화 요약) 활용 (계속)
- **Summarization 미들웨어**: 다중 턴 에이전트 구현 시 사용. 대화가 길어질 때 요약하는 기능.
- 다중 턴 에이전트에서 메시지 수가 많아지면 AI 모델이 입력받을 수 있는 **토큰 수** 초과 가능. 성능 저하 발생. 너무 많은 대화가 쌓이면 AI가 너무 많은 정보를 처리해야 함.
- 특정 토큰 수 또는 메시지 수가 임박하면 대화를 요약.
- 요약본을 갖고 원본 대화는 삭제. 요약본부터 다시 대화 축적.
- 요약 작업 수행할 **LLM 모델** 지정 (필수).
- **Trigger**: 요약 기능 실행 '발동 조건' (메시지 개수, 토큰 수 등) 설정.
- **Keep**: 요약 후 문맥 유지를 위해 남겨둘 '최신 대화' 범위 설정.
- **Summary\_prompt**: 기본 템플릿 대신 구체적인 요약 스타일 지시 '커스텀 프롬프트' 설정.
- **Trim\_tokens\_to\_summarize**: 요약 모델 입력 대화 내용 최대 토큰 수 제한.
- `summary_prompt`: 기본 템플릿 대신 구체적인 요약 스타일을 지시하는 **커스텀 프롬프트** 작성. 마치 시스템 프롬프트처럼 요약 시 어떤 스타일을 해야 하는지, 뭘 주의해야 하는지 지시.
- `trim_tokens_to_summarize`: 요약 모델에 입력할 대화 내용이 너무 길지 않도록 제한하는 **최대 토큰 수** 설정.

```python
agent = create_agent(
    model,
    tools,
    middleware=[
        SummarizationMiddleware(
            model="gpt-5-nano",
            trigger={"messages": 5},
            keep={"messages": 10},
            trim_tokens_to_summarize=4000
        ),
    ],
    checkpointer=InMemorySaver(),
)
```
- `model`: 요약에 사용할 LLM 모델 지정 (여기서는 `gpt-5-nano`).
- `trigger`: 요약이 실행될 조건 설정. `{"messages": 5}`는 5개의 메시지마다 요약을 트리거.
- `keep`: 요약 후에도 유지할 최신 메시지 수. `{"messages": 10}`은 최신 10개 메시지를 유지.
- `trim_tokens_to_summarize`: 요약 모델에 입력할 대화 내용의 최대 토큰 수 (여기서는 4000).
- `checkpointer=InMemorySaver()`: `SummarizationMiddleware`는 `checkpointer`와 함께 사용해야 함.
### Custom middleware (커스텀 미들웨어)
- LangChain은 **Built-in middleware** 외에 사용자가 직접 정의하는 **Custom middleware**도 지원.
### Custom middleware (커스텀 미들웨어) (계속)
- **개념**: `Agent`가 작동하는 특정 순간에 개입(`hook`)하도록 직접 미들웨어 개발 가능.
- **방식**:
    - 데코레이터 방식: 단일 훅을 간단하게 구현 시 적합.
    - 클래스 방식: 여러 훅을 포함한 복잡한 미들웨어 구현 시 적합.
- 지금까지는 랭체인 개발자들이 미리 구현해 놓은 **Built-in** 환경에서만 사용.
### Custom middleware (커스텀 미들웨어) (계속) 및 Structured output
- `Agent` 작동 특정 순간에 개입(`hook`)하도록 직접 개발 가능.
- 데코레이터 방식: 단일 훅 간단 구현 시 적합.
- 클래스 방식: 여러 훅 포함 복잡 구현 시 적합.
- `before_agent`, `before_model`, `wrap_tool_call`, `wrap_model_call`, `after_model`, `after_agent` 등 훅 사용.
- **Structured output**: 다음 작업을 위해 답변을 특정 형태로 파싱할 때 사용.
    - 스키마 (class) 생성.
    - `model.with_structured_output` 사용 새 모델 객체 생성.
    - 예시:

```python
from pydantic import BaseModel, Field

class Movie(BaseModel):
    """상세한 영화 정보."""
    title: str = Field(description="영화의 제목")
    year: int = Field(description="개봉 연도")
    director: str = Field(description="영화 감독 이름")
    rating: float = Field(description="영화 평점 (10점 만점)")

model_with_structure = model.with_structured_output(Movie)
response = model_with_structure.invoke("영화 인셉션에 대해 설명해 주세요")
```
### Custom middleware (커스텀 미들웨어) (계속)
- **구조화된 출력 (Structured output)**: AI 모델의 답변을 특정 데이터 형태로 **파싱**하고자 할 때 사용.
    - 데이터 **스키마 (class)** 생성.
    - `model.with_structured_output`을 사용하여 새로운 모델 객체 생성.
    - 스키마대로 답변을 생성하는 모델 객체 생성.
### Custom middleware (커스텀 미들웨어) (계속)
- **구조화된 출력 (Structured output)**: AI 모델의 답변을 특정 데이터 형태로 **파싱**하고자 할 때 사용.
    - 데이터 **스키마 (class)** 생성.
    - `model.with_structured_output`을 사용하여 새로운 모델 객체 생성.
    - 스키마대로 답변을 생성하는 모델 객체 생성.
- Agent의 실행 결과를 자연어가 아닌 특정 포맷의 구조화된 데이터로 파싱 가능.
    - case 1) 고객의 컴플레인 메일을 Agent가 응답 생성 -> 일반 자연어 답변 생성
    - case 2) Agent가 메일의 의도, 감정 상태, 요약, 다음 수행 업무 등을 분석 후 구조에 맞춰 데이터 생성 -> 구조화된 답변 생성
- 사용자가 자연어로 컴플레인, 질문, 주문 취소 등을 입력하면 Agent가 구조화된 답변을 생성.
- **구조화된 출력(Structured output)**: 자연어 입력을 받아 Agent가 특정 포맷으로 데이터를 파싱하여 데이터베이스에 저장.
- 예시: 고객의 자연어 입력을 파악, 의도를 분석하여 구조화된 형태로 저장.
### Custom middleware (커스텀 미들웨어) (계속)
- Agent가 메일의 의도(예: 컴플레인, 질문, 반품 요청)를 파악.
    - 컴플레인이면 1번, 단순 질문이면 2번 등으로 분류.
- 해당 의도에 대한 조치를 누가 해야 하는지 파악 (예: 배송팀).
### Custom middleware (커스텀 미들웨어) (계속)
- Agent가 메일의 의도, 감정 상태, 요약, 다음 수행 업무 등을 분석 후 구조에 맞춰 데이터를 생성 (구조화된 답변 생성).
- Agent가 단순히 자연어로 응답하는 게 아니라, 구조화된 형태로 응답/출력해야 DBMS에 저장 가능.
- 이후 대응을 누가 해야 하는지 필드에 작성할 수도 있음.
### Custom middleware (커스텀 미들웨어) (계속) 및 Structured output 활용
- Agent가 메일의 의도, 감정 상태, 요약, 다음 수행 업무 등을 분석 후 구조에 맞춰 데이터 생성해야 하는 상황에서 **구조화된 답변**이 필요.
- 데이터 후작업이 필요한 경우, 구조화된 답변 생성.
- **구조화된 답변** 생성을 위해 데이터 구조를 먼저 정의해야 함.
- `Pydantic`을 활용하여 데이터 구조 정의.
- 예: 이메일 내용 분석을 위한 스키마 작성.
    - `intent`: 이메일의 주된 의도 (예: complaint, inquiry 등).
    - `sentiment`: 이메일의 감정 상태 (예: positive, negative, neutral).
    - `summary`: 이메일 내용 요약.
    - `next_action`: 에이전트가 수행해야 할 다음 단계 (예: 회신, 확인, 무시 등).
### Custom middleware (커스텀 미들웨어) (계속) 및 Structured output 활용 (계속)
- `Pydantic`을 활용하여 데이터 구조 정의 (이메일 내용 분석 스키마 예시):
    - `intent`: 이메일의 주된 의도 (`complaint`, `inquiry` 등).
    - `sentiment`: 이메일의 감정 상태 (`positive`, `negative`, `neutral`).
    - `summary`: 이메일 내용 요약.
    - `next_action`: 에이전트가 수행해야 할 다음 단계 (`회신`, `확인`, `무시` 등).

```python
from pydantic import BaseModel, Field
from typing import Literal

class EmailAnalysis(BaseModel):
    """이메일 내용을 분석한 결과 구조."""
    intent: Literal["complaint", "inquiry", "confirmation", "other"] = Field(description="이메일의 주요 의도 (예: complaint=불만, inquiry=문의, confirmation=확인, other=기타)")
    sentiment: Literal["positive", "negative", "neutral"] = Field(description="이메일의 감정 상태")
    summary: str = Field(description="이메일 내용 요약")
    next_action: str = Field(description="에이전트가 수행해야 할 다음 단계 (예: 회신, 확인, 무시 등)")
```
- `intent` 필드: 이메일의 주요 의도 (불만, 문의, 확인, 기타) 선택 가능.
- `sentiment` 필드: 고객 감정 상태 (긍정, 부정, 중립) 선택.
- `summary` 필드: 이메일 내용 요약 (string 형태).
- `next_action` 필드: 에이전트가 수행할 다음 업무.
## Custom middleware (커스텀 미들웨어) 및 Structured output 활용 (계속)
- 정의한 스키마 (`EmailAnalysis`)를 `create_agent`에 전달하여 에이전트가 구조화된 답변을 생성하도록 설정.
- `response_format` 인자에 `ToolStrategy`를 사용하여 `EmailAnalysis` 스키마를 전달.
    - `ToolStrategy`는 `langchain.agents.structured_output`에서 임포트.

```python
from langchain.agents import create_agent
from langchain.agents.structured_output import ToolStrategy
from langchain.agents.middleware import LLMToolEmulator

agent = create_agent(
    model="gpt-5-nano",
    tools=[send_email_tool, read_email_tool],
    response_format=ToolStrategy(EmailAnalysis), # ToolStrategy에 구조 전달
    middleware=[
        LLMToolEmulator(model="gpt-5-nano"),
    ],
)
```
- 이렇게 설정하면 에이전트가 `invoke()`될 때 `EmailAnalysis` 스키마에 맞춰 구조화된 응답을 생성하게 됨.
### Custom middleware (커스텀 미들웨어) 및 Structured output 활용 (계속) 및 Agent 호출
- `agent = create_agent` 호출 시 `response_format` 인자에 `ToolStrategy`를 사용하여 `EmailAnalysis` 스키마 전달.
- 위 설정 시 `agent.invoke()`될 때 `EmailAnalysis` 스키마에 맞춰 구조화된 응답 생성.

![03:23:32](hover-notes-images/screenshot-01KJ21VD9YH4CMM4QQ94HA6F3D.png)
[03:23:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12212.022989s)
### Custom middleware (커스텀 미들웨어) 및 Structured output 활용 (계속)
- `create_agent` 호출 시 `response_format` 인자에 `ToolStrategy`를 사용하여 `EmailAnalysis` 스키마 전달.
- 위 설정 시 `agent.invoke()`될 때 `EmailAnalysis` 스키마에 맞춰 구조화된 응답 생성.
- `response_format`을 `ToolStrategy`로 전달.

![03:24:14](hover-notes-images/screenshot-01KJ21X190074K4ZPYRK80NE0F.png)
[03:24:14](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=12254.248729s)
### Custom middleware (커스텀 미들웨어) 및 Structured output 활용 (계속)
- `response = agent.invoke()` 시 `messages`에 `role` (user) 과 `content` (최근 온 메일 확인하고 고객의 의도와 감정, 요약, 그리고 어떤 행동이 필요한지 분석하세요) 전달.
- Agent에게 `invoke`를 시켜서 온 메일을 확인하고 고객의 의도, 감정, 요약을 분석하도록 함.
- `agent.invoke()` 시 `messages`에 `role` (user) 과 `content` (최근 온 메일 확인하고 고객의 의도와 감정, 요약, 그리고 어떤 행동이 필요한지 분석하세요) 전달.
- Agent에게 `invoke`를 시켜서 온 메일을 확인하고 고객의 의도, 감정, 요약을 분석하도록 함.
- `agent.invoke()`에 `content`로 "최근 온 메일 확인하고 고객의 의도와 감정, 요약, 그리고 어떤 행동이 필요한지 분석하세요"를 요청할 수 있는 이유:
    - `create_agent` 함수에 `read_email_tool`이 포함되어 **메일 확인**이 가능함.
    - `response_format=ToolStrategy(EmailAnalysis)` 설정을 통해 `EmailAnalysis` 스키마에 맞춰 **의도, 감정, 요약, 다음 행동**을 분석하도록 강제했기 때문.
### Custom middleware (커스텀 미들웨어) 및 Structured output 활용 (계속)
- `LLMToolEmulator`가 `read_email_tool`을 통해 가상 이메일 생성.
- 가상 이메일을 분석 후 데이터 스키마대로 답변 생성.
- `ToolMessage`에 `tool`의 리턴 값이 담겨 옴.
- `structured_response` 키에 `EmailAnalysis` 스키마에 따른 분석 결과가 저장됨.
- `LLMToolEmulator`가 흉내 내는 답변 생성.
- `agent.invoke()`를 통해 메일 확인, 의도/감정/요약 분석.
    - `create_agent`에 `read_email_tool` 포함 -> 메일 확인 가능.
    - `response_format=ToolStrategy(EmailAnalysis)` -> 스키마 맞춰 분석 강제.
- `ToolMessage`에 `tool` 리턴 값, `structured_response` 키에 `EmailAnalysis` 스키마 분석 결과 저장.
### Custom middleware (커스텀 미들웨어) 및 Structured output 활용 결과
- `structured_response` 키에 `EmailAnalysis` 스키마에 따른 분석 결과 저장됨.
- `intent`, `sentiment`, `summary`, `next_action` 필드에 값 할당.
- `response["structured_response"]`로 **구조화된 답변** 접근 및 출력.
- 스키마 작성 후 `response_format`에 `ToolStrategy`로 전달하여 원하는 구조로 답변.
- `create_agent` 호출 시 스키마 전달.
- `response` 키의 `structured_response`로 접근.