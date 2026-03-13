package com.dailylog.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dailylog.mobile.data.ApiException
import com.dailylog.mobile.data.AuthRepository
import com.dailylog.mobile.data.AuthSession
import com.dailylog.mobile.data.CheckinRepository
import com.dailylog.mobile.data.FinishResult
import com.dailylog.mobile.data.Session
import com.dailylog.mobile.data.Turn
import com.dailylog.mobile.navigation.AppDestination
import com.dailylog.mobile.ui.components.AppBodyFamily
import com.dailylog.mobile.ui.screens.ForgotPasswordScreen
import com.dailylog.mobile.ui.screens.LoginScreen
import com.dailylog.mobile.ui.screens.SignupStep1Screen
import com.dailylog.mobile.ui.screens.SignupStep2Screen
import com.dailylog.mobile.ui.screens.SignupStep3Screen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DailyLogApp()
        }
    }
}

@Composable
private fun DailyLogApp(
    authRepository: AuthRepository = remember { AuthRepository() },
    checkinRepository: CheckinRepository = remember { CheckinRepository() },
) {
    val defaultStatusMessage = "준비 완료"
    val navController = rememberNavController()

    var authSession by remember { mutableStateOf<AuthSession?>(null) }
    var activeSession by remember { mutableStateOf<Session?>(null) }
    var finishResult by remember { mutableStateOf<FinishResult?>(null) }
    var statusMessage by remember { mutableStateOf(defaultStatusMessage) }
    var isLoading by remember { mutableStateOf(false) }

    var draftEmail by rememberSaveable { mutableStateOf("") }
    var draftPassword by rememberSaveable { mutableStateOf("") }
    var draftPasswordConfirm by rememberSaveable { mutableStateOf("") }
    var draftName by rememberSaveable { mutableStateOf("") }
    var draftSignupEmail by rememberSaveable { mutableStateOf("") }
    var draftSignupGoal by rememberSaveable { mutableStateOf("steady") }
    var draftBirthDate by rememberSaveable { mutableStateOf("") }
    var draftGender by rememberSaveable { mutableStateOf("남") }
    var draftJob by rememberSaveable { mutableStateOf("") }
    var draftRegion by rememberSaveable { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun resetSession(message: String = defaultStatusMessage) {
        authSession = null
        activeSession = null
        finishResult = null
        statusMessage = message
    }

    fun clearStatus() {
        statusMessage = defaultStatusMessage
    }

    fun updateDraft(update: () -> Unit) {
        update()
        if (!isLoading) {
            clearStatus()
        }
    }

    fun navigateTo(route: String, popUpToRoute: String? = null, inclusive: Boolean = false, clearMessage: Boolean = true) {
        if (clearMessage) {
            clearStatus()
        }
        navController.navigate(route) {
            if (popUpToRoute != null) {
                popUpTo(popUpToRoute) { this.inclusive = inclusive }
            }
            launchSingleTop = true
        }
    }

    fun validateSignupStep1(): Boolean {
        val id = draftEmail.trim()
        val pw = draftPassword.trim()
        val pwConfirm = draftPasswordConfirm.trim()
        val name = draftName.trim()

        return when {
            id.isBlank() || pw.isBlank() || pwConfirm.isBlank() || name.isBlank() -> {
                statusMessage = "모든 항목을 입력해 주세요."
                false
            }
            pw != pwConfirm -> {
                statusMessage = "비밀번호 확인이 일치하지 않습니다."
                false
            }
            else -> true
        }
    }

    fun validateSignupFinal(): Boolean {
        if (!validateSignupStep1()) {
            return false
        }
        return true
    }

    fun requireUserId(): String? {
        return authSession?.user?.id ?: run {
            statusMessage = "로그인이 필요합니다."
            null
        }
    }

    fun requireSessionId(): String? {
        return activeSession?.id ?: run {
            statusMessage = "먼저 체크인 세션을 시작해 주세요."
            null
        }
    }

    fun launchRequest(
        apiErrorMessage: (ApiException) -> String,
        networkErrorMessage: String,
        onSuccess: suspend () -> Unit,
    ) {
        scope.launch {
            isLoading = true
            try {
                onSuccess()
            } catch (e: ApiException) {
                statusMessage = apiErrorMessage(e)
            } catch (_: Exception) {
                statusMessage = networkErrorMessage
            } finally {
                isLoading = false
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.Login.route,
                modifier = Modifier.fillMaxSize(),
            ) {
            composable(AppDestination.Login.route) {
                LoginScreen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onLogin = {
                        launchRequest(
                            apiErrorMessage = { "로그인 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "로그인 중 네트워크 오류가 발생했습니다.",
                        ) {
                            authSession = authRepository.login(draftEmail.trim(), draftPassword.trim())
                            statusMessage = "로그인 성공: ${authSession?.user?.name}"
                            navigateTo(
                                route = AppDestination.Checkin.route,
                                popUpToRoute = AppDestination.Login.route,
                                inclusive = true,
                            )
                        }
                    },
                    onGoSignup = {
                        navigateTo(AppDestination.SignupStep1.route)
                    },
                    onForgotPassword = {
                        navigateTo(AppDestination.ForgotPassword.route)
                    },
                )
            }

            composable(AppDestination.ForgotPassword.route) {
                ForgotPasswordScreen(
                    emailValue = draftEmail,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onEmailChange = { updateDraft { draftEmail = it } },
                    onSubmit = {
                        statusMessage = "아직 구현되지 않았습니다."
                    },
                    onBack = {
                        clearStatus()
                        navController.popBackStack()
                    },
                )
            }

            composable(AppDestination.SignupStep1.route) {
                SignupStep1Screen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    passwordConfirmValue = draftPasswordConfirm,
                    nameValue = draftName,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onPasswordConfirmChange = { updateDraft { draftPasswordConfirm = it } },
                    onNameChange = { updateDraft { draftName = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        if (validateSignupStep1()) {
                            navigateTo(AppDestination.SignupStep2.route)
                        }
                    },
                )
            }

            composable(AppDestination.SignupStep2.route) {
                SignupStep2Screen(
                    nameValue = draftSignupEmail,
                    birthDateValue = draftBirthDate,
                    gender = draftGender,
                    jobValue = draftJob,
                    regionValue = draftRegion,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onNameChange = { updateDraft { draftSignupEmail = it } },
                    onBirthDateChange = { updateDraft { draftBirthDate = it } },
                    onGenderChange = { updateDraft { draftGender = it } },
                    onJobChange = { updateDraft { draftJob = it } },
                    onRegionChange = { updateDraft { draftRegion = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        navigateTo(AppDestination.SignupStep3.route)
                    },
                )
            }

            composable(AppDestination.SignupStep3.route) {
                SignupStep3Screen(
                    selectedOption = draftSignupGoal,
                    onOptionChange = { updateDraft { draftSignupGoal = it } },
                    isLoading = isLoading,
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        navigateTo(AppDestination.SignupStep4.route)
                    },
                )
            }

            composable(AppDestination.SignupStep4.route) {
                SignupStep1Screen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    passwordConfirmValue = draftPasswordConfirm,
                    nameValue = draftName,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onPasswordConfirmChange = { updateDraft { draftPasswordConfirm = it } },
                    onNameChange = { updateDraft { draftName = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        if (validateSignupStep1()) {
                            navigateTo(AppDestination.SignupStep5.route)
                        }
                    },
                )
            }

            composable(AppDestination.SignupStep5.route) {
                SignupStep1Screen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    passwordConfirmValue = draftPasswordConfirm,
                    nameValue = draftName,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onPasswordConfirmChange = { updateDraft { draftPasswordConfirm = it } },
                    onNameChange = { updateDraft { draftName = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        if (validateSignupStep1()) {
                            navigateTo(AppDestination.SignupStep6.route)
                        }
                    },
                )
            }

            composable(AppDestination.SignupStep6.route) {
                SignupStep1Screen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    passwordConfirmValue = draftPasswordConfirm,
                    nameValue = draftName,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onPasswordConfirmChange = { updateDraft { draftPasswordConfirm = it } },
                    onNameChange = { updateDraft { draftName = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        if (validateSignupStep1()) {
                            navigateTo(AppDestination.SignupStep7.route)
                        }
                    },
                )
            }

            composable(AppDestination.SignupStep7.route) {
                SignupStep1Screen(
                    idValue = draftEmail,
                    passwordValue = draftPassword,
                    passwordConfirmValue = draftPasswordConfirm,
                    nameValue = draftName,
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                    onIdChange = { updateDraft { draftEmail = it } },
                    onPasswordChange = { updateDraft { draftPassword = it } },
                    onPasswordConfirmChange = { updateDraft { draftPasswordConfirm = it } },
                    onNameChange = { updateDraft { draftName = it } },
                    onPrev = {
                        clearStatus()
                        navController.popBackStack()
                    },
                    onNext = {
                        if (validateSignupStep1()) {
                            statusMessage = "회원가입 7단계까지 임시 생성되었습니다."
                        }
                    },
                )
            }

            composable(AppDestination.Checkin.route) {
                CheckinScreen(
                    authSession = authSession,
                    activeSession = activeSession,
                    statusMessage = statusMessage,
                    isLoading = isLoading,
                    onStartSession = {
                        val userId = requireUserId() ?: return@CheckinScreen
                        launchRequest(
                            apiErrorMessage = { "세션 시작 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "세션 시작 중 네트워크 오류가 발생했습니다.",
                        ) {
                            activeSession = checkinRepository.createSession(userId)
                            statusMessage = "체크인 세션 시작 완료"
                        }
                    },
                    onSendTurn = { text ->
                        val trimmed = text.trim()
                        if (trimmed.isBlank()) {
                            statusMessage = "답변을 입력해 주세요."
                            return@CheckinScreen
                        }
                        val userId = requireUserId() ?: return@CheckinScreen
                        val sessionId = requireSessionId() ?: return@CheckinScreen
                        launchRequest(
                            apiErrorMessage = { "턴 전송 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "턴 전송 중 네트워크 오류가 발생했습니다.",
                        ) {
                            val turnUpdate = checkinRepository.addTurn(sessionId, userId, trimmed)
                            activeSession = activeSession?.copy(turns = turnUpdate.turns)
                            statusMessage = "턴 전송 완료"
                        }
                    },
                    onRefreshSession = {
                        val userId = requireUserId() ?: return@CheckinScreen
                        val sessionId = requireSessionId() ?: return@CheckinScreen
                        launchRequest(
                            apiErrorMessage = { "세션 조회 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "세션 조회 중 네트워크 오류가 발생했습니다.",
                        ) {
                            activeSession = checkinRepository.getSession(sessionId, userId)
                            statusMessage = "세션 상태를 새로고침했습니다."
                        }
                    },
                    onFinishSession = {
                        val userId = requireUserId() ?: return@CheckinScreen
                        val sessionId = requireSessionId() ?: return@CheckinScreen
                        launchRequest(
                            apiErrorMessage = { "세션 종료 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "세션 종료 중 네트워크 오류가 발생했습니다.",
                        ) {
                            finishResult = checkinRepository.finishSession(sessionId, userId)
                            statusMessage = "세션 종료 완료"
                            navigateTo(AppDestination.Result.route, clearMessage = false)
                        }
                    },
                    onCancelSession = {
                        val userId = requireUserId() ?: return@CheckinScreen
                        val sessionId = requireSessionId() ?: return@CheckinScreen
                        launchRequest(
                            apiErrorMessage = { "세션 취소 실패(${it.statusCode}): ${it.message}" },
                            networkErrorMessage = "세션 취소 중 네트워크 오류가 발생했습니다.",
                        ) {
                            statusMessage = checkinRepository.cancelSession(sessionId, userId)
                            activeSession = null
                        }
                    },
                    onLogout = {
                        scope.launch {
                            isLoading = true
                            try {
                                authRepository.logout()
                                resetSession("로그아웃 완료")
                            } catch (e: ApiException) {
                                resetSession("로그아웃 실패(${e.statusCode}): ${e.message}")
                            } catch (_: Exception) {
                                resetSession("로그아웃 중 오류가 발생했지만 세션은 초기화했습니다.")
                            } finally {
                                isLoading = false
                                navigateTo(
                                    route = AppDestination.Login.route,
                                    popUpToRoute = AppDestination.Checkin.route,
                                    inclusive = true,
                                    clearMessage = false,
                                )
                            }
                        }
                    },
                )
            }

            composable(AppDestination.Result.route) {
                ResultScreen(
                    authSession = authSession,
                    result = finishResult,
                    statusMessage = statusMessage,
                    onBackToCheckin = {
                        activeSession = null
                        statusMessage = "새 체크인을 시작할 수 있습니다."
                        navigateTo(
                            route = AppDestination.Checkin.route,
                            popUpToRoute = AppDestination.Result.route,
                            inclusive = true,
                            clearMessage = false,
                        )
                    },
                    onReset = {
                        resetSession("처음 화면으로 돌아갑니다.")
                        navigateTo(
                            route = AppDestination.Login.route,
                            popUpToRoute = AppDestination.Result.route,
                            inclusive = true,
                            clearMessage = false,
                        )
                    },
                )
            }
            }
        }
    }
}

@Composable
private fun CheckinScreen(
    authSession: AuthSession?,
    activeSession: Session?,
    statusMessage: String,
    isLoading: Boolean,
    onStartSession: () -> Unit,
    onSendTurn: (String) -> Unit,
    onRefreshSession: () -> Unit,
    onFinishSession: () -> Unit,
    onCancelSession: () -> Unit,
    onLogout: () -> Unit,
) {
    var turnInput by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Text(
            text = "안녕하세요, ${authSession?.user?.name ?: "사용자"}님",
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AppBodyFamily),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "MVP-006 체크인 플로우",
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AppBodyFamily),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = statusMessage, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily))
        Spacer(modifier = Modifier.height(14.dp))

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (activeSession == null) {
            Text(text = "활성 세션이 없습니다.", fontFamily = AppBodyFamily)
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = onStartSession, enabled = !isLoading) {
                Text("체크인 세션 시작", fontFamily = AppBodyFamily)
            }
        } else {
            Text(
                text = "Session ID: ${activeSession.id}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppBodyFamily),
            )
            Text(
                text = "상태: ${activeSession.status}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppBodyFamily),
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
            ) {
                items(activeSession.turns) { turn ->
                    TurnCard(turn = turn)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = turnInput,
                onValueChange = { turnInput = it },
                label = { Text("답변 입력", fontFamily = AppBodyFamily) },
                textStyle = TextStyle(fontFamily = AppBodyFamily),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        onSendTurn(turnInput.trim())
                        turnInput = ""
                    },
                    enabled = !isLoading && turnInput.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("턴 전송", fontFamily = AppBodyFamily)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onRefreshSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("새로고침", fontFamily = AppBodyFamily)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onFinishSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("세션 종료", fontFamily = AppBodyFamily)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onCancelSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("세션 취소", fontFamily = AppBodyFamily)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = onLogout, enabled = !isLoading) {
            Text("로그아웃", fontFamily = AppBodyFamily)
        }
    }
}

@Composable
private fun TurnCard(turn: Turn) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            text = if (turn.role == "assistant") "Assistant" else "You",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = AppBodyFamily),
        )
        Text(text = turn.text, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily))
    }
}

