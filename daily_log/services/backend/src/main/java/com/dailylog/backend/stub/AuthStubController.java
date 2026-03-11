package com.dailylog.backend.stub;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthStubController {

    private final InMemoryStubStore store;

    public AuthStubController(InMemoryStubStore store) {
        this.store = store;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest body) {
        if (isBlank(body.email()) || isBlank(body.password()) || isBlank(body.name())) {
            return ResponseEntity.badRequest().body(Map.of("error", "이메일, 비밀번호, 이름은 필수입니다."));
        }

        try {
            InMemoryStubStore.User user = store.register(body.email(), body.password(), body.name());
            return ResponseEntity.ok(
                Map.of(
                    "user",
                    Map.of("id", user.id(), "email", user.email(), "name", user.name()),
                    "accessToken",
                    "mock-token-" + user.id()
                )
            );
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest body) {
        if (isBlank(body.email()) || isBlank(body.password())) {
            return ResponseEntity.badRequest().body(Map.of("error", "이메일과 비밀번호를 입력해 주세요."));
        }

        InMemoryStubStore.User user = store.login(body.email(), body.password());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "아이디 또는 비밀번호가 올바르지 않아요."));
        }

        return ResponseEntity.ok(
            Map.of(
                "user",
                Map.of("id", user.id(), "email", user.email(), "name", user.name()),
                "accessToken",
                "mock-token-" + user.id()
            )
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of("message", "로그아웃 처리 완료"));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record RegisterRequest(String email, String password, String name) {
    }

    public record LoginRequest(String email, String password) {
    }
}
