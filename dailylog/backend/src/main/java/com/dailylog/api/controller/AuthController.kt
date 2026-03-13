package com.dailylog.api.controller

import com.dailylog.domain.model.User
import com.dailylog.domain.model.UserInterest
import com.dailylog.domain.model.UserPurpose
import com.dailylog.domain.repository.*
import com.dailylog.infrastructure.security.JwtProvider
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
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

// ── DTOs ──────────────────────────────────────────────────────────────────────

data class RegisterReq(
    @field:NotBlank @field:Size(min = 3, max = 30) val username: String,
    @field:NotBlank @field:Size(min = 6) val password: String,
    @field:NotBlank @field:Size(min = 6) val passwordConfirm: String,
    @field:NotBlank val name: String,
    val nickname: String? = null,
    val birthDate: String? = null,   // "YYYY-MM-DD"
    val gender: String = "OTHER",
    val job: String? = null,
    val region: String? = null,
)
data class RegisterRes(val userId: String, val token: String, val nickname: String)

data class LoginReq(
    @field:NotBlank val username: String,
    @field:NotBlank val password: String,
)
data class LoginRes(
    val token: String,
    val userId: String,
    val nickname: String,
    val onboardingDone: Boolean = false,
)

data class ProfileRes(
    val userId: String,
    val username: String,
    val nickname: String,
    val name: String,
    val gender: String,
    val birthDate: String?,
    val job: String?,
    val region: String?,
    val createdAt: String,
    val purposes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
)

data class ProfileUpdateReq(
    val nickname: String? = null,
    val gender: String? = null,
    val name: String? = null,
    val job: String? = null,
    val region: String? = null,
)

data class ChangePasswordReq(
    @field:NotBlank val currentPassword: String,
    @field:NotBlank @field:Size(min = 6) val newPassword: String,
)

data class OnboardingReq(
    val purposes: List<String>,
    val interests: List<String>,
)

// ── Controller ────────────────────────────────────────────────────────────────

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userRepo: UserRepository,
    private val userInterestRepo: UserInterestRepository,
    private val userPurposeRepo: UserPurposeRepository,
    private val jwt: JwtProvider,
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterReq): RegisterRes {
        if (req.password != req.passwordConfirm)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "passwords_do_not_match")
        if (userRepo.findByUsername(req.username) != null)
            throw ResponseStatusException(HttpStatus.CONFLICT, "username_already_exists")

        val user = userRepo.save(User(
            username     = req.username,
            passwordHash = bcrypt.encode(req.password),
            nickname     = req.nickname ?: req.name,
            name         = req.name,
            birthDate    = req.birthDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            gender       = req.gender,
            job          = req.job,
            region       = req.region,
        ))
        val token = jwt.generate(user.userId)
        return RegisterRes(user.userId.toString(), token, user.nickname)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginReq): LoginRes {
        val user = userRepo.findByUsername(req.username)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        if (!bcrypt.matches(req.password, user.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        if (!user.isActive)
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "account_inactive")

        val token = jwt.generate(user.userId)
        val onboardingDone = userPurposeRepo.findByUserId(user.userId).isNotEmpty()
                          && userInterestRepo.findByUserId(user.userId).isNotEmpty()
        return LoginRes(token, user.userId.toString(), user.nickname, onboardingDone)
    }

    @PostMapping("/logout")
    fun logout(): Map<String, Boolean> = mapOf("ok" to true)

    @DeleteMapping("/account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAccount() {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        user.isActive = false
        userRepo.save(user)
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
        req.gender?.let { user.gender = it }
        req.name?.let { user.name = it }
        req.job?.let { user.job = it }
        req.region?.let { user.region = it }
        user.updatedAt = OffsetDateTime.now()
        return userRepo.save(user).toProfileRes()
    }

    @PostMapping("/onboarding")
    fun onboarding(@Valid @RequestBody req: OnboardingReq): ProfileRes {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        if (req.purposes.isEmpty())
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "purposes_required")
        userPurposeRepo.deleteByUserId(userId)
        userInterestRepo.deleteByUserId(userId)
        req.purposes.forEach { userPurposeRepo.save(UserPurpose(userId = userId, codeId = it)) }
        req.interests.forEach { userInterestRepo.save(UserInterest(userId = userId, codeId = it)) }
        return user.toProfileRes()
    }

    @PutMapping("/change-password")
    fun changePassword(@Valid @RequestBody req: ChangePasswordReq): Map<String, Boolean> {
        val userId = SecurityUtils.currentUserId()
        val user = userRepo.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }
        if (!bcrypt.matches(req.currentPassword, user.passwordHash))
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "wrong_current_password")
        user.passwordHash = bcrypt.encode(req.newPassword)
        user.updatedAt = OffsetDateTime.now()
        userRepo.save(user)
        return mapOf("ok" to true)
    }

    private fun User.toProfileRes(): ProfileRes {
        val purposes  = userPurposeRepo.findByUserId(userId).map { it.codeId }
        val interests = userInterestRepo.findByUserId(userId).map { it.codeId }
        return ProfileRes(
            userId    = userId.toString(),
            username  = username,
            nickname  = nickname,
            name      = name,
            gender    = gender,
            birthDate = birthDate?.toString(),
            job       = job,
            region    = region,
            createdAt = createdAt.toString(),
            purposes  = purposes,
            interests = interests,
        )
    }
}
