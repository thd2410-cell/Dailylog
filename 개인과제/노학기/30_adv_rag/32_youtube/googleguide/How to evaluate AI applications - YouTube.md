---
title: How to evaluate AI applications - YouTube
description: >-
  Vertex AI Evaluation Service Tutorial Notebooks → https://goo.gle/4i7vdxlHow
  do developers know if their AI applications are working effectively? How can
  dev...
author: YouTube
source: >-
  https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

https://docs.cloud.google.com/vertex-ai/docs/evaluation/model-evaluation-notebook-tutorials?utm\_source=youtube&utm\_medium=unpaidsoc&utm\_campaign=CDR\_efrainpedroza\_aiml\_oree2iui6m0\_RealTermsforAI\_112624&utm\_content=description&hl=ko

https://github.com/shgkrrl0924/generative-ai
### AI 어플리케이션 평가
- 특정 **LLM**, **토큰 카운터**, **RAG** 기술 시도 후 데이터에 적합한지 확인.
- AI 분야에서는 이를 **평가(Evaluation)**라고 부름.
- 평가에 사용 가능한 모든 세부 사항 및 기술을 살펴보기 위해 전체 시즌의 비디오를 시청.
- 모델 평가와 어플리케이션 평가로 나뉨.
- 여기서는 **어플리케이션 평가**에 집중.
- 어플리케이션 평가가 개발자에게 더 중요.

![Captured Video screenshot](hover-notes-images/screenshot-01KJD6ESV81SFJCXPHM78ZH4YR.png)
[00:01:20](https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34&t=80s)
- 더 나은 **벤치마크** 점수를 가진 모델이 항상 더 나은 어플리케이션 성능을 보장하지 않음. 다른 요소들 존재:
- **프롬프트 템플릿**
- **RAG 접근 방식**
- **미세 조정** (fine tuning)
- **알고리즘 접근 방식** 또는 **양자화** (quantization)
- 이러한 요소들이 품질에 영향.
- 평가할 코드는 모델 자체가 아닌, 우리가 작성하는 코드.
- **Ground Truths** 또는 **Golden Data Set**이라고도 불림.
- AI 앱의 출력을 알려진 좋은 데이터와 비교하여 정확성 및 진실성 확인.
- AI가 원하는 스타일로 응답하는지 평가 가능 (예: AI의 답변이 충분히 정중한지, 답변의 길이가 적절한지 등).

![Captured Video screenshot](hover-notes-images/screenshot-01KJD6GDMPW2Q8CFGRR2JVXWFP.png)
[00:02:15](https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34&t=135s)

![Captured Video screenshot](hover-notes-images/screenshot-01KJD6GYMNSJCCGWQ5SD1NCPD3.png)
[00:02:39](https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34&t=159s)
- **평가 데이터 확보 방법**: AI 앱을 평가하기 위한 데이터는 어떻게 얻을 수 있을까?
- **사용자**: 정책 허용 시, AI와의 상호 작용 로그 및 평가 활용.
- **수동 생성**: 사용자 및 AI 어플리케이션의 도메인 지식을 활용하여 데이터셋을 직접 생성.
- **AI 활용**: AI를 사용하여 평가 데이터 생성 (가장 흥미로운 옵션).
- **AI를 활용한 평가 데이터셋 생성**: 신중하게 구성된 **프롬프트**와 원하는 데이터 유형의 **예시**를 사용하여 **Golden Data Set** 생성.
- 예시: AI에게 도서관 카드 가입을 원하는 고객의 예시 50개를 생성하도록 요청 가능. 이때, 몇 가지 손으로 쓴 예시를 제공.
- AI가 잘못된 예시를 생성할 경우에 대한 고려 필요.
### AI 활용 평가 데이터셋 생성 (계속)
- AI가 생성한 데이터를 검증하는 것이 중요.
- **검증 방법**:
- 사람이 직접 평가하고 점수 매기기.
- 다른 AI에게 평가 요청.
- 모델을 사용하여 생성된 결과 검증 시에도 사람이 검토하여 **합성 데이터**가 AI 어플리케이션의 의도대로 작동하는지 확인 필요.

