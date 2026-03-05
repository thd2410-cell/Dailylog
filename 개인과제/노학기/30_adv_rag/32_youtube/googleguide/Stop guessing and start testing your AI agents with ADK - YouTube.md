---
title: Stop guessing and start testing your AI agents with ADK - YouTube
description: >-
  Introducing hybrid on device inference using Firebase AI logic →
  https://goo.gle/4qU3KmzBuild hybrid experiences with on device and cloud
  hosted models → htt...
author: YouTube
source: >-
  https://www.youtube.com/watch?v=20W-tHXcsb4&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=1
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

- Annie Wang은 소프트웨어 엔지니어로 6년간 일했고, 최근 3년간은 Google에서 근무. AI 교육과 커뮤니티 구축에 대한 애정으로 Developer Relations 팀으로 전환. Developer Relations 팀에서 동료와 함께 일하게 됨. Annie Wang의 주요 관심사는 AI를 활용한 빌딩.
- Annie는 Google Cloud에서 일함. 이전 영상에서 AI 앱 빌드 방법을 보여줬고, 시청자들이 AI 에이전트 테스트 방법에 대한 질문을 많이 함. 에이전트는 소프트웨어이며 테스트가 필요함. Annie가 만든 고객 서비스 앱 예시를 보여줌. 사용자가 제품을 찾도록 돕고, 고객에 대한 정보도 알고 있음.
### AI 에이전트 평가 방법
- AI 에이전트의 안전한 배포를 위해 평가 필요.
- 소프트웨어 생명 주기의 단계별 테스트 종류:
1. 개발 중: 사용자 인터페이스에서 **interactive 테스트** 실행.
2. 테스트 중: **command line**에서 테스트 실행.
3. 배포 중: **CI/CD 파이프라인**에서 테스트 실행.

