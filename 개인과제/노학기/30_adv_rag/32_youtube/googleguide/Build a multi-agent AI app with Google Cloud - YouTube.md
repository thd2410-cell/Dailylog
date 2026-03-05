---
title: Build a multi-agent AI app with Google Cloud - YouTube
description: >-
  Introducing hybrid on device inference using Firebase AI logic →
  https://goo.gle/4qU3KmzBuild hybrid experiences with on device and cloud
  hosted models → htt...
author: agent AI app with Google Cloud - YouTube
source: >-
  https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

- **Miguel Gutierrez**: 클라우드 기술 솔루션 엔지니어.
- 모델 배포 후 **신뢰성** 및 **네트워킹** 관련 교육 진행.
- Google 입사 전, **네트워크 오케스트레이션**에 집중.
- 일본 올림픽 게임을 위한 5G 네트워크 인프라 구축 지원.
- **오케스트레이션** 관련, `Google Agent Development Kit`을 사용하여 **멀티 에이전트 앱** 개발.
- 사용자와 `LLM`이 함께 시를 쓰는 80k 앱.
- 앱 이름: `Poet`.
- `Poet One` 앱 실행 및 테스트.
- 앱이 시 작성 주제를 물어봄.
- 멀티 에이전트 앱과 `ADK`에 대한 시를 쓰기로 함.
### `Poet One` 앱 시 작성 과정
- 앱이 첫 번째 **에이전트**인 `Muse Agent` 호출.
- `Muse Agent`: 시의 주제 및 개념 생성.
    - 출력 예시:
        - `Core Emotion`: Digital harmony, synchronized thought.
        - `Visual Anchor`: A loom of light, weaving threads of code.
        - `Sound/Texture`: The silent hum of a thousand minds.
        - `The Metaphor`: The orchestrator as a silent conductor for a symphony of logic.
- `Muse Agent`가 생성한 초기 개념을 사용자에게 제시하며 의견을 묻는다.
- 사용자는 개념을 **추가, 변경, 명확화**할 수 있다.
- (`The Metaphor`: The orchestrator as a silent conductor for a symphony of logic.) 메타포에 대해 긍정적인 반응.
- `Poet One`에게 시 구조를 짧게 6행으로 요청.
- `Architect Agent`가 시의 구조를 설계.
    - 선택된 형식: **Sestet in Couplets** (6행 2연).
    - 이유: 짝을 이루는 운율이 핵심 개념의 동기화된 조화를 반영.
    - 운율 및 운각: AABBCC, 느슨한 약강사보격.
    - 연 수: 6행, 3개의 압운 커플릿으로 제시.
- `Architect Agent`의 결과에 만족 후, `Poet One`에게 초안 작성을 요청.
- `Scribe Agent`가 이어받아 `Muse Agent`와 `Architect Agent`의 결과물을 입력으로 사용하여 시를 작성.
- `Scribe Agent`가 작성한 초안 시:
    - The threads of code across the loom alight, To weave the logic, shining ever bright.
    - A thousand minds now hum a single thought, The perfect harmony the conductor sought.
    - His silent hands conduct the grand design, And make the symphony of logic shine.
- 시에서 에이전트 **오케스트레이션** 강조 요청.
- `Scribe Agent`에게 오케스트레이션 아이디어를 더 강조하도록 지시.
- `Scribe Agent`가 오케스트레이션 아이디어를 더 강조하여 시 수정.
    - 수정된 시:
        - A silent hand conducts the beat, To make the symphony complete.
        - The threads of code now join and weave, A harmony our minds conceive.
        - One logic flows from every part, Directed by a single heart.
- 에이전트가 작업을 수행한 후, 다른 에이전트가 결과물을 검토하는 것이 유용할 수 있음.
- `Critic Agent`가 시 검토.
    - 전반적인 상태: 양호.
    - 유지할 문장: A silent hand conducts the beat.
    - 수정할 부분: 약한 동사 `make`와 예측 가능한 이미지 `a symphony complete`.
    - 구조적 준수: Yes.
    - 액션 아이템: 더 강한 동사와 생생하고 예상치 못한 이미지를 도입하기 위해 두 번째 줄을 개선.
