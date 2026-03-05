---
title: Evaluating and Debugging Non-Deterministic AI Agents - YouTube
description: >-
  Evaluate your ADK Agents → https://goo.gle/3EID0TM Evaluate Gen AI agents  | 
  Generative AI on Vertex AI → https://goo.gle/451lJQf Non-determinism means
  that...
author: Deterministic AI Agents - YouTube
source: >-
  https://www.youtube.com/watch?v=4u64WEuQHYE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=23
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

- AI는 **비결정론적** (non-deterministic) 특성을 가짐.
- 이는 AI를 실제 소프트웨어에 사용 불가능하게 만들지 않음.
- 애플리케이션 및 AI 에이전트 설계 시 고려할 사항이 있음.
- AI의 비결정성 처리 첫 단계: **Temperature**를 0으로 설정? -> 정확하지 않음.
- Temperature 조정은 중요 부분.
- Temperature를 0으로 설정하는 것이 항상 최선은 아님.
- 창의성을 저해하고 반복적인 결과 초래 가능.
- AI의 매력과 가치를 떨어뜨릴 수 있음.
- 비결정성을 논할 때, 결정적인 응답이 정말 필요한지 먼저 판단해야 함.
- 대다수의 경우, 합리적인 응답이면 충분.
- AI의 비결정성 자체보다 **결과**가 문제.
- 비결정성으로 인해 LLM의 동작을 예측 불가.
- 해결책: **평가(Evaluation)**. 이전 시즌에서 다룬 내용.
- 이전 시즌에서 평가의 중요성 및 기본 평가 기법 논의.
- (참고: 관련 영상 링크는 설명 참조)
- AI 에이전트는 도구 활용.
- AI 에이전트의 도구 활용과 관련된 평가 기법.
- 간단한 방법: 에이전트 플로우의 각 단계마다 평가 추가.
- 예시: 예약 대행 에이전트.
- **Chain of Thought** 프롬프트 사용.
- 예약에 필요한 단계를 거치도록 함.
- 1단계: 사용자에게 필요한 정보 요청 후 추출 (인원수, 식단 제약 등).

![00:03:07](hover-notes-images/screenshot-01KJD46DRZJ2AQNGEJRD327DWV.png)
[00:03:07](https://www.youtube.com/watch?v=4u64WEuQHYE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=23&t=187.123711s)
- 2단계: 예약 API 또는 도구를 사용하여 사용자의 요구 사항에 맞는 레스토랑 검색.
- 3단계: 사용자에게 옵션 제시 후 선택 요청.
- 4단계: 실제 예약 진행.
- 각 단계 후 평가 추가하여 진행 상황 확인.
- 1단계 후, 대화 내용과 추출된 정보를 평가기에 전달하여 정보 추출 정확성 검증.
- 2단계에서 예약 API에 전달되는 정보의 정확성 검증.
- 각 단계 후 평가를 추가하여 진행 상황을 확인.
- 평가기가 문제를 발견한 경우:
- 전체 플로우 재시작.
- 사용자에게 오류 반환.
- AI 또는 알고리즘으로 오류 수정 시도 후 플로우 계속 진행.
- **Human-in-the-loop** 활용 가능.
- AI 에이전트 플로우에서 평가기가 문제 발견 시 대처 방법:
- 전체 플로우 재시작
- 사용자에게 오류 반환
- AI/알고리즘으로 오류 수정 시도 후 플로우 진행
- **Human-in-the-loop** 활용
- 생성형 AI를 사용하지 않는 시스템도 유사하게 작동.
- 예시: 코드 병합(merging code).
- 컴퓨터는 수십 년 동안 자체적으로 병합 처리.
- 처리 불가능한 병합 상황 발생 시, 필요한 정보를 인간에게 전달하여 해결.
- AI 에이전트 플로우에도 동일하게 적용 가능.
- 평가기가 AI 에이전트의 동작이 기준에 미달하는 부분을 식별하는 경우의 다른 옵션.
- 기본적인 소프트웨어 엔지니어링 적용.
- 시스템이 예상치 못한 출력을 생성할 수 있다고 가정해야 함.
-

```javascript
AI processes user input
↓
Unexpected output?
```
- AI 에이전트 설계 시 에러 **catch**, 합리적인 **default** 사용, 에러 핸들링 필요.
- 예상치 못한 출력에 대한 처리 중요.
- **디버깅**이 어려운 점이 있음.
- LLM 코딩 시 예상치 못한 동작 발생 가능.

![00:05:40](hover-notes-images/screenshot-01KJD4A6TW911E9H4PCMBXAS4V.png)
[00:05:40](https://www.youtube.com/watch?v=4u64WEuQHYE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=23&t=340.745984s)

![00:05:44](hover-notes-images/screenshot-01KJD4A9KY2HK37C2P4AT5RNAX.png)
[00:05:44](https://www.youtube.com/watch?v=4u64WEuQHYE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=23&t=344.162505s)
- AI 에이전트 플로우의 각 단계별 로깅 중요. 모든 단계에서 로깅을 해야 문제 발생 위치 파악 가능.
- 어떤 도구를 사용하는지, 어떤 파라미터를 보내는지 로깅해야 함.
- 로깅은 쉬운 문제 해결 방법.
- `Chain of Thought` 또는 플로우의 각 단계에서 로깅 설정.
- 많은 AI 프레임워크와 에이전트 프레임워크에서 자동 로깅 지원.
- 에이전트 프레임워크를 사용했지만 로그를 확인하지 않은 사례 언급.
- 로그 확인의 중요성 강조.
- 엔지니어들은 결정론적 시스템에 훈련되어 있지만, 비결정론적 AI도 효과적으로 다룰 수 있음.
- 해결책은 기존 API 및 외부 시스템 작업에서 이미 알고 있는 기술 활용.
- 각 단계마다 오류 및 문제점 확인.
- 문제 발생 시점 파악을 위해 로깅 수행.
- 기존 소프트웨어 디자인 원칙을 AI에 적용 가능.
- 약간의 수정만으로 AI에 적용 가능.
- 예시 링크는 비디오 설명 참조.
- 다단계 시스템 평가
- 다단계 프롬프트 또는 에이전트 로깅 방법

https://docs.cloud.google.com/vertex-ai/generative-ai/docs/models/evaluation-agents?hl=ko

https://github.com/GoogleCloudPlatform/generative-ai/tree/main/gemini/evaluation/synthetic-data-evals