@Composable
private fun ResultScreen(
    authSession: AuthSession?,
    result: FinishResult?,
    statusMessage: String,
    onBackToCheckin: () -> Unit,
    onReset: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Text(text = "체크인 결과", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AppBodyFamily))
        Spacer(modifier = Modifier.height(14.dp))
        Text(text = "사용자: ${authSession?.user?.name ?: "-"}", fontFamily = AppBodyFamily)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "결과 메시지: ${result?.message ?: "결과 없음"}", fontFamily = AppBodyFamily)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Diary Entry ID: ${result?.diaryEntryId ?: "-"}", fontFamily = AppBodyFamily)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Mood Score: ${result?.moodScore ?: "-"}", fontFamily = AppBodyFamily)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = statusMessage, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily))
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onBackToCheckin, modifier = Modifier.fillMaxWidth()) {
            Text("새 체크인 시작", fontFamily = AppBodyFamily)
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
            Text("처음 화면으로", fontFamily = AppBodyFamily)
        }
    }
}

@Preview(name = "Checkin Preview", showBackground = true)
@Composable
private fun CheckinScreenPreview() {
    CheckinScreen(
        authSession = AuthSession(
            user = com.dailylog.mobile.data.AuthUser(
                id = "user-1",
                email = "test@dailylog.dev",
                name = "홍길동",
            ),
            accessToken = "token",
        ),
        activeSession = Session(
            id = "session-1",
            userId = "user-1",
            status = "IN_PROGRESS",
            createdAt = "2026-03-12T12:00:00",
            finishedAt = null,
            diaryEntryId = null,
            turns = listOf(
                Turn(id = "1", role = "assistant", text = "오늘 하루는 어땠나요?", createdAt = "2026-03-12T12:00:00"),
                Turn(id = "2", role = "user", text = "조금 바빴지만 괜찮았어요.", createdAt = "2026-03-12T12:01:00"),
            ),
        ),
        statusMessage = "세션 상태를 새로고침했습니다.",
        isLoading = false,
        onStartSession = {},
        onSendTurn = {},
        onRefreshSession = {},
        onFinishSession = {},
        onCancelSession = {},
        onLogout = {},
    )
}

@Preview(name = "Result Preview", showBackground = true)
@Composable
private fun ResultScreenPreview() {
    ResultScreen(
        authSession = AuthSession(
            user = com.dailylog.mobile.data.AuthUser(
                id = "user-1",
                email = "test@dailylog.dev",
                name = "홍길동",
            ),
            accessToken = "token",
        ),
        result = FinishResult(
            message = "오늘의 체크인이 저장되었습니다.",
            diaryEntryId = "diary-101",
            moodScore = 4,
        ),
        statusMessage = "세션 종료 완료",
        onBackToCheckin = {},
        onReset = {},
    )
}