- 리뷰 기반으로 시 완성 요청.
- `Wordsmith Agent`가 이어받음.
- `Wordsmith Agent`가 이전 에이전트들의 결과물을 받아 시를 마무리.
- `Critic Agent`의 리뷰를 바탕으로 다음 수정 진행:
    - 약한 동사 `make`를 더 강력한 동사 `marshal`로 대체 (능동적인 방향 및 통제 의미 부여).
    - 예측 가능한 이미지인 `symphony`를 `currents, sharp and fleet`으로 대체 (더 생생하고 역동적인 이미지 제공).
- **최종 완성된 시**: (Final Polished Poem)
    - A silent hand conducts the beat, To marshal currents, sharp and fleet.
    - The threads of code now join and weave, A harmony our minds conceive.
    - One logic flows from every part, Directed by a single heart.
- 최종 시는 인간과 컴퓨터의 협업으로 작성됨.
- **AI**와 인간이 협력할 때 최고의 결과물이 나옴.
- 사용된 **AI**는 **멀티 에이전트** 시스템임.

![00:07:10](hover-notes-images/screenshot-01KJDBGFR705PCE7VF1PBFRVNP.png)
[00:07:10](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=430.501311s)

![00:07:19](hover-notes-images/screenshot-01KJDBGRB7AA1YE2CA76Y0SMX0.png)
[00:07:19](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=439.28891s)

![00:07:45](hover-notes-images/screenshot-01KJDBHJ9SN4RTN7CW2WB28E3B.png)
[00:07:45](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=465.866414s)

![00:07:49](screenshot-01KJDBHP1A126DK5MBBB34WN7M.png)
[00:07:49](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=469.68946s)

![00:07:59](hover-notes-images/screenshot-01KJDBHZ840NGJSYBTT6J4RRE9.png)
[00:07:59](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=479.122898s)

![00:08:16](hover-notes-images/screenshot-01KJDBJGNQGVC2R6B5CX0NSH02.png)
[00:08:16](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=496.964888s)

![00:08:32](hover-notes-images/screenshot-01KJDBJZQM0T9TF721AEN1C9YP.png)
[00:08:32](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=512.349264s)

![00:08:36](hover-notes-images/screenshot-01KJDBK3F3FCHWPEV418MQAPT5.png)
[00:08:36](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=516.162065s)

![00:08:47](hover-notes-images/screenshot-01KJDBKEEJVM25PAGVCD6EPYT7.png)
[00:08:47](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=527.398154s)

![00:08:58](hover-notes-images/screenshot-01KJDBKRXBQKQVYCNGGCW5PSHY.png)
[00:08:58](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=538.140399s)

![00:09:01](hover-notes-images/screenshot-01KJDBKW3S2Y8BP7RG5WCNHD4K.png)
[00:09:01](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=541.454771s)

![00:09:33](hover-notes-images/screenshot-01KJDBMV80FMDFPM4G3PA7J4NX.png)
[00:09:33](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=573.322096s)

![00:09:39](hover-notes-images/screenshot-01KJDBN1108RX30HMZZP9Y3H53.png)
[00:09:39](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=579.235782s)

![00:09:43](hover-notes-images/screenshot-01KJDBN5M1BBV2161233HM5RZE.png)
[00:09:43](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=583.943844s)

![00:10:49](hover-notes-images/screenshot-01KJDBQ5K8AHWPHX171AG2KFFN.png)
[00:10:49](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=649.469306s)

![00:11:17](hover-notes-images/screenshot-01KJDBR0NQNWCY923WAZNXDPC1.png)
[00:11:17](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=677.168175s)

![00:11:22](hover-notes-images/screenshot-01KJDBR6BQTT57G5RFDER0DN24.png)
[00:11:22](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=682.992307s)

![00:11:59](hover-notes-images/screenshot-01KJDBS9XRNTAQSWTTZN56EDK1.png)
[00:11:59](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=719.446945s)

