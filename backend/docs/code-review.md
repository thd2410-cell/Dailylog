# 백엔드 코드 리뷰 — 정합성, 위험, 개선점

> 검토 대상: `develop` 브랜치 기준 백엔드 전체 코드
> 작성일: 2026-03-29

---

## P0 — 즉시 수정 필요

### 1. 일기 소유권 검증 로직 역전

**파일**: `DiaryService.java` `ensureDiaryOwner()`

```java
// 현재 (잘못됨)
if (diary.getUserId() == null || diary.getUserId().equals(currentUserId)) {
    return;  // 소유자면 통과 — 하지만 논리 역전으로 비소유자도 통과
}
throw new BusinessException(...);
```

**문제**: `userId == null`이면 소유권 검증 없이 통과. 조건이 `||`라서 비소유자도 첫 번째 조건에서 return될 수 있음.

**수정**:
```java
if (diary.getUserId() != null && !diary.getUserId().equals(currentUserId)) {
    throw new BusinessException(ErrorCode.INVALID_INPUT);
}
```

---

### 2. /admin 엔드포인트 인가 누락

**파일**: `AdminController.java`

SecurityConfig에서 `/api/admin/**`만 `hasRole("ADMIN")` 제약이 걸려 있고, 실제 컨트롤러는 `/admin/**` 경로를 사용. 인증된 사용자면 누구나 전체 일기 재임베딩 가능.

**수정**:
- `@RequestMapping("/admin")` → `@RequestMapping("/api/admin")` 변경
- 또는 `@PreAuthorize("hasRole('ADMIN')")` 추가

---

### 3. application.yaml 민감정보 하드코딩

**파일**: `application.yaml`

```yaml
mail:
  username: ${MAIL_USERNAME:garrywendm@gmail.com}   # 실제 이메일
  password: ${MAIL_PASSWORD:bdfxavlenrphylmu}        # 실제 비밀번호
jwt:
  secret: ${JWT_SECRET:change_me_in_prod_32chars_minimum!!}
```

**문제**: 환경변수 미설정 시 기본값이 그대로 사용됨. 특히 메일 비밀번호가 Git에 노출됨.

**수정**:
```yaml
mail:
  username: ${MAIL_USERNAME}
  password: ${MAIL_PASSWORD}
jwt:
  secret: ${JWT_SECRET}
```
기본값 제거하고, 환경변수 미설정 시 기동 실패하도록 변경. 이미 노출된 메일 비밀번호는 즉시 변경.

---

## P1 — 단기 수정 권장

### 4. 세션 중복 생성 레이스 컨디션

**파일**: `CheckinService.java` `start()`

```java
Optional<ConversationSession> existing = sessionPort.findByUserIdAndSessionDate(userId, date);
if (existing.isPresent()) { return ...; }
// ← 이 사이에 다른 요청이 같은 날짜로 세션 생성 가능
sessionPort.save(session);
```

**수정**: DB 레벨 유니크 제약 추가
```sql
ALTER TABLE conversation_sessions ADD CONSTRAINT uq_session_user_date UNIQUE (user_id, session_date);
```

---

### 5. N+1 쿼리 — 프로필 조회

**파일**: `AuthService.java`

```java
List<String> purposes = userPurposePort.findByUserId(userId).stream()
    .map(up -> commonCodePort.findByCodeId(up.getCodeId()))  // 목적 N개 × 1쿼리
    .map(CommonCode::getCodeName)
    .toList();
```

사용자 목적 5개면 5번 추가 쿼리. interests도 동일.

**수정**: JOIN 쿼리로 한번에 조회
```sql
SELECT cc.code_name FROM user_purposes up
JOIN common_codes cc ON up.code_id = cc.code_id
WHERE up.user_id = #{userId}
```

---

### 6. 날짜 파싱 예외 미처리

**파일**: `CheckinService.java` `start()`

```java
LocalDate date = (request.getDateLocal() != null)
    ? LocalDate.parse(request.getDateLocal())  // "invalid" 입력 시 DateTimeParseException
    : currentBusinessDate();
```

**수정**:
```java
LocalDate date;
try {
    date = request.getDateLocal() != null
        ? LocalDate.parse(request.getDateLocal())
        : currentBusinessDate();
} catch (DateTimeParseException e) {
    throw new BusinessException(ErrorCode.INVALID_INPUT);
}
```

---

### 7. 파일 업로드 크기/형식 검증 없음

**파일**: `DiaryService.java` `uploadPhoto()`

파일명 위험문자는 제거하지만, 크기 제한과 MIME 타입 검증이 없음.

**수정**:
```java
if (file.getSize() > 10 * 1024 * 1024) {
    throw new BusinessException(ErrorCode.INVALID_INPUT);
}
if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
    throw new BusinessException(ErrorCode.INVALID_INPUT);
}
```

---

## P2 — 장기 개선

### 8. Flyway repair-on-migrate 비활성화

**파일**: `application.yaml`

```yaml
flyway:
  repair-on-migrate: true   # 프로덕션에서 위험
  baseline-on-migrate: true
```

마이그레이션 실패 시 자동 수정을 시도하면 데이터 손실 가능. 프로덕션에서는 `false`로 설정하고 수동 처리.

---

### 9. 여러 곳의 Null 안전성

| 파일 | 위치 | 문제 |
|------|------|------|
| `DiaryService.java` | `findBySessionId` 후 | `diary.getSessionId()` null 체크 없이 사용 |
| `FeedbackService.java` | `orElse(null)` 반환 후 | 바로 메서드 호출하여 NPE 가능 |
| `CheckinService.java` | `aiResponse` null 시 | fallback 처리 있지만 일부 경로에서 누락 |

---

### 10. CalendarController 월 형식 검증 없음

```java
@GetMapping
public ResponseEntity<...> getMonth(@RequestParam String month) {
    // "2026-13", "abc" 등 입력 시 예외
}
```

`@Pattern(regexp = "\\d{4}-\\d{2}")` 또는 서비스에서 파싱 예외 처리 필요.

---

### 11. 중복 Flyway 설정

`application.yaml`과 `FlywayConfig.java`에 동일한 Flyway 설정이 존재. 초기화 순서 불명확.

`FlywayConfig.java`를 제거하고 `application.yaml`로 통일 권장.

---

## 정상 확인 항목

| 항목 | 상태 |
|------|------|
| SQL 인젝션 | ✅ MyBatis 파라미터 바인딩 사용 |
| CSRF | ✅ Stateless(JWT) 설정으로 비활성화 |
| CORS | ✅ 명시적 설정 존재 |
| 트랜잭션 | ✅ 쓰기 작업에 @Transactional 적용 |
| 에러 응답 형식 | ✅ GlobalExceptionHandler로 통일 |
| 타임존 | ✅ KST 명시적 사용 |
| 비밀번호 해싱 | ✅ PasswordEncoder(BCrypt) 사용 |
| 와일드카드 import | ✅ 없음 (1건 제외) |
