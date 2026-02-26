---
title: "Brunch, automated: How to architect AI agents for everyday tasks - YouTube"
description: >-
  Join us as we build a robust AI agent architecture capable of solving complex,
  real-world problems. This video demonstrates building an agent that
  intelligen...
author: YouTube
source: >-
  https://www.youtube.com/watch?v=HvZGl2qZVc4&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=9
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

### 에이전트 설계
- 에이전트에게 **입력(inputs)**을 제공하는 것부터 시작.
- 예시: "일요일 브런치 같이 갈래? 친구도 초대하고 싶어"와 같은 텍스트를 입력으로 줄 수 있음.
- 에이전트는 **브런치**가 뭔지, 대략적인 시간대를 안다고 가정.
- 에이전트가 "어떤 **일요일**"인지 알아야 함.
- LLM이 현재 날짜를 모를 수도 있음.
- 에이전트에게 현재 **날짜**를 프롬프트에 추가하여 제공.
- **어느 일요일**인지 (이번 주 일요일인지, 다음 주 일요일인지) 확인 필요.
- 에이전트가 해야 할 일:
- `get_avail`: 가능한 시간 확인
- `get_menu`: 메뉴 확인
- `make_reserve`: 예약 진행
- `store_details`: 세부 정보 저장
- `share_details`: 사용자에게 정보 공유
- 에이전트를 **예약 에이전트(Reservations Agent)**로 만듦.
- 이는 에이전트가 **자기 완결적(self-contained)**이며, 하나의 작업만 수행하도록 함.
- 에이전트는 작업과 LLM이 필요한 코드.
- 이렇게 구성하면 재사용이 용이함.
- 이제 예약 처리가 가능해짐.
### 에이전트 설계 (계속)
- **식단 제약 조건** 고려 필요.
- 이를 위해 **장기 기억(Long Term Memory, LTM)** 활용.
- LTM에 식단 정보가 없다면 **세션 메모리(Session Memory)**에서 정보 획득 가능.
- 획득한 정보를 바탕으로 **메뉴 평가(Eval Menu)** 진행. 메뉴가 식단 제약 조건에 얼마나 잘 맞는지 평가.
- **예약 에이전트**와 **메뉴 평가**를 분리하는 이유: 예약 에이전트는 누구인지, 식단 제약 조건이 무엇인지 알 필요가 없음. 단지 몇 명이 예약하는지만 알면 됨.
- **메뉴 평가** 에이전트는 **장기 기억(LTM)**에서 식단 정보를 가져와 메뉴를 평가함.
- 메인 **에이전트**는 메뉴 평가 결과를 바탕으로 초대장을 보낼 수 있음.

![00:07:13](hover-notes-images/screenshot-01KJD3T9RH01T943EKEPW0X3S4.png)
[00:07:13](https://www.youtube.com/watch?v=HvZGl2qZVc4&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=9&t=433.356231s)
### 에이전트 설계 (계속)
- **프롬프트 증강(Prompt Augmenting)**: 프롬프트에 **날짜** 정보를 추가.
- **메모리 및 컨텍스트** 활용: 에이전트 결과 개선 및 사용자 경험 향상.
- **예약 에이전트**: 자체적인 기능 집합을 가진 서비스로 추출됨. 다른 에이전트가 사용 가능.
- **메뉴 평가 에이전트**는 다른 에이전트가 상호 작용하는 도구.
- 이 과정은 **프로세스 엔지니어링**.
- 사람이 하는 모든 일을 나열한 다음, 필요한 **에이전트**와 **도구**로 논리적으로 분해하여 자동화.