"""서버 시작 스크립트 - 작업 디렉토리를 명확하게 설정"""
import os
import sys

# 이 파일이 있는 디렉토리로 이동
here = os.path.dirname(os.path.abspath(__file__))
os.chdir(here)
sys.path.insert(0, here)

from dotenv import load_dotenv
load_dotenv(os.path.join(here, ".env"))

import uvicorn

if __name__ == "__main__":
    uvicorn.run(
        "main:app",
        reload=True,
        host="0.0.0.0",
        port=8000,
        reload_dirs=[here],
    )
