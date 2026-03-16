package com.dailylog.api.domains.auth.adapter.in.web.response;

import com.dailylog.api.global.common.domain.CommonCode;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

public class AuthResponse {

    @Getter @Builder
    public static class Register {
        private UUID userId;
        private String username;
    }

    @Getter @Builder
    public static class Login {
        private String accessToken;
        private String refreshToken;
        private UUID userId;
        private boolean onboardingDone;
    }

    @Getter @Builder
    public static class Profile {
        private UUID userId;
        private String email;
        private String username;
        private String nickname;
        private String name;
        private String gender;
        private String job;
        private String region;
        private List<CommonCode> purposes;
        private List<CommonCode> interests;
    }
}
