# 긴급 수정 및 재임베딩 계획

## 우선순위 정리

| 순서 | 문제 | 심각도 | 상태 |
|------|------|--------|------|
| **1** | 카프카 DiaryGeneratedEvent 역직렬화 실패 | 🔴 서비스 장애 | ✅ 수정 완료 |
| **2** | Gemini 임베딩 404 — 엔드포인트 모델명 불일치 | 🔴 기능 미작동 | ✅ 수정 완료 (3개 모델 fallback) |
| **3** | 재배포 후 EC2에서 임베딩 정상 확인 | 🔴 | 대기 |
| **4** | 기존 hash 임베딩 → Gemini 재임베딩 | 🟠 | 대기 (3번 이후) |
| **5** | 일기 소유권 검증 로직 역전 (P0 보안) | 🔴 | 대기 |
| **6** | /admin 인가 누락 (P0 보안) | 🔴 | 대기 |
| **7** | application.yaml 민감정보 제거 (P0 보안) | 🔴 | 대기 |

---

## 1. 카프카 역직렬화 수정 (완료)

`DiaryGeneratedEvent`에 `@NoArgsConstructor` `@AllArgsConstructor` 추가.
Jackson이 기본 생성자로 역직렬화 가능.

---

## 2. Gemini 임베딩 엔드포인트 수정 (완료)

3개 모델명을 순서대로 시도하는 fallback 방식:
1. `embedding-001`
2. `text-embedding-004`
3. `gemini-embedding-exp-03-07`

성공한 엔드포인트가 로그에 찍힘.

---

## 3. EC2에서 임베딩 정상 확인 방법

### 방법 A: EC2에 SSH 접속 후 curl 테스트

```bash
# 1. EC2 접속
ssh ubuntu@<EC2_IP>

# 2. GMS_KEY 확인
docker exec backend env | grep GMS_KEY

# 3. 사용 가능한 모델 목록 확인
curl "https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com/v1beta/models?key=<GMS_KEY>" 2>/dev/null | python3 -m json.tool | grep -i embed

# 4. embedding-001 엔드포인트 테스트
curl -s "https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com/v1beta/models/embedding-001:embedContent?key=<GMS_KEY>" \
  -H 'Content-Type: application/json' \
  -d '{"model":"models/gemini-embedding-exp-03-07","content":{"parts":[{"text":"테스트 임베딩"}]}}' | python3 -m json.tool | head -5

# 5. 성공하면 차원 확인
curl -s "https://gms.ssafy.io/gmsapi/generativelanguage.googleapis.com/v1beta/models/embedding-001:embedContent?key=<GMS_KEY>" \
  -H 'Content-Type: application/json' \
  -d '{"model":"models/gemini-embedding-exp-03-07","content":{"parts":[{"text":"테스트"}]}}' | python3 -c "import sys,json; print(len(json.load(sys.stdin)['embedding']['values']))"
```

### 방법 B: 재배포 후 AI 서버 로그 확인

```bash
# AI 서버 로그에서 임베딩 성공/실패 확인
docker logs ai-server 2>&1 | grep -i "gemini\|임베딩\|embed" | tail -20
```

`Gemini 임베딩 성공: endpoint=XXX`가 찍히면 정상.

---

## 4. 재임베딩 실행 방법

### 전제조건
- 3번에서 Gemini 임베딩이 정상 동작하는 것 확인 완료

### 실행

```bash
# 방법 A: EC2에서 직접 curl
# 1. 먼저 로그인해서 JWT 토큰 획득
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

# 2. 재임베딩 실행
curl -X POST http://localhost:8080/admin/reembed-all \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool

# 예상 응답:
# {"total": 15, "success": 13, "failed": 0, "skipped": 2}
```

```bash
# 방법 B: 외부에서 도메인으로 호출 (Nginx 프록시 경유)
TOKEN=$(curl -s -X POST https://<도메인>/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

curl -X POST https://<도메인>/admin/reembed-all \
  -H "Authorization: Bearer $TOKEN"
```

### 확인

```bash
# 임베딩 저장 확인
docker exec -it db psql -U dailylog -d dailylog -c \
  "SELECT diary_id, model_version, array_length(string_to_array(embedding::text, ','), 1) as dim FROM diary_embeddings LIMIT 5;"
```

`model_version`이 `models/gemini-embedding-exp-03-07`이고 `dim`이 768이면 성공.

---

## 5~7. 보안 수정 (재배포 후 순차 진행)

code-review.md의 P0 항목 참조.
