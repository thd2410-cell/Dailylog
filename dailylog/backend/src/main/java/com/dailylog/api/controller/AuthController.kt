package com.dailylog.api.controller

import com.dailylog.domain.model.FcmToken
import com.dailylog.domain.model.PasswordResetToken
import com.dailylog.domain.model.User
import com.dailylog.domain.model.UserSettings
import com.dailylog.domain.repository.*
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
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

private val bcrypt = BCryptPasswordEncoder()

// ── Request/Response DTOs ─────────────────────────────────────────────────────

data class RegisterReq(
    @field:NotBlank @field:Size(min = 3, max = 50) val username: String,
    @field:NotBlank @field:Size(min = 6) val password: String,
    @field:NotBlank @field:Size(min = 6) val passwordConfirm: String,
    @field:NotBlank val name: String,
    @field:Email @field:NotBlank val email: String,
    val birthday: String? = null,   // ISO date "YYYY-MM-DD"
    val gender: String? = null,
    val job: String? = null,
    val region: String? = null,
    @field:NotBlank val ageGroup: String,
    val locale: String = "ko-KR",
    val privacyConsented: Boolean = false,
    // 하위 호환 nickname (없으면 name 사용)
    val nickname: String? = null,
)
data class RegisterRes(val userId: String, val token: String, val email: String, val nickname: String)

data class LoginReq(
    @field:NotBlank val username: String,   // username 또는 email 허용
    @field:NotBlank val password: String,
)
data class LoginRes(
    val token: String,
    val userId: String,
    val email: String,
    val nickname: String,
    val ageGroup: String,
    val onboardingDone: Boolean = false,
)

data class ProfileRes(
    val userId: String,
    val email: String?,
    val nickname: String?,
    val username: String?,
    val name: String?,
    val ageGroup: String,
    val gender: String?,
    val locale: String,
    val birthday: String?,
    val job: String?,
    val region: String?,
    val createdAt: String,
    val onboardingDone: Boolean = false,
    val purposes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
)

data class ProfileUpdateReq(
    val nickname: String? = null,
    val ageGroup: String? = null,
    val gender: String? = null,
    val locale: String? = null,
    val name: String? = null,
    val job: String? = null,
    val region: String? = null,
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

// us-f-003: 온보딩
data class OnboardingReq(
    val purposes: List<String>,
    val interests: List<String>,
)

// us-f-005: FCM 토큰
data class FcmTokenReq(
    @field:NotBlank val token: String,
    val deviceId: String? = null,
)

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userRepo: UserRepository,
    private val settingsRepo: UserSettingsRepository,
    private val tokenRepo: PasswordResetTokenRepository,
    private val fcmTokenRepo: FcmTokenRepository,
    private val jwt: JwtProvider,
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterReq): RegisterRes {
        if (req.password != req.passwordConfirm)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "passwords_do_not_match")
        if (!req.privacyConsented)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "privacy_consent_required")
        if (userRepo.findByEmail(req.email) != null)
            throw ResponseStatusException(HttpStatus.CONFLICT, "email_already_exists")
        if (userRepo.findByUsername(req.username) != null)
            throw ResponseStatusException(HttpStatus.CONFLICT, "username_already_exists")

        val displayName = req.nickname ?: req.name
        val user = userRepo.save(User(
            username         = req.username,
            name             = req.name,
            ageGroup         = req.ageGroup,
            gender           = req.gender,
            locale           = req.locale,
            email            = req.email,
            passwordHash     = bcrypt.encode(req.password),
            nickname         = displayName,
            birthday         = req.birthday?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            job              = req.job,
            region           = req.region,
            privacyConsented = req.privacyConsented,
        ))
        settingsRepo.save(UserSettings(userId = user.userId))
        val token = jwt.generate(user.userId, user.ageGroup)
        return RegisterRes(user.userId.toString(), token, user.email!!, user.nickname ?: user.name ?: "")
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginReq): LoginRes {
        // username 또는 email 로그인 지원
        val user = userRepo.findByUsername(req.username)
            ?: userRepo.findByEmail(req.username)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        if (user.passwordHash == null || !bcrypt.matches(req.password, user.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        val token = jwt.generate(user.userId, user.ageGroup)
        return LoginRes(token, user.userId.toString(), user.email ?: "", user.nickname ?: "", user.ageGroup, user.onboardingDone)
    }

    // us-f-007: 로그아웃 (FCM 토큰 무효화)
    @PostMapping("/logout")
    fun logout(@RequestBody(required = false) req: Map<String, String>?): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        val fcmToken = req?.get("fcmToken")
        if (!fcmToken.isNullOrBlank()) {
            fcmTokenRepo.findByToken(fcmToken)?.let {
                it.isActive = false
                it.updatedAt = OffsetDateTime.now()
                fcmTokenRepo.save(it)
            }
        } else {
            fcmTokenRepo.findByUserIdAndIsActiveTrue(userId).forEach {
                it.isActive = false
                it.updatedAt = OffsetDateTime.now()
                fcmTokenRepo.save(it)
            }
        }
        return mapOf("ok" to true)
    }

    // us-f-008: 회원 탈퇴
    @DeleteMapping("/account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAccount() {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        userRepo.delete(user)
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
        req.name?.let { user.name = it }
        req.job?.let { user.job = it }
        req.region?.let { user.region = it }
        return userRepo.save(user).toProfileRes()
    }

    // us-f-003: 온보딩 저장
    @PostMapping("/onboarding")
    fun onboarding(@Valid @RequestBody req: OnboardingReq): ProfileRes {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        if (req.purposes.isEmpty())
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "purposes_required")
        user.purposes = req.purposes.toTypedArray()
        user.interests = req.interests.toTypedArray()
        user.onboardingDone = true
        return userRepo.save(user).toProfileRes()
    }

    // us-f-005: FCM 토큰 등록
    @PostMapping("/fcm-token")
    @ResponseStatus(HttpStatus.CREATED)
    fun registerFcmToken(@Valid @RequestBody req: FcmTokenReq): Map<String, String> {
        val userId = SecurityUtils.currentUserId()
        val existing = fcmTokenRepo.findByToken(req.token)
        if (existing != null) {
            existing.isActive = true
            existing.updatedAt = OffsetDateTime.now()
            fcmTokenRepo.save(existing)
        } else {
            fcmTokenRepo.save(FcmToken(userId = userId, token = req.token, deviceId = req.deviceId))
        }
        return mapOf("status" to "registered")
    }

    // us-f-005: FCM 토큰 삭제
    @DeleteMapping("/fcm-token")
    fun deactivateFcmToken(@RequestBody req: FcmTokenReq): Map<String, Boolean> {
        fcmTokenRepo.findByToken(req.token)?.let {
            it.isActive = false
            it.updatedAt = OffsetDateTime.now()
            fcmTokenRepo.save(it)
        }
        return mapOf("ok" to true)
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
        userId        = userId.toString(),
        email         = email,
        nickname      = nickname,
        username      = username,
        name          = name,
        ageGroup      = ageGroup,
        gender        = gender,
        locale        = locale,
        birthday      = birthday?.toString(),
        job           = job,
        region        = region,
        createdAt     = createdAt.toString(),
        onboardingDone = onboardingDone,
        purposes      = purposes.toList(),
        interests     = interests.toList(),
    )
}
