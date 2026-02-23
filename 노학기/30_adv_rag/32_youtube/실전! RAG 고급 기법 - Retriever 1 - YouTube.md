---
title: 실전! RAG 고급 기법 - Retriever (1) - YouTube
description: >-
  RAG 시스템 실전 도입을 위해 Retrieveer 고급 기법 4가지를 소개합니다.Colab 링크:
  https://colab.research.google.com/drive/1PALBOJ-vXgKe3LOIbKoqeD8kuZYx_Lnr#scrollTo=vL-HP-9L8OIq
author: Retriever (1) - YouTube
source: https://www.youtube.com/watch?v=J2AsmUODBak&t=14s
created: "2026-02-22"
tags:
  - hover-notes
  - youtube
---

![00:00:06](hover-notes-images/screenshot-01KJ31H7A5VPP3Y2SE21PK07GZ.png)
[00:00:06](https://www.youtube.com/watch?v=J2AsmUODBak&t=6.30345s)

![00:00:37](hover-notes-images/screenshot-01KJ31J595991X69STTVD90FKQ.png)
[00:00:37](https://www.youtube.com/watch?v=J2AsmUODBak&t=37.036894s)

![00:01:28](hover-notes-images/screenshot-01KJ31K3MBS8S326KRGTA71D4Z.png)
[00:01:28](https://www.youtube.com/watch?v=J2AsmUODBak&t=88.549538s)

![00:04:51](hover-notes-images/screenshot-01KJ31P58KZYW3B2S12DMVGADR.png)
[00:04:51](https://www.youtube.com/watch?v=J2AsmUODBak&t=291.302838s)

![00:06:14](hover-notes-images/screenshot-01KJ31QE2HAT2NYBH9WKDEM0GS.png)
[00:06:14](https://www.youtube.com/watch?v=J2AsmUODBak&t=374.855188s)

![00:06:28](hover-notes-images/screenshot-01KJ31QMFPCJCM960YGQKH4WSG.png)
[00:06:28](https://www.youtube.com/watch?v=J2AsmUODBak&t=388.050703s)

![00:07:16](hover-notes-images/screenshot-01KJ31RC2AKWK872Y6VYYMG7EG.png)
[00:07:16](https://www.youtube.com/watch?v=J2AsmUODBak&t=436.328944s)


![00:08:27](hover-notes-images/screenshot-01KJ31RSSDA5ZAT6W0252THGMZ.png)
[00:08:27](https://www.youtube.com/watch?v=J2AsmUODBak&t=507.107542s)

![00:09:29](hover-notes-images/screenshot-01KJ31T11QFQN54V12MMHBV6MD.png)
[00:09:29](https://www.youtube.com/watch?v=J2AsmUODBak&t=569.934945s)


![00:11:14](hover-notes-images/screenshot-01KJ31W5D04M5544JES9X327S3.png)
[00:11:14](https://www.youtube.com/watch?v=J2AsmUODBak&t=674.616855s)

![00:13:01](hover-notes-images/screenshot-01KJ31YAQA5J7FTCCDEJXC1YDY.png)
[00:13:01](https://www.youtube.com/watch?v=J2AsmUODBak&t=781.119818s)

# 📚 실전 RAG 고급 기법: Retriever 심화 (1부)

RAG 시스템 구축은 비교적 쉽지만, 실제 프로덕트 레벨에서 만족스러운 품질을 얻기는 어렵습니다. 이를 해결하기 위해 **Retriever(검색기)** 의 성능을 끌어올리는 4가지 핵심 기법을 다룹니다.

## 1. RAG 시스템의 기본 구조와 한계

### 기본 구성 요소

- **Document Loaders**: 데이터 소스에서 문서를 가져옴.
    
- **Text Splitters**: 문서를 처리 가능한 단위(Chunk)로 나눔.
    
- **Embedding Model**: 텍스트를 벡터값으로 변환.
    
- **Vector Store**: 임베딩된 벡터 저장 및 검색.
    
- **Retrievers**: LLM에게 전달할 관련 문서를 추출.
    
- **PromptTemplate & Output Parser**: 답변 생성 및 포맷팅.
    

### ⚠️ 품질 저하의 원인 (Retriever의 중요성)

사용자는 검색 전문가가 아닙니다. 대충 질문해도 찰떡같이 알아듣고 정확한 답변을 주기를 원합니다.

1. **시맨틱 검색의 한계**: 단순히 벡터 유사도만 비교하면 문맥이 안 맞거나 일관성 없는 청크가 튀어나올 수 있음.
    
2. **필터링 부재**: "2023년 자료만 보여줘" 같은 명시적 조건(SQL, Excel 스타일)을 시맨틱 검색만으로는 처리하기 힘듦.
    
3. **최신성 무시**: 오래된 자료와 최신 자료가 섞여서 나올 수 있음.
    

---

## 2. 문제 상황별 해결책

어떤 문제를 해결하고 싶은지에 따라 적절한 Retriever를 선택해야 합니다.

| **사용자 니즈 / 문제점**                        | **해결책 (Retriever)**           |
| --------------------------------------- | ----------------------------- |
| **"질문을 대충 해도 잘 알아들었으면 좋겠어."**           | **Multi-Query Retriever**     |
| **"답변할 때 앞뒤 문맥 좀 잘 파악해서 말해줘."**         | **Parent-Document Retriever** |
| **"평점 4점 이상, 2024년 영화만 찾아줘."** (조건 필터링) | **Self-Querying Retriever**   |
| **"옛날 거 말고 최신 자료 위주로 알려줘."**            | **Time-weighted Retriever**   |

---

## 3. Multi-Query Retriever 상세 분석

### 🎯 목표

사용자의 질문이 모호하거나 추상적일 때, **질문의 의도를 다양한 각도에서 파악**하여 풍부하고 정확한 답변을 생성합니다.

### ⚙️ 동작 원리

1. 사용자의 **단일 질문**을 LLM을 이용해 **여러 개의 유사 질문(Perspective)**으로 확장/재생성합니다.
    
2. 생성된 모든 질문으로 Vector Store에서 관련 Chunk들을 검색합니다.
    
3. 검색된 결과들의 합집합(Union)을 LLM에게 전달합니다.
    

> [!example] 예시: "B 은행 대출 어때?" (추상적 질문)
> 
> - **기존 RAG**: "B 은행 대출은 좋은 편입니다." (단답형, 정보 부족)
>     
> - **Multi-Query**:
>     
>     1. "B 은행의 대출 금리는 얼마인가?"
>         
>     2. "B 은행의 대출 한도 및 조건은?"
>         
>     3. "B 은행 대출 심사 기간은?"
>         
>     
>     - 👉 **결과**: 금리, 한도, 심사 기간 등을 포함한 풍부한 답변 생성.
>         

---

## 4. 실습: Multi-Query Retriever 구현

### 🛠️ 환경 설정 및 라이브러리

다음 라이브러리 설치 및 임포트가 필요합니다.

- **설치**: `langchain`, `pypdf`, `sentence-transformers`, `chromadb`, `openai`
    
- **임포트**:
    
    - Loader: `WebBaseLoader` (네이버 뉴스 등 웹 데이터)
        
    - Splitter: `RecursiveCharacterTextSplitter`
        
    - VectorDB: `Chroma`
        
    - Embedding: `HuggingFaceEmbeddings` (`jhgan/ko-sbert-nli` 모델 사용)
        

### 💻 코드 구현 단계

#### 1. 데이터 로드 및 분할

Python

```
# 네이버 뉴스 등 웹 데이터 로드
loader = WebBaseLoader("뉴스_URL_입력")
docs = loader.load()

# 텍스트 분할 (Chunk Size 300)
text_splitter = RecursiveCharacterTextSplitter(chunk_size=300, chunk_overlap=50)
splits = text_splitter.split_documents(docs)
```

#### 2. 임베딩 및 벡터 저장소 구축

한국어 성능이 우수한 `ko-sbert-nli` 모델을 사용하여 ChromaDB에 저장합니다. (Colab GPU 권장)

Python

```
from langchain.embeddings import HuggingFaceEmbeddings
from langchain.vectorstores import Chroma

# 임베딩 모델 설정
ko_embedding = HuggingFaceEmbeddings(model_name="jhgan/ko-sbert-nli")

# 벡터 DB 생성
vectorDB = Chroma.from_documents(documents=splits, embedding=ko_embedding)
```

#### 3. Multi-Query Retriever 설정

LLM(`ChatOpenAI`)을 이용하여 질문을 생성하도록 설정합니다.

Python

```
from langchain.retrievers.multi_query import MultiQueryRetriever
from langchain.chat_models import ChatOpenAI

# LLM 초기화 (Temperature 0 권장)
llm = ChatOpenAI(temperature=0, openai_api_key="YOUR_KEY")

# 리트리버 생성
retriever = MultiQueryRetriever.from_llm(
    retriever=vectorDB.as_retriever(),
    llm=llm
)
```

#### 4. 로깅(Logging) 설정 (중요)

LLM이 내부적으로 어떤 질문들을 생성했는지 확인하기 위해 로깅을 켭니다.

Python

```
import logging

logging.basicConfig()
logging.getLogger("langchain.retrievers.multi_query").setLevel(logging.INFO)
```

### 🔍 실행 결과 분석

**사용자 질문**: _"삼성전자 갤럭시 S24는 어떨 예정이야?"_

**Multi-Query Retriever가 생성한 질문들 (Logging 확인)**:

1. "삼성전자 갤럭시 S24의 출시일은 언제인가요?"
    
2. "삼성 갤럭시 S24의 주요 기능과 사양(Spec)은 무엇인가요?"
    
3. "삼성 갤럭시 S24의 예상 가격과 구매 정보는?"
    

**최종 결과**:

단순히 "좋다/나쁘다"가 아니라, **출시일(언팩 행사), 스펙, 가격**에 대한 정보가 담긴 문서들을 모두 긁어와(`unique_docs`) 사용자에게 매우 구체적인 답변을 제공합니다.







![00:14:45](hover-notes-images/screenshot-01KJ320EJVJ8CZ42YFYDR99RMX.png)
[00:14:45](https://www.youtube.com/watch?v=J2AsmUODBak&t=885.391816s)

![00:16:41](hover-notes-images/screenshot-01KJ3245CM7BGM4Y39X0CCS8SZ.png)
[00:16:41](https://www.youtube.com/watch?v=J2AsmUODBak&t=1001.664764s)

![00:18:33](hover-notes-images/screenshot-01KJ3261KAMZJE65P91CKW986D.png)
[00:18:33](https://www.youtube.com/watch?v=J2AsmUODBak&t=1113.176174s)

![00:18:49](hover-notes-images/screenshot-01KJ326C1719Y8W0HMEKVWTM06.png)
[00:18:49](https://www.youtube.com/watch?v=J2AsmUODBak&t=1129.199615s)

![00:21:08](hover-notes-images/screenshot-01KJ329QS6J9YG52H5KB9MS8V1.png)
[00:21:08](https://www.youtube.com/watch?v=J2AsmUODBak&t=1268.308111s)

![00:21:13](hover-notes-images/screenshot-01KJ329V4VGKN4G23S6Q85B5KV.png)
[00:21:13](https://www.youtube.com/watch?v=J2AsmUODBak&t=1273.490741s)

![00:22:47](hover-notes-images/screenshot-01KJ32BRJDBS7A8EHRFDRSNKVV.png)
[00:22:47](https://www.youtube.com/watch?v=J2AsmUODBak&t=1367.808919s)

![00:25:34](hover-notes-images/screenshot-01KJ32G30FCCP4XVZ2JKNWTXP3.png)
[00:25:34](https://www.youtube.com/watch?v=J2AsmUODBak&t=1534.850241s)

![00:25:56](hover-notes-images/screenshot-01KJ32GGSNK92ECHNMFC3XE5HE.png)
[00:25:56](https://www.youtube.com/watch?v=J2AsmUODBak&t=1556.01445s)


 **Parent-Document Retriever(PDR)**의 모든 개념과 실습 과정

---

# 📑 Parent-Document Retriever (PDR) 완벽 가이드

Parent-Document Retriever는 검색 효율을 위해 문서를 작은 단위(**Child**)로 나누어 저장하되, 답변의 정확도와 맥락 파악을 위해 실제 리트리브 시에는 더 큰 단위(**Parent**)의 문서를 불러오는 방식입니다.

## 1. 개요 및 필요성

### 🧐 일반 RAG의 한계

- 일반 RAG는 질문과 가장 유사한 **단일 청크(1-1)**만 가져옵니다.
    
- 만약 답변의 핵심 내용이 바로 옆 청크(**1-2**)에 있거나 전체적인 맥락 파악이 중요하다면, LLM은 부족하거나 편향된 답변을 생성할 수 있습니다.
    

### ✨ PDR의 해결책

- 질문과 유사한 **자식 청크(Child)**를 식별하면, 해당 청크만 가져오는 것이 아니라 그 청크가 속한 **부모 문서(Parent Document)** 전체를 가져옵니다.
    
- 이를 통해 LLM에 앞뒤 맥락이 모두 포함된 풍부한 정보를 전달하여 답변 품질을 획기적으로 향상시킵니다.
    

---

## 2. 주요 구성 요소 및 아키텍처

PDR을 구현하기 위해서는 부모와 자식 간의 관계를 매핑하고 저장할 공간이 필요합니다.

|**구성 요소**|**역할**|
|---|---|
|**Vector Store (Chroma)**|잘게 쪼개진 **자식 청크(Child)**를 임베딩하여 저장하고 유사성 검색 수행.|
|**Docstore (InMemoryStore)**|부모 문서(Parent)를 Key-Value 형태로 저장하며, 자식의 ID와 매핑됨.|
|**Child Splitter**|검색 효율을 높이기 위해 문서를 아주 작은 단위(예: 200~500자)로 분할.|
|**Parent Splitter**|(선택 사항) 부모 문서가 너무 길 경우, LLM이 처리하기 적절한 크기(예: 800~1000자)로 분할.|

---

## 3. 코드 구현 (Google Style)

### 🧱 환경 설정 및 라이브러리 임포트

Python

```
from langchain.retrievers import ParentDocumentRetriever
from langchain.storage import InMemoryStore
from langchain.text_splitter import RecursiveCharacterTextSplitter
from langchain.vectorstores import Chroma
from langchain.document_loaders import PyPDFLoader
from langchain.embeddings import HuggingFaceEmbeddings # ko_embedding 예시
```

### 🛠 리트리버 설정 및 문서 추가

Python

```
# 1. 문서 로드 및 페이지 분할
loaders = [PyPDFLoader("sample_document.pdf")]
docs = []
for loader in loaders:
    docs.extend(loader.load_and_split())

# 2. 스플리터 정의
# 자식은 검색용으로 작게, 부모는 맥락용으로 적절하게 설정
parent_splitter = RecursiveCharacterTextSplitter(chunk_size=800)
child_splitter = RecursiveCharacterTextSplitter(chunk_size=200)

# 3. 저장소 설정
vectorstore = Chroma(
    collection_name="split_parents", 
    embedding_function=ko_embedding # 사전에 정의된 임베딩 모델
)
store = InMemoryStore()

# 4. PDR 초기화
retriever = ParentDocumentRetriever(
    vectorstore=vectorstore,
    docstore=store,
    child_splitter=child_splitter,
    parent_splitter=parent_splitter, # 설정 시 부모도 800자로 제한됨
)

# 5. 문서 추가 (부모-자식 관계 자동 생성 및 저장)
retriever.add_documents(docs, ids=None)
```

---

## 4. 결과 비교 및 검증

질문: **"인공지능 예산"** 에 대해 검색할 때의 결과 차이입니다.

### 🔍 일반 유사성 검색 (`similarity_search`)

- **반환 대상**: 자식 청크 (Child)
    
- **텍스트 길이**: 약 200~400자 내외
    
- **특징**: 질문에 딱 맞는 키워드는 포함되어 있으나 앞뒤 인과관계나 전체 예산 맥락이 부족할 수 있음.
    

### 🚀 PDR 검색 (`get_relevant_documents`)

- **반환 대상**: 부모 문서 (Parent)
    
- **텍스트 길이**: 약 800자 (Parent Splitter 사용 시) 또는 페이지 전체 (사용 안 할 시 수만 자)
    
- **특징**: 자식 청크를 포함한 주변 맥락이 모두 포함되어 LLM이 더 정확한 답변 생성이 가능함.
    

---

## 💡 성능 최적화 팁: Parent Splitter의 중요성

> [!important] **부모 문서가 너무 길 때의 문제점**
> 
> Parent Splitter를 사용하지 않고 `docs.extend(loader.load_and_split())`만 사용하면 **PDF 한 페이지 전체**가 부모 문서가 됩니다. 만약 한 페이지의 내용이 너무 방대하면 LLM의 컨텍스트 제한을 초과하거나 노이즈가 섞일 수 있습니다.

**해결 방안:**

- **Parent Splitter**를 선언하여 부모 문서도 적절한 크기(예: 800자)로 나눕니다.
    
- 결과적으로 `child(200자) < parent(800자) < full_document` 계층 구조가 형성되어 가장 효율적인 리트리브가 가능해집니다.
    

---

## 🛠 문제 해결 (Troubleshooting)

- `InMemoryStore`의 `yield_keys()`를 통해 현재 저장된 부모 문서의 개수를 확인할 수 있습니다.
    
- 검색 결과가 너무 길어 LLM이 답변을 거부한다면 `parent_splitter`의 `chunk_size`를 줄여보세요.
    

---








![00:26:34](hover-notes-images/screenshot-01KJ32H9W7PWSZ84PN8X13091X.png)
[00:26:34](https://www.youtube.com/watch?v=J2AsmUODBak&t=1594.60158s)

![00:27:47](hover-notes-images/screenshot-01KJ32JS3TE1BHE3WQRW562F6G.png)
[00:27:47](https://www.youtube.com/watch?v=J2AsmUODBak&t=1667.1506s)


![00:28:58](hover-notes-images/screenshot-01KJ33CXCFPG4QNXG9P352QG9H.png)
[00:28:58](https://www.youtube.com/watch?v=J2AsmUODBak&t=1738.406185s)

![00:29:34](hover-notes-images/screenshot-01KJ33EXPATD5EECRY9AS0H760.png)
[00:29:34](https://www.youtube.com/watch?v=J2AsmUODBak&t=1774.771684s)

![00:30:29](hover-notes-images/screenshot-01KJ33FY7B9FMCH45VKY71JK0S.png)
[00:30:29](https://www.youtube.com/watch?v=J2AsmUODBak&t=1829.240048s)

![00:30:32](hover-notes-images/screenshot-01KJ33G03ARZYC226DDKZXTWM2.png)
[00:30:32](https://www.youtube.com/watch?v=J2AsmUODBak&t=1832.124577s)

![00:31:02](hover-notes-images/screenshot-01KJ33GKRQ13KHRR5B61BQNDXH.png)
[00:31:02](https://www.youtube.com/watch?v=J2AsmUODBak&t=1862.330941s)


# 🔍 Self-Querying Retriever 개요

Self-Querying Retriever는 사용자의 자연어 질문을 분석하여 **벡터 검색을 위한 쿼리**와 **메타데이터 필터링을 위한 구조화된 쿼리**를 동시에 생성하는 리트리버입니다.

## 1. 핵심 개념

- **메타데이터 기반 필터링**: 단순한 텍스트 유사도 검색을 넘어, 문서에 부여된 속성(연도, 평점, 장르 등)을 조건으로 사용하여 검색 범위를 정확하게 좁힙니다.
    
- **쿼리 변환**: LLM이 사용자의 질문(예: "9점 이상")을 전산 쿼리(예: `rating >= 9`)로 변환합니다.
    

---

## 2. 일반 RAG vs. Self-Querying 비교

|**구분**|**일반 RAG (Basic Retrieval)**|**Self-Querying Retriever**|
|---|---|---|
|**검색 방식**|텍스트 유사도 기반 벡터 검색|**벡터 검색 + 메타데이터 필터링**|
|**한계점**|텍스트 내에 수치 정보가 명시되지 않으면 필터링 불가능|메타데이터 필드에 값이 있다면 정확히 필터링 가능|
|**응답 사례**|"평점 정보가 문서에 없어 답변이 어렵습니다."|"평점 9점 이상인 SF 영화 '쥬라기 공원'을 추천합니다."|

---

## 3. 작동 원리 (예시)

> [!example] **질문: "평점이 9점 이상인 영화 중 SF 영화를 추천해줘"**
> 
> 1. **일반 RAG**: '평점', '9점', 'SF', '영화'라는 키워드가 포함된 문서를 찾으려 시도하지만, 실제 데이터 구조에서 평점이 텍스트가 아닌 숫자로 따로 저장되어 있다면 검색에 실패할 확률이 높음.
>     
> 2. **Self-Querying**:
>     
>     - **Vector Search Query**: "영화 추천"
>         
>     - **Metadata Filter Query**: `rating >= 9` AND `genre == 'SF'`
>         
>     - **결과**: 필터링된 범위 안에서 가장 유사한 문서를 반환 (예: 스티븐 스필버그의 쥬라기 공원).
>         

---

## 4. 주요 특징 및 활용처

### ✅ 언제 유용한가?

- **정형/비정형 결합 데이터**: `Excel`, `CSV`와 같이 필드 값이 명확한 정형 데이터를 다룰 때 매우 강력합니다.
    
- **조건부 질문**: "특정 기간 내", "특정 점수 이상", "특정 카테고리" 등 **필터링 작업이 필요한 질문**이 많을 때 적합합니다.
    

### 🛠 준비 사항

- **라이브러리**: 자연어 파싱을 위한 `lark` 설치가 필수적입니다.
    
    Python
    
    ```
    pip install --upgrade --quiet lark
    ```
    
- **상세한 설명(Description)**: LLM이 메타데이터를 정확히 이해할 수 있도록 각 필드에 대한 상세한 가이드가 필요합니다.
    

## 💡 요약 노트

> Self-Querying Retriever는 질문자의 **의도(Intent)**에서 **조건(Constraint)**을 추출하여 DB에 직접 쿼리를 날리는 똑똑한 사서와 같습니다. 데이터가 정형화되어 있을수록 일반 RAG보다 압도적으로 정확한 답변을 제공합니다.

---




# Self-Querying Retriever 구현 가이드

Self-Querying Retriever는 사용자의 자연어 질문을 분석하여 **벡터 검색을 위한 쿼리**와 **메타데이터 필터링을 위한 구조화된 쿼리**를 동시에 생성하는 리트리버입니다.

## 1. 환경 설정 및 라이브러리 설치

Self-Querying 기능을 사용하기 위해서는 자연어 쿼리를 파싱하는 `lark` 라이브러리가 필수적입니다.


```
!pip install --upgrade --quiet lark
```

### 🧱 주요 임포트

Python

```
from langchain.schema import Document
from langchain.community.vectorstores import Chroma
from langchain.chains.query_constructor.base import AttributeInfo
from langchain.retrievers.self_query.base import SelfQueryRetriever
from langchain.chat_models import ChatOpenAI
```

---

## 2. 데이터 준비 (Documents)

각 문서는 `page_content`(영화 설명)와 `metadata`(영화 정보)로 구성됩니다.

- **page_content**: 모델이 벡터 검색을 수행할 텍스트 내용.
    
- **metadata**: 필터링에 사용될 구조화된 데이터 (`year`, `rating`, `genre`, `director`).
    

Python

```
docs = [
    Document(
        page_content="A group of scientists erase their memories of a failed experiment.",
        metadata={"year": 2004, "rating": 8.3, "genre": "science fiction", "director": "Michel Gondry"}
    ),
    # ... 추가 문서들
]
```

---

## 3. 벡터 스토어 구축

준비된 문서와 임베딩 모델을 사용하여 `Chroma` 벡터 스토어를 초기화합니다.

Python

```
# ko_embedding은 사전에 정의된 임베딩 모델입니다.
vectorstore = Chroma.from_documents(docs, ko_embedding)
```

---

## 4. 메타데이터 스키마 정의 (`AttributeInfo`)

LLM이 질문에서 어떤 필드를 추출하여 필터링할지 결정할 수 있도록 **상세한 설명**을 제공해야 합니다.

> [!warning] **주의사항**
> 
> `description` 속성에 가능한 값들(예: 장르 리스트)을 명시해야 LLM의 환각(Hallucination)을 방지하고 정확한 필터링 쿼리를 생성할 수 있습니다.

|**필드명 (Name)**|**설명 (Description)**|**데이터 타입 (Type)**|
|---|---|---|
|`genre`|영화 장르 (science fiction, comedy, drama, thriller, romance, action, animated 중 하나)|`string`|
|`year`|영화가 개봉된 연도|`integer`|
|`director`|영화 감독의 이름|`string`|
|`rating`|영화에 대한 1-10점 척도의 평점|`float`|


Self-Querying Retriever의 성능은 **메타데이터 필드를 얼마나 영리하게 설계하느냐**에 달려 있습니다. LLM이 자연어를 쿼리로 변환할 때 혼란을 느끼지 않도록 설계하는 **옵시디언 최적화 가이드**입니다.

---

# 💎 메타데이터 필드 설계 Best Practice

Self-Querying Retriever는 LLM이 `AttributeInfo`에 작성된 설명을 읽고 쿼리를 생성합니다. 따라서 개발자가 아닌 **LLM의 입장에서 이해하기 쉬운 이름과 설명**을 제공하는 것이 핵심입니다.

## 1. 필드 설명(Description)의 구체화

LLM은 설명 필드를 보고 필터링 조건을 결정합니다. 단순히 "장르"라고 적기보다, **어떤 값이 들어올 수 있는지**를 명시하는 것이 좋습니다.

- **Bad**: `description="영화의 장르"`
    
- **Good**: `description="영화의 카테고리. 장르는 반드시 ['action', 'comedy', 'drama'] 중 하나여야 함"`
    

> [!tip] **Enum 활용**
> 
> 범주형 데이터(Category)의 경우, 가능한 모든 선택지를 리스트 형태로 적어주면 LLM이 엉뚱한 값(Hallucination)으로 필터링하는 것을 방지할 수 있습니다.

---

## 2. 적절한 데이터 타입(Type) 선택

벡터 DB(Chroma 등)가 지원하는 타입을 명확히 지정해야 연산자(`>` , `<`, `==`)가 정확히 작동합니다.

|**타입**|**활용 사례**|**사용 가능한 연산자**|
|---|---|---|
|`string`|장르, 감독명, 국가|`eq`, `ne`, `in`|
|`integer`|개봉 연도, 조회수|`eq`, `gt`, `lt`, `gte`, `lte`|
|`float`|평점, 가격, 거리|`eq`, `gt`, `lt`, `gte`, `lte`|
|`boolean`|대여 가능 여부, 품절 여부|`eq`, `ne`|

---

## 3. 일관된 명명 규칙 (Naming Convention)

필드 이름은 짧고 명확하게 지정하세요. 관습적으로 **snake_case**를 사용합니다.

- `published_year` (O) / `WhenWasItPublished` (X)
    
- `average_rating` (O) / `Rate` (X - 비율인지 평점인지 모호함)
    

---

## 4. 데이터 중복 방지 (Granularity)

`page_content`에 있는 내용을 메타데이터에 중복해서 넣을 필요는 없지만, **검색 조건으로 쓰일 숫자나 날짜**는 반드시 메타데이터로 분리해야 합니다.

- **텍스트 검색**: "주인공이 고난을 극복하는 이야기" -> `page_content` 담당
    
- **조건 검색**: "2020년 이후에 개봉한 영화" -> `metadata` (`year > 2020`) 담당
    

---

## 5. 실전 설계 예시 (Good vs Bad)

### ❌ 개선이 필요한 설계

Python

```
metadata_field_info = [
    AttributeInfo(name="info", description="정보", type="string"), # 너무 모호함
    AttributeInfo(name="score", description="점수", type="integer"), # 평점인지 점수인지 불분명
]
```

### ✅ 모범적인 설계

Python

```
metadata_field_info = [
    AttributeInfo(
        name="genre",
        description="The genre of the movie. One of ['science fiction', 'comedy', 'drama', 'thriller', 'romance', 'action', 'animated']",
        type="string",
    ),
    AttributeInfo(
        name="year",
        description="The year the movie was released",
        type="integer",
    ),
    AttributeInfo(
        name="rating",
        description="A 1-10 rating for the movie",
        type="float",
    ),
]
```

---

## 🚀 옵시디언 활용 팁

옵시디언에 이 내용을 저장하실 때, 자주 사용하는 **메타데이터 템플릿**을 아래와 같이 만들어 두시면 편리합니다.

> **Self-Querying Check-list**
> 
> - [ ] 모든 필드에 `type`이 명시되었는가?
>     
> - [ ] 범주형 데이터에 선택 리스트(`Enum`)를 제공했는가?
>     
> - [ ] 설명(Description)에 LLM이 참고할만한 예시 문장을 넣었는가?
>     
> - [ ] 수치 데이터는 `integer`나 `float`으로 정의했는가?
>     

---

**이 가이드를 바탕으로 현재 작업 중인 프로젝트의 메타데이터 구조를 함께 검토해 볼까요?** 원하시는 데이터의 예시(예: 도서 정보, 뉴스 기사 등)를 알려주시면 맞춤형 스키마를 짜드릴 수 있습니다.




---

## 5. Self-Querying Retriever 초기화

LLM 설정 및 리트리버를 선언합니다.

Python

```
# 1. 메타데이터 필드 정보 설정
metadata_field_info = [
    AttributeInfo(
        name="genre",
        description="영화의 장르. 다음 중 하나: science fiction, comedy, drama, thriller, romance, action, animated",
        type="string",
    ),
    AttributeInfo(name="year", description="영화가 개봉된 연도", type="integer"),
    AttributeInfo(name="director", description="영화 감독의 이름", type="string"),
    AttributeInfo(name="rating", description="영화에 대한 1-10점 척도의 평점", type="float"),
]

# 2. 문서 내용에 대한 요약 설명
document_content_description = "영화에 대한 설명"

# 3. LLM 및 리트리버 선언
llm = ChatOpenAI(temperature=0, openai_api_key="YOUR_API_KEY")

retriever = SelfQueryRetriever.from_llm(
    llm=llm,
    vectorstore=vectorstore,
    document_content_description=document_content_description,
    metadata_field_info=metadata_field_info,
    verbose=True # 쿼리 변환 과정 출력
)
```

---

## 6. 실행 및 결과 확인

자연어 질문을 던지면 메타데이터 필터링이 자동으로 적용됩니다.

Python

```
# 예시: 평점 기반 필터링 검색
results = retriever.get_relevant_documents("평점이 8.5점 이상인 영화는 뭐야?")
```

- **결과**: 메타데이터의 `rating` 값이 8.5 이상인 문서들만 선별되어 반환됩니다.
    

---

## 🛠 문제 해결 (Troubleshooting)

> [!danger] **Lark 관련 NameError 발생 시**
> 
> 1. `lark` 설치 후에도 오류가 난다면 **Colab/Jupyter 런타임을 재시작**해야 합니다.
>     
> 2. 런타임 재시작 시 기존 변수(`ko_embedding`, `vectorstore` 등)가 삭제되므로 **해당 셀들을 순차적으로 다시 실행**해야 합니다.
>     

---





![00:35:18](hover-notes-images/screenshot-01KJ34NXBMZ91CBTZRTDBQHWRW.png)
[00:35:18](https://www.youtube.com/watch?v=J2AsmUODBak&t=2118.429951s)

![00:36:22](hover-notes-images/screenshot-01KJ34P7KAZNJZXYA96VQNPD3T.png)
[00:36:22](https://www.youtube.com/watch?v=J2AsmUODBak&t=2182.589718s)

![00:37:15](hover-notes-images/screenshot-01KJ34PGNJFE3FBPPC5JNPZHQT.png)
[00:37:15](https://www.youtube.com/watch?v=J2AsmUODBak&t=2235.073042s)

![00:37:41](hover-notes-images/screenshot-01KJ35WRPAGX37N7JXDD9MHHB7.png)
[00:37:41](https://www.youtube.com/watch?v=J2AsmUODBak&t=2261.030938s)

![00:38:41](hover-notes-images/screenshot-01KJ35Z4ZKXY5F338NKXSZA6ZY.png)
[00:38:41](https://www.youtube.com/watch?v=J2AsmUODBak&t=2321.089726s)

![00:39:24](hover-notes-images/screenshot-01KJ3604Z85X415XGHQPA3JB2K.png)
[00:39:24](https://www.youtube.com/watch?v=J2AsmUODBak&t=2364.226913s)

![00:40:05](hover-notes-images/screenshot-01KJ36102EQWMQMD2A2YQ1S8GC.png)
[00:40:05](https://www.youtube.com/watch?v=J2AsmUODBak&t=2405.866677s)

![00:42:01](hover-notes-images/screenshot-01KJ363NR0FXH3PZMGPQZE3BBP.png)
[00:42:01](https://www.youtube.com/watch?v=J2AsmUODBak&t=2521.9122s)

![00:42:11](hover-notes-images/screenshot-01KJ363W3HD0H779QNX48PK8PZ.png)
[00:42:11](https://www.youtube.com/watch?v=J2AsmUODBak&t=2531.720796s)


# Time-weighted Vector Retriever

## 1. 개념 정리

**Time-weighted Vector Retriever**는  
가장 최근에 이용된 문서를 우선적으로 참고하여 **답변의 신선함(Freshness)** 을 유지하는 Retriever 기법이다.

기존 벡터 검색은 **시맨틱 유사도(semantic similarity)** 만 고려하지만,  
Time-weighted 방식은 여기에 **시간 정보(time factor)** 를 추가로 반영한다.

---

## 2. 사용자 질문 예시

> "평점이 9점 이상인 영화 중 SF 영화를 추천해줘."

### 사용자의 속마음 (의도)

- 최신 영화 중에서
- 평점 9점 이상
- SF 장르
- 인기 있는 영화

→ 단순 장르/평점 필터링이 아니라  
**최근 이용 여부 + 인기도 + 시간 정보**까지 반영할 필요가 있음.

---

## 3. 시간 가중치(Time Weight) 개념

### 핵심 아이디어

- 시간이 지날수록 문서에 **페널티를 부여**
- 최신 문서를 LLM이 더 우선적으로 참고하도록 유도
- 유사 문서 선택 시 다음 두 요소를 함께 고려

| 요소 | 설명 |
|------|------|
| 시맨틱 유사도 | 쿼리와 문서 의미적 유사성 |
| 경과 시간 | 문서가 마지막으로 사용된 시간 |

---

## 4. 주요 파라미터

### decay_rate

- 시간이 지날수록 감소하는 비율
- 0 ~ 1 사이 값
- 값이 클수록 시간 가중치 영향이 큼

### time_decay_score

- 시맨틱 유사도 점수에 시간 가중치를 적용한 최종 점수

---

## 5. decay_rate 동작 이해

### decay_rate = 0.01

- 시간 영향 거의 없음
- 오래된 문서라도 유사하면 우선 검색
- 의미 중심 검색

예시:

- "영어는 훌륭합니다" (어제 접근)
- "한국어는 훌륭합니다" (오늘 생성)
- 쿼리: "영어가 좋아요"

→ "영어는 훌륭합니다" 반환  
(시간 페널티 거의 없음)

---

### decay_rate = 0.99

- 시간 영향 매우 큼
- 유사도보다 최근 문서를 더 우선

같은 예시에서:

→ "한국어는 훌륭합니다" 반환  
(최근 문서가 우선됨)

---

### 권장 설정

- 너무 높게(0.99) 설정하지 않는 것이 좋음
- 시간 가중치를 중요하게 여겨도 **0.5 정도가 균형적**
- 문장 유사성과 시간 간 밸런스 필요

---

# 6. 코드 구현 정리

## 6.1 라이브러리 설치

pip install -q faiss-gpu

---

## 6.2 필요한 라이브러리

```python
from datetime import datetime, timedelta
import faiss

from langchain.docstore import InMemoryDocstore
from langchain.retrievers import TimeWeightedVectorStoreRetriever
from langchain.schema import Document
from langchain.community.vectorstores import FAISS
```

---

## 6.3 임베딩 설정

```python
embedding_size = 768
```
- `jhgan/ko-sbert-nli` 모델의 임베딩 차원
- Hugging Face 페이지에서 Word Embedding Dimension = 768 확인 가능
- 사용하는 임베딩 모델에 따라 달라짐

---

## 6.4 Faiss 인덱스 생성

```python
index = faiss.IndexFlatL2(embedding_size)
```

- L2 거리 기반 인덱스 생성
- embedding_size와 반드시 일치해야 함

---

## 6.5 Vector Store 초기화

```python
vectorstore = FAISS(
    ko_embedding,
    index,
    InMemoryDocstore({})
)
```

구성 요소:
- `ko_embedding`: 한국어 임베딩 모델
- `index`: Faiss 인덱스
- `InMemoryDocstore`: 문서 저장소
---

## 6.6 Retriever 초기화

```python
retriever = TimeWeightedVectorStoreRetriever(
    vectorstore=vectorstore,
    decay_rate=0.01,
    k=1
)
```

- `decay_rate`: 시간 감소율
- `k`: 검색 문서 개수 (최소한으로 설정 권장)

---

## 6.7 문서 추가 (시간 메타데이터 포함)

```python
yesterday = datetime.now() - timedelta(days=1)

retriever.add_documents([
    Document(
        page_content="영어는 훌륭합니다",
        metadata={"last_accessed_at": yesterday}
    )
])
```

- `last_accessed_at` 메타데이터 중요
- 이 값이 시간 가중치 계산에 사용됨

---

## 6.8 검색 실행

```python
retriever.get_relevant_documents("영어가 좋아요")
```

- 시맨틱 유사도 + 시간 가중치 반영
- decay_rate 값에 따라 결과 달라짐

---

# 7. 핵심 결론

TimeWeightedVectorStoreRetriever는

- 단순 의미 유사도 기반 검색을 넘어
- 시간 정보를 반영하여
- 검색 결과의 **신선도(Freshness)** 를 높일 수 있는 고급 Retriever 기법

---

# 8. Retriever 기법 비교 정리

|Retriever|특징|
|---|---|
|Multi-Query Retriever|질문을 다양한 관점으로 재작성 후 검색|
|Parent Document Retriever|앞뒤 맥락을 고려한 검색|
|Self-Query Retriever|구조화된 질의 기반 정확 검색|
|Time-weighted Vector Retriever|시간 가중치를 반영한 검색|

---

# 9. 요약 핵심 포인트

- 시맨틱 유사도 + 시간 가중치 결합
- decay_rate 조절이 핵심
- 너무 높으면 최근 문서만 선택
- 너무 낮으면 기존 벡터 검색과 차이 없음
- 0.5 근처가 실무적으로 균형적

---




### Time-weighted Vector Retriever
- **가장 최근에 이용된 문서**를 기준으로 답변의 **신선함 (Freshness)** 유지.
- 사용자 질문 예시: "평점이 9점 이상인 영화 중 SF 영화를 추천해줘."
### Time-weighted Vector Retriever (계속)
- 사용자 의도: 최신 영화 또는 인기 있는 영화 추천.
- 단순히 평점, 장르 필터링 외에 **최근 이용** 여부, **인기도** 반영 필요.
- **시간 가중치** 개념 도입: LLM이 최신 정보를 우선 참고하도록 함.
- Document 중 최근 이용된 영화 위주로 추천.
- **Time-weighted Vector Retriever**: 가장 최근에 이용된 문서를 우선적으로 참고하여 답변의 신선함 유지.
- 사용자 질문 예시: "평점이 9점 이상인 영화 중 SF 영화를 추천해줘."
- 사용자의 속마음: "최신 영화 중에" + 평점 9점 이상 + SF 영화.
- 시간 가중치 개념 도입: LLM이 최신 정보를 우선 참고하도록 함.
- 시간이 지난 만큼 페널티를 주어 최신 문서를 참고.
- 유사한 문서를 뽑을 때 시맨틱 유사도와 경과한 시간을 고려.
- `decay_rate`: 시간이 얼마나 지나야 부패하는 정도.
### Time-weighted Vector Retriever (계속) - 코드 구현
- `decay_rate`: 시간이 지날수록 감소하는 비율. 0과 1 사이 값.
- `time_decay_score`: 시맨틱 유사도 점수에 시간 가중치를 적용한 최종 점수.
- `pip install -q faiss-gpu`: Faiss GPU 라이브러리 설치.
- `from datetime import datetime, timedelta`: `datetime`과 `timedelta` 임포트 (시간 계산).
- `import faiss`: Faiss 임포트.
- `from langchain.docstore import InMemoryDocstore` 등 필요한 모듈 임포트.
### Time-weighted Vector Retriever (계속) - 코드 구현
- Faiss 임포트 후, vector store를 초기화.
- `embedding_size = 768` 로 설정. 임베딩 사이즈는 사용하는 임베딩 모델에 따라 결정됨.
- 여기서는 `ko_sbert_nli` 모델의 임베딩 사이즈를 사용.
- Hugging Face 모델 페이지에서 확인 가능.
- `decay_rate` (시간에 따라 감소하는 비율) 설정.
- `time_decay_score` (시맨틱 유사도 점수에 시간 가중치를 적용한 최종 점수) 계산.

\`\`\`
- `embedding_size = 768`: `jhgan/ko-sbert-nli` 모델의 임베딩 차원(dimension)을 확인하여 `768`로 설정. 이 값은 사용하는 임베딩 모델에 따라 달라짐.
- `index = faiss.IndexFlatL2(embedding_size)`: `Faiss` 라이브러리의 `IndexFlatL2`를 사용하여 `embedding_size`만큼의 새로운 인덱스를 생성.
- `vectorstore = FAISS(ko_embedding, index, InMemoryDocstore({}))`: `FAISS` 벡터 스토어를 초기화.
    - `ko_embedding`: 한국어 임베딩 모델.
    - `index`: 위에서 생성한 `Faiss` 인덱스.
    - `InMemoryDocstore({})`: 문서를 저장할 `InMemoryDocstore`.
- `retriever = TimeWeightedVectorStoreRetriever(...)`: `TimeWeightedVectorStoreRetriever`를 초기화.
    - `vectorstore`: 위에서 초기화한 `FAISS` 벡터 스토어.
    - `decay_rate = 0.01`: 시간 경과에 따른 가중치 감소율 설정. (예시: `0.01`).
- `k` 값을 최대한 작게 설정.
- `datetime.now()`에서 `timedelta(days=1)`을 빼서 어제 날짜를 구함.
- `retriever.add_documents`를 사용하여
- `yesterday = datetime.now() - timedelta(days=1)`: 어제 날짜를 구함.
- `retriever.add_documents()`: 문서를 추가하여, `metadata`에 `last_accessed_at` 값을 어제 날짜로 설정.
- `get_relevant_documents()` 실행 시, 유사한 문장 검색.

  -
### Time-weighted Vector Retriever (계속) - 코드 구현 결과 확인
- `decay_rate` 0.99로 설정 시: 시간 가중치를 크게 두어 최근 문서 위주로 검색.
- 유사도가 더 높은 과거 문서보다 최근에 추가된 문서가 검색됨.
- `decay_rate` 값을 조정하여 시간 가중치 조절 가능.
- **결론**: `TimeWeightedVectorStoreRetriever`는 시맨틱 유사성 외에 시간 정보를 고려하여 검색 결과의 **신선도**를 높일 수 있다.
- RAG 고급 기법 (Retriever) 1부 종료, 2부에서 뵙겠습니다.
- `decay_rate` 값을 설정할 때, 문장 유사성을 고려한다면 0.99처럼 너무 높게 설정하지 않도록 한다. 시간 가중치에 치중하여 문장 유사도가 낮은 최근 문서를 가져올 수 있다.
- 시간 가중치를 중요하게 여겨도 `decay_rate`를 0.5 정도로 설정하여 문장 출력 정도의 밸런스를 조절하는 것이 좋다.
- Multi-Query Retriever: 찰떡같이 알아듣는 retriever.
- Parent Document Retriever: 앞뒤 맥락을 신경 써서 답변.
- Self-Querying Retriever: 정확한 정보를 원하는 질문에 답변.
- Time-weighted Vector Retriever: 시간 가중치를 고려하여 답변.
- `faiss-gpu` 라이브러리 설치: `pip install -q faiss-gpu`
- 필요한 라이브러리 import:
    - `datetime`, `timedelta` (from `datetime`)
    - `faiss`
    - `InMemoryDocstore` (from `langchain.docstore`)
    - `TimeWeightedVectorStoreRetriever` (from `langchain.retrievers`)
    - `Document` (from `langchain.schema`)
    - `FAISS` (from `langchain.community.vectorstores`)
- `embedding_size = 768` 설정. 임베딩 사이즈는 사용하는 임베딩 모델에 따라 결정.
- Faiss에서 넘겨주는 임베딩 펑션의 임베딩 사이즈를 `embedding_size`에 넣어줘야 함.
- `jhgan/ko-sbert-nli` 허깅페이스 모델 페이지에서 **Word Embedding Dimension** (768) 확인 가능.
- 확인된 임베딩 사이즈를 코드에 적용.
### Time-weighted Vector Retriever (계속) - 코드 구현
- `index = faiss.IndexFlatL2(embedding_size)`: `Faiss` 라이브러리의 `IndexFlatL2`를 사용하여 `embedding_size`만큼의 새로운 인덱스 생성.
- `vectorstore = FAISS(ko_embedding, index, InMemoryDocstore({}))`: `FAISS` 벡터 스토어 초기화.
    - `ko_embedding`: 한국어 임베딩 모델.
    - `index`: 위에서 생성한 `Faiss` 인덱스.
    - `InMemoryDocstore({})`: 문서를 저장할 `InMemoryDocstore`.
- `retriever = TimeWeightedVectorStoreRetriever(...)`: `TimeWeightedVectorStoreRetriever` 초기화.
    - `vectorstore`: 위에서 초기화한 `FAISS` 벡터 스토어.
    - `decay_rate = 0.01`: 시간 경과에 따른 가중치 감소율 설정 (예: `0.01`).
- `k` 값을 최대한 작게 설정.
- `datetime.now()`에서 `timedelta(days=1)`을 빼서 어제 날짜를 구함.
- `retriever.add_documents`를 사용하여 문서를 추가, `metadata`에 `last_accessed_at` 값을 어제 날짜로 설정.
- `datetime.now()`에서 `timedelta(days=1)`을 빼서 어제 날짜(`yesterday`)를 구함.
- `retriever.add_documents()`를 사용하여 문서를 추가하고, `metadata`에 `last_accessed_at` 값을 어제 날짜로 설정. 이 문서는 어제 접근한 문서가 됨.
- `retriever.get_relevant_documents()` 실행 시 유사한 문장 검색.
- `decay_rate`를 0.01로 설정하면 시간 가중치를 매우 적게 주는 것.
    - 즉, 문서가 오래되었더라도 유사한 것을 우선 찾아오도록 설정한 것.
    - 예시: "영어는 훌륭합니다" (어제 접근)와 "한국어는 훌륭합니다" (오늘 생성) 문서가 있을 때, 쿼리가 "영어가 좋아요"라면 `decay_rate`가 낮을 경우 어제 접근한 "영어는 훌륭합니다" 문서를 반환.
- 이는 시간 경과에 따른 페널티를 거의 주지 않아 **시맨틱 유사성**을 더 중요하게 여긴다는 의미.
- `decay_rate`를 0.99로 설정 후 '영어가 좋아요' 쿼리 실행 시, 유사한 문장인 '영어는 훌륭합니다'가 아닌 최근 추가된 '한국어는 훌륭합니다'가 검색됨.
- `decay_rate`를 극단적으로 설정 시 문장 유사성을 고려할 때 밸런스가 중요함.
- `decay_rate`가 너무 높으면 시간 값에 치중하여 문장 유사도와 관계없이 최근 값만 가져옴.
- 시간 가중치를 중요하게 여겨도 `decay_rate`를 0.5 정도로 설정하여 문장 출력 정도의 밸런스를 조절하는 것이 좋음.
- Multi-Query Retriever: 질문을 찰떡같이 알아듣는 retriever.
- Parent Document Retriever: 앞뒤 맥락을 신경 써서 답변하는 retriever.
- Self-Query Retriever: 정확한 정보를 원하는 질문에 답변하는 retriever.
- Time-weighted Vector Retriever: 시간 가중치를 고려하여 답변하는 retriever.