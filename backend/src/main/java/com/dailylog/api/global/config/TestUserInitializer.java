package com.dailylog.api.global.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 테스트 계정(username=t, password=t)의 비밀번호 해시를 서버 시작 시 자동 갱신.
 * V13 마이그레이션에서 생성된 유저의 password_hash를 실제 BCrypt 해시로 업데이트.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TestUserInitializer implements ApplicationRunner {

    private static final String TEST_USER_ID = "00000000-0000-0000-0000-000000000099";
    private static final String TEST_PASSWORD = "t";

    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        String encoded = passwordEncoder.encode(TEST_PASSWORD);
        int updated = jdbcTemplate.update(
                "UPDATE users SET password_hash = ? WHERE user_id = ?::uuid",
                encoded, TEST_USER_ID
        );
        if (updated > 0) {
            log.info("테스트 계정 비밀번호 초기화 완료 (username=t, password=t)");
        }
    }
}
