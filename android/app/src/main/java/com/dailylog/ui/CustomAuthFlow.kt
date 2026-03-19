package com.dailylog.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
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

private fun displayGenderToServer(value: String): String = when (value) {
    "남" -> "man"
    "여" -> "woman"
    else -> ""
}

@Composable
fun CustomLoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onOpenDevHub: () -> Unit,
) {
    val usernameState = rememberSaveable { mutableStateOf("") }
    val passwordState = rememberSaveable { mutableStateOf("") }
    val statusMessageState = rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is AuthUiState.Error) {
            statusMessageState.value = state.msg
        }
    }

    LaunchedEffect(statusMessageState.value) {
        if (statusMessageState.value.isBlank()) return@LaunchedEffect
        delay(2000)
        if (statusMessageState.value.isNotBlank()) {
            statusMessageState.value = ""
        }
    }

    CustomLoginLayout(
        idValue = usernameState.value,
        passwordValue = passwordState.value,
        isLoading = state is AuthUiState.Loading,
        statusMessage = statusMessageState.value,
        onIdChange = { usernameState.value = it },
        onPasswordChange = { passwordState.value = it },
        onLogin = { onLogin(usernameState.value.trim(), passwordState.value) },
        onGoSignup = onRegister,
        onForgotPassword = onForgotPassword,
        onOpenDevHub = onOpenDevHub,
    )
}

