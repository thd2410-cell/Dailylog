---
title: "AI + your code: Function Calling - YouTube"
description: >-
  Function Calling with Vertex Tutorial (Notebook) →
  https://goo.gle/4dGvBzzFunction Calling with Gemini API →
  https://goo.gle/4eEOLXRTool Calling with Genkit ...
author: YouTube
source: https://www.youtube.com/watch?v=NbAGbXr4DME
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

### LLM의 기능 호출 설명
- 이전에는 LLM을 사용하여 지식 기반에서 질문에 답변하거나 긴 텍스트를 요약하는 방법에 대해 논의했음.
- LLM으로 더 많은 것을 할 수 있는지에 대한 질문이 제기됨.
### LLM의 기능 호출 설명 (계속)
- **기능 호출(Function Calling)**: LLM이 코드 내 특정 메서드 또는 함수와 그 시그니처를 인식하도록 하는 기술.
- LLM은 텍스트나 이미지 대신 특정 함수를 특정 파라미터와 함께 호출하도록 요청하는 프롬프트에 응답 가능.
- 예: "다음 주 화요일 저녁에 캘린더에 퀴즈 추가"와 같은 프롬프트에 대해 LLM이 `create_new_appointment` 함수를 호출할 수 있음.

\`\`\`
- **기능 호출(Function Calling)**과 **도구(Tools)**의 관계: 기술적으로는 다르지만 실제로는 거의 같은 의미로 사용됨.
- **도구**: LLM이 프롬프트에 더 잘 응답하기 위해 수행할 수 있는 "일반적인 용어".
- **기능 호출**: 현재 가장 널리 사용되는 도구 중 하나.
- **예시**: LLM에 데이터베이스 스키마와 연결 정보를 제공하면, LLM이 사용자를 대신하여 데이터베이스에 대한 SQL 쿼리를 생성하고 실행할 수 있는 `데이터베이스 도구`와 같음.
### LLM의 기능 호출 설명 (계속)
- **데이터베이스 도구** 예시: LLM에 데이터베이스 스키마와 연결 정보를 제공 -> LLM이 SQL 쿼리 생성 및 실행.
- 기능 호출은 구현 방식에 따라 달라질 수 있음.
- 기능 호출의 실제 예시와 정보 흐름을 살펴볼 것임.
### 새로운 약속 생성 기능
- LLM이 사용할 함수를 작성하는 것부터 시작.
- 예시: `createAppointment` 함수 (새로운 약속 생성).
- 이 함수는 캘린더 API를 사용하여 약속을 생성한다고 가정.
- `createAppointment` 함수는 `date`(날짜), `title`(제목), `location`(장소)을 인수로 받음.
### LLM의 기능 호출 설명 (계속)
- LLM에게 도구를 사용할 수 있음을 알려줘야 함.
- 모델과 프레임워크는 이를 다르게 처리하므로, 해당 모델 또는 프레임워크의 문서를 참조해야 함.
- 요청 바디에서 사용 가능한 도구 목록을 지정할 수 있다고 가정.
- LLM은 어떤 함수를 호출해야 하는지, 어떤 파라미터를 전달해야 하는지에 대한 지침과 함께 프롬프트에 응답.
### LLM 기능 호출 과정
- LLM 응답을 분석하여 함수 호출 여부 확인.
- 적절한 함수 호출.
- 프레임워크가 이 과정을 자동으로 처리할 수도 있음.
- 함수 호출 결과는 이전 상호 작용의 맥락과 함께 LLM으로 반환됨.
- 일부 프레임워크는 이 과정 자동 처리.
- LLM은 원래 프롬프트에 대한 응답을 반환.
### 기능의 활용
- 캘린더 약속 관리 개선 가능.
### 기능 호출의 활용 (계속)
- 실시간 또는 거의 실시간 데이터가 필요한 상황에 유용.
- 예: 날씨, 주가, 교통 상황, 주문 상태 등.
- RAG는 이러한 유형의 정보에 사용 불가.
- RAG는 관련 정보를 미리 수집하는 전처리 단계가 필요.
- 데이터가 자주 변경되는 경우 전처리 단계를 계속 다시 실행하는 것은 비효율적.
- API를 사용하여 정보에 접근해야 하는 상황에서도 유용.
- 데이터를 RAG에 사용할 수 있는 형식으로 가지고 있지 않은 경우.
### 기능 호출의 활용 (계속)
- 도시의 쓰레기 수거일 정보 API 예시.
- 정보가 자주 변경될 수 있으므로 실시간 접근 필요.
- 기능 호출을 통해 필요할 때마다 정보 접근, 실시간 변경 사항 반영 가능.
- LLM이 사용자를 대신하여 작업을 수행하도록 함.
- 회의 일정 잡기, 버그 생성, 우유 구매 알림 설정 등.
## 기능 호출의 과제
- **프레임워크 및 모델별 차이**: 기능 호출 처리 방식이 프레임워크와 모델마다 다름.
- 어떤 경우에는 API 명세만 업로드하면 프레임워크가 인증 및 함수 호출을 처리.
- 다른 경우에는 직접 코드를 작성해야 함:
    - 인증 처리.
    - API 호출.
    - LLM 응답을 파싱(parsing).
    - 성공적인 함수 호출을 LLM에 다시 전달.
### 기능 호출의 과제 (계속)
- 프레임워크가 대부분의 제어 흐름을 처리하지 않는 경우 직접 처리해야 하는 사항:
    - **HTTP 오류** 처리.
    - 모델이 도구를 사용할 수 없을 때 특정 오류 (예: '지정된 도구를 사용할 수 없음') 반환 시, 해당 오류를 코드에서 처리하여 사용자에게 적절한 오류 메시지 표시.
## 기능 호출의 과제 (계속)
- 기능 호출 통합 시 고려 사항:
    - LLM에 여러 도구/함수 시그니처 전달 가능.
    - LLM이 프롬프트에 가장 적합한 도구 선택.
    - 예: 예약 앱에서 새 예약, 예약 목록, 예약 취소 도구 제공.
    - LLM이 프롬프트에 따라 적절한 도구 선택 (기본적인 CRUD).
    - 도구 설명이 중요: LLM이 어떤 도구를 사용해야 할지 결정하는 데 영향.
### 기능 호출의 과제 (계속)
- 도구 설명의 중요성: LLM이 어떤 도구를 사용해야 할지 결정하는 데 영향.
- 도구 설명 작성 시, LLM이 프롬프트와의 관련성을 판단하는 데 사용되므로 좋은 설명을 작성해야 함.
- 해당 도구를 사용할 프롬프트 유형을 고려하고, 프롬프트에 나타날 단어를 설명에 포함해야 함.
- 장황하게 작성하는 것이 간결하게 작성하는 것보다 좋음.
- 기능 호출 디버깅은 간단한 애플리케이션 또는 마이크로서비스 디버깅보다 복잡함.
- 프레임워크가 함수 호출 및 응답 반환을 처리할 때 문제 발생 지점 파악이 어려울 수 있음.
- **관찰 가능성 도구(Observability tool)** 또는 **UI**를 사용하여 디버깅하는 것이 좋음.
### 기능 호출의 과제 (계속)
- **디버깅**: 관찰 가능성 도구 또는 UI 활용 권장.
- **Firebase Genkit**을 사용한 기능 호출 예시:
- LLM 호출 -> LLM 응답 (함수 호출) -> 함수 호출 응답 -> 모델에 피드백 -> 최종 응답.
- 기능 호출 관련 코드 랩 및 튜토리얼 링크가 설명란에 제공됨.
- 다양한 도구 및 프레임워크 비교 가능.
- LLM과 AI의 능력을 활용하여 기능 호출 및 도구를 사용하는 자신만의 애플리케이션을 구축해볼 것을 권장.

Function Calling with Vertex Tutorial (Notebook) → [https://goo.gle/4dGvBzz](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbS0xbVhVbG9KTlhFRUZFODRUVnJReE96VWt3QXxBQ3Jtc0trdEREOVJzajJyaFpHQWhPcUZ0SGtQVmtTcTlzXzlSUExGUzU3SjVWcTc3YUwyQ081U0ZZMGg0bWw3c0VQdV80MDA1SVh2S0JwNHFjcXdGbVpUOWZwR1FUcEhJVXVVR19JVFhGT2YzbXg4ZVJ0elhkYw&q=https%3A%2F%2Fgoo.gle%2F4dGvBzz&v=NbAGbXr4DME)
Function Calling with Gemini API → [https://goo.gle/4eEOLXR](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbGZPMFNiV3ROaXJyRjNVNk9hZHZKSzBDN19QUXxBQ3Jtc0ttRENUNjczU1dzbURVNmlpblJfWnYyUUlJaDdBTjE1bnNVRHR3bFdnYU1VWi1fZGstVjc4X3J2S3o0TC1JcG1iaGJuMDZoMzM3cjlYZ0NGZXczdE1JUW53QmRfbndIb2ZiZ2FfejR2dzdwakdnR3BYUQ&q=https%3A%2F%2Fgoo.gle%2F4eEOLXR&v=NbAGbXr4DME)
Tool Calling with Genkit → [https://firebase.google.com/docs/genk...](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbWY0WVF0ME9SZDB5Z3NUcHhrekxwUzYya2JoZ3xBQ3Jtc0tublRKUjEtWHJCMHhXcENBd2JqejhQbmNCZGlWdllLaWF2UDduN1JLb01uQkJTUzg3U0xnZzVtNUtnWnhfOElySmpuLTdXWERvSlRZaC11Y0JNZjJHUVJUYU9NTzJ5MWk5S0hoY1c2ZkZzNXFoR2ljOA&q=https%3A%2F%2Ffirebase.google.com%2Fdocs%2Fgenkit%2Ftool-calling&v=NbAGbXr4DME)