package com.dailylog.auth.application

import com.dailylog.auth.domain.model.User
import com.dailylog.auth.domain.model.UserInterest
import com.dailylog.auth.domain.model.UserPurpose
import com.dailylog.auth.domain.repository.UserInterestRepository
import com.dailylog.auth.domain.repository.UserPurposeRepository
import com.dailylog.auth.domain.repository.UserRepository
import com.dailylog.infrastructure.security.JwtProvider
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class RegisterCommand(
    val username: String,
    val password: String,
    val passwordConfirm: String,
    val name: String,
    val nickname: String?,
    val birthDate: String?,
    val gender: String,
    val job: String?,
    val region: String?,
)

data class RegisterResult(val userId: String, val token: String, val nickname: String)

data class LoginCommand(val username: String, val password: String)
data class LoginResult(val token: String, val userId: String, val nickname: String, val onboardingDone: Boolean)

data class ProfileView(
    val userId: String,
    val username: String,
    val nickname: String,
    val name: String,
    val gender: String,
    val birthDate: String?,
    val job: String?,
    val region: String?,
    val createdAt: String,
    val purposes: List<String>,
    val interests: List<String>,
)

data class ProfileUpdateCommand(
    val userId: UUID,
    val nickname: String?,
    val gender: String?,
    val name: String?,
    val job: String?,
    val region: String?,
)

data class ChangePasswordCommand(val userId: UUID, val currentPassword: String, val newPassword: String)
data class OnboardingCommand(val userId: UUID, val purposes: List<String>, val interests: List<String>)

@Service
class AuthService(
    private val userRepo: UserRepository,
    private val userInterestRepo: UserInterestRepository,
    private val userPurposeRepo: UserPurposeRepository,
    private val jwt: JwtProvider,
) {
    private val bcrypt = BCryptPasswordEncoder()

    fun register(command: RegisterCommand): RegisterResult {
        if (command.password != command.passwordConfirm) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "passwords_do_not_match")
        }
        if (userRepo.findByUsername(command.username) != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "username_already_exists")
        }

        val user = userRepo.save(
            User(
                username = command.username,
                passwordHash = bcrypt.encode(command.password),
                nickname = command.nickname ?: command.name,
                name = command.name,
                birthDate = command.birthDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                gender = command.gender,
                job = command.job,
                region = command.region,
            ),
        )
        return RegisterResult(user.userId.toString(), jwt.generate(user.userId), user.nickname)
    }

    fun login(command: LoginCommand): LoginResult {
        val user = userRepo.findByUsername(command.username)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        if (!bcrypt.matches(command.password, user.passwordHash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid_credentials")
        }
        if (!user.isActive) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "account_inactive")
        }

        val onboardingDone = userPurposeRepo.findByUserId(user.userId).isNotEmpty() &&
            userInterestRepo.findByUserId(user.userId).isNotEmpty()
        return LoginResult(jwt.generate(user.userId), user.userId.toString(), user.nickname, onboardingDone)
    }

    fun deleteAccount(userId: UUID) {
        val user = getUser(userId)
        user.isActive = false
        userRepo.save(user)
    }

    fun getProfile(userId: UUID): ProfileView = getUser(userId).toProfileView()

    fun updateProfile(command: ProfileUpdateCommand): ProfileView {
        val user = getUser(command.userId)
        command.nickname?.let { user.nickname = it }
        command.gender?.let { user.gender = it }
        command.name?.let { user.name = it }
        command.job?.let { user.job = it }
        command.region?.let { user.region = it }
        user.updatedAt = OffsetDateTime.now()
        return userRepo.save(user).toProfileView()
    }

    fun onboarding(command: OnboardingCommand): ProfileView {
        val user = getUser(command.userId)
        if (command.purposes.isEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "purposes_required")
        }
        userPurposeRepo.deleteByUserId(command.userId)
        userInterestRepo.deleteByUserId(command.userId)
        command.purposes.forEach { userPurposeRepo.save(UserPurpose(userId = command.userId, codeId = it)) }
        command.interests.forEach { userInterestRepo.save(UserInterest(userId = command.userId, codeId = it)) }
        return user.toProfileView()
    }

    fun changePassword(command: ChangePasswordCommand): Map<String, Boolean> {
        val user = getUser(command.userId)
        if (!bcrypt.matches(command.currentPassword, user.passwordHash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "wrong_current_password")
        }
        user.passwordHash = bcrypt.encode(command.newPassword)
        user.updatedAt = OffsetDateTime.now()
        userRepo.save(user)
        return mapOf("ok" to true)
    }

    private fun getUser(userId: UUID): User =
        userRepo.findById(userId).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "user_not_found") }

    private fun User.toProfileView(): ProfileView {
        val purposes = userPurposeRepo.findByUserId(userId).map { it.codeId }
        val interests = userInterestRepo.findByUserId(userId).map { it.codeId }
        return ProfileView(
            userId = userId.toString(),
            username = username,
            nickname = nickname,
            name = name,
            gender = gender,
            birthDate = birthDate?.toString(),
            job = job,
            region = region,
            createdAt = createdAt.toString(),
            purposes = purposes,
            interests = interests,
        )
    }
}

