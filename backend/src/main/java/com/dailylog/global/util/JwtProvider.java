package com.dailylog.global.util;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.dailylog.domain.auth.model.CustomUserDetails;
import com.dailylog.domain.user.model.User;
import com.dailylog.global.error.BusinessException;
import com.dailylog.global.error.ErrorCode;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import lombok.extern.slf4j.Slf4j;
import java.util.*;

@Slf4j
@Component
public class JwtProvider {
    private final SecretKey key;
    private final long accessTokenValidityMilliseconds;
    private final long refreshTokenValidityMilliseconds;

    // 생성자
    public JwtProvider(
            @Value("${jwt.secret}") String secretKey,
            @Value("${jwt.access-token-validity}") String accessTokenValidityMilliseconds,
            @Value("${jwt.refresh-token-validity}") String refreshTokenValidityMilliseconds) {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidityMilliseconds = Long.parseLong(accessTokenValidityMilliseconds);
        this.refreshTokenValidityMilliseconds = Long.parseLong(refreshTokenValidityMilliseconds);

    }

    /*
     * access token 생성
     */
    public String createAccessToken(Authentication authentication) {
        return createToken(authentication, accessTokenValidityMilliseconds);
    }

    /**
     * refresh token 생성
     */
    public String createRefreshToken(Authentication authentication) {
        return createToken(authentication, refreshTokenValidityMilliseconds);
    }

    /**
     * JWT 생성
     */
    public String createToken(Authentication authentication, long expirationTime) {
        try {
            CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = customUserDetails.getUser();
            Collection<? extends GrantedAuthority> auth = authentication.getAuthorities();
            String authorities = auth.stream()
                    .map(a -> a.getAuthority())
                    .collect(Collectors.joining(","));
            Date now = new Date();
            Date expiration = new Date(now.getTime() + expirationTime);

            return Jwts.builder()
                    .subject(user.getEmail()) // 사용자 이메일(고유식별정보)
                    .claim("authorities", authorities)
                    .claim("userName", user.getEmail()) // 사용자 실명
                    .claim("birthDate", user.getBirthDate()) // Oauth 구분자
                    .issuedAt(now)
                    .expiration(expiration)
                    .signWith(key)
                    .compact();
        } catch (BusinessException e) {
            log.error("JWT 토큰 생성 실패", e);
            throw new BusinessException(ErrorCode.JWT_TOKEN_CREATION_FAILED);
        }
    }

    /**
     * JWT 유효성 검증
     * 
     * @param token
     * @return true: 유효한 토큰, false: 유효하지 않은 토큰
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException | io.jsonwebtoken.MalformedJwtException e) {
            log.debug("잘못된 JWT 서명: {}", e.getMessage());
            return false;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.debug("만료된 JWT 토큰: {}", e.getMessage());
            return false;
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            log.debug("지원되지 않는 JWT: {}", e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            log.debug("잘못된 JWT 토큰: {}", e.getMessage());
            return false;
        }
    }

    // ================= Claim 추출 ================= //
    private Claims getClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("JWT Claims 추출 실패", e);
            throw new BusinessException(ErrorCode.JWT_TOKEN_INVALID);
        }
    }

    // 사용자의 고유식별정보 추출
    public String getSubject(String token) {
        return getClaims(token).getSubject();
    }

    // 사용자의 실명 추출
    public String getName(String token) {
        return getClaims(token).get("userName", String.class);
    }

    // 사용자의 OAuth 제공자 추출. OAtuh가 아니면 local
    public String getProvider(String token) {
        return getClaims(token).get("provider", String.class);
    }

    // JWT의 만료 시간 추출
    public Date getExpiration(String token) {
        return getClaims(token).getExpiration();
    }

}
