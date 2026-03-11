# 클라이언트 전략 메모 (Android-Only 확정)

## 결정

- 최종 클라이언트 전략: Android Native(Kotlin/Compose) 단일 채널
- 유지 클라이언트 경로: `apps/mobile`
- 제거 대상: `apps/web` 및 웹 전용 실행 스크립트

## 근거

1. 서비스 채널 정합성
   - 프로젝트 현황시트 기준 최종 제공 채널이 모바일 앱이다.
2. 개발 효율
   - Web + Mobile 병행으로 발생하는 중복 구현 비용을 제거한다.
3. 운영 단순화
   - 외부 API 기준점을 Spring 백엔드(`services/backend`)로 통일한다.

## 적용 원칙

1. 웹 Mock API가 담당하던 필수 계약을 Spring 스텁으로 먼저 이관한다.
2. 계약 이관 완료 후 웹 자산을 제거한다.
3. 모바일-백엔드-AI-인프라 4분야 실행체계만 유지한다.
4. 프론트 UI 구현은 Figma를 단일 시각 기준(source of truth)으로 사용한다.
5. Figma 반영 절차는 `node-id 단위 구현 -> 스크린샷 대조 -> 앱 반영` 순서로 진행한다.
