package com.dailylog.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.dailylog.data.remote.dto.RegisterReq
import com.dailylog.ui.screens.ForgotPasswordScreen as CustomForgotPasswordLayout
import com.dailylog.ui.screens.LoginScreen as CustomLoginLayout
import com.dailylog.ui.screens.SignupCompleteScreen
import com.dailylog.ui.screens.SignupStep1Screen
import com.dailylog.ui.screens.SignupStep2Screen
import com.dailylog.ui.screens.SignupStep3Screen
import com.dailylog.ui.screens.SignupStep4Screen
import com.dailylog.ui.screens.SignupStep5Screen
import com.dailylog.ui.screens.SignupStep6Screen

@Composable
fun CustomLoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val statusMessage = (state as? AuthUiState.Error)?.msg.orEmpty()

    CustomLoginLayout(
        idValue = username,
        passwordValue = password,
        isLoading = state is AuthUiState.Loading,
        statusMessage = statusMessage,
        onIdChange = { username = it },
        onPasswordChange = { password = it },
        onLogin = { onLogin(username.trim(), password) },
        onGoSignup = onRegister,
        onForgotPassword = onForgotPassword,
    )
}

@Composable
fun CustomForgotPasswordScreen(
    state: AuthUiState,
    onSubmit: (String, (String, String?) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var statusMessage by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state !is AuthUiState.Error) return@LaunchedEffect
        statusMessage = state.msg
    }

    CustomForgotPasswordLayout(
        emailValue = email,
        isLoading = state is AuthUiState.Loading,
        statusMessage = statusMessage,
        onEmailChange = {
            email = it
            if (statusMessage.isNotBlank()) statusMessage = ""
        },
        onSubmit = {
            onSubmit(email.trim()) { message, _ ->
                statusMessage = message
            }
        },
        onBack = onBack,
    )
}

