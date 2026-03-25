package com.dailylog.api.domains.auth.adapter.in.web.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

public class AuthResponse {

    @Getter @Builder
    public static class Register {
        private String userId;
        private String username;
        private String accessToken;
        private String refreshToken;
        private String nickname;
    }

    @Getter @Builder
    public static class Login {
        private String accessToken;
        private String refreshToken;
        private String userId;
        private String nickname;
        private boolean onboardingDone;
    }

    @Getter @Builder
    public static class Reissue {
        private String accessToken;
        private String refreshToken;
    }

    @Getter @Builder
    public static class Profile {
        private String userId;
        private String email;
        private String username;
        private String nickname;
        private String gender;
        private String birthDate;
        private String job;
        private String region;
        private String createdAt;
        private List<String> purposes;
        private List<String> interests;
    }

    @Getter @Builder
    public static class PasswordVerifyResult {
        private String resetToken;
    }

    @Getter @Builder
    public static class NotificationSettings {
        private boolean notificationsEnabled;
        private String notificationTime;
        private String timezone;
    }
}
