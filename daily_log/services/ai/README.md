# ai

DailyLog AI 서비스(FastAPI)입니다.

## 요구 환경

- Python 3.11+

## 설치

```powershell
python -m venv .venv
.\.venv\Scripts\activate
python -m pip install -r requirements.txt
```

## 실행

```powershell
python -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8001
```

## 확인 엔드포인트

- `GET /health`
- `POST /v1/analyze`