@Composable
fun CustomRegisterScreen(
    state: AuthUiState,
    onRegister: (RegisterReq, String) -> Unit,
    onBack: () -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(0) }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordConfirm by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("") }
    var job by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf("") }
    var purpose by rememberSaveable { mutableStateOf("") }
    var interests by rememberSaveable { mutableStateOf(listOf<String>()) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(false) }
    var notificationMeridiem by rememberSaveable { mutableStateOf("오전") }
    var notificationHour by rememberSaveable { mutableStateOf(9) }
    var notificationMinute by rememberSaveable { mutableStateOf(30) }
    var consentChecked by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf("") }

    val remoteError = (state as? AuthUiState.Error)?.msg.orEmpty()
    val statusMessage = localError.ifBlank { remoteError }

    fun clearError() {
        if (localError.isNotBlank()) localError = ""
    }

    when (step) {
        0 -> SignupStep1Screen(
            idValue = username,
            passwordValue = password,
            passwordConfirmValue = passwordConfirm,
            nameValue = name,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onIdChange = { username = it; clearError() },
            onPasswordChange = { password = it; clearError() },
            onPasswordConfirmChange = { passwordConfirm = it; clearError() },
            onNameChange = { name = it; clearError() },
            onPrev = onBack,
            onNext = {
                localError = when {
                    username.isBlank() || password.isBlank() || passwordConfirm.isBlank() || name.isBlank() -> "모든 항목을 입력해 주세요."
                    username.length < 3 -> "아이디는 3자 이상이어야 합니다."
                    password.length < 6 -> "비밀번호는 6자 이상이어야 합니다."
                    password != passwordConfirm -> "비밀번호 확인이 일치하지 않습니다."
                    else -> ""
                }
                if (localError.isBlank()) step = 1
            },
        )

        1 -> SignupStep2Screen(
            nameValue = email,
            birthDateValue = birthDate,
            gender = gender,
            jobValue = job,
            regionValue = region,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onNameChange = { email = it; clearError() },
            onBirthDateChange = { birthDate = it; clearError() },
            onGenderChange = { gender = it; clearError() },
            onJobChange = { job = it; clearError() },
            onRegionChange = { region = it; clearError() },
            onPrev = { step = 0 },
            onNext = {
                localError = when {
                    email.isBlank() -> "이메일을 입력해주세요."
                    birthDate.isBlank() -> "생년월일을 입력해주세요."
                    gender.isBlank() -> "성별을 선택해주세요."
                    else -> ""
                }
                if (localError.isBlank()) step = 2
            },
        )

        2 -> SignupStep3Screen(
            selectedOption = purpose,
            onOptionChange = { purpose = it; clearError() },
            isLoading = state is AuthUiState.Loading,
            onPrev = { step = 1 },
            onNext = {
                localError = if (purpose.isBlank()) "목적을 선택해주세요." else ""
                if (localError.isBlank()) step = 3
            },
        )

        3 -> SignupStep4Screen(
            selectedInterests = interests,
            onToggleInterest = { interest ->
                interests = when {
                    interest in interests -> interests - interest
                    interests.size >= 5 -> interests
                    else -> interests + interest
                }
                clearError()
            },
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onPrev = { step = 2 },
            onNext = {
                localError = when {
                    interests.size < 3 -> "관심사는 최소 3개 선택해주세요."
                    interests.size > 5 -> "관심사는 최대 5개까지 선택할 수 있습니다."
                    else -> ""
                }
                if (localError.isBlank()) step = 4
            },
        )

        4 -> SignupStep5Screen(
            notificationsEnabled = notificationsEnabled,
            meridiem = notificationMeridiem,
            hour = notificationHour,
            minute = notificationMinute,
            onNotificationToggle = { notificationsEnabled = !notificationsEnabled },
            onMeridiemChange = { notificationMeridiem = it; clearError() },
            onHourChange = { notificationHour = it; clearError() },
            onMinuteChange = { notificationMinute = it; clearError() },
            onPrev = { step = 3 },
            onNext = { if (localError.isBlank()) step = 5 },
        )

        5 -> SignupStep6Screen(
            consentChecked = consentChecked,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onConsentToggle = {
                consentChecked = !consentChecked
                clearError()
            },
            onPrev = { step = 4 },
            onNext = {
                localError = if (!consentChecked) "개인정보 수집 동의가 필요합니다." else ""
                if (localError.isBlank()) step = 6
            },
        )

        else -> SignupCompleteScreen(
            isLoading = state is AuthUiState.Loading,
            onPrev = { step = 5 },
            onComplete = {
                if (localError.isBlank()) {
                    onRegister(
                        RegisterReq(
                            username = username.trim(),
                            password = password,
                            passwordConfirm = passwordConfirm,
                            name = name.trim(),
                            nickname = name.trim(),
                            birthDate = birthDate.trim().ifBlank { null },
                            gender = when (gender) {
                                "남" -> "MALE"
                                "여" -> "FEMALE"
                                else -> "OTHER"
                            },
                            job = job.trim().ifBlank { null },
                            region = region.trim().ifBlank { null },
                        ),
                        when (purpose) {
                            "steady" -> "꾸준히 일기 써보기"
                            "mood" -> "나의 기분을 정리하기"
                            else -> "오늘 있었던 일을 정리하기"
                        },
                    )
                }
            },
        )
    }
}

@Preview(name = "Custom Login Flow (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Custom Login Flow (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Custom Login Flow (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CustomLoginScreenPreview() {
    MaterialTheme {
        CustomLoginScreen(
            state = AuthUiState.Error("아이디 또는 비밀번호를 확인해주세요."),
            onLogin = { _, _ -> },
            onRegister = {},
            onForgotPassword = {},
        )
    }
}

@Preview(name = "Custom Forgot Password Flow (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Custom Forgot Password Flow (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Custom Forgot Password Flow (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CustomForgotPasswordScreenPreview() {
    MaterialTheme {
        CustomForgotPasswordScreen(
            state = AuthUiState.Error("등록된 이메일을 확인할 수 없습니다."),
            onSubmit = { _, callback -> callback("비밀번호 재설정 링크를 보냈습니다.", null) },
            onBack = {},
        )
    }
}

@Preview(name = "Custom Register Flow (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Custom Register Flow (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Custom Register Flow (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CustomRegisterScreenPreview() {
    MaterialTheme {
        CustomRegisterScreen(
            state = AuthUiState.Error("회원가입 정보를 다시 확인해주세요."),
            onRegister = { _, _ -> },
            onBack = {},
        )
    }
}
