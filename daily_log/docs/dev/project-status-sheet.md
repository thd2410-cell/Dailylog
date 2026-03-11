# 프로젝트 현황시트

- 작성 기준: 사용자 제공 내용 반영
- 팀장: 강동휘
- 팀명: N6M1
- 서비스명: DailyLog

## 서비스 개요

- 서비스 한줄 소개:
  - 음성 인식 AI 기반 사용자 맥락 이해 및 맞춤형 기록 추천 다이어리 서비스
- 서비스 설명 / 주요 기능:
  - [사용자 맥락 인지 기반 지능형 다이어리] 서비스
  - 대화형 음성 인터페이스 (Voice-to-Diary)
  - 사용자 맥락 및 페르소나 분석
  - 지능형 과거 기록 큐레이션 (Recommendation)
  - 데이터 기반 일상 재구성 (Reconstruction)
  - 내일의 액션 플랜(Action Plan) 제안
  - 개인화 데이터 인덱싱 및 검색 (Vector Search)

## 프로젝트 특장점 (기능 관점)

1. 기록 -> 분석 -> 행동 설계까지 하나의 플로우로 통합된 다이어리 서비스
2. 텍스트 입력 최소화, 음성 기반 자동 구조화 기록 방식
3. 감정 점수 시각화 및 주간/월간 하이라이트 제공
4. 기록 데이터를 기반으로 한 내일 일정 및 행동 추천 기능
5. 음성 원본 데이터는 저장하지 않는 구조로 개인정보 보호 설계

## 프로젝트 차별점/독창성 (기술 관점)

1. 대화형 인터페이스 기반 자동 데이터 구조화
   - 사용자의 발화에서 장소, 인물, 사건 등의 주요 슬롯을 자동 추출
   - 부족 정보는 꼬리 질문으로 자연스럽게 보완하는 지능형 UX 구조 설계
2. 사용자 히스토리 기반 개인화 맥락 유지
   - 과거 기록(Context)을 벡터 DB(pgvector)에 저장/검색
   - 이전 기록과 연결된 대화 경험 제공

## AI 사용 내용

1. 사용자 상태 분석을 위한 다중 모달리티 활용
   - 텍스트 및 음성 데이터 기반 감정 상태/상황 맥락 분석
   - 감정 분석 모델: BERT 계열 모델로 긍정/부정/중립 및 세부 감정 분류
   - 맥락 추출: NLP 기반 키워드/토픽 추출로 핵심 정보 구조화
2. 맞춤형 추천을 위한 사용자 데이터 분석
   - 추천 엔진: 협업 필터링 + 콘텐츠 기반 필터링 결합
   - 데이터 시각화: 감정 지수 및 토픽 기반 사용자 리포트 제공
3. 모델 최적화 및 서비스 통합
   - HuggingFace 기반 모델 활용 및 파인튜닝
   - LLM 기반 응답 생성 및 AI 서버 연동

## 역할별 담당자

- FE: 손지유, 장병헌
- BE: 강동휘, 송이룸, 주요한
- Infra: 강동휘, 주요한
- AI: 노학기, 김범수

## 기술 스택

- 프론트/모바일 프레임워크:
  - Android Native (Kotlin), Jetpack Compose
- 백엔드 프레임워크:
  - Spring Boot
- DB:
  - PostgreSQL, Redis
- 주요 기술 스택:
  - Mobile: Android Native (Kotlin), Jetpack Compose
  - BE: Java 17, Spring Boot 3.5.11
  - AI/LLM: Gemma (On-device), RAG Engine
  - DB: PostgreSQL 16+, pgvector, Redis
  - Infra: Ubuntu 20.04, Docker

## 산출물/문서

- 요구사항 명세서: DailyLog 요구사항 명세서
- 기획(와이어프레임): DailyLog 와이어프레임
- 설계(ERD): DailyLog ERD
- 설계(API): DailyLog API 명세서

## 외부 API / 배포 / 테스트

- 외부 API: Google Speech-to-Text API
- 배포 자동화: Jenkins, Docker, Kubernetes
- 테스트 계획/결과:
  - MVP 테스트 예정
  - 1차 내부 기능 테스트 진행

## 서비스 접근 정보

- 서비스 URL: (배포 예정)
- 테스트 계정:
  - 사용자 ID: `testuser`
  - 사용자 PW: `test1234`
  - 관리자 ID: `admin`
  - 관리자 PW: `admin1234`
