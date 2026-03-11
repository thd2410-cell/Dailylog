package com.dailylog.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailylog.mobile.data.ApiException
import com.dailylog.mobile.data.AuthRepository
import com.dailylog.mobile.data.AuthSession
import com.dailylog.mobile.data.CheckinRepository
import com.dailylog.mobile.data.FinishResult
import com.dailylog.mobile.data.Session
import com.dailylog.mobile.data.Turn
import kotlin.math.min
import kotlinx.coroutines.launch

private val cormorantFamily = FontFamily(
    Font(resId = R.font.cormorant_garamond_variable, weight = FontWeight.Bold),
)
private val gowunFamily = FontFamily(
    Font(resId = R.font.gowun_batang_regular, weight = FontWeight.Normal),
)
private val preahvihearFamily = FontFamily(
    Font(resId = R.font.preahvihear_regular, weight = FontWeight.Normal),
)

private val loginTextColor = Color(0xFF222831)
private val loginTitleColor = Color(0xFFB6957A)
private val loginButtonColor = Color(0xFFF2D4B3)
private val loginBorderColor = Color(0xFFCFB4A2)
private val loginStatusColor = Color(0xFF3A3A3A)

private val signupTextColor = Color(0xFF000000)
private val signupNavTextColor = Color(0xFFA6794D)
private val signupStatusColor = Color(0xFF6E4F2A)

private const val figmaLoginCanvasWidth = 617f
private const val figmaLoginCanvasHeight = 926f
private const val figmaSignupCanvasWidth = 617f
private const val figmaSignupCanvasHeight = 1337f
private const val figmaSignup2CanvasWidth = 428f
private const val figmaSignup2CanvasHeight = 926f

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DailyLogApp()
        }
    }
}

private enum class Screen {
    AUTH,
    SIGNUP_STEP1,
    SIGNUP_STEP2,
    CHECKIN,
    RESULT,
}

