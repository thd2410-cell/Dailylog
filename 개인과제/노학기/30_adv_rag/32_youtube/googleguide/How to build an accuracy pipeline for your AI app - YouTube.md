---
title: How to build an accuracy pipeline for your AI app - YouTube
description: >-
  Evaluating agents with ADK code lab → https://goo.gle/3NRVhSB Evaluating
  single LLM outputs With Vertex AI evaluation code lab →
  https://goo.gle/4jYfYZ0 Larg...
author: YouTube
source: >-
  https://www.youtube.com/watch?v=SHe6ylu_f1Q&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=5
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

- 애플리케이션은 버그를 가짐. LLM과 통합된 앱도 마찬가지.
- LLM은 때때로 **환각(hallucinate)**을 일으킴.
- 오늘은 환각 다루기에 대해 이야기할 것임.
### 환각(Hallucination) 정의
- LLM이 완전히 말이 안 되는 내용을 생성하는 경우.
- LLM이 학습 데이터 또는 주어진 맥락과 일치하지 않는 내용을 생성하는 경우.
- LLM이 가진 다른 **ground source of truth**와 일치하지 않는 내용을 생성하는 경우.
### 부정확성(Inaccuracy)과 프로그래머의 역할
- LLM의 부정확성에 초점을 맞춤.
- 프로그래머가 AI 애플리케이션의 정확성에 대한 **신뢰**를 얻기 위해 할 수 있는 일.
- 많은 연구가 진행 중이며, 시리즈로 다룰 수 있을 정도의 양.
- 핵심 **키워드**, 기본 **어휘**, **개념**에 집중.
- 애플리케이션과 문제 영역을 이해하는 것이 중요.
### 정확도 이해의 중요성
- 시스템 정확도에 대한 **신뢰**를 얻기 위해 정확도에 대한 **정의** 필요.
- 정확도 기준은 **가이드라인** 또는 **데이터**에서 얻을 수 있음.
- 데이터 예시:
- **질문-답변** 쌍으로 구성된 프롬프트.
- 기존 시스템 (예: **고객 서비스 에이전트**).
- 서비스 약관 준수 여부 확인.
- 기존 고객 상호 작용 데이터를 활용 가능.
- LLM을 사용하여 데이터를 생성할 수도 있음. 이를 **합성 데이터(synthetic data)**라고 부름.
- LLM을 사용하면 수동으로 할 때보다 훨씬 나음.
- 데이터가 있다면 애플리케이션의 정확성을 언제 테스트할지 고려해야 함.
- BDD(Behavior-Driven Development) 악몽을 겪을 수 있음.
- 정확성 평가는 시스템 테스팅의 한 형태.
- 시스템 다이어그램을 통해 테스팅 논의.

```javascript

```

Input -> App -> Output

```javascript
- **AI 정확도** 정의 및 자동화된 테스팅 형태로 만들기.
```
- **정확도 파이프라인(Accuracy Pipeline)**
- 입력(Input) -> 앱(App) -> 출력(Out) 과정.
- 각 단계의 정확성을 평가하는 방법이 중요.
- **정확성 테스트 방법**
- 사람이 직접 응답을 확인하고 평가.
- 이미 정확하다고 알려진 출력 예시가 있는 경우, 다양한 알고리즘을 사용하여 비교.
### 정확도 파이프라인(Accuracy Pipeline) 테스트
- 애플리케이션의 출력이 기존의 '좋은' 출력과 얼마나 유사한지 확인.
- 더 효과적인 평가 방법은 또 다른 LLM 또는 AI 모델을 사용하여 응답의 다양한 요소를 분석하는 것.
- LLM에게 채점 기준(grading rubric)을 제공하여 응답의 각 범주를 평가하게 할 수 있음.
- 예: 응답이 사용자의 초기 프롬프트와 일치하는가?
- LLM 응답 평가를 위한 **채점 기준(rubric)**:
- **유용성(Usefulness)**: 응답이 유용한가?
- **정확성(Accuracy)**: 응답이 정확한가?
    - **정확성(Accurate)**: 제공된 맥락에 근거하는가?
    - **스타일(Style)**: 문법적으로 정확하고 적절한 어조를 사용하는가?
- **일관성(Consistency)**: 가이드라인/시스템 지침을 준수하는가?
- LLM을 사용하여 응답의 다양한 요소를 분석하고 평가할 수 있음.
- LLM에게 채점 기준을 제공하여 응답의 각 범주를 평가하게 할 수 있음.
- LLM 호출을 통해 응답을 평가.
- LLM을 사용하여 AI 애플리케이션을 평가할 수 있음.
- **유용성**, **정확성**, **스타일**, **일관성** 등을 테스트하는 적절한 프롬프트 작성.
- 이러한 프롬프트는 **유닛 테스트**의 한 형태로 간주할 수 있음.
- 유닛 테스트와 마찬가지로 **체크인** 시마다 실행해야 함.
- 정확성 테스트 실행 빈도:
- 테스트 실행 속도에 따라 빈도 결정.
- 빠른 테스트: 자주 실행.
- 느린 테스트: 통합 테스트/기능 테스트처럼 야간 또는 릴리스 후보 생성 전에 실행.
- 팀과 테스트에 적합한 방식으로 결정.
- 다양한 모델 또는 모델 버전에 대해 테스트 실행 가능.
- 더 저렴하면서도 충분히 정확한 모델을 찾을 수 있는지 확인.
### 다중 에이전트 시스템(Multi-Agent System) 정확성 테스트
- **에이전트(Agent)**와 **오케스트레이터(Orchestrator)** 필요.
- **입력(Input)**을 받아 **출력(Output)**을 생성.
- 다중 에이전트 시스템의 응답이 **정확(accurate)**하고 **유용(useful)**하며 **사실에 기반(grounded in truth)**해야 함.

