---
title: 랭체인 Ver.1 무료 강의 - 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
description: >-
  AI 에이전트가 복잡한 문제를 해결할 때 여러 사고 경로를 탐색하고 평가하는 Tree of Thoughts 기법을 배웁니다. BFS/DFS
  탐색 전략부터 가지치기, 백트래킹까지 실전 예제와 함께 쉽게 설명합니다.---🎓 CodeDeck - AI 기반 코딩 교육 플랫폼📖 원본
  보...
author: 이 영상 하나면 당신도 AI Agent 개발자가 됩니다🚀 - YouTube
source: https://www.youtube.com/watch?v=rb3ZYR_Q1po
created: "2026-02-22"
tags:
  - hover-notes
  - youtube
---

![05:56:32](hover-notes-images/screenshot-01KJ2F82B8CD2AY3BZECRFR58K.png)
[05:56:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21392.6659s)

![05:57:20](hover-notes-images/screenshot-01KJ2F8ST7TMSXFHE2SE301PYK.png)
[05:57:20](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21440.686577s)

![05:58:05](hover-notes-images/screenshot-01KJ2F9FQCBQ5QF1T85JSCJ5K4.png)
[05:58:05](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21485.501083s)

![05:58:59](hover-notes-images/screenshot-01KJ2FAQ227G5SAH0F000AC1PX.png)
[05:58:59](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21539.827748s)
### 랭체인으로 AI Agent 개발하기 (RAG)
- 에이전트 구현을 위해 **모델**과 **툴** 준비, 미들웨어를 통한 내부 활동 컨트롤 필요.
- **툴** 제작 시 고려 사항:
    - 외부 API 활용 (예: 베스트셀러 정보 조회).
    - 자체 보유 데이터 활용 가능.
    - 예시: 교육 회사인 경우, 자체 교육 콘텐츠 기반 툴.
### 툴 제작 예시 (교육 회사)
- 사용자가 A 강의 수강 후, B 또는 C 강의 추천.
- **필요 정보**:
    - B, C 강의 존재 여부.
    - A 강의에 대한 사용자 평가.
    - A 강의 수강 후 얻은 인사이트.
    - 사용자 피드백.
- 사용자 데이터 (평가, 성적, 나이/직군 등)와 교육 콘텐츠 데이터를 AI 모델이 참고하여 답변/추천하는 에이전트 시스템 구축 가능.
- 자체 데이터를 AI 모델이 사용 가능한 **툴** 형태로 제공 필요.
- **RAG (Retrieval Augmented Generation)**: 자체 데이터 기반 답변 시스템 구축 개념.

![05:59:23](hover-notes-images/screenshot-01KJ2FB2JXH1AF2MKRZNMH9A40.png)
[05:59:23](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21563.584446s)
### RAG (Retrieval Augmented Generation) 심층 학습
- 자체 데이터 기반 답변 시스템 구축을 위해 RAG 개념 학습.
- RAG를 통해 자체 데이터베이스를 참조, 답변/추천 에이전트 구축 가능.
- **학습 목표**:
    - RAG 개념 이해.
    - RAG 시스템 구축 방법 학습.
    - 에이전트 개발 및 데이터 참조 답변 구현.
### RAG 개요
- RAG란 무엇인가?

![05:59:48](hover-notes-images/screenshot-01KJ2FBEYWYDYBDNG38036BW6Q.png)
[05:59:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21588.909684s)

![05:59:51](hover-notes-images/screenshot-01KJ2FBGBYNX71SH7Z2E1QP55B.png)
[05:59:51](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21591.821888s)

![05:59:56](hover-notes-images/screenshot-01KJ2FBJJA1TW9J4KRW4AK2FMR.png)
[05:59:56](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21596.315155s)

![06:01:45](hover-notes-images/screenshot-01KJ2FC0QQJYZB0NXVCVY4NVFW.png)
[06:01:45](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21705.603912s)
### RAG 개요 (계속)
- LLM의 한계:
    - **유한한 컨텍스트**: 한 번에 모든 데이터를 입력 불가.
    - **정적인 지식**: 학습 데이터가 특정 시점에 고정.
- LLM은 크기 때문에 한계가 존재.
- RAG (**Retrieval-Augmented Generation**)는 이러한 문제 해결을 위해 등장.
    - **Retrieval**: 검색
    - **Augmented**: 증강
    - **Generation**: 생성
- LLM이 `Tool` (Database)에서 정보를 검색하는 것과 유사.

![06:03:39](hover-notes-images/screenshot-01KJ2FD2DART71QJ6V8YD4D3HY.png)
[06:03:39](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21819.811978s)
### RAG 개요 (계속)
- **RAG**는 LLM이 `Tool` (Database)에서 정보를 검색하는 것과 유사.
- **Agent**: AI 모델이 요청하고 `Tool`이 응답하는 시스템. 차이점은 API가 아닌 자체 데이터 (직접 구축한 데이터베이스 기반)를 사용한다는 점.
- RAG 작동 방식:
    - 사용자 질문 -> 데이터베이스에서 관련 정보 검색 (SQL 쿼리처럼).
    - AI 모델이 검색된 정보를 활용하여 답변.

![06:04:24](hover-notes-images/screenshot-01KJ2FDACB0H6SP9XKM3GFMC5R.png)
[06:04:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=21864.602472s)
### RAG 개요 (계속)
- RAG 시스템 구축 순서:
    - **Load**: 텍스트, 이미지 등 다양한 형태의 데이터를 로드.
    - **Split**: 로드된 데이터를 작은 단위로 분할.
    - **Embed**: 분할된 데이터를 벡터 형태로 임베딩.
    - **Store**: 임베딩된 벡터를 저장.

![06:06:48](hover-notes-images/screenshot-01KJ2FEKSQEXN32KAGSY76MV63.png)
[06:06:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22008.240071s)
### RAG 개요 (계속)
- **Store**: 임베딩된 벡터를 데이터베이스에 저장. 저장된 데이터는 이미지, 텍스트, 음성 파일 등 다양한 형태일 수 있음. 최종적으로 데이터베이스 구축.
- RAG 시스템 전체 흐름:
    - 소스 (Google Drive, Slack 등) -> 문서 로더 -> 문서 -> 청크 분할 -> 임베딩 변환 (숫자) -> **벡터 저장소 (Vector Store)** -> 검색기 -> LLM 검색 정보 활용 -> 답변
    - 사용자 질문 -> 질문 임베딩 (숫자) -> 벡터 저장소에서 유사도 기반 검색.

![06:08:05](hover-notes-images/screenshot-01KJ2FFGHZXSSFND01AXZ8DWGP.png)
[06:08:05](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22085.507744s)

![06:08:10](hover-notes-images/screenshot-01KJ2FFK4D91FB1VE08R230FMH.png)
[06:08:10](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22090.799824s)

![06:08:14](hover-notes-images/screenshot-01KJ2FFWP7XWMV3QCHHA4RBS1K.png)
[06:08:14](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22094.669487s)
### RAG 개요 (계속)
- 사용자 질문 임베딩 -> **벡터 저장소**에서 유사도 기반 검색 후 LLM이 검색 정보를 활용하여 답변.
### RAG 시스템 구축
- 총 4단계로 구성.
### Load
- RAG 시스템 구축의 첫 번째 단계.
- 다양한 데이터 소스 (PDF, CSV, Google Drive 등)를 LangChain에서 작업 가능한 `Document` 객체로 변환하는 단계.

![06:08:56](hover-notes-images/screenshot-01KJ2FGAC7TEG8XGQX6VG0NE89.png)
[06:08:56](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22136.43054s)

![06:09:17](hover-notes-images/screenshot-01KJ2FGMTHFS80Q99CAKS1C90R.png)
[06:09:17](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22157.777705s)

![06:09:27](hover-notes-images/screenshot-01KJ2FGW4HGQS36N3DGMF8JPM9.png)
[06:09:27](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22167.585105s)
- 다양한 데이터 소스를 LangChain의 `Document` 객체로 변환하는 과정. (예: PDF, CSV, Google Drive 등)
- LangChain은 다양한 소스에서 데이터를 로드할 수 있는 `Document Loader`를 제공함.
    - **PDFs**: `PyPDF`, `PyPDFium2`, `Mathpix` 등 다양한 로더.
    - **소셜 플랫폼**: `Twitter`, `Reddit` 데이터 로드 가능.
    - **메시징 서비스**: `Telegram`, `Discord`, `Facebook Chat` 등에서 데이터 로드 가능.
    - **일반 파일 형식**: `CSVLoader`, `JSONLoader`, `BSHTMLLoader` (HTML 파일), `DocxLoader` (다양한 파일 형식) 등.
