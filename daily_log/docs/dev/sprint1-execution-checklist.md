# Sprint 1 Execution Checklist (P0)

- 작성일: 2026-03-10
- 범위: `MVP-001` ~ `MVP-006`, `MVP-012`
- 목표: 회원가입 이후 "대화 세션 시작/진행/종료 + 기본 조회"까지 E2E 동작

## Sprint 1 완료 기준

- 사용자 흐름
  - 회원가입 → 로그인 → 메인 진입 → 세션 시작 → 턴 진행 → 세션 종료까지 성공
- 실패 흐름
  - 인증 실패, 네트워크 실패, 검증 실패에 대한 사용자 메시지 노출
- 품질
  - 핵심 API smoke test + 기본 회귀 테스트 통과

## 작업 분해 (실행 단위)

| 트랙 | 백로그 ID | 작업 항목 | 선행조건 | 상태 |
|---|---|---|---|---|
| Auth | MVP-001 | 회원가입/로그인/탈퇴 화면 + API 연결 | API 계약 확정 | TODO |
| Auth | MVP-001 | 세션 토큰 저장/복원 및 인증 가드 | MVP-001 API | TODO |
| Consent | MVP-002 | 알림/마이크/개인정보 동의 UI 및 로컬 상태 | MVP-001 | TODO |
| Consent | MVP-002 | 디바이스 토큰 등록/갱신 API 연결 | MVP-001 | TODO |
| Onboarding | MVP-003 | 목적/관심사 선택 UI | MVP-001 | TODO |
| Onboarding | MVP-003 | 선택값 조회/저장 연결 | GAP-004 해결 | BLOCKED |
| Profile | MVP-004 | 프로필 조회/수정 페이지 | MVP-001 | TODO |
| Home | MVP-005 | 메인 대시보드 + 캘린더 진입 | MVP-001 | TODO |
| Check-in | MVP-006 | 세션 시작/상태 조회/종료/취소 API 연결 | MVP-001, MVP-005 | TODO |
| Check-in | MVP-006 | 턴 제출 흐름 구현 | MVP-006 API | TODO |
| Quality | MVP-012 | 공통 에러 핸들러 + API 에러 매핑 | API 에러 규약 | TODO |
| Quality | MVP-012 | 핵심 시나리오 E2E 테스트 | 위 작업 완료 | TODO |

## 데일리 운영 포맷

| 항목 | 내용 |
|---|---|
| 어제 완료 | 완료 ticket/PR |
| 오늘 목표 | 당일 반드시 끝낼 항목 1~2개 |
| 블로커 | API 미확정, 테스트 데이터 부족 등 |
| 의사결정 필요 | 담당자/기한 명시 |

## 이번 주 우선 실행 순서

1. `API Gap Log`의 `GAP-004~005` 확정
2. `MVP-001`(Auth) + `MVP-012`(공통 에러 처리) 병행 착수
3. `MVP-005` 메인 진입점 구축 후 `MVP-006` 세션 라이프사이클 연결
4. 세션 종료 결과를 `MVP-007` 진입점과 연결 가능한 형태로 반환 계약 선반영

## 리스크 관리

- API 계약 미확정이 가장 큰 일정 리스크이므로 Sprint 초반에 해결
- 음성/STT는 Sprint 1에서 "텍스트 입력 fallback"을 기본으로 두고 추후 확장
- 신규 endpoint 추가 시 CSV 단일 원본 유지 (중복 파일 금지)
