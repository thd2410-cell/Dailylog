"""
services/logging_config.py

운영 환경: JSON 구조화 로그 (ELK / CloudWatch 파싱 친화적)
개발 환경: 컬러 텍스트 로그
"""
from __future__ import annotations

import json
import logging
import os
import sys
import time


class JsonFormatter(logging.Formatter):
    """모든 로그를 단일 JSON 라인으로 출력."""

    def format(self, record: logging.LogRecord) -> str:  # noqa: A003
        base = {
            "ts":      self.formatTime(record, "%Y-%m-%dT%H:%M:%S"),
            "level":   record.levelname,
            "logger":  record.name,
            "msg":     record.getMessage(),
        }
        # extra 필드 머지 (request_id, latency_ms 등)
        skip = {"args", "created", "exc_info", "exc_text", "filename", "funcName",
                "levelname", "levelno", "lineno", "message", "module", "msecs",
                "msg", "name", "pathname", "process", "processName", "relativeCreated",
                "stack_info", "taskName", "thread", "threadName"}
        for k, v in record.__dict__.items():
            if k not in skip:
                base[k] = v
        if record.exc_info:
            base["exc"] = self.formatException(record.exc_info)
        return json.dumps(base, ensure_ascii=False)


def setup_logging() -> None:
    env = os.getenv("ENV", "prod")
    level = logging.DEBUG if env == "dev" else logging.INFO

    handler = logging.StreamHandler(sys.stdout)
    if env == "prod":
        handler.setFormatter(JsonFormatter())
    else:
        handler.setFormatter(
            logging.Formatter("%(asctime)s [%(levelname)s] %(name)s — %(message)s")
        )

    root = logging.getLogger()
    root.setLevel(level)
    root.handlers = [handler]

    # 써드파티 라이브러리 로그 레벨 조정
    logging.getLogger("uvicorn.access").setLevel(logging.WARNING)  # 미들웨어에서 이미 로깅
    logging.getLogger("httpx").setLevel(logging.WARNING)
    logging.getLogger("anthropic").setLevel(logging.WARNING)
