# 프론트-백엔드 API 정합성 보고서

> 비교: 안드로이드 (`refact/MO_snakecase`) vs 백엔드 (`develop`)
> 작성일: 2026-03-29

---

## 엔드포인트 일치: 22개 전체 일치

프론트에서 호출하는 모든 API가 백엔드에 구현되어 있음. 프론트에만 있는 API 없음.

## 미연결 API (백엔드에만 있음)

| API | 중요도 | 설명 |
|-----|--------|------|
| GET /checkin/yesterday-todos | 높음 | 어제 추천 일정 확인 → 피드백 루프 완성 |
| POST /checkin/todos/{id}/decision | 높음 | 추천 수락/거절 → 밴딧 학습 데이터 |
| POST /auth/password-reset/* (3개) | 중간 | 비밀번호 찾기 |
| GET/PUT /auth/notification-settings | 낮음 | 서버 알림 설정 (로컬 사용 중) |

## 주의 항목

1. **finish 응답 tomorrowAction**: diary 내부 → 최상위로 이동. 프론트 fallback 파싱으로 양쪽 시도 중 (호환됨)
2. **recommendation → activity_recommendation**: 프론트 `firstField`로 3가지 이름 시도 (호환됨)
3. **content/body 중복**: 프론트가 양쪽 fallback 처리 중 (동작에 문제없음)
4. **CalendarEventRes.todoId**: 프론트 String, 백엔드 Integer (Jackson 자동 변환으로 호환)