![Captured Video screenshot](hover-notes-images/screenshot-01KJD6KFTVQ9SBB738GK87179H.png)
[00:04:11](https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34&t=251s)
### AI 어플리케이션 평가 측정 기준
- 어플리케이션에 중요한 특정 **측정 기준** 정의 필요.
- AI 어플리케이션이 사용자 질문에 답변하는 경우:
- **관련성** (Relevance)
- **정확성** (Accuracy)
- **정중함** (Politeness)
- **유창성** (Fluency)
- **응답 길이** (Response length) 등이 중요.
- 응답 생성에 걸리는 시간 (latency).
- 토큰 수.
- 각 **평가 지표**에는 프롬프트-응답 쌍을 평가하기 위한 여러 알고리즘이나 기술이 있을 수 있음.
- 이를 **점별 평가(pointwise evaluation)**라고 부름.
- 시스템, 도메인, 사용자 지식에 기반하여 **고유한 평가 지표**를 정의할 수도 있음.
- 고유 지표를 정의할 경우, 응답을 평가하기 위한 **명확한 기준**과 **일관된 채점 방식**이 중요.
- 예시: AI가 응답을 얼마나 잘 **개인화(personalizing)**하는지 평가.
### AI 어플리케이션 평가 (계속)
- AI 응답이 정확한 **개인화**를 포함하는지 평가 가능.
- AI 응답이 사용자 이름 또는 선호도와 같은 개인화 요소를 얼마나 많이 포함하는지 평가 가능.
- AI 어플리케이션, **Golden Data Set**, 원하는 **평가 지표**가 있다면 평가 실행.
- 이를 수행하는 데 사용할 수 있는 기성 도구 존재.
- 예: Vertex AI의 Generative AI Evaluation Service와 같은 평가 서비스.
- 대부분의 도구는 유사하며 원하는 지표를 선택하여 평가.
- **평가 서비스 사용의 장점**: 여러 프롬프트 변형, 모델 매개변수, 기본 모델들을 쉽게 시도하여 최적의 결과를 찾을 수 있음.
- 다른 도구들과 통합되어 수행한 다양한 실험의 **이력 기록**을 제공.
### AI 어플리케이션 평가 시점
- 평가 단계를 언제 수행해야 할까?
    - 앱 출시 직전에 일회성으로 수행하여 앱이 잘 작동하는지 확인?
    - 아니면 정기적으로 평가를 실행 (예: 모든 체크인 시)?
        - 통합 테스트와 유사하게 보일 수 있음.
### AI 어플리케이션 평가 시점 (계속)
- 앱의 모든 응답에 대한 **실시간 평가** 가능.
- **오프라인 평가**는 앱 개발 중 개선을 위해 실행 가능.
- 배포 전 품질 기준 충족 확인.
- **MLOps 파이프라인**의 일부로 활용 가능.
- 앱 코드 변경이 지표에 부정적 영향 주지 않는지 확인.

![Captured Video screenshot](hover-notes-images/screenshot-01KJD6XQFAVEW0JAHK5NF0QSQN.png)
[00:08:05](https://www.youtube.com/watch?v=OREE2Iui6m0&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=34&t=485s)
### AI 어플리케이션 평가 요약
- **평가**는 AI 어플리케이션이 요구 사항을 충족하는 결과물을 내는지 확인하는 기술.
- 평가를 위해 필요한 요소:
    - **측정 기준**: 정확성, 지연 시간, 어조, 유용성 등.
    - **평가 데이터**: 프롬프트-응답 쌍 (Ground Truth 또는 Golden Data Set), 테스트 프롬프트 세트 등.
- 기성 도구 사용 또는 자체 평가 방법 개발 가능.
- AI 어플리케이션 평가는 개발 초기부터 운영 환경까지 전 과정에서 유용함.