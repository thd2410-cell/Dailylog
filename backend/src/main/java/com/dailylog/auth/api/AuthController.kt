package com.dailylog.auth.api

import com.dailylog.auth.application.AuthService
import com.dailylog.auth.application.ChangePasswordCommand
import com.dailylog.auth.application.LoginCommand
import com.dailylog.auth.application.LoginResult
import com.dailylog.auth.application.OnboardingCommand
import com.dailylog.auth.application.ProfileUpdateCommand
import com.dailylog.auth.application.ProfileView
import com.dailylog.auth.application.RegisterCommand
import com.dailylog.auth.application.RegisterResult
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

data class RegisterReq(
    @field:NotBlank @field:Size(min = 3, max = 30) val username: String,
    @field:NotBlank @field:Size(min = 6) val password: String,
    @field:NotBlank @field:Size(min = 6) val passwordConfirm: String,
    @field:NotBlank val name: String,
    val nickname: String? = null,
    val birthDate: String? = null,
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

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterReq): RegisterRes {
        return authService.register(
            RegisterCommand(
                username = req.username,
                password = req.password,
                passwordConfirm = req.passwordConfirm,
                name = req.name,
                nickname = req.nickname ?: req.name,
                birthDate = req.birthDate,
                gender = req.gender,
                job = req.job,
                region = req.region,
            ),
        ).toRegisterRes()
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginReq): LoginRes {
        return authService.login(LoginCommand(req.username, req.password)).toLoginRes()
    }

    @PostMapping("/logout")
    fun logout(): Map<String, Boolean> = mapOf("ok" to true)

    @DeleteMapping("/account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteAccount() {
        authService.deleteAccount(SecurityUtils.currentUserId())
    }

    @GetMapping("/profile")
    fun getProfile(): ProfileRes {
        return authService.getProfile(SecurityUtils.currentUserId()).toProfileRes()
    }

    @PutMapping("/profile")
    fun updateProfile(@RequestBody req: ProfileUpdateReq): ProfileRes {
        return authService.updateProfile(
            ProfileUpdateCommand(
                userId = SecurityUtils.currentUserId(),
                nickname = req.nickname,
                gender = req.gender,
                name = req.name,
                job = req.job,
                region = req.region,
            ),
        ).toProfileRes()
    }

    @PostMapping("/onboarding")
    fun onboarding(@Valid @RequestBody req: OnboardingReq): ProfileRes {
        return authService.onboarding(
            OnboardingCommand(
                userId = SecurityUtils.currentUserId(),
                purposes = req.purposes,
                interests = req.interests,
            ),
        ).toProfileRes()
    }

    @PutMapping("/change-password")
    fun changePassword(@Valid @RequestBody req: ChangePasswordReq): Map<String, Boolean> {
        return authService.changePassword(
            ChangePasswordCommand(
                userId = SecurityUtils.currentUserId(),
                currentPassword = req.currentPassword,
                newPassword = req.newPassword,
            ),
        )
    }

    private fun ProfileView.toProfileRes(): ProfileRes {
        return ProfileRes(
            userId = userId,
            username = username,
            nickname = nickname,
            name = name,
            gender = gender,
            birthDate = birthDate,
            job = job,
            region = region,
            createdAt = createdAt,
            purposes = purposes,
            interests = interests,
        )
    }

    private fun RegisterResult.toRegisterRes(): RegisterRes {
        return RegisterRes(
            userId = userId,
            token = token,
            nickname = nickname,
        )
    }

    private fun LoginResult.toLoginRes(): LoginRes {
        return LoginRes(
            token = token,
            userId = userId,
            nickname = nickname,
            onboardingDone = onboardingDone,
        )
    }
}

