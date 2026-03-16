package com.dailylog.api.domains.auth.application.service;

import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.application.port.in.LoadUserQuery;
import com.dailylog.api.domains.auth.application.port.in.LoginUseCase;
import com.dailylog.api.domains.auth.application.port.in.RegisterUserUseCase;
import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.domains.auth.application.port.out.LoadUserPort;
import com.dailylog.api.domains.auth.domain.model.User;
import com.dailylog.api.domains.auth.domain.model.UserRole;
import com.dailylog.api.global.common.exception.BusinessException;
import com.dailylog.api.global.common.exception.ErrorCode;
import com.dailylog.api.global.security.JwtTokenProvider;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService implements LoginUseCase, RegisterUserUseCase, LoadUserQuery {

    private final LoadUserPort loadUserPort;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(LoadUserPort loadUserPort,
                       PasswordEncoder passwordEncoder,
                       @Lazy AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.loadUserPort = loadUserPort;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional
    public AuthResponse.Register register(RegisterUserCommand command) {
        loadUserPort.findByEmail(command.getEmail())
                .ifPresent(u -> { throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS); });

        User user = User.builder()
                .userId(UUID.randomUUID())
                .email(command.getEmail())
                .username(command.getUsername())
                .passwordHash(passwordEncoder.encode(command.getPassword()))
                .nickname(command.getNickname())
                .role(UserRole.USER)
                .isActive(true)
                .build();

        loadUserPort.save(user);

        return AuthResponse.Register.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse.Login login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));

        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);

        User user = loadUserPort.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return AuthResponse.Login.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getUserId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> loadByEmail(String email) {
        return loadUserPort.findByEmail(email);
    }
}