![00:02:30](hover-notes-images/screenshot-01KJDAN6XTKNG7CDB30C04JGVS.png)
[00:02:30](https://www.youtube.com/watch?v=20W-tHXcsb4&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=1&t=150.504632s)

![00:02:33](hover-notes-images/screenshot-01KJDAN9A4GEGPEN8Z607GE9CB.png)
[00:02:33](https://www.youtube.com/watch?v=20W-tHXcsb4&list=TLPQMjYwMjIwMjY3EVoUVdr5pg&index=1&t=153.438013s)
### AI 에이전트 평가 방법 (계속)
- 개발 단계:
- Google의 **Agent Development Kit (ADK)** 사용.
- `uv run adk web` 명령어로 ADK 웹 UI 시작.
- UI를 통해 에이전트와 interactive하게 대화하며 테스트.
- 만족스러운 interaction은 저장 가능.
### AI 에이전트 평가 방법 (계속)
- 개발 단계 (ADK 웹 UI): 저장된 interaction을 **evaluation dataset**으로 사용.
- evaluation dataset 이름 지정 가능.
- 저장된 interaction은 'golden dataset'으로 활용.
- 테스트 실행 시 golden dataset과 비교.
- **Evaluation Metric** 설정:
- `Tool trajectory avg score`: 테스트가 golden dataset의 tool call과 얼마나 일치해야 하는지 결정.
- `Response match score`: 응답 정확도 기준 설정.
### AI 에이전트 평가 방법 (계속)
- **Evaluation Metric**:
- `Tool trajectory avg score`: 0에서 1 사이 값 설정 가능. 1에 가까울수록 golden dataset과 tool 호출 순서가 정확히 일치해야 테스트 통과.
- `Response match score`: 새로운 응답이 golden dataset과 얼마나 유사해야 테스트를 통과하는지 결정.
- 고객이 환불을 요청하는 메시지를 재생하여 에이전트 테스트.
- 테스트 중인 에이전트가 새로운 답변 생성.
- 생성된 답변을 이전에 저장한 데이터 세트와 비교 평가.
- 테스트 통과 여부 확인.
### AI 에이전트 평가 방법 (계속)
- 새로운 기능 추가 시 기존 기능(환불 워크플로우)에 영향 주지 않는지 확인.
- **golden dataset**은 일반적인 `JSON` 파일로 저장됨.
- JSON 파일에는 사용자가 입력한 메시지 포함.
### AI 에이전트 평가 방법 (계속)
- **golden dataset** JSON 파일 수정 또는 동일 형식의 새 파일 생성 가능.
- ADK 웹 UI를 통한 interactive 테스트는 매우 유용.
- 최종적으로 **command line**으로 전환 필요.
### AI 에이전트 평가 방법 (계속)
- 테스트 단계: **command line**에서 테스트 실행
- 명령어 예시: `uv run adk eval customer_service_agent customer_service_agent_agent customer_service_agent/test_config.json`
- 웹 브라우저 UI 없이 테스트 가능.
- 배포 단계: **CI/CD 파이프라인**에서 테스트 실행.
- 배포 단계: **CI/CD 파이프라인**에서 테스트 실행
- 파이프라인에 기존 테스트를 통합 가능.
- AI 앱 테스트를 `pytest`로 실행할 수 있도록 코드 추가.
- `test_agent_eval.py` 파일 예시:

```python
import os
    from adk.agent_evaluator import AgentEvaluator

    async def test_single_test_file():
        script_dir = os.path.dirname(os.path.abspath(__file__))
        eval_file = os.path.join(script_dir, "CUST001.evalset.json")

        await AgentEvaluator.evaluate(
            agent_module=module_name, # 에이전트 모듈 이름
            eval_dataset_file_path_or_dir=eval_file, # 평가 데이터셋 파일 경로
            num_runs=1,
        )
```
- `pytest` 명령어로 CI/CD 환경에서 테스트 실행:

```bash
uv run pytest customer_service_agent/test_agent_eval.py
```
- 테스트 실패 시 배포 파이프라인 중단 가능.
### AI 에이전트 평가 방법 (계속)
- **Logic** 중요: 앱이 고객에게 환불되었다고 알릴 때, 환불 가능 여부를 확인했는지 점검 필요.
- 환불 가능성 확인 없이 환불 알림 시 테스트 실패로 처리, 버그 수정.
- 동일 질문 반복 시 일관된 답변 기대.
### AI 에이전트 평가 방법 (계속)
- 기본적으로 테스트 도구는 **ROUGE (Recall-Oriented Understudy for Gisting Evaluation) metric** 사용.
    - 두 텍스트 간의 단어 중복 측정.
- 필요에 따라 **LM(Language Model)**을 judge로 사용 가능.
    - LM이 더 스마트하게 판단 가능.
    - 예: golden dataset에 "Yes, I can help"라는 문구가 있을 때,
        - 실제 테스트에서 에이전트가 "Sure, I would be happy to assist"라고 응답해도 LM은 유사하다고 판단 가능.
### AI 에이전트 평가 방법 (계속)
- **LM (Language Model)**을 judge로 사용할 때:
    - **ROUGE metric** 테스트에서 실패하더라도, LM이 응답이 유사하다고 판단하면 테스트 통과 가능.
- Annie가 AI 에이전트 빌드하며 배운 3가지:

    1.  결과뿐 아니라 여정(trajectory) 테스트:

        - **Trajectory score**를 사용하여 에이전트가 비즈니스 로직을 따르는지 확인 (예: 환불 전에 고객 조회).

    1.  개발 초기에 `adk web` 사용, 로컬 유닛 테스트에 `adk eval` 사용, CI/CD에 `pytest` 사용.
### AI 에이전트 평가 방법 (계속)
- Annie가 AI 에이전트 빌드하며 배운 3가지 (계속):
    - ADK의 다양한 도구와 메트릭 활용으로 개발 간편화.
    - Agent Evaluation 연습을 위한 Colab 게시.
        - 해당 Colab 링크는 영상 description에 추가될 예정.
- ADK를 사용하면 개발이 더 쉬워짐.