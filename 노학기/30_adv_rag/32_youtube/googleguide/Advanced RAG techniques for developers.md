---
title: Advanced RAG techniques for developers - YouTube
description: >-
  Advanced RAG Techniques→ https://goo.gle/4dQTxQPCombining Semantic & Keyword
  Search  → https://goo.gle/3NuYQuzTask Type Embedding  →
  https://goo.gle/3AfAlOSU...
author: YouTube
source: https://www.youtube.com/watch?v=sGvXO7CVwc0
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

Advanced RAG Techniques→ [https://goo.gle/4dQTxQP](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbWw3WU1jUExjZUFUZlVKQmpxNGFhSl9pLVZ0d3xBQ3Jtc0tud2Y5d3VrSVRHZ05NRXlTTzVaSVlsNGlkc1libUFsb1lkWGxSRk9UN2ZYakU3dDRYQU5MazhBVTZPN3cyVW9aeS1feXl6cmE5dlVVMFgwYTY2Z0hrNjJXRDNId1paVC04anBlSldJdW1oX1BNMmNjRQ&q=https%3A%2F%2Fgoo.gle%2F4dQTxQP&v=sGvXO7CVwc0)
Combining Semantic & Keyword Search  → [https://goo.gle/3NuYQuz](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqa1FBa05NWTJRTGpSa0Z6LUdqSXM2SjFicWxBUXxBQ3Jtc0trQzktcnFuYjJYZ0pSNVRBRkJLY1E5Mk5CeDVhcEp3TzRsUUVBc0I3NHctbm52RTZoMk1tMDVwQldfcmQxSFFHWUJ6WWY1MHF0YW9uM2l6S3pCLVBrT1VxcW1KNnpFOG1jOGdSS19NWmFoM3BvN3B0Yw&q=https%3A%2F%2Fgoo.gle%2F3NuYQuz&v=sGvXO7CVwc0)
Task Type Embedding  → [https://goo.gle/3AfAlOS](https://www.youtube.com/redirect?event=video_description&redir_token=QUFFLUhqbDdNZXBZOFdTdTZ4OHBzZHl2S2VZVDZYM3A1UXxBQ3Jtc0tubTNRc0hhb0JsY3NnMzNJa2xEVG5TMlBxNEZBUEdMRkliaV8tODZMSUo1anhnQUtiTTZVc0dUZjNWTmRGMUtxWW93T2pEWWM5MGUtakczUVdlZElveS1lbTc3bmgzQlAwTWloNlRwWFpWbkZnSGVPaw&q=https%3A%2F%2Fgoo.gle%2F3AfAlOS&v=sGvXO7CVwc0)

![00:01:18](hover-notes-images/screenshot-01KJD310ZR4Q4TRNXAJHK4C4EP.png)
[00:01:18](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=78.838177s)
### RAG (Retrieval-Augmented Generation) 고급 기술
- RAG는 LLM 응답 품질을 향상시키는 강력한 아키텍처다.
- 기본 RAG만으로는 원하는 품질에 도달하기 어려울 수 있다.
- RAG 기반의 고급 기술들이 존재한다.
- LLM에 제공하는 **컨텍스트**가 매우 중요하다.
- 여기서 컨텍스트는 검색하고 검색된 자료를 의미한다.
### 컨텍스트의 중요성
- LLM이 사용자 질문에 관련 없는 응답을 생성할 수 있다.
- 컨텍스트가 부족하면 LLM이 부정확한 응답을 생성하거나 응답을 아예 생성하지 않을 수 있다.
- 응답 품질에 컨텍스트가 매우 중요하기 때문에 고급 RAG 기술은 사용자 프롬프트에 포함된 컨텍스트 개선에 집중한다.
### RAG 작동 방식

```javascript

```

Reference Material -> Pre-processing -> Embedding Model -> Vector Database -> LLM

User --------------------------------------------------------^

![00:01:26](hover-notes-images/screenshot-01KJD3182FNHYGSANHVTWNJ4N5.png)
[00:01:26](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=86.078594s)
### RAG 작동 방식
- 기본 RAG 전처리:
- Reference Material을 Data Chunk로 나눈다.
- Data Chunk들을 Embedding Model에 넣는다.
- Embedding Model의 결과값을 Vector Database에 저장한다.
- 정확도 향상을 위한 옵션:
- 각 Chunk에 메타데이터를 저장한다.
    - 예: 주요 토픽, 카테고리, 관련 제품 등

| Metadata | Vector Embedding | Raw Data |
| --- | --- | --- |
| RT320X, US, GB | [0.9772, 0.1843, 0.9182, 0.1629, 0.5702,...] | The power button is located on the rear of the unit. |
| RT320X, US, GB | [0.6351, 0.77, 0.0849, 0.1751, 0.0259,...] | To configure your router, first plug it in... |
| WS888, EU, JP | [0.4954, 0.5616, 0.0275, 0.3556, 0.8561,...] | You can select different cycles by rotating the dial. |
| DW7020J, EU | [0.4922, 0.0276, 0.1772, 0.525, 0.0725,...] | The top rack is for delicate items like glassware. |
### 메타데이터 활용의 예
- 특정 제품 사용자 설명서의 모든 chunk에 제품 ID를 메타데이터로 추가.
- chunk가 관련된 국가의 국가 태그를 추가.
- LLM을 사용하여 새로운 메타데이터 생성 가능.
    - LLM에 잠재적 레이블 목록을 제공하고, 특정 chunk에 어떤 레이블을 적용할지 분류하도록 요청.

![00:02:32](hover-notes-images/screenshot-01KJD331HCCZRPAGMPMKZ7RJGW.png)
[00:02:32](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=152.852693s)
### 메타데이터 필터링
- 벡터 데이터베이스에서 유사한 chunk를 찾기 전에 메타데이터로 필터링한다.
    - 특정 제품에 대한 사용자 문의 시, chunk에 제품 ID 메타데이터가 있다면 해당 제품 관련 데이터만 필터링 가능.
    - 이를 통해 프롬프트와 관련된 특정 제품 정보만 반환한다.
### 질문/응답 임베딩
- 질문과 답변은 종종 다른 단어와 순서를 사용한다.
- 데이터 전처리 시 LLM에 chunk로 답변할 수 있는 질문을 생성하도록 요청한다.

![00:02:57](hover-notes-images/screenshot-01KJD33KTZFGGA352P8NM9N6D0.png)
[00:02:57](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=177.21224s)
- 데이터 전처리 시, LLM에 chunk로 답변할 수 있는 **가상 질문(hypothetical question)**을 생성하도록 요청.
- 특정 데이터베이스에서 사용자 프롬프트와 관련된 정보를 찾을 때, raw chunk 대신 가상 질문에서 유사성을 검색.
- RAG는 **벡터 데이터베이스**를 반드시 사용할 필요는 없다.
- **관계형 데이터베이스**나 **그래프 데이터베이스**도 사용 가능하다.
### 다양한 데이터 소스 활용
- 데이터 전처리 시, LLM에 chunk로 답변할 수 있는 가상 질문을 생성하도록 요청.
- 특정 데이터베이스에서 사용자 프롬프트와 관련된 정보를 찾을 때, raw chunk 대신 가상 질문에서 유사성을 검색.
- RAG는 벡터 데이터베이스를 반드시 사용할 필요는 없다.
- 관계형 데이터베이스나 그래프 데이터베이스도 사용 가능하다.
- 데이터가 구조화되어 있다면, 벡터 데이터베이스보다 관계형 데이터베이스가 더 적합할 수 있다.
- 동일한 데이터를 여러 방식으로 저장 가능.
    - 예: chunk 크기를 다르게 하여 데이터를 두 번 저장하고, 필요에 따라 둘 다 사용.
- 여러 데이터 저장소의 데이터를 검색 단계에서 결합 가능.

![00:04:11](hover-notes-images/screenshot-01KJD35FH5FYR7CV95G26AAYJS.png)
[00:04:11](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=251.515899s)
### 예시: 배송 회사 고객 응대
- 고객 프롬프트: "새 라우터 패키지는 어디에 있나요? 배송이 지연되었나요?"
- 벡터 데이터베이스: "미국 배송은 5\~10일 소요됩니다."
- PostgreSQL 데이터베이스: "주문 2045293은 11월 31일에 배송되었습니다."
- API: 날씨가 국내 소포 배송 지연을 일으키고 있다.
- **벡터 데이터베이스**가 모든 사용 사례에 필수적이거나 최고의 검색 방법은 아니다.
- 요구 사항에 따라 다른 검색 방법(예: 관계형 데이터베이스, 키워드 검색, 하이브리드 검색, 그래프 데이터베이스)을 고려할 수 있다.
- 시스템에 이미 있는 모든 검색 API를 사용할 수 있다.

![00:05:21](hover-notes-images/screenshot-01KJD370NJ4Y4PYV47JT9G25K7.png)
[00:05:21](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=321.764155s)
### Reranking
- 검색된 데이터를 LLM이 더 효율적으로 사용하도록 돕는 과정.
- RAG 애플리케이션에 Reranking을 추가하면, chunk 검색과 LLM에 프롬프트 전송 사이에 단계가 추가된다.
- Reranking 단계에서는 특정 알고리즘을 사용하여 chunk의 점수를 매긴다.
- 사용자 프롬프트와 관련된 chunk를 기준으로 점수 재정렬 및 선택.
- Reranking 알고리즘은 각 chunk에 대한 점수를 반환한다.
- RAG 시스템은 특정 점수 이상의 chunk만 LLM에 보내도록 프로그래밍할 수 있다. (예: 0.9 이상)
- Reranking 알고리즘은 여러 요소를 고려한다.
    - 어떤 데이터 조각이 가장 유용한지 판단한다.
    - 최신 정보를 더 관련성 높게 취급한다.
    - 사용자 피드백을 고려하여 관련 데이터 결정.
- Reranking은 검색된 데이터가 LLM에 더 효율적으로 사용되도록 한다.
- RAG 애플리케이션에 Reranking 단계를 추가한다.
- Reranking 알고리즘은 사용자 프롬프트와 관련된 chunk를 기준으로 점수를 재정렬하고 선택한다.
- Reranking 알고리즘은 각 chunk에 대한 점수를 반환한다.
- RAG 시스템은 특정 점수 이상의 chunk만 LLM에 보내도록 프로그래밍할 수 있다 (예: 0.9 이상).
- Reranking 알고리즘은 어떤 데이터 조각이 가장 유용한지, 최신 정보를 더 관련성 높게 취급하는지, 사용자 피드백을 고려하여 관련 데이터를 결정하는지 등 여러 요소를 고려한다.
- Reranking은 LLM에 보내는 컨텍스트가 질문에 답변하는 데 가장 관련성이 높고 도움이 되는지 확인하는 데 도움이 된다.

![00:06:58](hover-notes-images/screenshot-01KJD3990C3BQWJP7X8XFB9EKF.png)
[00:06:58](https://www.youtube.com/watch?v=sGvXO7CVwc0&t=418.082284s)
### Prompt 튜닝
- LLM이 사용자 프롬프트를 최적화하도록 한다.
    - 철자 오류 및 불필요한 단어 제거.
    - 더 일반적인 동의어로 단어 대체.
- LLM에 데이터 저장소에서 검색한 모든 데이터 청크를 요약하도록 요청할 수 있다.
    - 응답의 품질 또는 정확도 향상.
- LLM에 정확도 평가를 요청할 수 있다.