- `Document Loader`의 주요 메서드:
    - `load()`: 모든 문서를 한 번에 로드.
    - `lazy_load()`: 대규모 데이터셋에 유용한, 문서를 스트리밍 방식으로 지연 로드.
- `CSVLoader` 예시:

```python
from langchain_community.document_loaders.csv_loader import CSVLoader
# 로더 초기화 (필요시 파라미터 설정)
loader = CSVLoader(file_path="./example.csv")
# 모든 문서 로드
documents = loader.load()
# 대규모 데이터셋의 경우, 지연 로드
for document in loader.lazy_load():
    print(document)
```
### Load (계속)
- LangChain은 다양한 데이터 소스에서 데이터를 로드하는 `Document Loader` 제공.
    - 웹 페이지: `WebBaseLoader`, `UnstructuredURLLoader` 등.
    - 클라우드 스토리지: `AWS S3`, `Google Cloud Storage` 등.
    - 소셜 플랫폼: `Twitter`, `Reddit` 등.
    - 메시징 서비스: `Telegram`, `Discord`, `Facebook Chat` 등.
    - 생산성 도구: `Figma`, `Notion`, `Slack` 등.
- `PyMuPDFLoader`:
    - 로컬에서 지원, 직렬화 및 JS 지원은 X.
    - 소스, 문서 지연 로딩, 네이티브 비동기 지원, 이미지 추출, 텍스트 추출 기능 제공.
    - 설치: `pip install langchain-community pymupdf`
### Load (계속)
- PDF 데이터 로더 예시: `PDFPlumber` 사용.
    - 설치: `pip install -qU langchain-community pdfplumber`
    - PDFPlumberLoader 임포트 후 사용.
    - [PDFPlumberLoader 관련 LangChain 공식 문서](https://python.langchain.com/docs/integrations/document_loaders/pdfplumber)

```python
from langchain_community.document_loaders import PDFPlumberLoader

loader = PDFPlumberLoader("./example.pdf")
documents = loader.load()
```
- 코랩 환경에서 PDF 파일 로드 및 RAG 에이전트 실습 가능.
### Load (계속)
- `PDFPlumber` 사용 시, 공식 문서와 코랩 환경에서 패키지 설치 및 초기화 방법이 다를 수 있음.
- `PDFPlumberLoader`를 사용한 초기화 코드:

```python
from langchain_community.document_loaders import PDFPlumberLoader

loader = PDFPlumberLoader("./example.pdf")
documents = loader.load()
```
- `example.pdf` 파일은 코랩 환경에 미리 준비되어 있어야 함.
- 코랩에서 RAG 에이전트 실습 시 PDF 파일 로드 가능.
### Load (계속)
- 코랩 실습 파일에서 `ARK`로 시작하는 PDF 파일 다운로드.
- 해당 파일은 **ARK Innovation ETF**의 투자 포트폴리오 구성표.
### Load (계속)
- RAG 시스템 구축 목표: 2025년 8월까지 학습된 LLM이 2025년 11월 26일 **ARK Innovation ETF** 데이터에 대한 질문에 답변하도록 하는 것.
- 사용자 질문 예시: "아크 인베스트먼트의 테슬라 투자 비중은?"
- LLM은 데이터 로드, 분할, 임베딩 후 구축된 시스템을 통해 답변 (예: 12.26%).
- 코랩 환경에서 PDF 파일을 업로드하여 RAG 에이전트 실습 가능.
### Load (계속)
- `PDFPlumberLoader` 초기화 후 `loader.load()` 메서드 사용.
- 코랩에서 PDF 파일 로드 후 `docs` 변수에 할당, 내용 출력 확인.

```python
loader = PDFPlumberLoader("./content/ARK_INNOVATION_ETF_ARK_HOLDINGS.pdf")
docs = loader.load()
docs
```
- `load()` 메서드를 사용하면 `docs` (list) 생성.
- `loader.load()` 실행 결과: `Document` 객체 리스트 생성.
- `Document` 객체는 `metadata`와 페이지 내용(`page_content`)으로 구성됨.
- `len(docs)` 실행 결과: PDF 파일이 3페이지로 구성되어 3개의 `Document` 객체가 생성됨.

![06:17:59](hover-notes-images/screenshot-01KJ2FQWQSHF9RX5QHR7WS44GQ.png)
[06:17:59](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22679.345937s)

![06:18:26](hover-notes-images/screenshot-01KJ2FRA7EZZ6FY2Q0H9HXEWY1.png)
[06:18:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22706.96718s)

![06:18:47](hover-notes-images/screenshot-01KJ2FRM4KPPSRFH5SF9CF4DS0.png)
[06:18:47](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22727.269918s)
### Load (계속)
- `docs[0].metadata` 출력 결과:
    - `'source'`: PDF 파일의 경로.
    - `'file_path'`: PDF 파일의 경로.
    - `'total_pages'`: PDF 파일의 총 페이지 수 (3).
    - `'CreationDate'`: PDF 파일 생성 날짜.
    - `'ModDate'`: PDF 파일 수정 날짜.
- `docs[0].page_content[:100]` 출력 결과: PDF 파일의 첫 페이지 내용 중 처음 100글자 출력. 실제 PDF 데이터와 동일한 내용 확인.

![06:19:01](hover-notes-images/screenshot-01KJ2FS37Q7KVDQ0JQS9HF8VE9.png)
[06:19:01](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22741.905671s)
- `docs[0].page_content[:500]` 출력 결과:
    - 1페이지 내용 확인 가능.
    - **Tesla** 비중: 12.26%

![06:19:31](hover-notes-images/screenshot-01KJ2FSCVV960CMPCYSC5KCH0F.png)
[06:19:31](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22771.129275s)

![06:19:38](hover-notes-images/screenshot-01KJ2FSGH1E57R3NHBVNBN4T63.png)
[06:19:38](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22778.564527s)

![06:19:50](hover-notes-images/screenshot-01KJ2FSP36KTKXWYP96R4EMKWN.png)
[06:19:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22790.002604s)

![06:20:22](hover-notes-images/screenshot-01KJ2FT025EN6K7THTQRWHBEPK.png)
[06:20:22](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22822.594246s)

![06:20:24](hover-notes-images/screenshot-01KJ2FT0Z668T1Z0FGJ99P6S7W.png)
[06:20:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22824.441706s)

![06:20:28](hover-notes-images/screenshot-01KJ2FT308HHRQSQHW0H6J6S0Y.png)
[06:20:28](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22828.657958s)
### Load (계속)
- `PDFPlumberLoader`로 로드한 PDF 파일은 **Document 객체**로 변환됨.
- `loader.load()` 메서드 실행 결과:
    - `Document` 객체 리스트 생성.
    - 각 객체는 `metadata`와 `page_content`로 구성.
    - `metadata`: PDF 파일의 경로, 총 페이지 수, 생성/수정 날짜 등 정보 포함.
    - `page_content`: PDF 파일의 페이지 내용.
- `PyMuPDFLoader`:
    - Python 기반.
    - 표 추출에 유리, 더 많은 Metadata 제공.
    - 논문, 재무제표, 표가 많은 문서 정밀 분석에 유리.
- `PyMuPDFLoader` vs `PDFPlumberLoader`:
    - `PDFPlumberLoader`는 C 기반으로 작동하여 속도가 빠름.
    - `PyMuPDFLoader`는 Python 기반으로 작동, 속도는 느리지만 표 추출 및 더 많은 Metadata 제공.
    - 논문, 재무제표 등 표가 많은 문서 분석에 유리.
- `PyMuPDFLoader` 사용 예시:
    - 패키지 설치: `pip install langchain-community pymupdf`
    - `langchain_community.document_loaders` 모듈에서 `PyMuPDFLoader`를 임포트하여 사용.
    - `file_path`를 파라미터로 넣어 로더 초기화.

![06:23:14](hover-notes-images/screenshot-01KJ2FVH8FH3DGC643NBFQY91R.png)
[06:23:14](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=22994.06354s)

![06:23:51](hover-notes-images/screenshot-01KJ2FVWKVTPTREH11WH2CD200.png)
[06:23:51](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23031.554164s)

![06:24:49](hover-notes-images/screenshot-01KJ2FWRASWBF3Z4GCT91KRTSE.png)
[06:24:49](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23089.038863s)
### Split
- RAG 시스템 구축의 두 번째 단계.
- `Document` 객체를 작은 말뭉치 (**Chunk**)로 변환하는 단계.
- LLM의 **Context Window 사이즈** 한계 때문.
### Split (계속)
- `Document` 객체를 작은 말뭉치 (**Chunk**)로 변환하는 단계 == **Chunking**.
- LLM의 **Context Window 사이즈** 제한으로 인해 필요.
- **Transform** 단계에서 **Split** 작업 진행.
### Split (계속)
- **RecursiveCharacterTextSplitter**: 재귀적 문자 텍스트 분할기.
    - 큰 단위에서 작은 단위로 순차적으로 쪼개는 방식.
    - 예시:
        - `\n\n` (문단): 가장 큰 단위.
        - `\n` (줄바꿈).
        - (공백/띄어쓰기).
        - "" (글자): 가장 작은 단위.
- 문맥을 최대한 보존할 수 있음.
### Split (계속)
- **Chunk Size** 설정 필요 (예: 500 글자).
- **RecursiveCharacterTextSplitter** 작동 방식:

    1.  문단 단위로 분할 시, 설정된 Chunk Size 초과 시 문장 단위로 재분할.
    2.  문장 단위로도 Chunk Size 초과 시, 띄어쓰기 기준으로 다시 분할.
    3.  계속 쪼개면서 Chunk Size를 맞춤.

![06:28:32](hover-notes-images/screenshot-01KJ2FZ08CXJ9YDXYEBRGC5BZ6.png)
[06:28:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23312.022211s)

![06:28:41](hover-notes-images/screenshot-01KJ2FZ4Z1M7NF05MKJRYEMBEA.png)
[06:28:41](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23321.722739s)

![06:28:49](hover-notes-images/screenshot-01KJ2FZ8MM1AFQZJPF6DARTJQW.png)
[06:28:49](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23329.255253s)

![06:29:11](hover-notes-images/screenshot-01KJ2FZKQQDHJA4QBFJ3YJ2NFW.png)
[06:29:11](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23351.976463s)
### Split (계속)
- **Chunk Size**를 100으로 설정 시, **RecursiveCharacterTextSplitter**는 다음 과정 수행:

    1.  첫 번째 청크 생성을 위해 가장 큰 단위인 문단을 확인.
    2.  문단이 100글자 이내인지 확인.

![06:30:15](hover-notes-images/screenshot-01KJ2G0DTTBBCG3VY189ZSGA12.png)
[06:30:15](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23415.061484s)

![06:32:18](hover-notes-images/screenshot-01KJ2G1MG7G6EC2B2SVC55281M.png)
[06:32:18](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23538.83979s)

![06:33:15](hover-notes-images/screenshot-01KJ2G2G6R83C6ZG55SEAWJHWR.png)
[06:33:15](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23595.510024s)
- **RecursiveCharacterTextSplitter** 작동 방식 (계속):
    - **Chunk Size**가 100일 때,

        1.  문단 확인 후 100글자 초과 시 문장 단위로 재분할.
        2.  문장 단위로도 초과 시 띄어쓰기 기준으로 분할.
        3.  Chunk Size를 맞출 때까지 반복.

    - 예시:
        - 첫 번째 문단이 96글자이므로 chunk 1로 설정.
        - 두 번째 문단이 68글자이므로 chunk 2로 설정.
        - 세 번째 문단이 100글자 초과 시 줄바꿈 기준으로 첫 번째 문장 삽입.
        - 이후, 두 번째 문장 삽입 시 100글자 초과, 세 번째 문장 삽입.
        - 첫 번째, 두 번째 문장만 chunk 2로 설정.
        - 세 번째, 네 번째 문장을 chunk 3으로 설정.
### Split (계속)
- 청크 크기를 100으로 설정했을 때, **RecursiveCharacterTextSplitter**는 문단 확인 후 100글자 초과 시 문장 단위로, 문장 단위로도 초과 시 띄어쓰기 기준으로 분할하여 청크 크기를 맞춤.
- 100글자 기준으로 단순하게 잘라버리면 문맥이 어색하게 끊길 수 있음.
- 예시:
    - 첫 번째 청크가 "일으켰습니다"에서 끝나고,
    - 두 번째 청크가 "정보를 알" 에서 끝나고,
    - 세 번째 청크가 "위에서" 끝나버리는 식.

\`\`\`
- 청크 사이즈 기반으로 단순하게 자르는 것보다 **RecursiveCharacterTextSplitter**를 사용하는 것이 좋다.
- 단순하게 자르면 문맥이 어색하게 끊길 수 있고, 잘못된 형태로 데이터베이스에 저장될 수 있다.
- LLM이 잘못된 정보를 기반으로 답변을 생성할 수 있다.
- LLM 모델이 스토어에서 관련 정보를 검색할 때 잘못된 형태의 데이터가 증가할 수 있다.

![06:33:23](hover-notes-images/screenshot-01KJ2G2M0JC8NAB267C3K3X5YN.png)
[06:33:23](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23603.430504s)
### Split (계속)
- `split_texts`: 문자열 청킹 시 사용.
- `split_documents`: `Document` 객체 리스트 청킹 시 사용.
- **RecursiveCharacterTextSplitter** 사용 예시:

    1.  `from langchain.text_splitters import RecursiveCharacterTextSplitter` 임포트.
    2.  `chunk_size`, `chunk_overlap`, `separators` 설정.

        - `chunk_size`: 청크 크기 설정 (예: 300).
        - `chunk_overlap`: 청크 간 겹침 설정. 문맥 유지를 위해 이전 청크의 일부를 다음 청크에 포함시키는 방식.
        - `separators`: 분할 기준 설정 (기본 우선순위: 문단, 문장, 단어, 글자).

```javascript
text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=300,
            chunk_overlap=0,
            separators=["\n\n", "\n", " ", ""]
        )