![00:06:54](hover-notes-images/screenshot-01KJD7B9YWK0MBVN1NVYE1P168.png)
[00:06:54](https://www.youtube.com/watch?v=SHe6ylu_f1Q&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=5&t=414.301252s)

![00:08:10](hover-notes-images/screenshot-01KJD7DM6YC6YPEZEM9K5X5625.png)
[00:08:10](https://www.youtube.com/watch?v=SHe6ylu_f1Q&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=5&t=490.316883s)
### 다중 에이전트 시스템 정확성 테스트 (계속)
- 모든 **에이전트** 단계에서 **평가(evaluation)**를 삽입 가능.
- 각 에이전트가 정확하고 기준을 충족하는지 확인.
- 정보가 시스템의 다른 부분으로 전달되기 전에 확인하는 것이 중요.
- **다중 에이전트 시스템**에서 각 **에이전트** 단계에 **평가(evaluation)**를 추가하는 것이 중요.
- **오케스트레이터(Orchestrator)**가 계획한 내용을 실행 전에 평가하여 계획이 적절한지 확인하고, 그렇지 않다면 LLM 호출이나 도구 호출 전에 계획을 재작성해야 함.
- 온라인 평가(Online Eval)를 통해 정확도를 높일 수 있음.
- 온라인 평가(Online Eval)를 추가하는 것은 **트레이드오프(trade-off)**가 될 수 있지만, 대부분의 경우 결과를 향상시킬 수 있음.
- **온라인 평가(Online Eval)**가 항상 효과적인 것은 아님. 하지만 LLM을 사용하여 각 단계별로 평가 가능.
- LLM을 사용하여 응답을 평가할 때, 오류가 발생한 **에이전트**를 찾아 수정 가능.
- 오류가 다른 단계로 전파되는 것을 방지 가능.
- 문제를 조기에 발견하고 수정 가능.
- **온라인 평가(Online Eval)** 추가는 트레이드오프가 될 수 있지만, 대부분의 경우 결과 향상 가능.
- **오케스트레이터**가 사용자에게 명확성을 요청하여 시스템 전체를 다시 실행하기 전에 확인 가능.
- AI 모델을 사용하여 AI 애플리케이션의 정확성 판단 가능.
- 대규모(scale)로 정확성 테스트를 쉽게 수행 가능.
- 설명(description)에 더 많은 링크가 게시되어 있음.

ADK 코드랩을 이용한 에이전트 평가 → [https://goo.gle/3NRVhSB](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbmJGUEVoeXF3eGl1QnY4NUNlWEV4NHNIXzJDd3xBQ3Jtc0tsRER1VVg1OVhaeFh6QjFKTEZudjUxdHhOamg1bHpOYWN6V29mYzNOaDMwN2l5b3MzZE1jWTlqT25rLU9oYkVvdHZUbldoQTEyVk1YTzVXX0s2SlZ5NlJFMS11NHdDRTVZNkI1dEt1X3J4LVJHemlBSQ&q=https%3A%2F%2Fgoo.gle%2F3NRVhSB&v=SHe6ylu_f1Q)
Vertex AI 평가 코드랩을 이용한 단일 LLM 출력 평가 → [https://goo.gle/4jYfYZ0](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbnlRc0stY0hmYVZpMVV3bWFuTzhpODlTQlcxUXxBQ3Jtc0ttdTZ3WE1wRVJMeTQyTVhnYnBCWlFKTnpKSUxSeE9sRFMwam1BZlpYYVY0Q1dKS3FmRVVGZHpqelpCcjZxNnY1MkNpTVBjQlZnVGdXYzhjZDNTQkVrWWpna2t5S1podGYwZVAxNzYwenA3VW1EOU5lSQ&q=https%3A%2F%2Fgoo.gle%2F4jYfYZ0&v=SHe6ylu_f1Q)

Vertex AI Gen AI 평가 서비스의 에이전트 평가 → [https://goo.gle/3M0l3Dw](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqa3B5TDJ4cERHeWNhbWxCQjYxLVFkcTBqV2JJQXxBQ3Jtc0tsd3FHWVRVbHRBNGtMcTZZWGNuczVHRlgtUk1DOUxaczhJdDIybERWTlZMVFEyYmlJUmdvc0N6bnRuOF8xUUN0ZGtjaW9DMVl5ZHNRaW9SenI2RVFramZNYUFMM0Nqa0E2a21GRnZyV0VJMTFGdzd6bw&q=https%3A%2F%2Fgoo.gle%2F3M0l3Dw&v=SHe6ylu_f1Q)