package com.dailylog.global.config;
import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.dailylog.domain.auth.service.CustomUserDetailsService;
import com.dailylog.global.error.BusinessException;
import com.dailylog.global.error.ErrorCode;
import com.dailylog.global.util.JwtProvider;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * JWT 인증 중 예외가 발생하면 필터는 예외를
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final CustomUserDetailsService userDetailsService;
    private final AntPathMatcher pathMatcher;
    // JWT 검증 패스 URL 리스트
    private static final List<String> PERMIT_URLS = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            // Spring Boot Actuator가 제공하는 애플리케이션 헬스 체크 엔드포인트
            "/health",
            // SpringDoc OpenAPI(Swagger) API 문서 엔드포인트
            "/swagger-ui/**",
            "/v3/api-docs/**");

    public JwtAuthenticationFilter(JwtProvider jwtProvider, CustomUserDetailsService userDetailsService,
            AntPathMatcher pathMatcher) {
        this.jwtProvider = jwtProvider;
        this.userDetailsService = userDetailsService;
        this.pathMatcher = pathMatcher;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (shouldFilter(request)) {
                String token = resolveToken(request);

                if (token != null && jwtProvider.validateToken(token)) {
                    String email = jwtProvider.getSubject(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                    /**
                     * UsernamePasswordAuthenticationToken의 생성자는 principal, credential, authorities를
                     * 인자로 받는다.
                     * JWT를 사용하는 경우 JWT로 이미 인증이 완료되었기 때문에 굳이 authentication에 비밀번호를 넣지 않는 것이 좋다.
                     * 비밀번호를 넣으면 메모리에 계속 사용자의 비밀번호를 들고 있어서 메모리에서 탈취 당할 위험이 있기 때문.
                     */
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("인증 성공. 사용자: {}, URL: {}", email, request.getRequestURI());
                } else {
                    log.debug("유효한 JWT가 없음. URI: {}", request.getRequestURI());
                }
            }

        } catch (BusinessException e) {
            log.error("JWT 인증 실패: {} - {}", e.getErrorCode().getCode(), e.getMessage());
            request.setAttribute("exception", e);
            SecurityContextHolder.clearContext();
        } catch (Exception e) {
            log.error("JWT 필터 처리 중 알 수 없는 예외 발생", e);
            request.setAttribute("exception",
                    new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, e.getMessage()));
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    // 필터링 해야하면 true, 필터링 필요 없으면 false 반환
    protected boolean shouldFilter(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // Http OPTIONS 메소드는 필터링 없이 통과
        if ("OPTIONS".equals(method)) {
            return false;
        }

        return !isExcludedURL(requestURI);
    }

    // 매개변수로 들어온 URL이 PERMIT_URLS에 존재하는 URL인지 Spring의 AntPathMatcher로 검사
    protected boolean isExcludedURL(String requestURI) {
        return PERMIT_URLS.stream()
                .anyMatch((pattern -> pathMatcher.match(pattern, requestURI)));
    }

    // request 헤더에서 JWT 토큰을 추출
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        // 반드시 Bearer뒤에 공백 한 칸 있어야함.
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }

}