```
- 청크 오버랩 (Chunk Overlap):
    - 청크 분할 시 일부 내용을 겹치게 하여 문맥 유지.
    - 예: 300 글자씩 분할 시, 일부 구간을 겹치게 설정.
- `separators`:
    - 분할 기준 문자열 리스트. 우선순위대로 적용.
    - 기본값: 문단 -> 문장 -> 공백 -> 글자 순.

![06:36:59](hover-notes-images/screenshot-01KJ2G44WCDSDW6G28JF7DJZEB.png)
[06:36:59](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23819.454219s)
### Split (계속)
- `text_splitter.split_documents(docs)`를 사용하여 `Document` 객체 리스트를 청킹.
- 코랩 예시:
- `chunk_size = 100`, `chunk_overlap = 0`으로 설정.
- `text_splitter.split_text(sample_text)`를 통해 텍스트 분할.
- 분할된 청크 개수 및 내용 출력.

![06:38:16](hover-notes-images/screenshot-01KJ2G4Q7361ZTC485NAZ161EQ.png)
[06:38:16](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23896.354427s)

![06:38:48](hover-notes-images/screenshot-01KJ2G4XQ6PGSJY5ZJYHPBVKW2.png)
[06:38:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23928.559916s)
- 텍스트 분할 예시:
    - Chunk 1 (96자): 인공지능 기술 발전, OpenAI, LLM 언급.
    - Chunk 2 (68자): LLM의 한계, 학습 데이터 정적, 최신 정보 부재.
    - Chunk 3 (57자): 모델이 한 번에 처리 가능한 입력 토큰 수 (Context Window) 제한.
    - Chunk 4 (46자): RAG (검색 증강 생성) 기술 탄생.
    - Chunk 5 (69자): RAG 시스템 핵심 프로세스: 데이터 로드, 텍스트 분할.
- 텍스트 분할 중요.
- 텍스트가 너무 긴 경우 줄바꿈으로 처리, 띄어쓰기 없는 텍스트 존재.

![06:39:55](hover-notes-images/screenshot-01KJ2G5GEFMP0W8DW1K8J5SVH1.png)
[06:39:55](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=23995.158806s)

![06:40:02](hover-notes-images/screenshot-01KJ2G5M6MP2P7KMHQ0YCWJ73T.png)
[06:40:02](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24002.833507s)

![06:40:30](hover-notes-images/screenshot-01KJ2G5X2SDGB145PSZR5PHFGW.png)
[06:40:30](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24030.631385s)
### Split (계속)
- **CharacterTextSplitter**: 단순히 글자 수 기준으로 자르는 방식.
- **CharacterTextSplitter** 사용 예시:
    - `chunk_size = 100`, `chunk_overlap = 0`으로 설정 후 텍스트 분할.
    - 문맥이 어색하게 끊기는 문제 발생 (예: '하지'로 끝나거나 '만'으로 끝나는 청크).
- 단순히 정해진 사이즈대로 자르면 문맥을 잃어버리는 청크가 생성될 수 있음.
- 문맥 유지를 위해 **RecursiveCharacterTextSplitter**가 더 효과적.

![06:43:46](hover-notes-images/screenshot-01KJ2G7V1K4XGVX0K6JQ5XPXQM.png)
[06:43:46](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24226.763269s)

![06:44:58](hover-notes-images/screenshot-01KJ2G8XTBPH4ZGBQ81YYM14KB.png)
[06:44:58](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24298.471606s)

![06:45:26](hover-notes-images/screenshot-01KJ2G9BHZA8GZRRZFNHD319AE.png)
[06:45:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24326.631166s)
### Split (계속)load() 와 text\_splitter
- PDF 파일을 로드 후, `text_splitter`를 사용하여 분할.
- `PDFPlumberLoader`로 PDF 파일을 로드하여 `Document` 객체 생성.
- `loader = PDFPlumberLoader(file_path)`
- `docs = loader.load()`
- `text_splitter`로 분할 시, 청크들이 의미를 유지하도록 분할하는 것이 중요.
### Split (계속)
- 청크 크기를 300으로 설정, `chunk_overlap = 0`.
- `text_splitter.split_documents(docs)` 실행.
- 분할된 결과는 `recursive_docs` 변수에 저장.
- **주의**: 청크가 너무 클 경우 LLM의 Hallucination 발생 가능성 증가. 공식 문서나 사례에서 300\~500 글자, 오버랩 100 글자 정도를 권장.
- `text_splitter.split_documents(docs)` 실행 후 결과를 출력하여 분할된 청크 확인.
- 기존 3개의 `Document` 객체가 여러 개의 청크로 분할됨.
- 각 청크는 설정된 `chunk_size`에 맞춰 분할됨.
### Split (계속)
- `len(recursive_docs)` 실행 결과: 청크 개수 25개.
- `recursive_docs[0].page_content` 실행 결과: 첫 번째 청크의 내용 출력. 약 300글자 (청크 사이즈를 300으로 설정했기 때문).
- RAG 시스템 구축 두 번째 단계인 Split 완료. Document 객체를 청크로 나누는 작업 완료.
- 다음 단계: 청크를 숫자로 변환하는 **Embedding** 과정 학습.

![06:46:03](hover-notes-images/screenshot-01KJ2GA04TG498EHFDXNA9NP1T.png)
[06:46:03](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24363.620309s)
### Split (계속)
- **AWS Bedrock 지원 Split**: LangChain에서 직접 구현하는 것 외에 AWS Bedrock이나 Google Vertex AI 같은 클라우드 서비스에서도 RAG 시스템을 위한 스플릿 기능을 제공함.
    - **청킹 전략**: 임베딩 전에 텍스트를 작은 세그먼트로 나누는 전략.
        - **기본 청킹**: 텍스트를 약 300개의 토큰 크기(청크)로 자동 분할. (문서의 토큰이 300개 미만이거나 이미 있는 경우엔 분할 안 됨)
        - **고정 크기 청킹**: 텍스트를 설정된 대략적인 토큰 크기로 분할.
        - **계층적 청킹**: 텍스트 청크(노드)를 상위-하위 관계의 계층 구조로 구성. 각 하위 노드에는 상위 노드에 대한 참조가 포함됨.
        - **의미 체계 청킹**: 서로 의미상 얼마나 유사한지를 기준으로 텍스트 청크 또는 문장 그룹을 구성.
        - **청킹 없음**: 이미 사전 처리된 텍스트는 추가 청킹 없이 파일명의 별도 문서로 적재.
### Split (계속)
- **고정 크기 청킹**: 텍스트를 설정된 대략적인 토큰 크기로 분할 (예: 300 또는 100). 지정된 크기에 맞춰 텍스트를 자름.
- **계층적 청킹**: 텍스트 청크(노드)를 상위-하위 관계의 계층 구조로 구성. 각 하위 노드에는 상위 노드에 대한 참조 포함.
- **의미 체계 청킹**: 의미 유사성을 기준으로 텍스트 청크 또는 문장 그룹 구성. **Embed** 개념을 사용하여 관계/유사도를 계산, 의미가 유사한 것끼리 청크로 나눔.
- **청킹 없음**: 사전 처리된 텍스트는 추가 청킹 없이 파일명으로 분할된 문서로 적재.
- **Embed**: 입력 들어오는 값들의 관계 또는 유사도를 계산.

![06:47:29](hover-notes-images/screenshot-01KJ2GBPDPRD2NP19619D7GE66.png)
[06:47:29](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24449.645131s)

![06:47:31](hover-notes-images/screenshot-01KJ2GBFGCR4TZRB8H2796RTZH.png)
[06:47:31](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24451.135335s)
### ### Embed
- RAG 시스템 구축의 세 번째 단계.
- 작은 말뭉치를 고정 길이의 숫자로 변환 (**Vectorizing**).
- 이후 유사도 검색을 위함.
### Embed (계속)
- 작은 말뭉치를 고정된 길이의 **숫자**로 변환 (**Vectorizing**). 이후 **유사도 검색**을 위함.
- 사용자 질문과 `Vector Store`에 있는 정보를 유사도로 검색.
### Embed (계속)
- **Vectorizing**: 작은 말뭉치를 고정된 길이의 숫자로 변환.
- **유사도 검색**: 사용자 질문과 `Vector Store` 정보를 유사도로 검색.
- 텍스트 청크(Text Chunk)가 숫자로 변환되는 과정 이해 필요.
- 숫자 기반으로 유사도 판단하는 방법이 중요.
- 텍스트 청크를 숫자로 변환하는 규칙/로직 학습.

![06:49:35](hover-notes-images/screenshot-01KJ2ZSKWKWXMAB736F77YBKF2.png)
[06:49:35](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24575.820781s)
### Embed (계속)
- **임베딩/벡터라이징**: 텍스트, 이미지 등을 컴퓨터가 이해하고 계산할 수 있는 **숫자**들로 바꾸는 과정.
- 텍스트 청크를 숫자로 변환하는 규칙/로직 학습.
- 텍스트(Text Chunk) -> 숫자 변환 과정 이해 필요.
- 숫자 기반으로 유사도 판단하는 방법 중요.

![06:51:57](hover-notes-images/screenshot-01KJ2ZT0ZWCXT0EJ56EEHG3H39.png)
[06:51:57](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=24717.240559s)
### Embed (계속)
- **임베딩 모델**은 텍스트를 벡터 (숫자)로 변환.
    - 예시: "anatine amigos" -> [-0.027, -0.001, -0.020, -0.023]
    - 512는 벡터의 차원 수를 의미 (모델마다 차원 수 상이).
    - 각 차원의 값은 -1과 1 사이의 실수 값.
- 축구 선수 데이터베이스 예시:
    - **FIFA 21** 선수 능력치 그래프를 통해 선수 간 유사성 표현.
    - 유사한 선수 (예: 공격수)는 유사한 형태의 그래프.
    - 공격수는 공격 능력치가 높고 수비 능력치가 낮게 표현.
    - 수비수는 파워, 디펜스 능력치가 높게 표현.
    - 선수 능력치 패턴을 숫자로 표현하는 것이 임베딩의 핵심.
### Embed (계속)
- 선수 데이터베이스 예시:
    - **FIFA 21** 선수 능력치 그래프 활용. 선수 간 유사성 표현.
    - 유사한 선수 (예: 공격수)는 그래프 형태도 유사.
    - 공격수는 공격 능력치가 높고 수비 능력치가 낮음.
    - 수비수는 파워, 디펜스 능력치가 높음.
    - 선수 능력치 패턴을 숫자로 표현하는 것이 **임베딩**의 핵심.
    - 각 능력치를 0.9, 0.3, 0.2, 0.5 등으로 표현.
- **임베딩 모델**: 인간 세계의 텍스트, 이미지 등을 컴퓨터가 이해할 수 있는 숫자로 변환.
- 반환된 숫자를 통해 겹치는 정도나 가까운 정도 계산 가능.

![06:56:43](hover-notes-images/screenshot-01KJ2ZVWCPXQ9N1D0Q54M9VXSC.png)
[06:56:43](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25003.260373s)

![06:57:42](hover-notes-images/screenshot-01KJ2ZWSG8PA4NKS01G094T6JJ.png)
[06:57:42](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25062.838293s)
### Embed (계속)
- **AI 모델**이 텍스트, 이미지 등을 컴퓨터가 이해할 수 있는 숫자로 변환.
- 유사성/관련성 계산 가능.
- LangChain에서 다양한 **임베딩 모델** 지원. (예: OpenAI 임베딩 모델).
- OpenAI 임베딩 모델 사용 예시:

```python
from langchain_openai import OpenAIEmbeddings
from langchain_core.vectorstores import InMemoryVectorStore
# 임베딩 모델 객체 생성
embeddings = OpenAIEmbeddings(
    model="text-embedding-3-large",
)

