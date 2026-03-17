"""
services/claude_client.py

문제: 기존 코드는 모듈 임포트 시 Anthropic() 를 즉시 생성.
     → 워커 여러 개면 각각 별도 client, API key 검증 타이밍 불명확.

해결:
- 싱글턴 패턴: init_claude_client() 를 lifespan startup에서 한 번만 호출.
- get_claude_client() 로 어디서든 같은 인스턴스 참조.
- API key 미설정 시 startup 단계에서 명확한 에러 발생.
"""
from __future__ import annotations

import logging
import os

import anthropic

log = logging.getLogger(__name__)

_client: anthropic.Anthropic | None = None


def init_claude_client() -> anthropic.Anthropic:
    global _client
    # GMS proxy 우선, 없으면 직접 Anthropic API
    gms_key  = os.getenv("GMS_KEY", "")
    anth_key = os.getenv("ANTHROPIC_API_KEY", "")
    if gms_key:
        _client = anthropic.Anthropic(
            api_key=gms_key,
            base_url="https://gms.ssafy.io/gmsapi/api.anthropic.com",
            max_retries=1,
            timeout=60.0,
        )
        log.info("claude client initialized via GMS proxy (max_retries=1, timeout=60s)")
    elif anth_key:
        _client = anthropic.Anthropic(
            api_key=anth_key,
            max_retries=1,
            timeout=60.0,
        )
        log.info("claude client initialized via Anthropic direct (max_retries=1, timeout=60s)")
    else:
        raise RuntimeError("GMS_KEY 또는 ANTHROPIC_API_KEY 환경변수가 설정되지 않았습니다.")
    return _client


def get_claude_client() -> anthropic.Anthropic:
    if _client is None:
        raise RuntimeError("Claude client가 초기화되지 않았습니다. lifespan startup을 확인하세요.")
    return _client
