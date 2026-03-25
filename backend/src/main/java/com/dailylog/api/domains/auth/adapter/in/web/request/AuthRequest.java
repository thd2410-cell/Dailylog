package com.dailylog.api.domains.auth.adapter.in.web.request;

import lombok.Getter;
import lombok.Setter;

public class AuthRequest {

    @Getter @Setter
    public static class Register {
        private String email;
        private String username;
        private String password;
        private String nickname;
        private String birthDate;
        private String gender;
        private String job;
        private String region;
    }

    @Getter @Setter
    public static class Login {
        private String username;
        private String password;
    }

    @Getter @Setter
    public static class ProfileUpdate {
        private String nickname;
        private String gender;
        private String job;
        private String region;
    }

    @Getter @Setter
    public static class ChangePassword {
        private String currentPassword;
        private String newPassword;
    }

    @Getter @Setter
    public static class Onboarding {
        private java.util.List<String> purposeCodeIds;
        private java.util.List<String> interestCodeIds;
    }

    @Getter @Setter
    public static class Reissue {
        private String refreshToken;
    }

    @Getter @Setter
    public static class PasswordResetRequest {
        private String email;
    }

    @Getter @Setter
    public static class PasswordVerify {
        private String email;
        private String verifyingCode;
    }

    @Getter @Setter
    public static class PasswordReset {
        private String email;
        private String resetToken;
        private String newPassword;
    }

    @Getter @Setter
    public static class NotificationSettings {
        private Boolean notificationsEnabled;
        private String notificationTime;
        private String timezone;
    }
}

