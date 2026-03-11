# API Gap Log (Mobile-Only 기준)

- 작성일: 2026-03-10
- 기준 문서:
  - `docs/dev/api-spec.csv`
  - `docs/dev/requirements-functional.csv`
  - `docs/dev/mobile-transition-status.md`

## 핵심 갭 현황

| ID | 이슈 | 상태 | 비고 |
|---|---|---|---|
| GAP-001 | 로그아웃 API 부재 | Done | `POST /auth/logout` 스텁 반영 |
| GAP-002 | 턴 제출 메서드 오류 가능성 | Done | `POST /checkin/sessions/{id}/turns`로 확정 |
| GAP-003 | 최신일기 endpoint 불일치 | Done | `GET /diary/entries/latest`로 확정 |
| GAP-004 | 온보딩 저장 API 부재 | Open | `PATCH /users/me/preferences` 계약 추가 필요 |
| GAP-005 | 사진 첨부 업로드 API 부재 | Open | `POST /diary/entries/{entryId}/media` 계약 추가 필요 |

## Important

| ID | 이슈 | 영향 |
|---|---|---|
| GAP-006 | `Calender` 표기 오탈자 | 코드/문서 도메인 키 혼선 |
| GAP-007 | 디바이스 등록 API 도메인 경계 모호 | Auth/User 책임 분리 필요 |
| GAP-008 | 공통 에러 코드 체계 미정 | 모바일-백엔드 오류 처리 규약 불일치 |

## 다음 액션

1. `GAP-004~005`를 Sprint 1 계약회의에서 확정한다.
2. 공통 에러 스키마(`code`, `message`, `traceId`)를 백엔드 스텁에 먼저 적용한다.
3. 확정 내용을 `api-spec.csv`와 모바일 API 클라이언트에 동시에 반영한다.