@Composable
fun CustomForgotPasswordScreen(
    state: AuthUiState,
    onSubmit: (String, (String, String?) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val emailState = rememberSaveable { mutableStateOf("") }
    val statusMessageState = rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state !is AuthUiState.Error) return@LaunchedEffect
        statusMessageState.value = state.msg
    }

    LaunchedEffect(statusMessageState.value) {
        if (statusMessageState.value.isBlank()) return@LaunchedEffect
        delay(2000)
        if (statusMessageState.value.isNotBlank()) {
            statusMessageState.value = ""
        }
    }

    CustomForgotPasswordLayout(
        emailValue = emailState.value,
        isLoading = state is AuthUiState.Loading,
        statusMessage = statusMessageState.value,
        onEmailChange = {
            emailState.value = it
            if (statusMessageState.value.isNotBlank()) statusMessageState.value = ""
        },
        onSubmit = {
            onSubmit(emailState.value.trim()) { message, _ ->
                statusMessageState.value = message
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
    val stepState = rememberSaveable { mutableIntStateOf(0) }
    val usernameState = rememberSaveable { mutableStateOf("") }
    val passwordState = rememberSaveable { mutableStateOf("") }
    val passwordConfirmState = rememberSaveable { mutableStateOf("") }
    val nicknameState = rememberSaveable { mutableStateOf("") }
    val emailState = rememberSaveable { mutableStateOf("") }
    val birthDateState = rememberSaveable { mutableStateOf("") }
    val genderState = rememberSaveable { mutableStateOf("") }
    val jobState = rememberSaveable { mutableStateOf("") }
    val regionState = rememberSaveable { mutableStateOf("") }
    val purposeState = rememberSaveable { mutableStateOf("") }
    val interestsState = rememberSaveable { mutableStateOf(listOf<String>()) }
    val notificationsEnabledState = rememberSaveable { mutableStateOf(false) }
    val notificationMeridiemState = rememberSaveable { mutableStateOf("오전") }
    val notificationHourState = rememberSaveable { mutableIntStateOf(9) }
    val notificationMinuteState = rememberSaveable { mutableIntStateOf(30) }
    val consentCheckedState = rememberSaveable { mutableStateOf(false) }
    val localErrorState = rememberSaveable { mutableStateOf("") }

    val remoteError = (state as? AuthUiState.Error)?.msg.orEmpty()
    val statusMessage = localErrorState.value.ifBlank { remoteError }

    fun clearError() {
        if (localErrorState.value.isNotBlank()) localErrorState.value = ""
    }

    LaunchedEffect(localErrorState.value) {
        if (localErrorState.value.isBlank()) return@LaunchedEffect
        delay(2000)
        if (localErrorState.value.isNotBlank()) {
            localErrorState.value = ""
        }
    }

    when (stepState.intValue) {
        0 -> SignupStep1Screen(
            idValue = usernameState.value,
            passwordValue = passwordState.value,
            passwordConfirmValue = passwordConfirmState.value,
            nameValue = nicknameState.value,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onIdChange = { usernameState.value = it; clearError() },
            onPasswordChange = { passwordState.value = it; clearError() },
            onPasswordConfirmChange = { passwordConfirmState.value = it; clearError() },
            onNameChange = { nicknameState.value = it; clearError() },
            onPrev = onBack,
            onNext = {
                localErrorState.value = when {
                    usernameState.value.isBlank() || passwordState.value.isBlank() || passwordConfirmState.value.isBlank() || nicknameState.value.isBlank() -> "모든 항목을 입력해 주세요."
                    usernameState.value.length < 3 -> "아이디는 3자 이상이어야 합니다."
                    passwordState.value.length < 6 -> "비밀번호는 6자 이상이어야 합니다."
                    passwordState.value != passwordConfirmState.value -> "비밀번호 확인이 일치하지 않습니다."
                    else -> ""
                }
                if (localErrorState.value.isBlank()) stepState.intValue = 1
            },
        )

        1 -> SignupStep2Screen(
            nameValue = emailState.value,
            birthDateValue = birthDateState.value,
            gender = genderState.value,
            jobValue = jobState.value,
            regionValue = regionState.value,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onNameChange = { emailState.value = it; clearError() },
            onBirthDateChange = { birthDateState.value = it; clearError() },
            onGenderChange = { genderState.value = it; clearError() },
            onJobChange = { jobState.value = it; clearError() },
            onRegionChange = { regionState.value = it; clearError() },
            onPrev = { stepState.intValue = 0 },
            onNext = {
                localErrorState.value = when {
                    emailState.value.isBlank() -> "이메일을 입력해주세요."
                    birthDateState.value.isBlank() -> "생년월일을 입력해주세요."
                    !birthDateState.value.matches(Regex("\\d{8}")) -> "생년월일이 유효하지 않습니다."
                    genderState.value.isBlank() -> "성별을 선택해주세요."
                    else -> ""
                }
                if (localErrorState.value.isBlank()) stepState.intValue = 2
            },
        )

        2 -> SignupStep3Screen(
            purposeState.value,
            statusMessage,
            { purposeState.value = it; clearError() },
            state is AuthUiState.Loading,
            { stepState.intValue = 1 },
            {
                localErrorState.value = if (purposeState.value.isBlank()) "목적을 선택해주세요." else ""
                if (localErrorState.value.isBlank()) stepState.intValue = 3
            },
        )

        3 -> SignupStep4Screen(
            selectedInterests = interestsState.value,
            onToggleInterest = { interest ->
                interestsState.value = when {
                    interest in interestsState.value -> interestsState.value - interest
                    interestsState.value.size >= 5 -> interestsState.value
                    else -> interestsState.value + interest
                }
                clearError()
            },
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onPrev = { stepState.intValue = 2 },
            onNext = {
                localErrorState.value = when {
                    interestsState.value.size < 3 -> "관심사는 최소 3개 선택해주세요."
                    interestsState.value.size > 5 -> "관심사는 최대 5개까지 선택할 수 있습니다."
                    else -> ""
                }
                if (localErrorState.value.isBlank()) stepState.intValue = 4
            },
        )

        4 -> SignupStep5Screen(
            notificationsEnabled = notificationsEnabledState.value,
            meridiem = notificationMeridiemState.value,
            hour = notificationHourState.intValue,
            minute = notificationMinuteState.intValue,
            onNotificationToggle = { notificationsEnabledState.value = !notificationsEnabledState.value },
            onMeridiemChange = { notificationMeridiemState.value = it; clearError() },
            onHourChange = { notificationHourState.intValue = it; clearError() },
            onMinuteChange = { notificationMinuteState.intValue = it; clearError() },
            onPrev = { stepState.intValue = 3 },
            onNext = { if (localErrorState.value.isBlank()) stepState.intValue = 5 },
        )

        5 -> SignupStep6Screen(
            consentChecked = consentCheckedState.value,
            isLoading = state is AuthUiState.Loading,
            statusMessage = statusMessage,
            onConsentToggle = {
                consentCheckedState.value = !consentCheckedState.value
                clearError()
            },
            onPrev = { stepState.intValue = 4 },
            onNext = {
                localErrorState.value = if (!consentCheckedState.value) "개인정보 수집 동의가 필요합니다." else ""
                if (localErrorState.value.isBlank()) stepState.intValue = 6
            },
        )

        else -> SignupCompleteScreen(
            isLoading = state is AuthUiState.Loading,
            onPrev = { stepState.intValue = 5 },
            onComplete = {
                if (localErrorState.value.isBlank()) {
                    onRegister(
                        RegisterReq(
                            username = usernameState.value.trim(),
                            password = passwordState.value,
                            passwordConfirm = passwordConfirmState.value,
                            name = nicknameState.value.trim(),
                            nickname = nicknameState.value.trim(),
                            birthDate = birthDateState.value.trim().ifBlank { null },
                            gender = displayGenderToServer(genderState.value),
                            job = jobState.value.trim().ifBlank { null },
                            region = regionState.value.trim().ifBlank { null },
                        ),
                        when (purposeState.value) {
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

