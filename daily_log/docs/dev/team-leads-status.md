# Team Leads Status Board

- 기준 시각(KST): 2026-03-11
- 운영 방식: 프론트 우선 구현/검증 후, 백엔드/AI/인프라는 병렬 준비 상태로 관리

## 1) Frontend Lead (진행 중)

- 목표: Sprint 1 핵심 플로우(`MVP-001`, `MVP-006`) 앱 내 동작 확인
- 디자인 기준: Figma source of truth (node-id 단위 구현)
- 오늘 작업:
  - `MainActivity`를 인증/체크인/결과 플로우로 교체
  - `ApiClient`, `AuthRepository`, `CheckinRepository` 신규 추가
  - Android 네트워크 설정(`INTERNET`, cleartext, base URL) 반영
- 현재 상태: In Progress (CLI 빌드 통과, 실기동 검증 대기)
- 확인 포인트:
  - 로그인/회원가입 성공 후 체크인 화면 진입
  - 턴 전송/세션 종료 결과 노출
  - Figma 노드 기준 UI 차이(간격/타이포/컬러) 보정

## 2) Backend Lead (대기)

- 목표: `MVP-012` 공통 에러 스키마 정리 + 스텁 검증 강화
- 준비 작업:
  - `CheckinStubController` 응답 포맷 일관성 점검
  - `InMemoryStubStore` 상태 전이 검증 보강
- 현재 상태: Ready

## 3) AI Lead (대기)

- 목표: 백엔드 연동 전제의 최소 헬스/인터페이스 유지
- 준비 작업:
  - `/health` 기준 정상 상태 유지
  - 백엔드 연동용 계약 포인트 정리
- 현재 상태: Ready

## 4) Infra Lead (대기)

- 목표: 로컬 개발환경 재현성 유지
- 준비 작업:
  - `docker-compose` 기동 체크리스트 유지
  - 개발자 환경 점검 스크립트(`doctor.ps1`) 보강 후보 정리
- 현재 상태: Ready

## 다음 동기화 시점

1. Android Studio에서 에뮬레이터 실행 후 화면 흐름 확인
2. Figma URL/노드 전달받아 프론트 화면 1차 정합화
3. 사용자 확인 후 Backend Lead 작업 착수 여부 결정