text = "랭체인이 뭔가요?"
# 임베딩 결과 저장
vectorstore = InMemoryVectorStore.from_texts(
    [text],
    embedding=embeddings,
)
```
- 임베딩 결과는 **숫자**로 표현 (예: 512차원 벡터).
- 숫자를 저장할 데이터베이스 필요.
### Embed (계속)
- `InMemoryVectorStore.from_texts` 메서드 사용.
    - 첫 번째 인자: 입력 데이터 (`text`).
    - 두 번째 인자: 임베딩 모델 (`embeddings`).
- `vectorstore` 변수에 임베딩 결과 저장.
- 임베딩 모델을 어떻게 사용하는지 LangChain 공식 문서에서 확인 가능.

![06:58:49](hover-notes-images/screenshot-01KJ2ZXYMC40B8Q8M562183Z6B.png)
[06:58:49](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25129.482673s)

![06:59:00](hover-notes-images/screenshot-01KJ2ZY46WR20DWQC6BW8Q0BW2.png)
[06:59:00](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25140.850529s)
### Embed (계속)
- OpenAI는 세 가지 임베딩 모델 제공:
    - `text-embedding-3-small`
    - `text-embedding-3-large`
    - `text-embedding-ada-002`
- 페이지별 달러 비용: 1달러당 임베딩 가능한 페이지 수 제시. 페이지 수가 많을수록 저렴.
- OpenAI 임베딩 모델 비교: 페이지당 비용과 성능을 고려하여 모델 선택. (800 토큰 = 1페이지 기준)

| 모델 | 1달러당 처리 페이지 | 성능 (MTEB Eval) | 최대 입력 토큰 |
| --- | --- | --- | --- |
| text-embedding-3-small | 62,500 | 62.3% | 8192 |
| text-embedding-3-large | 9,615 | 64.6% | 8192 |
| text-embedding-ada-002 | 12,500 | 61.0% | 8192 |
- **`text-embedding-3-large`**: 가장 **성능**이 좋지만, 1달러당 처리 페이지 수가 가장 적어 **비용**이 높음.
- **`text-embedding-3-small`**: `text-embedding-3-large`보다 성능은 약간 낮지만, 1달러당 처리 페이지 수가 약 7배 많아 **가성비**가 가장 좋음.
- **`text-embedding-ada-002`**: 성능이 가장 낮음.

![07:01:45](hover-notes-images/screenshot-01KJ300NBX3EV021PXZS8H1X0T.png)
[07:01:45](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25305.443249s)
### Embed (계속)
- OpenAI 외 **NVIDIA**, **Upstage** 등 다양한 임베딩 모델 존재.
- **Upstage** 모델: 한국어 데이터 임베딩에 특화.
- 입력 데이터 -> Upstage 임베딩 모델 -> 벡터 변환. 이 때, 유사한 데이터는 더 유사하게, 덜 유사한 데이터는 덜 유사하게 특징을 추출하여 벡터화.
### Embed (계속)
- **OpenAI Embedding 모델** 사용 시, **가성비** 좋은 `text-embedding-3-small` 모델을 사용하는 것이 좋음.
- **캐싱 기능**: 임베딩 모델 호출 시 과금을 줄이기 위해 사용. 입력 데이터가 벡터로 변환되기 위해 임베딩 모델이 호출될 때마다 과금 발생.
- **캐싱**: 한 번 임베딩된 텍스트 결과를 로컬 파일에 저장하고, 같은 텍스트가 들어오면 API 호출 대신 저장된 파일을 사용.

![07:03:26](hover-notes-images/screenshot-01KJ3026EXR2SB7M6SVWRFQSDJ.png)
[07:03:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25406.034858s)
### Embed (계속)
- **캐싱 기능**:
    - 동일 입력 시 API 호출 없이 로컬 파일에서 임베딩 결과 재사용, 과금 절약.
    - 질문-답변 시, 동일 질문에 대해 로컬에 저장된 답변 활용.
- `CacheBackedEmbeddings`:
    - 캐싱 지원 임베딩 모델.
    - 실제 임베딩 수행 모델 객체(`underlying_embeddings`)와 결과 저장소를 가짐.
- 캐싱 구현 예시:

```python
from langchain_classic.embeddings import CacheBackedEmbeddings
# 1. 실제 계산을 담당할 핵심 임베딩 모델
underlying_embeddings = OpenAIEmbeddings(model="text-embedding-3-small")
# 2. 캐시 데이터를 저장할 물리적 위치 설정
store = LocalFileStore("./cache/")
# 3. 캐시 지원 임베딩 래퍼(Wrapper) 생성
cached_embedder = CacheBackedEmbeddings.from_bytes_store(
    underlying_embeddings=underlying_embeddings,  # 실제 임베딩을 수행할 모델 객체
    store=store, # 결과를 저장하고 불러올 저장소 객체
    namespace=underlying_embeddings.model  # 충돌 방지용 이름
)
```
### Embed (계속)
- `CacheBackedEmbeddings` 래퍼 생성 후, 첫 번째 인자로 실제 임베딩 수행 모델 객체 (`underlying_embeddings`)를 넣음.
- 두 번째 인자: 캐시 저장 공간 (`store`).
- 세 번째 인자: 네임스페이스 (충돌 방지용 이름).
- OpenAI 임베딩 모델 사용 위해 패키지 설치 필요: `pip install -U langchain-openai`
- LangChain 공식 문서 참고.
- OpenAI API 호출 위해 API 키 설정 필요.
### Embed (계속)
- 실제 계산을 담당할 **underlying\_embeddings**에 **OpenAI 임베딩 모델** (`text-embedding-3-small`) 할당.
- 캐시 데이터를 저장할 물리적 위치인 `store` 설정.
- `CacheBackedEmbeddings` 래퍼 생성 후, 첫 번째 인자로 실제 임베딩 수행 모델 객체 (`underlying_embeddings`)를 넣음.
- 두 번째 인자: 캐시 저장 공간 (`store`).
- 세 번째 인자: 네임스페이스 (충돌 방지용 이름).
- `InMemoryVectorStore`를 사용하여 임베딩 결과를 저장할 인 메모리 벡터 저장소를 생성.
- `from_documents`를 사용하여 `recursive_docs` (분할된 문서)를 벡터로 변환하여 저장.

![07:08:48](hover-notes-images/screenshot-01KJ305BP73T75HWVC3CQJHKHC.png)
[07:08:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25728.742334s)

![07:08:54](hover-notes-images/screenshot-01KJ305EGR90KEGJMNYKG6TB9J.png)
[07:08:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25734.54837s)

![07:10:02](hover-notes-images/screenshot-01KJ3068RMNZEEYNVQF93HTFKR.png)
[07:10:02](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25802.257725s)

![07:10:56](hover-notes-images/screenshot-01KJ30710QCY2F883B4VB6PZV1.png)
[07:10:56](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25856.726975s)
### Embed (계속)
- `InMemoryVectorStore.from_documents` 사용 시 `from_texts` 대신 `from_documents` 메서드 사용.
- 첫 번째 인자로 `recursive_docs` (분할된 Document 객체 리스트)를 넣음.
- 두 번째 인자로 `cached_embedder` (캐싱된 임베딩 모델)를 넣음.
- 코드를 실행하면 `cache` 폴더에 텍스트 임베딩 결과가 해시값으로 저장된 파일 형태로 생성됨.
- 임베딩된 파일은 숫자로 변환된 벡터 형태로 저장됨.
### Embed (계속)
- `recursive_docs`의 `page_content` (문자열)가 **임베딩 모델**에 전달.
- 임베딩 모델은 문자열에서 특징을 추출, 벡터 생성.
- 생성된 벡터는 리스트 형태로 표현되며, 각 값은 -1과 1 사이의 실수.
- 캐시 폴더 내 파일명은 `text-embedding-3-small`로, 이는 `namespace`에 지정된 `underlying_embeddings.model` 값을 그대로 사용했기 때문.
### Embed (계속)
- 캐시된 **page\_content**는 파일명 (예: `04141fd1-dfb5...`)으로 저장.
- 동일한 입력 (page\_content)이 들어오면, 캐싱된 파일명을 확인하여 동일한 파일이 존재할 경우, 임베딩 모델 API 호출 없이 저장된 벡터 값을 재사용.
- 이를 통해 중복 계산을 줄여 비용 절감.

![07:12:54](hover-notes-images/screenshot-01KJ308RKN254FGZSVABXQ1WMC.png)
[07:12:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=25974.228422s)
## Embed (계속)
- `InMemoryVectorStore.from_documents`를 사용하여 `recursive_docs` (분할된 문서)를 벡터로 변환하여 저장 완료.
- **쿼리(Query)**: 임베딩된 `vectorstore`에서 사용자 질문과 유사한 문서를 검색.
    - 예시 질문: "Tesla 투자 비중이 얼마나 되나요?"
    - `vectorstore.similarity_search(query)` 메서드를 사용하여 질문(`query`)과 가장 유사한 청크를 찾음.

![07:15:48](hover-notes-images/screenshot-01KJ30B5AY4R5CQ0B7D89F2B0A.png)
[07:15:48](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26148.706995s)

![07:15:51](hover-notes-images/screenshot-01KJ30B6HQ6CK97QX3D7GPHPP7.png)
[07:15:51](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26151.187729s)
### Store
- RAG 시스템 구축의 네 번째 단계.
- 임베딩된 벡터들을 영구적으로 저장할 **벡터 데이터베이스** 구축.
- LangChain은 다양한 벡터 스토어를 지원함.
- **ChromaDB** 설치:

```bash
pip install -qU langchain-chroma
```
- `vectorstore.similarity_search(query)` 실행 결과 확인. "Tesla 투자 비중이 얼마나 되나요?"라는 질문에 대해 가장 유사한 청크 검색.
- 검색 결과는 `Document` 객체 리스트 형태로 반환.
- 각 `Document` 객체는 `metadata`와 `page_content`로 구성됨.
- 첫 번째 `Document` 객체의 `page_content`에 "Tesla" 관련 내용이 포함되어 있음.
- 질문이 임베딩 모델에 전달되어 숫자로 변환된 후, 벡터 스토어에 저장된 벡터들과 유사도 비교.
- **벡터 데이터베이스**: 임베딩된 벡터들을 영구적으로 저장하는 장소.
- LangChain은 다양한 벡터 스토어 지원.

![07:17:24](hover-notes-images/screenshot-01KJ30D9Z3GVXCSX946EJNXF0T.png)
[07:17:24](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26244.466267s)

![07:17:35](hover-notes-images/screenshot-01KJ30DH6EM5GFNS58M0S2NHXF.png)
[07:17:35](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26255.572909s)

![07:17:26](hover-notes-images/screenshot-01KJ30DCWJYFNC864T5BNAXRFH.png)
[07:17:26](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26246.750279s)

![07:17:29](hover-notes-images/screenshot-01KJ30DE7W7VNB1AGB46ZBETNB.png)
[07:17:29](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26249.460259s)

![07:17:37](hover-notes-images/screenshot-01KJ30F9HZ79N3DHFFZCGKZANM.png)
[07:17:37](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26257.582502s)

![07:17:50](hover-notes-images/screenshot-01KJ30FMZCXSJ268SK1TF3S294.png)
[07:17:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26270.46673s)

![07:18:38](hover-notes-images/screenshot-01KJ30GFNF56YR13SV5B8N5C7E.png)
[07:18:38](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26318.66997s)
## Store (계속)
- `InMemoryVectorStore`는 세션 종료 시 초기화되므로, 벡터화된 결과물을 저장할 **저장소(Store)** 필요.
- **RAG** 시스템 구축의 네 번째 단계는 **Store** 단계, 즉 **DB 구축** 단계이다.
## Store (계속)
- RAG 시스템 구축의 네 번째 단계: 임베딩된 결과를 저장, **DB 구축** 단계.
- `similarity_search` 메서드 파라미터:
    - `k`: 유사한 문서 개수 지정 (예: 3개).
    - `filter`: 메타데이터 기반 필터링.
### Store (계속)
- LangChain은 다양한 벡터 스토어 통합 지원.
- **벡터화**된 결과를 저장할 벡터 스토어 선택 필요.
- 예시로, `In-Memory` 벡터 스토어 사용 가능.
- `In-Memory` 벡터 스토어는 RAM에 저장되므로 휘발성.

```python
pip install -qU langchain-core
from langchain_core.vectorstores import InMemoryVectorStore

