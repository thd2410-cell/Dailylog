# Cleanup Log

- 실행일: 2026-03-10
- 목적: 개발 착수 전 문서/파일 구조 단순화 + 모바일 전용 전환 반영

## 1차 정리(문서/파편 파일)

- `inbox/` 전체 삭제
  - Notion 내보내기 파편 문서(md/csv) 제거
- `docs/processed/duplicates/` 전체 삭제
  - 중복 보관본 제거
- `docs/manifest.csv`, `docs/catalog.csv`, `docs/overview.md` 삭제
  - 인덱싱 중간 산출물 제거
- `scripts/index-docs.ps1`, `scripts/process-docs.ps1` 삭제
  - 문서 인제스트 전용 스크립트 제거

## 2차 정리(모바일 전용 전환)

- `apps/web` 제거
  - 웹 클라이언트 코드/의존성 제거
- 루트 `package.json` 웹 스크립트 제거
  - `dev:web`, `build:web`, `lint:web` 삭제
  - 기본 실행을 백엔드 중심(`dev`, `build`)으로 정리
- 모바일 빌드 환경 고정
  - JDK 17 설치 및 `apps/mobile/gradle.properties`에 `org.gradle.java.home` 지정
  - `apps/mobile`에 Gradle Wrapper 추가(`gradlew`, `gradlew.bat`, `gradle/wrapper/*`)
- 개발 문서 모바일 기준 재정렬
  - `README.md`, `environment-setup.md`, `frontend-strategy-note.md`
  - `api-spec.csv`, `api-gap-log.md`, `file-priority-todo.md`
  - `mobile-transition-status.md`, `00-doc-index.md`

## 유지한 핵심 문서

- `docs/dev/00-doc-index.md`
- `docs/dev/prd.md`
- `docs/dev/prd-source.md`
- `docs/dev/requirements-functional.csv`
- `docs/dev/api-spec.csv`
- `docs/dev/api-gap-log.md`
- `docs/dev/backlog-mvp.md`
- `docs/dev/backlog-mvp.csv`
- `docs/dev/sprint1-execution-checklist.md`
- `docs/dev/mobile-transition-status.md`