![00:12:33](hover-notes-images/screenshot-01KJDBTGFP9XBP61SQ8NDBC5WR.png)
[00:12:33](https://www.youtube.com/watch?v=TokTTzq5rtg&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=2&t=753.769196s)
---
### `Poet One` 앱 구조 및 설정
- `agent.py` 파일에서 앱의 구조 및 설정을 확인할 수 있다.
- `MODEL = "gemini-2.5-pro"`: 사용할 **LLM** 모델 버전을 지정.
- `poet_coordinator = LlmAgent(...)`: **LLM 에이전트** 정의.
    - `description`: 에이전트의 역할에 대한 설명 제공. `ADK`가 어떤 작업을 수행하는지 알 수 있도록 함.
    - `instruction`: 에이전트에게 **프롬프트** 제공.
    - `output_key`: 에이전트의 출력 변수 정의. 다른 에이전트가 해당 변수를 사용할 수 있도록 함.
    - `tools`: 사용할 다른 에이전트들을 정의 (Muse, Architect, Scribe, Critic, Wordsmith).
### `Poet One` 앱 구조 및 설정 (계속)
- `ADK`에게 `poet_coordinator`가 루트 에이전트임을 알림.
    - 루트 에이전트는 초기 사용자 요청을 받음.
- `prompt.py` 파일에서 **프롬프트** 확인 가능.
### `Poet One` 앱 구조 및 설정 (계속)
- `prompt.py` 파일: 에이전트의 작동 방식과 사용자 상호작용 지침 포함.
    - `POET_COORDINATOR_PROMPT`:
        - **역할**: AI 시적 오케스트레이터, 마스터 코디네이터.
        - **사용자 상호작용 지침 (`Overall Instructions for Interaction`)**:
            - **소개**: 명확하고 환영하는 인사말 제공, AI 에이전트 팀의 코디네이터로 자신 소개, 사용자에게 시 주제를 제안하도록 질문으로 마무리.
            - **핵심 시퀀스 (`CRITICAL SEQUENCE`)**: 서브 에이전트 호출 및 작업 완료 후 다음 단계 수행:

                1.  **헤더 출력**: Markdown 헤더(`##`) 표시.
                2.  **출력 표시**: 서브 에이전트의 출력 직접 표시.
                3.  **구분자 출력**: `---`와 같은 구분자 표시.
                4.  **피드백 요청**: 구분자 바로 뒤에 피드백 요청.
                5.  **피드백 반영**: 사용자가 피드백 제공 시, 원래 입력과 새 정보를 사용하여 동일한 서브 에이전트 재실행.
                6.  **다음 단계 진행**: 사용자가 출력을 승인하면 다음 단계로 진행.
                7.  **상태 키 전달**: 모든 상태 키가 에이전트 간 정보 전달에 올바르게 사용되는지 확인.

            - **단계별 지침**: 각 단계마다 지정된 서브 에이전트를 명시적으로 호출.
                - **1단계: 브레인스토밍 & 영감 (서브 에이전트:&#32;`muse_agent`)**
                    - **입력**: 사용자에게 테마, 주제, 분위기 또는 이미지 제공 요청.
                    - **액션**: 이 단계를 명확히 알림 (예: "먼저, Muse 에이전트와 브레인스토밍을 해보세요").
                    - **출력 지침**: `muse_agent` 완료 및 출력 반환 시, 출력 표시, 피드백 요청, 사용자 변경 요청 시 `muse_agent` 재실행.
                - **2단계: 청사진 설계 (서브 에이전트:&#32;`architect_agent`)**
                    - **입력**: `muse_agent`의 출력.
                    - **액션**: 다음 단계를 알림 (예: "다음으로, Architect 에이전트가 시를 설계할 것입니다").
                    - **출력 지침**: `architect_agent` 완료 및 출력 반환 시, 출력 표시, 피드백 요청, 사용자 변경 요청 시 `architect_agent` 재실행.
- **서브 에이전트 코드**: `root agent`와 매우 유사한 구조를 가짐.
    - 서브 에이전트 목록: `critic`, `architect`, `muse`, `scribe`, `wordsmith`.
- `sub_agents/scribe/agent.py` 파일: `Scribe Agent` 설정. (다른 서브 에이전트들도 유사한 구조)
    - `MODEL = "gemini-2.5-pro"` 사용.
    - `scribe_agent = Agent(...)`
        - `name="scribe_agent"`
        - `instruction=prompt.scribe_prompt` (Scribe Agent의 프롬프트 지정)
        - `output_key="scribe_output"` (다른 에이전트가 사용할 수 있도록 출력 변수 정의)
        - `tools=[google_search]` (Google Search 도구 사용)
- `sub_agents/scribe/prompt.py` 파일: `SCRIBE_PROMPT` 정의.
    - `Agent Role`: Scribe agent.
    - `Tool Usage`: 외부 도구 불필요. (단, `agent.py`에서는 `google_search`가 `tools`에 포함되어 있음. 실제 사용 여부는 프롬프트 지침에 따라 달라질 수 있음)
    - `Overall Goal`: `Concept Brief` (Muse Agent 출력)와 `poetic blueprint` (Architect Agent 출력)의 창의적인 자료들을 종합하여 응집력 있고 감성적인 시의 초안을 작성.
    - `Inputs` (호출 에이전트/환경으로부터):
        - `concept_brief` (필수): `muse_agent`의 출력 (`muse_output`).
        - `poetic_blueprint` (필수): `architect_agent`의 출력 (`architect_output`).
### `Scribe Agent` 프롬프트 세부 사항 (`sub_agents/scribe/prompt.py`)
- **입력**: 다른 에이전트로부터의 입력 사용.
    - `concept_brief`: `muse_agent`의 출력.
    - `poetic_blueprint`: `architect_agent`의 출력.
- **필수 프로세스**: 창의적 초안 작성.

    1.  입력 데이터 **내면화**: 키워드, 이미지, 은유 철저히 검토.
    2.  **요소 결합**: 감각적 디테일을 통합하는 행과 연 구성 시작.
    3.  **구조 준수**: 연 분리, 운율, 압운 체계 준수 노력.
    4.  **완성 우선**: 처음부터 끝까지 완전한 초안 작성에 집중.
- **출력 형식**: 일반 텍스트 시.

    1.  텍스트는 행 수, 연 그룹화, 명시된 분리를 엄격히 준수해야 함.
    2.  각 행은 시의 모든 운율에 사용해야 함.
    3.  각 행은 *기울임꼴*로 묶어야 함.

`ADK`가 에이전트들을 묶어주므로, 직접 코드를 작성할 필요가 없다.
### `Poet One` 앱: 멀티 에이전트 사용 이유
- 긴 프롬프트를 사용하는 대신 **멀티 에이전트**를 사용하는 이유.
    - **특화된 에이전트**를 통해 더 나은 결과 도출 가능.
### `Poet One` 앱: 멀티 에이전트 사용 이유 (계속)
- 특히 **서브 작업**들이 서로 매우 다를 경우, **멀티 에이전트** 사용이 더 효과적임.
- 예시: **AI** 애플리케이션이 **사이버 보안 사고**에 대응하는 경우.
    - 에이전트 1: 사고 원인 분석.
    - 에이전트 2: 문제 해결.
    - 에이전트 3: 사용자 소통.
- 위 세 가지 작업은 매우 다른 기술과 도구를 필요로 함.
- **AI**가 이러한 작업들을 혼동하지 않도록 해야 함.
### 에이전트 간 통신
- 각 에이전트는 다른 에이전트의 **output key**를 자신의 **프롬프트**에서 사용할 수 있다.
- 예: `Muse Agent`의 출력이 `muse_output`으로 정의됨.
- `Scribe Agent`의 프롬프트에서 `muse_output`을 사용한다.
### `ADK` 사용 이유
- (이후 내용)
### `ADK` 사용 이유 (계속)
- `ADK`를 사용하면 에이전트 오케스트레이션을 정의 가능.
    - 복잡한 코딩 없이 자연어(plain English)로 가능.
- `ADK`는 세션 데이터를 추적하고 관리.
    - 각 에이전트가 필요한 데이터를 다른 에이전트로부터 받을 수 있도록 보장.
- `ADK`는 테스트를 위한 웹 도구를 제공.
### `ADK` 사용 이유 (계속)
- `ADK`를 사용하면 에이전트 오케스트레이션 정의 가능.
    - 복잡한 코딩 없이 자연어로 가능.
    - `ADK`는 세션 데이터를 추적 및 관리.
        - 각 에이전트가 필요한 데이터를 다른 에이전트로부터 받을 수 있도록 보장.
        - `ADK`는 테스트를 위한 웹 도구 제공.
### `Poet One` 앱 개발 후 얻은 교훈
- `ADK`로 **멀티 에이전트 앱**을 쉽게 만들 수 있다.
- **AI**가 한 번에 하나의 작업에 집중하면 최상의 결과를 얻을 수 있다.
    - **에이전트**를 통해 가능.
- **멀티 에이전트 앱**을 `Cloud Run`에 배포하여 다른 사람들도 사용할 수 있다.
- `ADK`를 사용하면 **멀티 에이전트 앱**을 단일 명령으로 `Cloud Run`에 배포 가능.
- 다른 사람들과 쉽게 공유 가능.
- 질문이나 의견은 댓글로 남겨주세요.