vector_store = InMemoryVectorStore(embeddings)
```
## Store (계속)
- 랭체인은 다양한 **벡터 스토어** 통합 지원.
    - 예시: `In-Memory` 외에 **Chroma**, **FAISS**, **MongoDB** 등.
    - **Chroma**, **FAISS**는 코드 구현이 쉬워 많이 활용됨.
### Store (계속)
- **FAISS**: 페이스북에서 만든 스토어, 성능 우수.
- **MongoDB**: NoSQL 지원. 프로덕션 환경 고려 시 검토.
- **Pinecone**: 클라우드 형태, 원격 데이터베이스 저장 및 API 형태로 사용 가능.
- 빠른 시작 목적 시 **Chroma** DB 사용 고려.
- Chroma DB 사용을 위해 `pip install -qU langchain-chroma` 설치 필요.
- `from langchain_chroma import Chroma` 임포트.
## Store (계속)
- **Chroma DB** 사용 예시:
    - `from langchain_chroma import Chroma` 임포트.
    - `Chroma.from_documents` 메서드로 스토어 생성.
        - 첫 번째 인자: `documents` (임베딩할 문서, Split된 문서 리스트).
        - 두 번째 인자: `embedding` (임베딩 모델, 캐싱 지원 임베더).
        - 세 번째 인자: `persist_directory` (데이터 저장 경로).
        - 네 번째 인자: `collection_name` (DB 테이블 이름).
    - `Chroma.from_documents`는 입력 데이터가 `Document`인지 `Text`인지에 따라 선택 (from\_documents 혹은 from\_texts).

![07:19:07](hover-notes-images/screenshot-01KJ30J9E66T9QKEE5PQQ4BCMA.png)
[07:19:07](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26347.519198s)
### Store (계속)
- **Chroma DB** 사용 시, 벡터로 변환된 데이터를 파일 형태로 저장하여 컴퓨터를 껐다 켜도 데이터 보존.
- `from langchain_chroma import Chroma` 임포트.
- Chroma DB 설정:
    - `CHROMA_PATH`: DB 경로 설정 (예: `./chroma_db`).
    - `db = Chroma.from_documents(...)`: 스토어 생성.
        - `documents`: Split된 문서 리스트 (`recursive_docs`).
        - `embedding`: 임베딩 모델 (`cached_embedder`).
        - `persist_directory`: 데이터를 저장할 폴더 경로 (`CHROMA_PATH`).
        - `collection_name`: DB 테이블 이름 (선택 사항, 예: `rag_collection`).
- `Chroma.from_documents`는 입력 데이터가 `Document`인지 `Text`인지에 따라 선택.
### Store (계속)
- `Chroma.from_documents` 메서드 인자:
    - `documents`: Split된 문서 리스트 (`recursive_docs`).
    - `embedding`: 임베딩 모델 (`cached_embedder`).
    - `persist_directory`: 데이터 저장 경로 (`CHROMA_PATH`).
    - `collection_name`: DB 테이블 이름 (`rag_collection`, 선택 사항).
- 데이터베이스 생성을 위해 위 인자들을 넣어준다.
- `CHROMA_PATH` 경로로 데이터베이스 생성.
### Store (계속)까지
- `CHROMA_PATH` 경로에 **Chroma DB**가 생성됨.
- 임베딩 시 캐싱을 사용했기 때문에 빠르게 데이터베이스 구축 가능.
### Store (계속)
- **유사도 검색** 실행:
    - `results = db.similarity_search(query, k=1)`: **쿼리**에 가장 유사한 문서를 `k`개 반환.
    - `len(results)`: 결과 개수 확인.
    - `print(f"검색된 문서 내용:\n{results[0].page_content}")`: 검색 결과 출력.
- RAG 시스템 흐름:
    - **Load**: PDF 파일 로드.
    - **Split**: 텍스트 분할.
    - **Embed**: 임베딩.
    - **Store**: 벡터 DB에 저장.
    - **Retriever**: 쿼리를 통해 관련 정보 검색.

![07:26:47](hover-notes-images/screenshot-01KJ30NZTRGZ0ZS0WYCARMDD9M.png)
[07:26:47](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26807.944705s)

![07:26:50](hover-notes-images/screenshot-01KJ30P16DK8QQBHBC32DN4JPD.png)
[07:26:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=26810.853953s)
### Retrieve
- **유사도 측정** 방법:
    - **코사인 유사도 (Cosine Similarity)**:
        - 두 벡터 사이의 각도 계산. 벡터 크기는 무시, 방향이 얼마나 비슷한지 계산.
    - **유클리드 거리 (Euclidean Distance)**:
        - 두 점 사이의 직선거리 (L2 Distance) 계산. 거리가 가까울수록 유사.
    - **내적 (Dot Product)**:
        - 한 벡터를 다른 벡터에 투영했을 때의 길이 곱. 방향과 크기 모두 고려.
### Retrieve (계속)
- **유사도 측정** 방법:
    - **코사인 유사도 (Cosine Similarity)**: 두 벡터 사이의 각도 계산, 벡터 크기 무시, 방향 유사성 측정. 랭체인에서 `similarity_search` 메서드 사용 시, 디폴트로 사용되는 유사도 측정 방식.
    - **유클리드 거리 (Euclidean Distance)**: 두 점 사이의 직선 거리 (L2 Distance) 계산, 거리가 가까울수록 유사.

![07:31:32](hover-notes-images/screenshot-01KJ30QW2WXEZB4KEZZWCXYZE7.png)
[07:31:32](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27092.881827s)
### Retrieve (계속)
- **HNSW (Hierarchical Navigable Small World)**: 계층적 구조를 만들어 검색 효율을 높이는 알고리즘.
    - 데이터를 계층적으로 구성하여 검색 시 효율성을 높임.
    - 6단계만 거치면 전 세계 모든 사람이 연결된다는 아이디어와 유사.
    - 최대 하이퍼큐브(hypercube) 구조로 데이터를 계층화.
    - 검색 시 효율적인 데이터 탐색 가능.

![07:32:39](hover-notes-images/screenshot-01KJ30RWESN9TMPVQ8M4MFR3RC.png)
[07:32:39](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27159.181839s)

![07:33:51](hover-notes-images/screenshot-01KJ30SZX7553V5HKWYYRXWEBN.png)
[07:33:51](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27231.763633s)

![07:34:35](hover-notes-images/screenshot-01KJ30TN7KEPJE4TA7MZBN3R2M.png)
[07:34:35](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27275.424425s)

![07:34:49](hover-notes-images/screenshot-01KJ30TW9HNJ1HBZA4DWX1PGVM.png)
[07:34:49](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27289.853333s)

![07:35:03](hover-notes-images/screenshot-01KJ30V308AJC5TAJQRKJRAN6V.png)
[07:35:03](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27303.573249s)
### Retrieve (계속)
- `db = Chroma(...)`로 데이터베이스 생성.
    - `collection_name`: "rag\_collection".
    - `embedding_function`: `cached_embedder`.
    - `persist_directory`: `CHROMA_PATH`.
    - `collection_metadata`: HNSW 알고리즘 사용 설정 (코사인 유사도).
- `results = db.similarity_search(query)`: 쿼리 기반 유사도 검색.
- 결과: 코사인 유사도 기반 가장 유사한 문서 검색, 테슬라 관련 문서 포함.
- `db.as_retriever()`: Vector Store 기반 검색기 생성, `invoke()` 메서드로 실행.
- `search_type`으로 threshold 및 MMR(Maximal Marginal Relevance) 설정 가능.
### Retrieve (계속)
- `db.as_retriever()` 메서드 사용 시 `search_type`을 `similarity_score_threshold`로 설정 가능.
    - `search_kwargs` 파라미터로 `score_threshold` 값 설정 (예: 0.4). 0.4 이상의 유사도 점수를 가진 문서만 검색.
- `search_type`을 `mmr`로 설정 시, Maximal Marginal Relevance 알고리즘 적용, 문서 다양성 유지.
    - `search_kwargs` 파라미터로 `k` 값 설정, 반환할 문서 개수 지정 (예: 5개).
- **MMR (Maximal Marginal Relevance)**: 관련 있으면서 서로 다른 내용 찾기.
- **MMR (Maximal Marginal Relevance)** 작동 방식:
    - 가장 `유사한` 문서만 찾으면 내용이 겹치는 문장이 여러 개 나올 수 있음.
    - MMR은 `관련 있으면서도 서로 다른 (다양한)` 내용을 찾아 줌.
    - **단계:**

        1.  `All docs` (모든 문서)에서 사용자 쿼리와 가장 유사한 문서 `x`개 (예: 5개)를 먼저 가져옴 (`Fetch x most similar docs`).
        2.  가져온 `x`개의 문서 중에서 최종적으로 `k`개 (예: 3개)의 문서를 선택. 이때, 단순히 유사도 순서가 아니라 `관련성`과 `다양성`을 모두 고려하여 선택 (`k most diverse`).

    - 예시: `k`를 3으로 설정했을 때, 유사도 순서대로 1, 2, 3번 문서가 아니라 1, 2, 4번 문서가 선택될 수 있음. (4번 문서가 3번 문서보다 다양성이 높으면서도 관련성이 유지될 경우)
- `db.as_retriever()`에 `search_type="mmr"`로 MMR 알고리즘을 지정.
- `search_kwargs={"k": 5}`로 MMR이 고려할 초기 문서 개수 또는 최종 반환할 문서 개수를 설정.
    - 코드 예시에서는 `k=5`로 설정하여 최종 5개의 문서를 반환.
    - `results = retriever.invoke("ARK의 Tesla 투자 비중은?")` 실행 후 `len(results)`는 5.
### Retrieve (계속)
- MMR 설정 및 k 값 지정 시, 관련된 문서 5개가 검색됨.
- 알고리즘상 문서의 출처를 최대한 다양하게 만들어 언어 모델에 증강, 더 풍성한 답변 가능.
- `search_kwargs`에서 `k` 값을 조정하여 관련 문서 개수 변경 가능.
### Retrieve (계속)
- 다양한 데이터를 임베딩하여 스토어에 저장 후 데이터베이스를 검색기로 활용 가능.
- `search_type`을 `similarity_score_threshold`로 설정: `search_kwargs`에서 `score_threshold` 값을 설정하여 유사도 점수 기반 검색 가능. (0.4 이상)
- `search_type`을 `mmr`로 설정: **MMR**(Maximal Marginal Relevance) 알고리즘 적용, 관련성 + 다양성 고려.
    - `search_kwargs` 파라미터로 `k` 값 설정, 반환할 문서 개수 지정.
### Agentic RAG
- **RAG 시스템 구축 순서**:

    1.  **Load**: 데이터 로드.
    2.  **Split**: 텍스트 분할.
    3.  **Embed**: 임베딩.
    4.  **Store**: 벡터 DB에 저장.
    5.  **Retrieve**: 쿼리를 통해 관련 정보 검색.
- LLM이 Tool (Database)에서 정보를 검색하는 것과 유사.

![07:39:40](hover-notes-images/screenshot-01KJ30X9HV0GHCCEE0PDMBZV2R.png)
[07:39:40](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27580.925309s)

![07:39:50](hover-notes-images/screenshot-01KJ30XE4P586R5DSN1FR32PWM.png)
[07:39:50](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27590.30637s)

![07:40:16](hover-notes-images/screenshot-01KJ30XTZGE09XMNWVH7M016VS.png)
[07:40:16](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27616.574865s)

![07:40:43](hover-notes-images/screenshot-01KJ30Y8C2R8JRK6QM64BYXA8F.png)
[07:40:43](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27643.981557s)
### Retrieve (계속)
- **LLM**을 `Tool`로 전환하여 언어 모델이 외부 도구를 기반으로 답변 생성.
- **Agentic RAG**: 리트리버로 검색기를 만들어 구현.
- 사용자 쿼리 입력 시 검색기의 `invoke()` 메서드를 사용하여 유사 문서 검색.
## RAG Architecture
- 시스템의 요구사항에 따라 여러 방식으로 구현 가능.
### 2-Step RAG
- **사용자 질문**이 들어오면 **관련 문서 검색**을 바로 수행.
- 검색된 내용을 바탕으로 **답변 생성** 후 **사용자에게 답변 반환**.
- 정해진 코드 기반의 흐름으로 동작.
### Agentic RAG
- **에이전트 (LLM)**가 스스로 판단하여 외부 도구 사용 여부를 결정.
- **사용자 입력/질문**이 들어오면 **에이전트 (LLM)**가 판단:
    - "외부 정보가 필요한가?"
        - **Yes**: **도구 검색** (예: 벡터 스토어에서 정보 검색).
        - **No**: 추가 검색 없이 바로 답변 생성으로 진행.
    - 도구 검색 후, 에이전트가 다시 판단: "답변하기에 충분한가?"
        - **Yes**: **최종 답변 생성** 후 **사용자에게 답변 반환**.
        - **No**: 다시 외부 정보 검색이 필요한지 판단하는 과정으로 돌아가거나, 추가 도구 검색을 수행.
- LLM이 스스로 **추론**을 통해 필요한 도구를 호출하고, 답변 생성 여부를 결정하는 방식.
## RAG Architecture (계속)
- **Agentic RAG**에서 LLM은 추론을 통해 필요한 도구를 호출, 답변 생성 여부 결정.
- 검색기를 **Tool**로 만들어야 에이전트가 외부 도구를 검색 가능.

![07:43:28](hover-notes-images/screenshot-01KJ3101HYR17Z644DJ8S89P9C.png)
[07:43:28](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27808.229755s)
### Agentic RAG 구현
- **LLM**의 한계 (유한한 컨텍스트, 정적인 지식) 극복 위해 검색기를 `Tool`로 만들어 사용.
- 검색 함수 생성 및 `langchain.tools`에서 `tool` 가져와 데코레이터로 사용.
- `search_portfolio` 함수:
    - `query` (str) 입력 파라미터 받음.
    - 입력 기반으로 검색기 실행.
    - 독스트링 작성: "ARK ETF 포트폴리오 정보를 검색할 때 사용. 특정 기업의 보유 비중, 주식 수 검색".
### Agentic RAG 구현 (계속) - 검색기 Tool 화
- 검색기 Tool로 만들기:
    - 검색 함수 생성 후 `@tool` 데코레이터 사용.
    - `search_portfolio` 함수 구현:
        - 입력: `query` (str).
        - 기능: 입력 기반으로 검색기 실행.
        - 독스트링: "ARK ETF 포트폴리오 정보를 검색할 때 사용. 특정 기업의 보유 비중, 주식 수 검색 시 활용."
        - 코드:

```python
@tool
        def search_portfolio(query: str):
            """ARK ETF 포트폴리오 정보를 검색할 때 사용합니다. 특정 기업의 보유 비중, 주식 수, 가치 등을 찾을 때 이 도구를 호출하세요."""
            docs = retriever.invoke(query)
            return docs # 단순히 문서 객체 리턴 말고, page_content만 추출하여 문자열로 리턴하는 것이 좋음
