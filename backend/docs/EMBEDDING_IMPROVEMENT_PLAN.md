# 일기 임베딩 기반 유사도 개선 계획서

## 현재 상태

### 임베딩 생성
- `CheckinService.triggerEmbedding()` → AI 서버 `/ai/embed/entry` 호출
- AI 서버가 임베딩 벡터를 반환하지만 **결과를 DB에 저장하지 않음**
- 임베딩이 생성만 되고 버려지는 상태

### 유사도 계산 (FeedbackService.calculateSimilarityScore)
```
axisSimilarity = 같은 축이면 0.35
keywordSimilarity = overlapScore(키워드 집합) * 0.40   ← 자카드 유사도
emotionSimilarity = vectorSimilarity(ekman 7감정) * 0.25  ← L1 거리 기반
```
- 키워드 겹침은 정확도가 낮음 (같은 의미 다른 단어를 못 잡음)
- 감정 벡터는 7차원으로 차원이 낮아 변별력 제한적

---

## 개선 목표

1. AI 서버에서 생성한 일기 본문 임베딩을 DB에 저장
2. 추천 시 키워드 자카드 유사도 대신 임베딩 코사인 유사도로 교체
3. 점진적으로 pgvector로 전환하여 DB 레벨 유사도 검색 지원

---

## 구현 방식 비교

### 방식 A: JSONB + Java 계산 (변경 최소화)

**저장**: `diary_embeddings` 테이블에 `JSONB` 배열로 저장
```sql
CREATE TABLE diary_embeddings (
    diary_id INT PRIMARY KEY REFERENCES diary(diary_id),
    embedding JSONB NOT NULL,  -- [0.1, 0.2, 0.3, ...]
    model_version VARCHAR(30),
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);
```

**조회/계산**: Java에서 JSONB → `double[]` 파싱 후 코사인 유사도 계산

**장점**:
- Docker 이미지 변경 불필요
- PostgreSQL 기본 기능만 사용
- 즉시 적용 가능

**단점**:
- 유사도 계산이 Java 애플리케이션 레벨 (DB 인덱스 활용 불가)
- 데이터 많아지면 전체 로딩 후 계산 → 느려짐
- 일기 수백 개까지는 문제없지만 수만 개부터 병목

### 방식 B: pgvector 확장 (DB 레벨 유사도)

**저장**: `vector` 타입으로 저장
```sql
CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE diary_embeddings (
    diary_id INT PRIMARY KEY REFERENCES diary(diary_id),
    embedding vector(768),  -- 임베딩 차원에 맞게
    model_version VARCHAR(30),
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX ON diary_embeddings USING ivfflat (embedding vector_cosine_ops);
```

**조회/계산**: SQL로 직접 유사도 검색
```sql
SELECT diary_id, 1 - (embedding <=> $1) AS similarity
FROM diary_embeddings
WHERE diary_id IN (...)
ORDER BY embedding <=> $1
LIMIT 5;
```

**장점**:
- DB 레벨 인덱스 기반 유사도 검색 (빠름)
- SQL 한 줄로 Top-K 유사 일기 조회
- 데이터 스케일에 강함

**단점**:
- Docker 이미지를 `pgvector/pgvector:pg16` 으로 변경 필요
- MyBatis에서 vector 타입 처리를 위한 TypeHandler 필요
- 팀원 환경 동기화 필요

### 방식 C: 점진적 전환 (A → B)

**Phase 1**: JSONB로 시작 (즉시)
- `diary_embeddings` 테이블을 JSONB로 생성
- Java에서 코사인 유사도 계산
- 기존 키워드 유사도와 블렌딩 (`0.6 * embedding + 0.4 * keyword`)

**Phase 2**: pgvector로 전환 (안정화 후)
- Docker 이미지 변경
- JSONB → vector 컬럼 마이그레이션
- Java 계산 → SQL 유사도 쿼리로 교체
- 키워드 유사도 제거, 임베딩만 사용

---

## 채택: 방식 C (점진적 전환)

---

## Phase 1 커밋 계획 (JSONB + Java)

### Commit 1: V13 마이그레이션 — diary_embeddings 테이블
**파일**: `V13__diary_embeddings.sql`
**내용**:
```sql
CREATE TABLE IF NOT EXISTS diary_embeddings (
    diary_id      INT           NOT NULL,
    embedding     JSONB         NOT NULL,
    model_version VARCHAR(30)   NULL,
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT PK_DIARY_EMBEDDINGS PRIMARY KEY (diary_id),
    CONSTRAINT FK_DIARY_EMBEDDINGS_DIARY FOREIGN KEY (diary_id) REFERENCES diary(diary_id)
);
```
**위험도**: 낮음