@Composable
private fun DailyLogApp(
    authRepository: AuthRepository = remember { AuthRepository() },
    checkinRepository: CheckinRepository = remember { CheckinRepository() },
) {
    var currentScreen by rememberSaveable { mutableStateOf(Screen.AUTH) }
    var authSession by remember { mutableStateOf<AuthSession?>(null) }
    var activeSession by remember { mutableStateOf<Session?>(null) }
    var finishResult by remember { mutableStateOf<FinishResult?>(null) }
    var statusMessage by remember { mutableStateOf("준비 완료") }
    var isLoading by remember { mutableStateOf(false) }

    var draftEmail by rememberSaveable { mutableStateOf("test@dailylog.dev") }
    var draftPassword by rememberSaveable { mutableStateOf("test1234") }
    var draftPasswordConfirm by rememberSaveable { mutableStateOf("test1234") }
    var draftName by rememberSaveable { mutableStateOf("테스트 유저") }
    var draftBirthDate by rememberSaveable { mutableStateOf("") }
    var draftGender by rememberSaveable { mutableStateOf("남") }
    var draftJob by rememberSaveable { mutableStateOf("") }
    var draftRegion by rememberSaveable { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun resetToAuth(message: String) {
        authSession = null
        activeSession = null
        finishResult = null
        statusMessage = message
        currentScreen = Screen.AUTH
    }

    MaterialTheme {
        when (currentScreen) {
            Screen.AUTH -> LoginScreen(
                idValue = draftEmail,
                passwordValue = draftPassword,
                isLoading = isLoading,
                statusMessage = statusMessage,
                onIdChange = { draftEmail = it },
                onPasswordChange = { draftPassword = it },
                onLogin = {
                    scope.launch {
                        isLoading = true
                        try {
                            authSession = authRepository.login(draftEmail.trim(), draftPassword.trim())
                            statusMessage = "로그인 성공: ${authSession?.user?.name}"
                            currentScreen = Screen.CHECKIN
                        } catch (e: ApiException) {
                            statusMessage = "로그인 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "로그인 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onGoSignup = { currentScreen = Screen.SIGNUP_STEP1 },
            )

            Screen.SIGNUP_STEP1 -> SignupStep1Screen(
                idValue = draftEmail,
                passwordValue = draftPassword,
                passwordConfirmValue = draftPasswordConfirm,
                nameValue = draftName,
                isLoading = isLoading,
                statusMessage = statusMessage,
                onIdChange = { draftEmail = it },
                onPasswordChange = { draftPassword = it },
                onPasswordConfirmChange = { draftPasswordConfirm = it },
                onNameChange = { draftName = it },
                onPrev = { currentScreen = Screen.AUTH },
                onNext = {
                    val id = draftEmail.trim()
                    val pw = draftPassword.trim()
                    val pwConfirm = draftPasswordConfirm.trim()
                    val name = draftName.trim()

                    if (id.isBlank() || pw.isBlank() || pwConfirm.isBlank() || name.isBlank()) {
                        statusMessage = "모든 항목을 입력해 주세요."
                        return@SignupStep1Screen
                    }
                    if (pw != pwConfirm) {
                        statusMessage = "비밀번호 확인이 일치하지 않습니다."
                        return@SignupStep1Screen
                    }
                    currentScreen = Screen.SIGNUP_STEP2
                },
            )

            Screen.SIGNUP_STEP2 -> SignupStep2Screen(
                nameValue = draftName,
                birthDateValue = draftBirthDate,
                gender = draftGender,
                jobValue = draftJob,
                regionValue = draftRegion,
                isLoading = isLoading,
                statusMessage = statusMessage,
                onNameChange = { draftName = it },
                onBirthDateChange = { draftBirthDate = it },
                onGenderChange = { draftGender = it },
                onJobChange = { draftJob = it },
                onRegionChange = { draftRegion = it },
                onPrev = { currentScreen = Screen.SIGNUP_STEP1 },
                onNext = {
                    val id = draftEmail.trim()
                    val pw = draftPassword.trim()
                    val pwConfirm = draftPasswordConfirm.trim()
                    val name = draftName.trim()

                    if (id.isBlank() || pw.isBlank() || pwConfirm.isBlank() || name.isBlank()) {
                        statusMessage = "필수 항목(ID/비밀번호/비밀번호 확인/이름)을 입력해 주세요."
                        return@SignupStep2Screen
                    }
                    if (pw != pwConfirm) {
                        statusMessage = "비밀번호 확인이 일치하지 않습니다."
                        return@SignupStep2Screen
                    }

                    scope.launch {
                        isLoading = true
                        try {
                            authSession = authRepository.register(id, pw, name)
                            statusMessage = "회원가입 성공: ${authSession?.user?.name}"
                            currentScreen = Screen.CHECKIN
                        } catch (e: ApiException) {
                            statusMessage = "회원가입 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "회원가입 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
            )

            Screen.CHECKIN -> CheckinScreen(
                authSession = authSession,
                activeSession = activeSession,
                statusMessage = statusMessage,
                isLoading = isLoading,
                onStartSession = {
                    val userId = authSession?.user?.id ?: return@CheckinScreen
                    scope.launch {
                        isLoading = true
                        try {
                            activeSession = checkinRepository.createSession(userId)
                            statusMessage = "체크인 세션 시작 완료"
                        } catch (e: ApiException) {
                            statusMessage = "세션 시작 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "세션 시작 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onSendTurn = { text ->
                    val userId = authSession?.user?.id ?: return@CheckinScreen
                    val sessionId = activeSession?.id ?: return@CheckinScreen
                    scope.launch {
                        isLoading = true
                        try {
                            val turnUpdate = checkinRepository.addTurn(sessionId, userId, text)
                            activeSession = activeSession?.copy(turns = turnUpdate.turns)
                            statusMessage = "턴 전송 완료"
                        } catch (e: ApiException) {
                            statusMessage = "턴 전송 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "턴 전송 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onRefreshSession = {
                    val userId = authSession?.user?.id ?: return@CheckinScreen
                    val sessionId = activeSession?.id ?: return@CheckinScreen
                    scope.launch {
                        isLoading = true
                        try {
                            activeSession = checkinRepository.getSession(sessionId, userId)
                            statusMessage = "세션 상태를 새로고침했습니다."
                        } catch (e: ApiException) {
                            statusMessage = "세션 조회 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "세션 조회 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onFinishSession = {
                    val userId = authSession?.user?.id ?: return@CheckinScreen
                    val sessionId = activeSession?.id ?: return@CheckinScreen
                    scope.launch {
                        isLoading = true
                        try {
                            finishResult = checkinRepository.finishSession(sessionId, userId)
                            statusMessage = "세션 종료 완료"
                            currentScreen = Screen.RESULT
                        } catch (e: ApiException) {
                            statusMessage = "세션 종료 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "세션 종료 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onCancelSession = {
                    val userId = authSession?.user?.id ?: return@CheckinScreen
                    val sessionId = activeSession?.id ?: return@CheckinScreen
                    scope.launch {
                        isLoading = true
                        try {
                            statusMessage = checkinRepository.cancelSession(sessionId, userId)
                            activeSession = null
                        } catch (e: ApiException) {
                            statusMessage = "세션 취소 실패(${e.statusCode}): ${e.message}"
                        } catch (_: Exception) {
                            statusMessage = "세션 취소 중 네트워크 오류가 발생했습니다."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                onLogout = {
                    scope.launch {
                        isLoading = true
                        try {
                            authRepository.logout()
                            resetToAuth("로그아웃 완료")
                        } catch (_: Exception) {
                            resetToAuth("로그아웃 중 오류가 발생했지만 세션은 초기화했습니다.")
                        } finally {
                            isLoading = false
                        }
                    }
                },
            )

            Screen.RESULT -> ResultScreen(
                authSession = authSession,
                result = finishResult,
                statusMessage = statusMessage,
                onBackToCheckin = {
                    activeSession = null
                    currentScreen = Screen.CHECKIN
                    statusMessage = "새 체크인을 시작할 수 있습니다."
                },
                onReset = { resetToAuth("처음 화면으로 돌아갑니다.") },
            )
        }
    }
}

@Composable
private fun LoginScreen(
    idValue: String,
    passwordValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onGoSignup: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val scale = min(maxWidth.value / figmaLoginCanvasWidth, maxHeight.value / figmaLoginCanvasHeight)
        fun s(px: Float): Dp = (px * scale).dp
        fun ss(px: Float, minSp: Float): TextUnit = (px * scale).coerceAtLeast(minSp).sp

        Image(
            painter = painterResource(id = R.drawable.login_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = "Daily Log",
            color = loginTitleColor,
            fontFamily = cormorantFamily,
            fontWeight = FontWeight.Bold,
            fontSize = ss(80f, 44f),
            modifier = Modifier.offset(x = s(156f), y = s(103f)),
        )

        Text(
            text = "대화로 작성하는 일기",
            color = Color.Black,
            fontFamily = gowunFamily,
            fontSize = ss(32f, 20f),
            modifier = Modifier.offset(x = s(168f), y = s(204f)),
        )

        FigmaInputField(
            value = idValue,
            onValueChange = onIdChange,
            placeholder = "ID",
            textSize = ss(20f, 16f),
            borderWidth = s(4f).coerceAtLeast(2.dp),
            cornerRadius = s(9f),
            modifier = Modifier
                .offset(x = s(101f), y = s(340f))
                .width(s(388f))
                .height(s(61f).coerceAtLeast(48.dp)),
        )

        Row(
            modifier = Modifier.offset(x = s(101f), y = s(410f)),
            horizontalArrangement = Arrangement.spacedBy(s(10f)),
        ) {
            FigmaInputField(
                value = passwordValue,
                onValueChange = onPasswordChange,
                placeholder = "PASSWORD",
                isPassword = true,
                textSize = ss(20f, 16f),
                borderWidth = s(4f).coerceAtLeast(2.dp),
                cornerRadius = s(9f),
                modifier = Modifier
                    .width(s(275.294f))
                    .height(s(61f).coerceAtLeast(48.dp)),
            )

            FigmaActionButton(
                text = "Login",
                textSize = ss(20f, 16f),
                enabled = !isLoading,
                borderWidth = s(4f).coerceAtLeast(2.dp),
                cornerRadius = s(9f),
                modifier = Modifier
                    .width(s(103f).coerceAtLeast(74.dp))
                    .height(s(61f).coerceAtLeast(48.dp)),
                onClick = onLogin,
            )
        }

        FigmaActionButton(
            text = "회원가입",
            textSize = ss(20f, 15f),
            enabled = !isLoading,
            borderWidth = s(4f).coerceAtLeast(2.dp),
            cornerRadius = s(9f),
            modifier = Modifier
                .offset(x = s(403f), y = s(478f))
                .width(s(86f).coerceAtLeast(80.dp))
                .height(s(40f).coerceAtLeast(48.dp)),
            onClick = onGoSignup,
        )

        Text(
            text = statusMessage,
            color = loginStatusColor,
            fontFamily = preahvihearFamily,
            fontSize = ss(14f, 12f),
            modifier = Modifier
                .offset(x = s(101f), y = s(545f))
                .width(s(388f)),
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = loginTextColor,
                strokeWidth = s(3f).coerceAtLeast(2.dp),
                modifier = Modifier
                    .offset(x = s(530f), y = s(545f))
                    .size(s(24f).coerceAtLeast(20.dp)),
            )
        }
    }
}

@Composable
private fun SignupStep1Screen(
    idValue: String,
    passwordValue: String,
    passwordConfirmValue: String,
    nameValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val scale = min(maxWidth.value / figmaSignupCanvasWidth, maxHeight.value / figmaSignupCanvasHeight)
        fun s(px: Float): Dp = (px * scale).dp
        fun ss(px: Float, minSp: Float): TextUnit = (px * scale).coerceAtLeast(minSp).sp

        Image(
            painter = painterResource(id = R.drawable.signup1_bg_table),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_page_sheet),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = s(-94f), y = s(155f))
                .width(s(806f))
                .height(s(1004f)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_pencil),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = s(29.49f), y = s(651.16f))
                .width(s(96.022f))
                .height(s(389.67f))
                .rotate(-9.66f),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_progress_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = s(54f), y = s(19f))
                .width(s(510f))
                .height(s(135f)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup1_paw),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = s(76f), y = s(51f))
                .width(s(94f))
                .height(s(70f)),
        )

        val pawXs = listOf(170f, 245f, 320f, 395f, 470f)
        pawXs.forEach { x ->
            Image(
                painter = painterResource(id = R.drawable.signup1_paw),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset(x = s(x), y = s(61f))
                    .width(s(61f))
                    .height(s(50f)),
            )
        }

        SignupLineField(
            value = idValue,
            onValueChange = onIdChange,
            placeholder = "ID",
            textSize = ss(36f, 20f),
            modifier = Modifier
                .offset(x = s(85f), y = s(303f))
                .width(s(442f)),
            keyboardType = KeyboardType.Email,
        )

        SignupLineField(
            value = passwordValue,
            onValueChange = onPasswordChange,
            placeholder = "PASSWORD",
            textSize = ss(36f, 20f),
            modifier = Modifier
                .offset(x = s(85f), y = s(439f))
                .width(s(442f)),
            isPassword = true,
        )

        SignupLineField(
            value = passwordConfirmValue,
            onValueChange = onPasswordConfirmChange,
            placeholder = "PASSWORD 확인",
            textSize = ss(36f, 20f),
            modifier = Modifier
                .offset(x = s(85f), y = s(575f))
                .width(s(442f)),
            isPassword = true,
        )

        SignupLineField(
            value = nameValue,
            onValueChange = onNameChange,
            placeholder = "이름",
            textSize = ss(36f, 20f),
            modifier = Modifier
                .offset(x = s(88f), y = s(695f))
                .width(s(442f)),
        )

        SignupWoodNavButton(
            text = "← 이전",
            textSize = ss(36f, 22f),
            isLoading = isLoading,
            modifier = Modifier
                .offset(x = s(19f), y = s(1189f))
                .width(s(265.44f))
                .height(s(96f)),
            onClick = onPrev,
        )

        SignupWoodNavButton(
            text = "다음 →",
            textSize = ss(36f, 22f),
            isLoading = isLoading,
            modifier = Modifier
                .offset(x = s(333f), y = s(1189f))
                .width(s(265f))
                .height(s(96f)),
            onClick = onNext,
        )

        Text(
            text = statusMessage,
            color = signupStatusColor,
            fontFamily = preahvihearFamily,
            fontSize = ss(16f, 12f),
            modifier = Modifier
                .offset(x = s(88f), y = s(840f))
                .width(s(442f)),
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = signupNavTextColor,
                strokeWidth = s(3f).coerceAtLeast(2.dp),
                modifier = Modifier
                    .offset(x = s(550f), y = s(1220f))
                    .size(s(26f).coerceAtLeast(20.dp)),
            )
        }
    }
}

@Composable
private fun SignupStep2Screen(
    nameValue: String,
    birthDateValue: String,
    gender: String,
    jobValue: String,
    regionValue: String,
    isLoading: Boolean,
    statusMessage: String,
    onNameChange: (String) -> Unit,
    onBirthDateChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onJobChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val scale = min(maxWidth.value / figmaSignup2CanvasWidth, maxHeight.value / figmaSignup2CanvasHeight)
        fun s(px: Float): Dp = (px * scale).dp
        fun ss(px: Float, minSp: Float): TextUnit = (px * scale).coerceAtLeast(minSp).sp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F8F8)),
        )

        Box(
            modifier = Modifier
                .offset(y = 0.dp)
                .fillMaxWidth()
                .height(s(70f))
                .background(Color(0xFFF3F2F2)),
        )

        Box(
            modifier = Modifier
                .offset(y = s(856f))
                .fillMaxWidth()
                .height(s(70f))
                .background(Color(0xFFF3F2F2)),
        )

        Image(
            painter = painterResource(id = R.drawable.signup2_progress),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = s(114f), y = s(56f))
                .width(s(199f))
                .height(s(46f)),
        )

        Signup2FlatField(
            label = "이름",
            value = nameValue,
            onValueChange = onNameChange,
            modifier = Modifier
                .offset(x = s(26f), y = s(335f))
                .width(s(370f)),
            textSize = ss(13f, 13f),
        )

        Signup2FlatField(
            label = "생년월일",
            value = birthDateValue,
            onValueChange = onBirthDateChange,
            modifier = Modifier
                .offset(x = s(26f), y = s(417f))
                .width(s(250f)),
            textSize = ss(13f, 13f),
            placeholder = "돌아가는 방식의 생년월일 UI로",
        )

        Column(
            modifier = Modifier
                .offset(x = s(289f), y = s(427f))
                .width(s(107f)),
        ) {
            Text(
                text = "성별",
                color = loginTextColor,
                fontFamily = preahvihearFamily,
                fontSize = ss(13f, 13f),
            )
            Spacer(modifier = Modifier.height(s(8f)))
            Row(horizontalArrangement = Arrangement.spacedBy(s(10f))) {
                Signup2GenderOption(
                    label = "남",
                    selected = gender == "남",
                    onClick = { onGenderChange("남") },
                    textSize = ss(13f, 13f),
                )
                Signup2GenderOption(
                    label = "여",
                    selected = gender == "여",
                    onClick = { onGenderChange("여") },
                    textSize = ss(13f, 13f),
                )
            }
        }

        Signup2FlatField(
            label = "직업(optional)",
            value = jobValue,
            onValueChange = onJobChange,
            modifier = Modifier
                .offset(x = s(26f), y = s(499f))
                .width(s(370f)),
            textSize = ss(13f, 13f),
        )

        Signup2FlatField(
            label = "지역(optional)",
            value = regionValue,
            onValueChange = onRegionChange,
            modifier = Modifier
                .offset(x = s(26f), y = s(573f))
                .width(s(370f)),
            textSize = ss(13f, 13f),
        )

        Box(
            modifier = Modifier
                .offset(x = s(26f), y = s(810f))
                .width(s(111.216f))
                .height(s(111.836f))
                .clickable(enabled = !isLoading, onClick = onPrev),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.signup2_prev),
                contentDescription = "이전",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .offset(x = s(306f), y = s(810f))
                .width(s(111.659f))
                .height(s(111.3f))
                .clickable(enabled = !isLoading, onClick = onNext),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.signup2_next),
                contentDescription = "다음",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Text(
            text = statusMessage,
            color = signupStatusColor,
            fontFamily = preahvihearFamily,
            fontSize = ss(12f, 11f),
            modifier = Modifier
                .offset(x = s(26f), y = s(780f))
                .width(s(370f)),
        )

        if (isLoading) {
            CircularProgressIndicator(
                color = signupNavTextColor,
                strokeWidth = s(2f).coerceAtLeast(2.dp),
                modifier = Modifier
                    .offset(x = s(384f), y = s(822f))
                    .size(s(20f).coerceAtLeast(18.dp)),
            )
        }
    }
}

@Composable
private fun Signup2FlatField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    textSize: TextUnit,
    placeholder: String = "",
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = loginTextColor,
            fontFamily = preahvihearFamily,
            fontSize = textSize,
        )
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = loginTextColor,
                fontFamily = preahvihearFamily,
                fontSize = textSize,
            ),
            cursorBrush = SolidColor(loginTextColor),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(Color(0xFFD9D9D9), RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank() && placeholder.isNotBlank()) {
                        Text(
                            text = placeholder,
                            color = Color.Black,
                            fontFamily = preahvihearFamily,
                            fontSize = textSize,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun Signup2GenderOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    textSize: TextUnit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            color = loginTextColor,
            fontFamily = preahvihearFamily,
            fontSize = textSize,
        )
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (selected) Color(0xFF0A7AFF) else Color.Transparent)
                .border(1.dp, Color(0xFFAEAEB2), RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontFamily = preahvihearFamily,
                )
            }
        }
    }
}

@Composable
private fun SignupLineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textSize: TextUnit,
    modifier: Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    Column(modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = signupTextColor,
                fontFamily = preahvihearFamily,
                fontSize = textSize,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(signupTextColor),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            color = signupTextColor,
                            fontFamily = preahvihearFamily,
                            fontSize = textSize,
                        )
                    }
                    inner()
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Image(
            painter = painterResource(id = R.drawable.signup1_line),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp),
        )
    }
}