```

![07:45:33](hover-notes-images/screenshot-01KJ311YFZ990RPYNCT9RDKPVB.png)
[07:45:33](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=27933.081769s)
### Agentic RAG 구현 (계속) - 검색기 Tool 화
- `search_portfolio` 함수 수정:
    - `return` 값: `docs` 객체 리스트 대신 `page_content`만 추출하여 문자열로 반환.
    - 리스트 컴프리헨션과 `join` 메서드 사용.
    - 코드:

```python
@tool
def search_portfolio(query: str):
    """ARK ETF 포트폴리오 정보를 검색할 때 사용합니다. 특정 기업의 보유 비중, 주식 수, 가치 등을 찾을 때 이 도구를 호출하세요."""
    docs = retriever.invoke(query)
    return "\n".join([doc.page_content for doc in docs])
```
- `tools = [search_portfolio]` : 검색 툴 리스트 생성.
- 에이전트 생성:
    - `from langchain.agents import create_agent` 임포트.
    - `create_agent` 함수 사용, `model`과 `tools`를 인자로 전달.
- `tools = [search_portfolio]`로 검색 툴 리스트를 생성. 이 툴을 에이전트에게 제공.
### Agentic RAG 구현 (계속) - 에이전트 실행 및 결과 확인
- 에이전트에게 "ARK 펀드의 Tesla 투자 비중" 질문:
    - `response = agent.invoke(...)` 실행.
    - `response` 반환:
        - `messages`:
            - `HumanMessage`:
                - `content`: "ARK 펀드의 Tesla 투자 비중이 어떻게 돼?"
            - `AIMessage`:
                - `content`: "TSLA 비중은 12.26%입니다."
- **Agentic RAG**는 질문에 따라 외부 도구 활용 여부 LLM이 판단.
- **2-Step RAG**는 정해진 코드 기반으로 동작.
- **Agentic RAG** 추가 질문 예시: "ARK 펀드의 Amazon 투자 비중과 총 몇 주를 매수했는지?"
    - `response["messages"][-1].content` 실행 결과:
        - "ARK 펀드의 Amazon 보유 현황은 투자 비중 1.73%, 보유 주식 수 568,449주입니다."
- 검색된 정보를 기반으로 답변 생성.

![07:49:51](hover-notes-images/screenshot-01KJ314V9NX40ADC2GBSQW3DZE.png)
[07:49:51](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=28191.706705s)

![07:49:57](hover-notes-images/screenshot-01KJ314Y0ZPG6JHK4WWCGWA1R4.png)
[07:49:57](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=28197.296676s)
### Agentic RAG 구현 (계속) - 에이전트 동작 방식
- 질문에 대해 AI가 바로 답변하지 않고, `Tool Call`을 통해 관련 정보를 검색.
- 필요한 정보를 찾지 못하면, AI는 다시 `Tool Call`을 수행, 관련 정보를 얻은 후 최종 답변 생성.
- AI는 스스로 판단하여 외부 도구 사용 여부 결정.
### Hybrid RAG
- **2-Step RAG**와 **Agentic RAG**를 결합한 형태.
- **Hybrid RAG** 시스템 흐름:

    1.  사용자 질문(쿼리)을 향상(재작성).
### Hybrid RAG (계속)까지
- 사용자가 대략적인 질문 (예: "강의 추천") 시, **LLM**이 맥락 기반으로 **쿼리 재작성**.
- 재작성된 쿼리로 문서 검색 후 답변 생성.
- **Hybrid RAG**는 **Modular RAG**라고도 불림.
- **LangGraph**: Hybrid/Modular RAG 구현에 필요한 랭체인의 랭그래프.

![07:53:54](hover-notes-images/screenshot-01KJ3188VVZXTHNSWWP2XDSMT5.png)
[07:53:54](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=28434.36817s)

![07:54:38](hover-notes-images/screenshot-01KJ318YJ7J1DD2Q6HEEE05G62.png)
[07:54:38](https://www.youtube.com/watch?v=rb3ZYR_Q1po&t=28478.808662s)
### Hybrid RAG (계속)
- **Agent**가 쿼리를 재작성하는 방법.
- **Runtime**의 **Store**에 사용자 선호, 정보 저장 (수강 강의, 점수, 관심 강의 등).
- 입력 쿼리에 대해 **Runtime** 정보를 활용.