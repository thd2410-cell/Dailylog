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
    api_key = os.getenv("ANTHROPIC_API_KEY", "")
    if not api_key:
        raise RuntimeError("ANTHROPIC_API_KEY 환경변수가 설정되지 않았습니다.")
    _client = anthropic.Anthropic(
        api_key=api_key,
        max_retries=1,         # SDK 내장 재시도 (네트워크 오류만, 429/5xx 제외)
        timeout=60.0,          # 전체 타임아웃 (라우터별로 더 짧게 설정)
    )
    log.info("claude client initialized (max_retries=1, timeout=60s)")
    return _client


def get_claude_client() -> anthropic.Anthropic:
    if _client is None:
        raise RuntimeError("Claude client가 초기화되지 않았습니다. lifespan startup을 확인하세요.")
    return _client
