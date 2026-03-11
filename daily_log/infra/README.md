# infra

인프라 로컬 구성 파일입니다.

## 포함 항목

- `docker-compose.yml`
  - postgres, redis, backend, ai 컨테이너 구성
- `.env.example`
  - 로컬 기본 환경변수
- `k8s/namespace.yaml`
  - Kubernetes 네임스페이스 기본 템플릿

## 실행

```powershell
docker compose -f docker-compose.yml --env-file .env.example up -d
```
