---
title: Conversational vs non-conversational AI agents - YouTube
description: >-
  Agent starter pack → https://goo.gle/4iZiz35School agent sample →
  https://goo.gle/3E4MGrfWhat's the difference between a conversational agent
  and a non-conve...
author: conversational AI agents - YouTube
source: >-
  https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

- **대화형 에이전트 (Conversational agents)**:
- 다이나믹한 경험 제공
- 다중 턴 상호작용 (Multi-turn interactions) 지원
- 복잡한 쿼리 분석 (Complex query analysis) 가능
- 목표 지향적 (Goal-oriented)
- **비대화형 에이전트 (Non-conversational agents)**:
- 더 간단한 디자인
- 단일 작업 지향적 (Single-task oriented)
- 기본적인 질문 응답
- 제한적인 분석
- **비대화형 에이전트**는 간단한 질문에 답하지만, 복잡한 사용자 목표나 쿼리 이해를 위한 분석 능력은 부족하다. 하지만 중요성이 덜한 것은 아니다.
- 챗봇 디자인 및 구축에 대한 자료가 많음. `Dialogflow` 같은 도구 활용.
- **대화형 에이전트**는 몇 가지 논리적 구성 요소가 필요.
- **대화형 에이전트의 논리적 구성 요소**:
- **프롬프트 템플릿**: 사용자 질문에 대한 응답 형식.
- **도구 또는 기능**: 작업을 수행하는 데 필요한 외부 기능.
- **상태 관리 또는 기억**: 대화의 이전 상태를 추적하고 기억하는 기능.
- **사고 사슬 또는 반성**을 수행할 수 있는 **LLM**: 복잡한 추론 및 의사 결정.
- 간단한 **LLM**을 대화 흐름에 사용할 수 있지만, 때로는 흐름을 더 직접적으로 제어해야 할 수도 있다.
- 사용자가 질문을 하면 **LLM**이 **사고 사슬 (Chain of Thought)**을 수행하도록 할 수 있다.
- 질문에 답하기 위해 수행해야 할 단계들을 생성한다.
- 각 단계를 단일 턴 **LLM**에 전달하여 실행한다.
- **사고 사슬 (Chain of Thought)**을 분해해야 하는 경우, 더 복잡한 에이전트 필요. 상호작용과 반복을 통해 목표 달성.
- **프롬프트 템플릿**:
- 단일 **LLM**이 다양한 에이전트 역할 수행 가능.
- 템플릿에 따라 역할 부여.
- 최상위 에이전트 템플릿은 시스템 지침 제공.
- 비즈니스 컨텍스트, 목표 등을 포함.
### 프롬프트 템플릿
- **에이전트 템플릿**:
- 시스템 지침 제공
- 구체적인 속성
- 관련 맥락
- **태스크 특정 템플릿** 추가 가능: 특정 작업 수행에 필요.
- 예: 데이터 분석 프롬프트 템플릿
    - 에이전트가 SQL 사용자 역할 수행 (BigQuery).
    - 유효한 SQL 생성.
### 도구 (Tools) 및 기능 (Functions)
- LLM이 필요하다고 판단 시 **RAG (Retrieval-Augmented Generation)** 쿼리 도구 생성 가능.
- 예시: 사용자의 청구서 관련 질문에 답변 시, 약관 또는 FAQ에서 특정 답변 검색.
- 도구는 글로벌 에이전트 또는 특정 에이전트만 접근 가능.
- 애플리케이션에서 함수를 만들고 연결하는 것과 유사.
- 에이전트가 각 기능의 능력을 이해할 수 있도록 메타데이터 중요.
- 함수의 목적 명확히 해야 함.
### 프롬프트 템플릿 확장
- 에이전트가 도구나 기능을 호출할 때, 입력과 응답이 메타데이터에 명확히 나타나야 한다.
- 이는 특정 시나리오에 따라 열쇠 또는 카드를 사용하는 것과 유사하다.
- 실제 애플리케이션에서 매우 다를 수 있으므로 메타데이터를 갖는 것이 좋다.
- **상태 관리**: 에이전트의 **메모리**에 대한 내용.
- 에이전트 내에서 발생하는 작업에 대한 특정 정보를 저장하고 검색하는 방법이 필요.
- 사용자 정보 또는 에이전트 작업 수행의 결과물 등.
- **상태 관리**: 에이전트의 메모리는 애플리케이션 개발에서의 상태 관리와 유사.
- 애플리케이션 개발 패턴을 활용하여 사용 편의성을 높일 수 있다.
- 펫 케어 관련 질문에 응답하는 간단한 대화형 에이전트 예시.

