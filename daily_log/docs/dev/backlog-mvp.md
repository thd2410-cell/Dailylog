# MVP Development Backlog

- generated_utc: 2026-03-09T20:12:00Z
- source_docs: `docs/dev/prd-source.md`, `docs/dev/requirements-functional.csv`, `docs/dev/api-spec.csv`
- 기준: `필수 기능` 우선 + API 명세(중복 제거 22개 endpoint) 기반

## 우선순위 원칙

- `P0`: 회원가입 후 핵심 사용 흐름(대화 시작 -> 피드백/조회)이 실제 동작해야 함
- `P1`: 핵심 흐름의 품질/완성도 강화
- `P2`: 운영/확장 기능

## Backlog

| ID | Priority | Epic | Item | Linked Req IDs | API Endpoints | Depends On | DoD |
|---|---|---|---|---|---|---|---|
| MVP-001 | P0 | Auth | 회원가입/로그인/탈퇴 및 세션 인증 | `us-f-01`, `1-2-1`, `1-2-2`, `1-2-3`, `1-2-4` | `POST /auth/register`, `POST /auth/login`, `DELETE /users/me` | 없음 | 가입/로그인/탈퇴 E2E 성공, 실패 케이스(중복/인증 오류/네트워크) 처리 |
| MVP-002 | P0 | Device & Consent | 알림/마이크/개인정보 동의 + 디바이스 토큰 저장 | `1-3`, `1-6`, `1-7`, `1-8` | `POST /users/me/devices`, `PATCH /users/me/settings` | MVP-001 | 권한 상태 저장, 토큰 등록/갱신 성공, 거부 시 graceful fallback |
| MVP-003 | P0 | Onboarding | 사용 목적/관심사 선택 및 저장 플로우 | `1-4`, `1-5` | `GET /metadata/options`, `GET /users/me/preferences` | MVP-001 | 최초 진입 시 선택 완료, 재진입 시 기존 값 반영 |
| MVP-004 | P0 | Profile | 마이홈 + 프로필 조회/수정 페이지 | `1-1-2. 유저 인적사항 수정`, `6-1`, `6-2` | `GET /users/me/profile`, `PATCH /users/me/profile` | MVP-001 | 수정 성공/검증 오류/저장 실패 메시지 처리 |
| MVP-005 | P0 | Home | 메인 대시보드(일기/달력/대화 버튼, 날짜, FAB) | `2-1`, `2-2`, `2-3`, `2-4`, `2-5` | `GET /calendar`, `GET /calendar/day` | MVP-001 | 진입점 UI 동작, 화면 이동/상태 복귀 정상 |
| MVP-006 | P0 | Check-in | 대화 세션 핵심 플로우(시작/질문/답변/종료/취소/복기) | `2-3`, `3-1`, `3-2`, `3-3`, `3-4` | `POST /checkin/sessions`, `GET /checkin/sessions/{id}`, `GET /checkin/sessions/{id}/turns`, `GET /checkin/sessions/{id}/history`, `POST /checkin/sessions/{id}/finish`, `DELETE /checkin/sessions/{id}` | MVP-001, MVP-005 | 1개 세션 전체 라이프사이클 완료 가능 |
| MVP-007 | P1 | Diary | 일기 결과/상세 조회 | `4-1` | `GET /diary/entries/{entryId}` | MVP-006 | 세션 종료 후 일기 상세 페이지 연결 |
| MVP-008 | P1 | Feedback | 추천 생성/평점/완료 처리 | `4-1` | `GET /feedback/today`, `POST /feedback/rate`, `POST /feedback/complete` | MVP-006 | 피드백 노출 -> 평점 -> 완료까지 상태 반영 |
| MVP-009 | P1 | Calendar | 월간 캘린더 + 일자별 조회 + 감정 그래프 | `5-1`, `5-2` | `GET /calendar`, `GET /calendar/day` | MVP-006 | 월/일 데이터 조회와 시각화 정상 |
| MVP-010 | P1 | Media | 일기 사진 첨부 플로우 | `4-2` | (명세 없음) | MVP-007 | 첨부/미첨부 모두 저장 가능, 실패 복구 가능 |
| MVP-011 | P2 | Operations | 이벤트 벌크 적재 운영 기능 | (운영성) | `POST /events/bulk` | MVP-006 | 샘플 이벤트 일괄 업로드 성공 |
| MVP-012 | P0 | Quality | 공통 에러 핸들링/로깅/기본 테스트 | 전 항목 공통 | 전 endpoint 공통 | MVP-001~011 | 주요 실패 시나리오 회귀 테스트 통과 |

## Sprint 제안

- Sprint 1 (P0 핵심): `MVP-001` ~ `MVP-006`, `MVP-012`
- Sprint 2 (기능 완성): `MVP-007` ~ `MVP-010`
- Sprint 3 (운영/고도화): `MVP-011` + 성능/안정화

## 확인 필요사항

- `질문에 대한 답변 제출 (턴 진행)`이 현재 명세상 `GET /checkin/sessions/{id}/turns`로 되어 있음
- `로그아웃` 전용 endpoint가 API 명세에 없음
- `사용목적/관심사 저장`에 대한 `POST/PATCH` endpoint가 API 명세에 없음
- `사진 첨부` 업로드 endpoint가 API 명세에 없음

