package com.dailylog.api.controller

import com.dailylog.domain.model.PasswordResetToken
import com.dailylog.domain.model.User
import com.dailylog.domain.model.UserSettings
import com.dailylog.domain.repository.PasswordResetTokenRepository
import com.dailylog.domain.repository.UserRepository
import com.dailylog.domain.repository.UserSettingsRepository
import com.dailylog.infrastructure.security.JwtProvider
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.OffsetDateTime
import java.util.UUID

private val bcrypt = BCryptPasswordEncoder()

// ── Request/Response DTOs ─────────────────────────────────────────────────────

data class RegisterReq(
    @field:Email @field:NotBlank val email: String,
    @field:NotBlank @field:Size(min = 6) val password: String,
    @field:NotBlank val nickname: String,
    @field:NotBlank val ageGroup: String,
    val gender: String? = null,
    val locale: String = "ko-KR",
)
data class RegisterRes(val userId: String, val token: String, val email: String, val nickname: String)

data class LoginReq(
    @field:NotBlank val email: String,
    @field:NotBlank val password: String,
)
data class LoginRes(val token: String, val userId: String, val email: String, val nickname: String, val ageGroup: String)

data class ProfileRes(
    val userId: String,
    val email: String?,
    val nickname: String?,
    val ageGroup: String,
    val gender: String?,
    val locale: String,
    val createdAt: String,
)

data class ProfileUpdateReq(
    val nickname: String? = null,
    val ageGroup: String? = null,
    val gender: String? = null,
    val locale: String? = null,
)

data class ChangePasswordReq(
    @field:NotBlank val currentPassword: String,
    @field:NotBlank @field:Size(min = 6) val newPassword: String,
)

data class ForgotPasswordReq(@field:NotBlank val email: String)
data class ForgotPasswordRes(val message: String, val resetToken: String? = null)

data class ResetPasswordReq(
    @field:NotBlank val token: String,
    @field:NotBlank @field:Size(min = 6) val newPassword: String,
)

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userRepo: UserRepository,
    private val settingsRepo: UserSettingsRepository,
    private val tokenRepo: PasswordResetTokenRepository,
    private val jwt: JwtProvider,
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterReq): RegisterRes {
        if (userRepo.findByEmail(req.email) != null)
            throw ResponseStatusException(HttpStatus.CONFLICT, "email_already_exists")
        val user = userRepo.save(User(
            ageGroup     = req.ageGroup,
            gender       = req.gender,
            locale       = req.locale,
            email        = req.email,
            passwordHash = bcrypt.encode(req.password),
            nickname     = req.nickname,
        ))
        settingsRepo.save(UserSettings(userId = user.userId))
        val token = jwt.generate(user.userId, user.ageGroup)
        return RegisterRes(user.userId.toString(), token, user.email!!, user.nickname!!)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginReq): LoginRes {
        val user = userRepo.findByEmail(req.email)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        if (user.passwordHash == null || !bcrypt.matches(req.password, user.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        val token = jwt.generate(user.userId, user.ageGroup)
        return LoginRes(token, user.userId.toString(), user.email ?: "", user.nickname ?: "", user.ageGroup)
    }

    @GetMapping("/profile")
    fun getProfile(): ProfileRes {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        return user.toProfileRes()
    }

    @PutMapping("/profile")
    fun updateProfile(@RequestBody req: ProfileUpdateReq): ProfileRes {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        req.nickname?.let { user.nickname = it }
        req.ageGroup?.let { user.ageGroup = it }
        req.gender?.let { user.gender = it }
        req.locale?.let { user.locale = it }
        return userRepo.save(user).toProfileRes()
    }

    @PutMapping("/change-password")
    fun changePassword(@Valid @RequestBody req: ChangePasswordReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        if (user.passwordHash == null || !bcrypt.matches(req.currentPassword, user.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "wrong_current_password")
        user.passwordHash = bcrypt.encode(req.newPassword)
        userRepo.save(user)
        return mapOf("ok" to true)
    }

    @PostMapping("/forgot-password")
    fun forgotPassword(@Valid @RequestBody req: ForgotPasswordReq): ForgotPasswordRes {
        val user = userRepo.findByEmail(req.email)
            ?: return ForgotPasswordRes("이메일이 등록되어 있지 않습니다.")
        val resetToken = UUID.randomUUID().toString().replace("-", "")
        tokenRepo.save(PasswordResetToken(
            token     = resetToken,
            userId    = user.userId,
            expiresAt = OffsetDateTime.now().plusMinutes(30),
        ))
        // 실제 서비스에서는 이메일로 발송. 개발 환경에서는 응답에 포함.
        return ForgotPasswordRes("비밀번호 재설정 코드가 발송되었습니다.", resetToken)
    }

    @PostMapping("/reset-password")
    fun resetPassword(@Valid @RequestBody req: ResetPasswordReq): Map<String, Boolean> {
        val tokenEntity = tokenRepo.findById(req.token)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid_token") }
        if (tokenEntity.used)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "token_already_used")
        if (tokenEntity.expiresAt.isBefore(OffsetDateTime.now()))
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "token_expired")
        val user = userRepo.findById(tokenEntity.userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        user.passwordHash = bcrypt.encode(req.newPassword)
        userRepo.save(user)
        tokenEntity.used = true
        tokenRepo.save(tokenEntity)
        return mapOf("ok" to true)
    }

    private fun User.toProfileRes() = ProfileRes(
        userId    = userId.toString(),
        email     = email,
        nickname  = nickname,
        ageGroup  = ageGroup,
        gender    = gender,
        locale    = locale,
        createdAt = createdAt.toString(),
    )
}
