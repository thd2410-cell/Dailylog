# DailyLog 인프라 구성 (Docker Compose)

## 전체 구조

```
┌─────────────────────────────────────────────────────┐
│                  docker-compose                      │
│                                                      │
│  ┌────────────┐  ┌────────────┐  ┌────────────────┐ │
│  │ db         │  │ redis      │  │ ai-server      │ │
│  │ :5432      │  │ :6379      │  │ :8001          │ │
│  │ PostgreSQL │  │ Redis 7    │  │ Python/FastAPI  │ │
│  │ (공식이미지) │  │ (공식이미지) │  │ (직접 빌드)     │ │
│  └─────┬──────┘  └─────┬──────┘  └───────┬────────┘ │
│        │               │                  │          │
│        └───────┬───────┘                  │          │
│                │                          │          │
│          ┌─────▼──────────────────────────▼─────┐   │
│          │ backend                               │   │
│          │ :8080                                  │   │
│          │ Spring Boot 4.0 / Java 21             │   │
│          │ (직접 빌드)                             │   │
│          └───────────────────────────────────────┘   │
└─────────────────────────────────────────────────────┘
```

## 서비스 상세

| 서비스 | 이미지 | 포트 | 역할 | 빌드 방식 |
|--------|--------|------|------|----------|
| `db` | `postgres:16-alpine` | 5432 | 유저, 일기, 체크인, 추천 등 전체 데이터 저장 | Docker Hub 공식 이미지 (자동 pull) |
| `redis` | `redis:7-alpine` | 6379 | RefreshToken 저장, AI서버 캐시 | Docker Hub 공식 이미지 (자동 pull) |
| `ai-server` | 직접 빌드 | 8001 | 체크인 대화, 일기 생성, 추천 AI 처리 (Gemini API) | `./ai_server/Dockerfile` |
| `backend` | 직접 빌드 | 8080 | REST API, 인증, 비즈니스 로직 | `./backend/Dockerfile` |

### 이미지 출처

- `postgres:16-alpine`, `redis:7-alpine`은 Docker Hub 공식 이미지. `docker-compose up` 시 자동으로 pull됨
- `ai-server`, `backend`는 프로젝트 내 Dockerfile로 로컬에서 빌드됨

## 기동 순서

```
db (healthy) ──────┐
                   ├──▶ backend
redis (healthy) ───┤
                   └──▶ ai-server (healthy) ──▶ backend
```

1. `db`와 `redis`가 병렬로 시작
2. `ai-server`는 redis가 healthy 되면 시작
3. `backend`는 db, redis, ai-server **세 개 모두** healthy 되면 시작

각 서비스는 `healthcheck`를 통해 실제로 요청 가능한 상태인지 확인한 후 다음 서비스를 시작한다.

| 서비스 | healthcheck 방식 |
|--------|-----------------|
| `db` | `pg_isready -U dailylog` |
| `redis` | `redis-cli ping` |
| `ai-server` | `http://localhost:8001/health` HTTP 요청 |

## 환경변수

### .env (프로젝트 루트)

```env
GMS_KEY=<Gemini API 키>
REDIS_URL=redis://localhost:6379
JWT_SECRET=<JWT 서명 시크릿, 32자 이상>
```

### 환경변수 흐름

```
.env (프로젝트 루트)
├── GMS_KEY ──────▶ ai-server (Gemini API 키)
├── REDIS_URL ────▶ ai-server (Redis 연결)
└── JWT_SECRET ───▶ backend  (JWT 토큰 서명)

docker-compose 내부 (하드코딩)
├── DB 접속정보 ──▶ backend (jdbc:postgresql://db:5432/dailylog)
├── Redis 접속 ───▶ backend (redis:6379)
└── AI서버 URL ───▶ backend (http://ai-server:8001)
```

> 컨테이너끼리는 서비스 이름(`db`, `redis`, `ai-server`)으로 통신한다.
> Docker 내부 네트워크를 사용하므로 `localhost`가 아님에 주의.

## DB 마이그레이션

DB 스키마는 **Flyway**가 단독 관리한다. 별도 SQL 실행 불필요.

- 마이그레이션 파일: `backend/src/main/resources/db/migration/`
- 네이밍 규칙: `V{번호}__{설명}.sql`
- backend 기동 시 Flyway가 자동으로 미적용 마이그레이션을 순서대로 실행

```
V1__init_schema.sql                            # 전체 테이블 생성
V2__seed_data.sql                              # 초기 데이터
V3__recommendation_schema_upgrade.sql          # 추천 스키마 확장
V4__todo_completed.sql                         # todo 완료 필드
V5__todo_items_learning_log.sql                # todo 학습 로그
V6__session_id_to_uuid.sql                     # 세션 ID UUID 변환
V7__revert_todo_status_update.sql              # todo 상태 원복
V8__username_unique_drop_name_email_expand.sql # username UNIQUE, name 삭제, email 확장
```

## 명령어 모음

### 전체 실행

```bash
docker-compose up --build
```

### 전체 종료

```bash
# 컨테이너만 종료 (DB 데이터 유지)
docker-compose down

# 컨테이너 + 볼륨 종료 (DB 데이터 초기화)
docker-compose down -v
```

### 인프라만 실행 (디버깅 시)

```bash
# DB + Redis만 실행, backend는 IDE에서 직접 실행
docker-compose up -d db redis
```

### 로그 확인

```bash
# 전체 로그
docker-compose logs -f

# 특정 서비스 로그
docker-compose logs -f backend
docker-compose logs -f ai-server
```

### DB 직접 접속

```bash
docker-compose exec db psql -U dailylog -d dailylog
```

### Redis 직접 접속

```bash
docker-compose exec redis redis-cli
```

## 처음 실행 시 체크리스트

1. Docker Desktop 설치 및 실행 확인
2. WSL 사용 시: Docker Desktop > Settings > Resources > WSL Integration 활성화
3. 프로젝트 루트에 `.env` 파일 확인 (`GMS_KEY`, `JWT_SECRET` 필수)
4. 이전에 실행한 적 있으면 `docker-compose down -v`로 볼륨 초기화
5. `docker-compose up --build` 실행
6. http://localhost:8080/swagger-ui.html 접속 확인