![00:05:00](hover-notes-images/screenshot-01KJD4V5JSZRY19ZEGXJJNST9P.png)
[00:05:00](https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25&t=300.162676s)

![00:05:05](hover-notes-images/screenshot-01KJD4T828C6X0FXY6J7185Y0B.png)
[00:05:05](https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25&t=305.458678s)

![00:05:11](hover-notes-images/screenshot-01KJD4VXCSM5GDD749WNC18WD9.png)
[00:05:11](https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25&t=311.939687s)

![00:05:17](hover-notes-images/screenshot-01KJD4TP2WYFHS9KGHT8RVA7MZ.png)
[00:05:17](https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25&t=317.44182s)

![00:05:24](hover-notes-images/screenshot-01KJD4TW4M5MD72XE5ABPK8CFX.png)
[00:05:24](https://www.youtube.com/watch?v=Zgdg8MPrGZg&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=25&t=324.880141s)
### 펫케어 에이전트 예시 구현
- **`routingAgent.ts`&#32;(라우팅 에이전트)**:
    - `ai.definePrompt`를 사용해 에이전트 정의.
    - `name`: 'petCareAgent' (펫케어 에이전트 이름).
    - `description`: 펫 관련 모든 것을 돕는 에이전트.
    - `tools`: `[searchSupplies]` (사용할 도구 목록).
    - `system` 프롬프트: 펫케어 전문가 역할 부여, 사용자 질문에 도구를 사용하도록 지시.
- **`tools.ts`&#32;(도구 정의)**:
    - `ai.defineTool`을 사용해 `searchSupplies` 도구 정의.
    - `name`: 'searchSupplies'.
    - `description`: 특정 기준에 맞는 강아지 용품을 찾을 때 사용.
    - `inputSchema`: `description` (검색 설명), `purpose` (활동 목적) 등을 포함.
- **`genkit.ts`&#32;(상태/메모리 관리)**:
    - `ai.defineHelper`를 사용해 `userContext` 정의.
    - `state: AgentState`를 통해 이전 대화 내용 기억 (예: 이전에 질문했던 펫 정보).
- **터미널 상호작용 예시**:
    - 사용자 질문: "what do you have for training tools?"
    - 에이전트 응답: 훈련 도구 목록 제공.
    - `Tools Used`: `searchSupplies({"purpose": "training"})` 호출을 통해 도구가 사용되었음을 확인.
### 펫케어 에이전트 예시 구현 (계속)
- **`routingAgent.ts`**: 질문 유형과 에이전트의 문제 해결 접근 방식 정의.
- **도구 (Tools)**: 에이전트에 플러그인되는 함수 또는 도구들.
- **상태 관리 (State Management)**: 간단한 상태 또는 메모리 관리 예시.
- **상태/메모리 관리**: 과거 대화 내용을 기억하여 어떤 펫에 대해 질문했었는지 등을 기억.
- **터미널 상호작용 예시**: 계속해서 훈련 도구 관련 질문에 `searchSupplies({"purpose": "training"})` 도구를 호출하여 적절한 답변을 제공함. 이는 에이전트가 도구를 성공적으로 활용했음을 보여준다.
- 이 예시를 바탕으로 **템플릿 변경**을 통해 다양한 유스케이스에 맞춰 에이전트를 확장하거나 수정할 수 있다.
- 대화형 에이전트 시작을 위한 더 많은 자료는 설명란에서 확인할 수 있다.