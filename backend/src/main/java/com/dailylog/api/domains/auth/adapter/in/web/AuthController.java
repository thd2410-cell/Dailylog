package com.dailylog.api.domains.auth.adapter.in.web;

import com.dailylog.api.domains.auth.adapter.in.web.request.AuthRequest;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.application.port.in.LoginUseCase;
import com.dailylog.api.domains.auth.application.port.in.RegisterUserUseCase;
import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.domains.auth.application.service.AuthService;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Tag(name = "Auth", description = "인증/사용자 API")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RegisterUserUseCase registerUserUseCase;
    private final AuthService authService;

    @Operation(summary = "회원가입")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse.Register>> register(
            @RequestBody AuthRequest.Register request) {
        RegisterUserCommand command = RegisterUserCommand.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .password(request.getPassword())
                .nickname(request.getNickname())
                .name(request.getName())
                .birthDate(request.getBirthDate() != null ? java.time.LocalDate.parse(request.getBirthDate()) : null)
                .gender(request.getGender())
                .job(request.getJob())
                .region(request.getRegion())
                .build();
        AuthResponse.Register result = registerUserUseCase.register(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result));
    }

    @Operation(summary = "로그인")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse.Login>> login(
            @RequestBody AuthRequest.Login request) {
        AuthResponse.Login result = loginUseCase.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "로그아웃")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> logout() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "프로필 조회")
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<AuthResponse.Profile>> getProfile() {
        UUID userId = SecurityUtils.currentUserId();
        AuthResponse.Profile result = authService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "프로필 수정")
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> updateProfile(
            @RequestBody AuthRequest.ProfileUpdate request) {
        UUID userId = SecurityUtils.currentUserId();
        authService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "온보딩 (목적·관심사 저장)")
    @PostMapping("/onboarding")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> onboarding(
            @RequestBody AuthRequest.Onboarding request) {
        UUID userId = SecurityUtils.currentUserId();
        authService.saveOnboarding(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "비밀번호 변경")
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> changePassword(
            @RequestBody AuthRequest.ChangePassword request) {
        UUID userId = SecurityUtils.currentUserId();
        authService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "회원 탈퇴 (소프트 딜리트)")
    @DeleteMapping("/account")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> deleteAccount() {
        UUID userId = SecurityUtils.currentUserId();
        authService.deleteAccount(userId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}

