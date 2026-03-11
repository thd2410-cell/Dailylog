# Development Document Index

- 최종 정리일: 2026-03-10
- 목적: 개발에 직접 필요한 문서만 유지
- 정책: 클라이언트는 Android-only(`apps/mobile`)

## 1) 제품/기획

- `docs/dev/prd.md`
  - MVP 목표, 핵심 사용자 흐름, 기술 스택, 범위 정의

## 2) 요구사항

- `docs/dev/requirements-functional.csv`
  - 총 38개 기능 요구사항
  - 기능별 상세 요구/에러 메시지/우선순위 포함

## 3) API 계약

- `docs/dev/api-spec.csv`
  - 모바일 클라이언트 기준 Spring API 계약 단일본
- `docs/dev/api-gap-log.md`
  - 계약 공백/불일치 및 결정 상태 관리

## 4) 개발 계획

- `docs/dev/backlog-mvp.md`
- `docs/dev/backlog-mvp.csv`
  - MVP-001 ~ MVP-012 우선순위 백로그
- `docs/dev/sprint1-execution-checklist.md`
  - Sprint 1 실행 체크리스트

## 5) 참고 소스(원문 1개)

- `docs/dev/prd-source.md`
  - 기존 기획서 원문(아카이브)

## 6) 정리 로그

- `docs/dev/cleanup-log.md`
  - 삭제/유지 기준과 개발환경 착수 결과 기록

## 7) 실행 TODO

- `docs/dev/file-priority-todo.md`
  - 파일/폴더 위치 기준 개발 우선순위 TODO

## 8) 프로젝트 현황

- `docs/dev/project-status-sheet.md`
  - 팀/서비스/기술스택/역할/테스트 정보 통합 현황시트
- `docs/dev/mobile-transition-status.md`
  - 모바일 전용 전환 진행 현황/작업 로그
- `docs/dev/team-leads-status.md`
  - 프론트/백엔드/AI/인프라 팀장별 실행 상태 보드

## 9) 환경 세팅

- `docs/dev/environment-setup.md`
  - 모바일/백엔드/AI/인프라 개발환경 실행 가이드
- `docs/dev/frontend-strategy-note.md`
  - Android-only 확정 결정 메모

## 제거 원칙

- Notion 내보내기 파편 문서(엔드포인트 1개짜리 md)는 통합 CSV로 대체
- `_all`, `제목 없음`, `processed/duplicates` 등 중복 파생 파일 삭제
- 문서 인덱싱용 임시 산출물(`manifest`, `catalog`, `overview`) 삭제