@Composable
private fun SignupWoodNavButton(
    text: String,
    textSize: TextUnit,
    isLoading: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(48.dp))
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.signup1_nav_btn),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
        )
        Text(
            text = text,
            color = signupNavTextColor,
            fontFamily = preahvihearFamily,
            fontSize = textSize,
        )
    }
}

@Composable
private fun FigmaInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textSize: TextUnit,
    borderWidth: Dp,
    cornerRadius: Dp,
    modifier: Modifier,
    isPassword: Boolean = false,
) {
    val shape = RoundedCornerShape(cornerRadius)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        textStyle = TextStyle(
            color = loginTextColor,
            fontSize = textSize,
            fontFamily = preahvihearFamily,
        ),
        cursorBrush = SolidColor(loginTextColor),
        modifier = modifier,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(borderWidth, loginBorderColor, shape)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isBlank()) {
                    Text(
                        text = placeholder,
                        color = loginTextColor,
                        fontSize = textSize,
                        fontFamily = preahvihearFamily,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun FigmaActionButton(
    text: String,
    textSize: TextUnit,
    enabled: Boolean,
    borderWidth: Dp,
    cornerRadius: Dp,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(loginButtonColor)
            .border(borderWidth, loginBorderColor, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = loginTextColor,
            fontSize = textSize,
            fontFamily = preahvihearFamily,
        )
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
        Text(text = "안녕하세요, ${authSession?.user?.name ?: "사용자"}님", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "MVP-006 체크인 플로우", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = statusMessage, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(14.dp))

        if (isLoading) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (activeSession == null) {
            Text(text = "활성 세션이 없습니다.")
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = onStartSession, enabled = !isLoading) {
                Text("체크인 세션 시작")
            }
        } else {
            Text(text = "Session ID: ${activeSession.id}", style = MaterialTheme.typography.bodySmall)
            Text(text = "상태: ${activeSession.status}", style = MaterialTheme.typography.bodySmall)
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
                label = { Text("답변 입력") },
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
                    Text("턴 전송")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onRefreshSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("새로고침")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onFinishSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("세션 종료")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onCancelSession,
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("세션 취소")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        TextButton(onClick = onLogout, enabled = !isLoading) {
            Text("로그아웃")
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
            style = MaterialTheme.typography.labelLarge,
        )
        Text(text = turn.text, style = MaterialTheme.typography.bodyMedium)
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
        Text(text = "체크인 결과", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(14.dp))
        Text(text = "사용자: ${authSession?.user?.name ?: "-"}")
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "결과 메시지: ${result?.message ?: "결과 없음"}")
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Diary Entry ID: ${result?.diaryEntryId ?: "-"}")
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Mood Score: ${result?.moodScore ?: "-"}")
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = statusMessage, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onBackToCheckin, modifier = Modifier.fillMaxWidth()) {
            Text("새 체크인 시작")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
            Text("처음 화면으로")
        }
    }
}
