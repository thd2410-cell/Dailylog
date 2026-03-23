package com.dailylog.api.domains.auth.application.service;

import com.dailylog.api.domains.auth.adapter.in.web.request.AuthRequest;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.application.port.in.LoadUserQuery;
import com.dailylog.api.domains.auth.application.port.in.LoginUseCase;
import com.dailylog.api.domains.auth.application.port.in.RegisterUserUseCase;
import com.dailylog.api.domains.auth.application.port.in.command.RegisterUserCommand;
import com.dailylog.api.domains.auth.application.port.out.LoadUserPort;
import com.dailylog.api.domains.auth.application.port.out.UserInterestPort;
import com.dailylog.api.domains.auth.application.port.out.UserPurposePort;
import com.dailylog.api.domains.auth.domain.model.User;
import com.dailylog.api.domains.auth.domain.model.UserInterest;
import com.dailylog.api.domains.auth.domain.model.UserPurpose;
import com.dailylog.api.domains.auth.domain.model.UserRole;
import com.dailylog.api.global.common.domain.CommonCode;
import com.dailylog.api.global.common.domain.CommonCodePort;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService implements LoginUseCase, RegisterUserUseCase, LoadUserQuery {

    private final LoadUserPort loadUserPort;
    private final UserInterestPort userInterestPort;
    private final UserPurposePort userPurposePort;
    private final CommonCodePort commonCodePort;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(LoadUserPort loadUserPort,
                       UserInterestPort userInterestPort,
                       UserPurposePort userPurposePort,
                       CommonCodePort commonCodePort,
                       PasswordEncoder passwordEncoder,
                       @Lazy AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.loadUserPort = loadUserPort;
        this.userInterestPort = userInterestPort;
        this.userPurposePort = userPurposePort;
        this.commonCodePort = commonCodePort;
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
                .name(command.getName())
                .birthDate(command.getBirthDate())
                .gender(command.getGender())
                .job(command.getJob())
                .region(command.getRegion())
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
    public AuthResponse.Login login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        User user = loadUserPort.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.getIsActive()) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);

        boolean onboardingDone = !userPurposePort.findByUserId(user.getUserId()).isEmpty()
                && !userInterestPort.findByUserId(user.getUserId()).isEmpty();

        return AuthResponse.Login.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getUserId())
                .onboardingDone(onboardingDone)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> loadByUsername(String username) {
        return loadUserPort.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public AuthResponse.Profile getProfile(UUID userId) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<CommonCode> purposes = userPurposePort.findByUserId(userId).stream()
                .map(up -> commonCodePort.findByCodeId(up.getCodeId()))
                .toList();

        List<CommonCode> interests = userInterestPort.findByUserId(userId).stream()
                .map(ui -> commonCodePort.findByCodeId(ui.getCodeId()))
                .toList();

        return AuthResponse.Profile.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .name(user.getName())
                .gender(user.getGender())
                .job(user.getJob())
                .region(user.getRegion())
                .purposes(purposes)
                .interests(interests)
                .build();
    }

    @Transactional
    public void updateProfile(UUID userId, AuthRequest.ProfileUpdate request) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        user.setNickname(request.getNickname());
        user.setName(request.getName());
        user.setGender(request.getGender());
        user.setJob(request.getJob());
        user.setRegion(request.getRegion());

        loadUserPort.updateProfile(user);
    }

    @Transactional
    public void saveOnboarding(UUID userId, AuthRequest.Onboarding request) {
        loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        userPurposePort.deleteByUserId(userId);
        for (String codeId : request.getPurposeCodeIds()) {
            UserPurpose purpose = new UserPurpose();
            purpose.setUserId(userId);
            purpose.setCodeId(codeId);
            userPurposePort.insert(purpose);
        }

        userInterestPort.deleteByUserId(userId);
        for (String codeId : request.getInterestCodeIds()) {
            UserInterest interest = new UserInterest();
            interest.setUserId(userId);
            interest.setCodeId(codeId);
            userInterestPort.insert(interest);
        }
    }

    @Transactional
    public void changePassword(UUID userId, AuthRequest.ChangePassword request) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_INVALID_PASSWORD);
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        loadUserPort.updatePassword(user);
    }

    @Transactional
    public void deleteAccount(UUID userId) {
        loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        loadUserPort.deactivate(userId);
    }
}

