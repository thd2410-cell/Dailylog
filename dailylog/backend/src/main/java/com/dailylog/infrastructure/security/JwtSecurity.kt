package com.dailylog.infrastructure.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

// ── JwtProvider ───────────────────────────────────────────────────────────────
@Component
class JwtProvider(
    @Value("\${jwt.secret}") secret: String,
    @Value("\${jwt.expiry-ms}") private val expiryMs: Long,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    fun generate(userId: UUID, ageGroup: String): String =
        Jwts.builder()
            .subject(userId.toString())
            .claim("age_group", ageGroup)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiryMs))
            .signWith(key)
            .compact()

    fun parse(token: String): Claims =
        Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload

    fun getUserId(token: String): UUID = UUID.fromString(parse(token).subject)
    fun getAgeGroup(token: String): String = parse(token)["age_group"] as String
}

// ── JwtFilter ────────────────────────────────────────────────────────────────
@Component
class JwtAuthFilter(private val jwtProvider: JwtProvider) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        chain: FilterChain,
    ) {
        val header = request.getHeader("Authorization")
        if (header != null && header.startsWith("Bearer ")) {
            try {
                val token  = header.removePrefix("Bearer ")
                val claims = jwtProvider.parse(token)
                val auth   = UsernamePasswordAuthenticationToken(
                    claims.subject, null,
                    listOf(SimpleGrantedAuthority("ROLE_USER"))
                )
                auth.details = mapOf("age_group" to (claims["age_group"] ?: "unknown"))
                SecurityContextHolder.getContext().authentication = auth
            } catch (e: Exception) {
                response.status = HttpStatus.UNAUTHORIZED.value()
                response.writer.write("""{"error":"invalid_token"}""")
                return
            }
        }
        chain.doFilter(request, response)
    }
}

// ── SecurityConfig ────────────────────────────────────────────────────────────
@Configuration
@EnableWebSecurity
class SecurityConfig(private val jwtAuthFilter: JwtAuthFilter) {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers(
                    "/auth/**",
                    "/actuator/health",
                    "/actuator/prometheus",
                ).permitAll()
                it.anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }
}

// ── SecurityUtils ─────────────────────────────────────────────────────────────
object SecurityUtils {
    fun currentUserId(): UUID =
        UUID.fromString(
            SecurityContextHolder.getContext().authentication?.name
                ?: throw IllegalStateException("No authenticated user")
        )

    fun currentAgeGroup(): String {
        val details = SecurityContextHolder.getContext().authentication?.details
        return (details as? Map<*, *>)?.get("age_group") as? String ?: "unknown"
    }
}
