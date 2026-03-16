FROM python:3.12-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .

# 학습 배치 데이터 디렉터리
RUN mkdir -p data/events data/features data/models recsys/artifacts

# Fix 6: offline_train을 백그라운드에서 watch 모드로 실행 후 API 서버 시작
CMD ["sh", "-c", \
  "python -m recsys.offline_train --watch & \
   uvicorn main:app --host 0.0.0.0 --port 8001"]
