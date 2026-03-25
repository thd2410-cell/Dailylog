package com.dailylog.api.domains.auth.application.service;

import com.dailylog.api.domains.auth.adapter.in.web.request.AuthRequest;
import com.dailylog.api.domains.auth.adapter.in.web.response.AuthResponse;
import com.dailylog.api.domains.auth.adapter.in.security.CustomUserDetails;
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
import com.dailylog.api.global.util.MailService;
import com.dailylog.api.global.util.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class AuthService implements LoginUseCase, RegisterUserUseCase, LoadUserQuery {

    private final LoadUserPort loadUserPort;
    private final UserInterestPort userInterestPort;
    private final UserPurposePort userPurposePort;
    private final CommonCodePort commonCodePort;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RedisService redisService;
    private final MailService mailService;

    public AuthService(LoadUserPort loadUserPort,
                       UserInterestPort userInterestPort,
                       UserPurposePort userPurposePort,
                       CommonCodePort commonCodePort,
                       PasswordEncoder passwordEncoder,
                       @Lazy AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       RedisService redisService,
                       MailService mailService) {
        this.loadUserPort = loadUserPort;
        this.userInterestPort = userInterestPort;
        this.userPurposePort = userPurposePort;
        this.commonCodePort = commonCodePort;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.redisService = redisService;
        this.mailService = mailService;
    }

    @Override
    @Transactional
    public AuthResponse.Register register(RegisterUserCommand command) {
        loadUserPort.findByEmail(command.getEmail())
                .ifPresent(u -> { throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS); });
        loadUserPort.findByUsername(command.getUsername())
                .ifPresent(u -> { throw new BusinessException(ErrorCode.AUTH_DUPLICATE_USERNAME); });

        User user = User.builder()
                .userId(UUID.randomUUID())
                .email(command.getEmail())
                .username(command.getUsername())
                .passwordHash(passwordEncoder.encode(command.getPassword()))
                .nickname(command.getNickname())
                .birthDate(command.getBirthDate())
                .gender(command.getGender())
                .job(command.getJob())
                .region(command.getRegion())
                .role(UserRole.USER)
                .isActive(true)
                .build();

        loadUserPort.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(command.getUsername(), command.getPassword()));

        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);
        redisService.save("refreshToken:" + user.getUsername(), refreshToken, jwtTokenProvider.getRefreshTokenValidity());

        return AuthResponse.Register.builder()
                .userId(user.getUserId().toString())
                .username(user.getUsername())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .nickname(user.getNickname())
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

        // RefreshToken을 Redis에 저장
        redisService.save("refreshToken:" + username, refreshToken, jwtTokenProvider.getRefreshTokenValidity());

        boolean onboardingDone = !userPurposePort.findByUserId(user.getUserId()).isEmpty()
                && !userInterestPort.findByUserId(user.getUserId()).isEmpty();

        return AuthResponse.Login.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getUserId().toString())
                .nickname(user.getNickname())
                .onboardingDone(onboardingDone)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> loadByUsername(String username) {
        return loadUserPort.findByUsername(username);
    }

    public void logout(String username) {
        redisService.delete("refreshToken:" + username);
        log.info("로그아웃 완료: {}", username);
    }

    public AuthResponse.Reissue reissue(String oldRefreshToken) {
        if (!jwtTokenProvider.validateToken(oldRefreshToken)) {
            throw new BusinessException(ErrorCode.JWT_TOKEN_INVALID);
        }

        String username = jwtTokenProvider.getSubject(oldRefreshToken);
        String savedRefreshToken = redisService.get("refreshToken:" + username);
        if (savedRefreshToken == null || !savedRefreshToken.equals(oldRefreshToken)) {
            log.warn("Redis에 리프레시 토큰이 없거나 유효하지 않음");
            throw new BusinessException(ErrorCode.JWT_TOKEN_INVALID);
        }

        User user = loadUserPort.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        CustomUserDetails userDetails = new CustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());

        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);

        // 새 RefreshToken으로 갱신
        redisService.save("refreshToken:" + username, refreshToken, jwtTokenProvider.getRefreshTokenValidity());

        return AuthResponse.Reissue.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse.Profile getProfile(UUID userId) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<String> purposes = userPurposePort.findByUserId(userId).stream()
                .map(up -> commonCodePort.findByCodeId(up.getCodeId()))
                .map(CommonCode::getCodeName)
                .toList();

        List<String> interests = userInterestPort.findByUserId(userId).stream()
                .map(ui -> commonCodePort.findByCodeId(ui.getCodeId()))
                .map(CommonCode::getCodeName)
                .toList();

        return AuthResponse.Profile.builder()
                .userId(user.getUserId().toString())
                .email(user.getEmail())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .gender(user.getGender())
                .birthDate(user.getBirthDate() != null ? user.getBirthDate().toString() : null)
                .job(user.getJob())
                .region(user.getRegion())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                .purposes(purposes)
                .interests(interests)
                .build();
    }

    @Transactional
    public void updateProfile(UUID userId, AuthRequest.ProfileUpdate request) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        user.setNickname(request.getNickname());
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

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.SAME_AS_OLD_PASSWORD);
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

    public void sendVerifyingCode(String email) {
        String code = generateVerifyingCode();
        String content = String.format(
                "안녕하세요, DailyLog입니다.\n\n" +
                "비밀번호 재설정을 위한 인증번호는 다음과 같습니다.\n" +
                "인증번호: [%s]\n\n" +
                "해당 인증번호는 5분간 유효합니다.\n" +
                "본인이 요청하지 않았을 경우, 고객센터로 문의해 주세요.\n\n" +
                "감사합니다.",
                code
        );
        mailService.sendMail(email, "[DailyLog] 비밀번호 재설정 인증번호", content);
        redisService.save("verifyingCode:" + email, code, 5 * 60 * 1000L);
    }

    public AuthResponse.PasswordVerifyResult verifyCode(AuthRequest.PasswordVerify request) {
        String savedCode = redisService.get("verifyingCode:" + request.getEmail());
        if (savedCode == null || !savedCode.equals(request.getVerifyingCode())) {
            throw new BusinessException(ErrorCode.VERIFYING_CODE_INVALID);
        }
        redisService.delete("verifyingCode:" + request.getEmail());

        String resetToken = UUID.randomUUID().toString().replace("-", "");
        redisService.save("resetToken:" + request.getEmail(), resetToken, 5 * 60 * 1000L);

        return AuthResponse.PasswordVerifyResult.builder()
                .resetToken(resetToken)
                .build();
    }

    @Transactional
    public void resetPassword(AuthRequest.PasswordReset request) {
        String savedToken = redisService.get("resetToken:" + request.getEmail());
        if (savedToken == null || !savedToken.equals(request.getResetToken())) {
            throw new BusinessException(ErrorCode.INVALID_RESET_TOKEN);
        }
        redisService.delete("resetToken:" + request.getEmail());

        User user = loadUserPort.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        loadUserPort.updatePassword(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse.NotificationSettings getNotificationSettings(UUID userId) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return AuthResponse.NotificationSettings.builder()
                .notificationsEnabled(Boolean.TRUE.equals(user.getNotificationsEnabled()))
                .notificationTime(user.getNotificationTime() != null ? user.getNotificationTime().toString() : "09:00")
                .timezone(user.getTimezone() != null ? user.getTimezone() : "Asia/Seoul")
                .build();
    }

    @Transactional
    public void updateNotificationSettings(UUID userId, AuthRequest.NotificationSettings request) {
        User user = loadUserPort.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        user.setNotificationsEnabled(request.getNotificationsEnabled());
        user.setNotificationTime(LocalTime.parse(request.getNotificationTime()));
        user.setTimezone(request.getTimezone());

        loadUserPort.updateNotificationSettings(user);
    }

    private String generateVerifyingCode() {
        return String.valueOf(java.util.concurrent.ThreadLocalRandom.current().nextInt(100000, 1000000));
    }
}
