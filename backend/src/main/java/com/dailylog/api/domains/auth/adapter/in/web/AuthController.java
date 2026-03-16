package com.dailylog.api.domains.auth.adapter.in.web;

import com.dailylog.api.domains.auth.adapter.in.web.request.AuthRequest;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.application.port.in.LoginUseCase;
import com.dailylog.api.domains.auth.application.port.in.RegisterUserUseCase;
import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.global.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "인증/사용자 API")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RegisterUserUseCase registerUserUseCase;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse.Register>> register(
            @RequestBody AuthRequest.Register request) {
        RegisterUserCommand command = RegisterUserCommand.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .password(request.getPassword())
                .nickname(request.getNickname())
                .build();
        AuthResponse.Register result = registerUserUseCase.register(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse.Login>> login(
            @RequestBody AuthRequest.Login request) {
        AuthResponse.Login result = loginUseCase.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
