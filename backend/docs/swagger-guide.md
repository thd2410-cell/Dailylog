# Swagger (SpringDoc OpenAPI) 매뉴얼

## 개요

DailyLog 백엔드는 **SpringDoc OpenAPI**를 사용하여 API 문서를 자동 생성합니다.

| 항목 | 값 |
|------|-----|
| 라이브러리 | `springdoc-openapi-starter-webmvc-ui:2.8.6` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| OpenAPI YAML | `http://localhost:8080/v3/api-docs.yaml` |

## 접속 방법

1. 백엔드 서버 실행
2. 브라우저에서 `http://localhost:8080/swagger-ui.html` 접속
3. JWT가 필요한 API는 우측 상단 `Authorize` 버튼 클릭 → `Bearer {token}` 입력

## 어노테이션 가이드

### 1. Controller 레벨

```java
@Tag(name = "Auth", description = "인증 API")
@RestController
@RequestMapping("/auth")
public class AuthController { ... }
```

### 2. Endpoint 레벨

```java
@Operation(
    summary = "회원가입",
    description = "새 사용자를 등록합니다"
)
@ApiResponses({
    @ApiResponse(responseCode = "200", description = "성공"),
    @ApiResponse(responseCode = "409", description = "중복된 사용자명")
})
@PostMapping("/register")
public ApiResponse<RegisterRes> register(@RequestBody RegisterReq req) { ... }
```

### 3. DTO 레벨

```java
@Schema(description = "회원가입 요청")
public class RegisterReq {

    @Schema(description = "사용자명", example = "user1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "비밀번호", example = "pass123")
    private String password;
}
```

### 4. 인증이 필요 없는 엔드포인트

```java
@Operation(summary = "로그인", security = {})  // security = {} → 자물쇠 표시 제거
@PostMapping("/login")
public ApiResponse<LoginRes> login(@RequestBody LoginReq req) { ... }
```

## 어노테이션 요약표

| 어노테이션 | 위치 | 용도 |
|-----------|------|------|
| `@Tag` | Controller 클래스 | API 그룹 이름/설명 |
| `@Operation` | 메서드 | 엔드포인트 요약/설명 |
| `@ApiResponse` | 메서드 | 응답 코드별 설명 |
| `@ApiResponses` | 메서드 | 복수 응답 코드 묶음 |
| `@Parameter` | 파라미터 | 쿼리/패스 파라미터 설명 |
| `@Schema` | DTO 필드 | 필드 설명, 예시값, 필수여부 |
| `@Hidden` | 클래스/메서드 | Swagger UI에서 숨김 |

## 설정 파일

### application.yaml

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs            # OpenAPI JSON 경로
  swagger-ui:
    path: /swagger-ui.html        # Swagger UI 경로
    tags-sorter: alpha             # 태그 알파벳 정렬
    operations-sorter: alpha       # 엔드포인트 알파벳 정렬
    display-request-duration: true # 요청 소요시간 표시
  default-produces-media-type: application/json
```

### SwaggerConfig.java

`global/config/SwaggerConfig.java`에서 전역 설정을 관리합니다:
- API 제목, 버전, 설명
- JWT Bearer 인증 스키마 (Authorize 버튼)
- 전역 보안 요구사항 (기본적으로 모든 API에 자물쇠 표시)

## 프로필별 동작

| 환경 | Swagger |
|------|---------|
| local/dev | 활성화 (기본) |
| prod | `springdoc.api-docs.enabled=false` 로 비활성화 권장 |

프로덕션에서 비활성화하려면:
```yaml
# application-prod.yaml
springdoc:
  api-docs:
    enabled: false
```

## 자주 쓰는 패턴

### 페이징 응답
```java
@Operation(summary = "월간 캘린더 조회")
@Parameter(name = "month", description = "조회 월", example = "2026-03")
@GetMapping
public ApiResponse<List<CalendarDay>> month(@RequestParam String month) { ... }
```

### 파일 업로드
```java
@Operation(summary = "사진 업로드")
@PostMapping(value = "/{entryId}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ApiResponse<PhotoInfo> upload(
    @PathVariable Long entryId,
    @RequestPart MultipartFile file) { ... }
```

### 에러 응답 공통 정의
`GlobalExceptionHandler`에서 반환하는 `ApiResponse.error()`가 자동으로 문서화됩니다.
추가적으로 `@ApiResponse`로 도메인별 에러 코드를 명시하세요.