### Commit 2: 임베딩 저장 로직
**파일**: `DiaryEmbeddingPort.java`, `DiaryEmbeddingMapper.java/xml`, `DiaryEmbedding.java`, `CheckinService.java`
**내용**:
- `DiaryEmbedding` 도메인 모델 (diaryId, embedding as List<Double>, modelVersion)
- `DiaryEmbeddingPort` 인터페이스 (save, findByDiaryId, findByDiaryIds)
- `DiaryEmbeddingMapper` + XML
- `CheckinService.triggerEmbedding()` 수정: AI 응답에서 임베딩 벡터를 받아 DB에 저장
**위험도**: 중간 (AI 서버 응답 형식 확인 필요)

### Commit 3: 코사인 유사도 함수 + similarityScore 교체
**파일**: `FeedbackService.java`
**내용**:
- `cosineSimilarity(List<Double>, List<Double>)` 메서드 추가
- `calculateSimilarityScore`에서:
  - 현재 일기와 과거 일기의 임베딩을 조회
  - 임베딩이 있으면 코사인 유사도 사용
  - 없으면 기존 키워드 유사도로 fallback
- 블렌딩: `0.6 * embeddingSimilarity + 0.4 * keywordSimilarity`
**위험도**: 중간

### Commit 4: 데모 유저 임베딩 시드 데이터
**파일**: `V14__seed_demo_embeddings.sql`
**내용**: V12 데모 유저의 15개 일기에 대한 임베딩 벡터 시딩
**위험도**: 낮음

---

## Phase 2 커밋 계획 (pgvector 전환)

### Commit 5: Docker 이미지 변경
**파일**: `docker-compose.yml`
**내용**: `postgres:16-alpine` → `pgvector/pgvector:pg16`
**위험도**: 중간 (팀원 환경 동기화)

### Commit 6: V15 마이그레이션 — JSONB → vector 전환
**파일**: `V15__migrate_embeddings_to_pgvector.sql`
**내용**:
```sql
CREATE EXTENSION IF NOT EXISTS vector;
ALTER TABLE diary_embeddings ADD COLUMN embedding_vec vector(768);
-- JSONB → vector 데이터 이관
UPDATE diary_embeddings SET embedding_vec = embedding::text::vector;
ALTER TABLE diary_embeddings DROP COLUMN embedding;
ALTER TABLE diary_embeddings RENAME COLUMN embedding_vec TO embedding;
CREATE INDEX idx_diary_embeddings_cosine ON diary_embeddings USING ivfflat (embedding vector_cosine_ops);
```
**위험도**: 높음 (데이터 이관)

### Commit 7: SQL 유사도 쿼리로 교체
**파일**: `DiaryEmbeddingMapper.xml`, `FeedbackService.java`
**내용**:
- `findSimilarDiaries(embedding, userId, limit)` SQL 쿼리 추가
- Java 코사인 계산 제거, SQL 결과 사용
- TypeHandler for pgvector
**위험도**: 중간

### Commit 8: 키워드 유사도 제거
**파일**: `FeedbackService.java`
**내용**: 블렌딩 제거, 임베딩 유사도만 사용
**위험도**: 낮음 (Phase 2 안정화 후)

---

## AI 서버 임베딩 응답 확인 필요

현재 `AiResponse.Embed`:
```java
@Getter @Setter
public static class Embed {
    private List<Double> embedding;
}
```

AI 서버 `/ai/embed/entry`가 실제로 임베딩 벡터를 반환하는지,
차원이 몇인지(768? 1536?) 확인 후 Phase 1 Commit 2 진행.

---

## 기대 효과

| 지표 | 현재 (키워드) | Phase 1 (JSONB) | Phase 2 (pgvector) |
|------|-------------|-----------------|-------------------|
| 유사도 정확도 | 낮음 (동의어 못 잡음) | 높음 (의미 유사도) | 높음 |
| 검색 속도 | O(N) Java 루프 | O(N) Java 루프 | O(log N) 인덱스 |
| 스케일 한계 | ~수백 일기 | ~수백 일기 | ~수만 일기 |
| 인프라 변경 | 없음 | 없음 | Docker 이미지 변경 |
