package com.dailylog.api.domains.auth.adapter.in.web;

import com.dailylog.api.domains.auth.adapter.in.web.request.AuthRequest;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.application.port.in.LoginUseCase;
import com.dailylog.api.domains.auth.application.port.in.RegisterUserUseCase;
import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.domains.auth.application.service.AuthService;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
        LocalDate birthDate = parseRequiredBirthDate(request.getBirthDate());
        RegisterUserCommand command = RegisterUserCommand.builder()
                .email(requireText(request.getEmail(), "이메일은 필수입니다."))
                .username(requireText(request.getUsername(), "아이디는 필수입니다."))
                .password(requireText(request.getPassword(), "비밀번호는 필수입니다."))
                .nickname(requireText(request.getNickname(), "닉네임은 필수입니다."))
                .birthDate(birthDate)
                .gender(requireText(request.getGender(), "성별은 필수입니다."))
                .job(blankToNull(request.getJob()))
                .region(blankToNull(request.getRegion()))
                .build();
        AuthResponse.Register result = registerUserUseCase.register(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result));
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static LocalDate parseRequiredBirthDate(String birthDate) {
        String raw = requireText(birthDate, "생년월일은 필수입니다.");
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "생년월일 형식이 올바르지 않습니다. (YYYY-MM-DD)");
        }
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
        authService.logout(SecurityUtils.currentUsername());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "토큰 재발급")
    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<AuthResponse.Reissue>> reissue(
            @RequestBody AuthRequest.Reissue request) {
        AuthResponse.Reissue result = authService.reissue(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.ok(result));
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

    @Operation(summary = "비밀번호 재설정 - 인증번호 발송")
    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiResponse<Map<String, String>>> sendResetCode(
            @RequestBody AuthRequest.PasswordResetRequest request) {
        authService.sendVerifyingCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "입력하신 이메일로 인증코드를 발송했습니다.")));
    }

    @Operation(summary = "비밀번호 재설정 - 인증번호 검증")
    @PostMapping("/password-reset/verify")
    public ResponseEntity<ApiResponse<AuthResponse.PasswordVerifyResult>> verifyResetCode(
            @RequestBody AuthRequest.PasswordVerify request) {
        AuthResponse.PasswordVerifyResult result = authService.verifyCode(request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "알림 설정 조회")
    @GetMapping("/notification-settings")
    public ResponseEntity<ApiResponse<AuthResponse.NotificationSettings>> getNotificationSettings() {
        UUID userId = SecurityUtils.currentUserId();
        AuthResponse.NotificationSettings result = authService.getNotificationSettings(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "알림 설정 변경")
    @PutMapping("/notification-settings")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> updateNotificationSettings(
            @RequestBody AuthRequest.NotificationSettings request) {
        UUID userId = SecurityUtils.currentUserId();
        authService.updateNotificationSettings(userId, request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }

    @Operation(summary = "비밀번호 재설정 - 새 비밀번호 설정")
    @PatchMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse<Map<String, String>>> resetPassword(
            @RequestBody AuthRequest.PasswordReset request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "비밀번호 재설정 완료")));
    }
}
