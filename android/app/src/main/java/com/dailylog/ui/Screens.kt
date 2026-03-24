package com.dailylog.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import android.widget.NumberPicker
import com.dailylog.R
import com.dailylog.data.remote.dto.*
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.*

// ── Wellness 색상 정의 ──────────────────────────────────────────────────────────
private val WellnessColors = mapOf(
    "stability"   to Color(0xFF4A90D9),
    "achievement" to Color(0xFF4CAF50),
    "energy"      to Color(0xFFFF9800),
    "connection"  to Color(0xFF9C27B0),
    "joy"         to Color(0xFFFFC107),
    "ease"        to Color(0xFF009688),
)
private val WellnessKo = mapOf(
    "stability"   to "안정감",
    "achievement" to "성취감",
    "energy"      to "활력",
    "connection"  to "유대감",
    "joy"         to "즐거움",
    "ease"        to "여유",
)
private val EkmanKo = mapOf(
    "anger"     to "분노",
    "angry"     to "분노",
    "disgust"   to "혐오",
    "fear"      to "두려움",
    "fearful"   to "두려움",
    "happiness" to "행복",
    "happy"     to "행복",
    "sadness"   to "슬픔",
    "sad"       to "슬픔",
    "surprise"  to "놀람",
    "surprised" to "놀람",
    "neutral"   to "평범",
)

private fun emotionIconRes(emotion: String): Int? = when (emotion.lowercase()) {
    "anger", "angry" -> R.drawable.emotion_angry
    "disgust" -> R.drawable.emotion_disgust
    "fear", "fearful" -> R.drawable.emotion_fearful
    "happiness", "happy", "joy" -> R.drawable.emotion_happy
    "sadness", "sad" -> R.drawable.emotion_sad
    "surprise", "surprised" -> R.drawable.emotion_surprised
    else -> null
}

private fun fallbackEmotionEmoji(emotion: String) = when (emotion.lowercase()) {
    "anger", "angry" -> "😡"
    "disgust" -> "🤢"
    "fear", "fearful" -> "😨"
    "happiness", "happy", "joy" -> "😊"
    "sadness", "sad" -> "😢"
    "surprise", "surprised" -> "😮"
    else -> "😐"
}

@Composable
private fun EmotionIcon(
    emotion: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val iconRes = emotionIconRes(emotion)
    if (iconRes != null) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = emotion,
            modifier = modifier.size(size),
        )
    } else {
        Text(
            text = fallbackEmotionEmoji(emotion),
            fontSize = (size.value * 0.75f).sp,
            modifier = modifier,
        )
    }
}

private fun genderToDisplay(value: String) = when (value.lowercase()) {
    "man", "male", "남", "남성" -> "남"
    "woman", "female", "여", "여성" -> "여"
    else -> value
}

// ── LoginScreen ───────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(
    state: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {

            Text("DailyLog", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
            Text("나의 하루를 기록해보세요", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = username, onValueChange = { username = it },
                label = { Text("아이디") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("비밀번호") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = null)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onLogin(username, password) }),
            )

            if (state is AuthUiState.Error) {
                Text(state.msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { focusManager.clearFocus(); onLogin(username, password) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = state !is AuthUiState.Loading,
            ) {
                if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                else Text("로그인", style = MaterialTheme.typography.titleMedium)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onRegister) { Text("회원가입") }
                Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onForgotPassword) { Text("비밀번호 찾기") }
            }
        }
    }
}

// ── RegisterScreen (5-page flow) ──────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (RegisterReq) -> Unit,
    onBack: () -> Unit,
) {
    var page by remember { mutableStateOf(0) }

    // Page 1
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }

    // Page 2
    var email by remember { mutableStateOf("") }
    var birthday by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var job by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }

    // Page 3
    var selectedPurpose by remember { mutableStateOf("") }
    val purposes = listOf("꾸준히 일기 써보기", "나의 기분을 정리하기", "오늘 있었던 일을 정리하기")

    // Page 4
    val allInterests = listOf("노래","게임","러닝","웹툰","반려동물","SNS","건강","독서","스타트업","재테크","커리어","자기계발","사진","영상","패션","뷰티","강좌","테크","창작","인테리어","드라마","영화","전시","아이들","헬스","요리")
    val selectedInterests = remember { mutableStateListOf<String>() }

    // Page 5
    var privacyConsented by remember { mutableStateOf(false) }
    var pageError by remember { mutableStateOf("") }

    fun validatePage(): Boolean {
        pageError = ""
        return when (page) {
            0 -> when {
                username.isBlank()     -> { pageError = "아이디를 입력해주세요."; false }
                username.length < 3    -> { pageError = "아이디는 3자 이상이어야 합니다."; false }
                password.isBlank()     -> { pageError = "비밀번호를 입력해주세요."; false }
                password.length < 6    -> { pageError = "비밀번호는 6자 이상이어야 합니다."; false }
                password != passwordConfirm -> { pageError = "비밀번호가 일치하지 않습니다."; false }
                nickname.isBlank()     -> { pageError = "닉네임을 입력해주세요."; false }
                else -> true
            }
            1 -> true
            2 -> if (selectedPurpose.isEmpty()) { pageError = "목적을 선택해주세요."; false } else true
            4 -> if (!privacyConsented) { pageError = "개인정보 수집에 동의해주세요."; false } else true
            else -> true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("회원가입 (${page + 1}/5)") },
                navigationIcon = {
                    IconButton(onClick = { if (page > 0) page-- else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LinearProgressIndicator(progress = { (page + 1) / 5f }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))

            when (page) {
                0 -> {
                    Text("기본 정보", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    var pwV by remember { mutableStateOf(false) }
                    var pwcV by remember { mutableStateOf(false) }
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("아이디 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("비밀번호 * (6자 이상)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (pwV) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { pwV = !pwV }) { Icon(if (pwV) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } })
                    OutlinedTextField(value = passwordConfirm, onValueChange = { passwordConfirm = it }, label = { Text("비밀번호 확인 *") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (pwcV) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { pwcV = !pwcV }) { Icon(if (pwcV) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } })
                    OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("닉네임 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                1 -> {
                    Text("추가 정보", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("이메일 *") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    OutlinedTextField(value = birthday, onValueChange = { birthday = it }, label = { Text("생년월일 (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), placeholder = { Text("예: 1995-03-15") })
                    Text("성별", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("남" to "male", "여" to "female", "기타" to "other").forEach { (label, value) ->
                            FilterChip(selected = gender == value, onClick = { gender = if (gender == value) "" else value }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(value = job, onValueChange = { job = it }, label = { Text("직업") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("지역") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                2 -> {
                    Text("일기 목적", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("어떤 목적으로 일기를 쓰시나요?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    purposes.forEach { p ->
                        val sel = selectedPurpose == p
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selectedPurpose = p },
                            colors = CardDefaults.cardColors(containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                            border = if (sel) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        ) {
                            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = sel, onClick = { selectedPurpose = p })
                                Spacer(Modifier.width(8.dp))
                                Text(p, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                3 -> {
                    Text("관심사 선택", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("관심 있는 분야를 선택해주세요 (선택사항)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allInterests.forEach { interest ->
                            val sel = interest in selectedInterests
                            FilterChip(selected = sel, onClick = { if (sel) selectedInterests.remove(interest) else selectedInterests.add(interest) }, label = { Text(interest) })
                        }
                    }
                }
                4 -> {
                    Text("개인정보 수집 동의", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("개인정보 수집 및 이용 동의", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("수집 항목: 아이디, 닉네임, 이메일, 생년월일, 성별, 직업, 지역\n수집 목적: 서비스 제공, 개인화 추천, 감정 분석\n보유 기간: 회원 탈퇴 시까지", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = privacyConsented, onCheckedChange = { privacyConsented = it })
                        Text("개인정보 수집 및 이용에 동의합니다 *", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (pageError.isNotBlank()) Text(pageError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (state is AuthUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            Button(
                onClick = {
                    if (!validatePage()) return@Button
                    if (page < 4) { page++ } else {
                        onRegister(RegisterReq(
                            username = username,
                            email = email,
                            password = password,
                            nickname = nickname,
                            birthDate = birthday.ifBlank { null },
                            gender = gender.ifBlank { "OTHER" },
                            job = job.ifBlank { null },
                            region = region.ifBlank { null },
                        ))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = state !is AuthUiState.Loading,
            ) {
                if (state is AuthUiState.Loading && page == 4) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
                else Text(if (page < 4) "다음" else "회원가입 완료", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

// ── ForgotPasswordScreen ──────────────────────────────────────────────────────

@Composable
fun ForgotPasswordScreen(
    state: AuthUiState,
    onSendCode: (String, (String, String?) -> Unit) -> Unit,
    onResetPassword: (String, String, () -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var resetToken by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("비밀번호 찾기") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (!codeSent) {
                Text("가입한 이메일 주소를 입력하시면 재설정 코드를 발송해드립니다.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("이메일") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (state is AuthUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(onClick = { onSendCode(email) { msg, token -> message = msg; if (token != null) { resetToken = token; codeSent = true } } }, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = state !is AuthUiState.Loading) {
                    if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary) else Text("인증 코드 발송")
                }
            } else {
                Text("새 비밀번호를 설정해주세요.", style = MaterialTheme.typography.bodyMedium)
                var pwV by remember { mutableStateOf(false) }
                OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("새 비밀번호") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (pwV) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { IconButton(onClick = { pwV = !pwV }) { Icon(if (pwV) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } })
                if (state is AuthUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Button(onClick = { onResetPassword(resetToken, newPassword) { onBack() } }, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = state !is AuthUiState.Loading) {
                    if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary) else Text("비밀번호 재설정")
                }
            }
        }
    }
}

// ── OnboardingScreen ──────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(initialPurpose: String? = null, state: OnboardingUiState, onSubmit: (List<String>, List<String>) -> Unit) {
    var selectedPurpose by remember(initialPurpose) { mutableStateOf(initialPurpose.orEmpty()) }
    val selectedInterests = remember { mutableStateListOf<String>() }
    data class CodeItem(val codeId: String, val label: String)
    val purposes = listOf(
        CodeItem("PURPOSE_STEADY", "꾸준히 일기 써보기"),
        CodeItem("PURPOSE_MOOD", "나의 기분을 정리하기"),
        CodeItem("PURPOSE_TODAY", "오늘 있었던 일을 정리하기"),
    )
    val interests = listOf(
        CodeItem("INTEREST_SING", "노래"), CodeItem("INTEREST_GAME", "게임"),
        CodeItem("INTEREST_RUNNING", "러닝"), CodeItem("INTEREST_WEBTOON", "웹툰"),
        CodeItem("INTEREST_PET", "반려동물"), CodeItem("INTEREST_SNS", "SNS"),
        CodeItem("INTEREST_HEALTH", "건강"), CodeItem("INTEREST_READING", "독서"),
        CodeItem("INTEREST_STARTUP", "스타트업"), CodeItem("INTEREST_FINANCE", "재테크"),
        CodeItem("INTEREST_CAREER", "커리어"), CodeItem("INTEREST_SELFDEV", "자기계발"),
        CodeItem("INTEREST_PHOTO", "사진"), CodeItem("INTEREST_VIDEO", "영상"),
        CodeItem("INTEREST_FASHION", "패션"), CodeItem("INTEREST_BEAUTY", "뷰티"),
        CodeItem("INTEREST_LECTURE", "강좌"), CodeItem("INTEREST_TECH", "테크"),
        CodeItem("INTEREST_CREATE", "창작"), CodeItem("INTEREST_INTERIOR", "인테리어"),
        CodeItem("INTEREST_DRAMA", "드라마"), CodeItem("INTEREST_MOVIE", "영화"),
        CodeItem("INTEREST_EXHIBIT", "전시"), CodeItem("INTEREST_IDOL", "아이돌"),
        CodeItem("INTEREST_FITNESS", "헬스"), CodeItem("INTEREST_COOKING", "요리"),
    )

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("DailyLog를 어떻게 활용하시겠어요?", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
        Text("일기 목적을 하나 선택해주세요", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        purposes.forEach { p ->
            val sel = selectedPurpose == p.codeId
            Card(modifier = Modifier.fillMaxWidth().clickable { selectedPurpose = p.codeId },
                colors = CardDefaults.cardColors(containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                border = if (sel) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = sel, onClick = { selectedPurpose = p.codeId })
                    Spacer(Modifier.width(8.dp))
                    Text(p.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Divider()
        Text("관심사를 선택해주세요", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            interests.forEach { item ->
                val sel = item.codeId in selectedInterests
                FilterChip(selected = sel, onClick = { if (sel) selectedInterests.remove(item.codeId) else selectedInterests.add(item.codeId) }, label = { Text(item.label) })
            }
        }
        if (state is OnboardingUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { if (selectedPurpose.isNotBlank()) onSubmit(listOf(selectedPurpose), selectedInterests.toList()) }, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = selectedPurpose.isNotBlank() && state !is OnboardingUiState.Loading) {
            if (state is OnboardingUiState.Loading) CircularProgressIndicator(Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary) else Text("시작하기", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ── HomeScreen (4 cards) ──────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    todayEntry: DiaryEntryRes?,
    nickname: String?,
    onStartCheckin: () -> Unit,
    onViewDiary: () -> Unit,
    onViewFeedback: () -> Unit,
    onViewCalendar: () -> Unit,
    onViewProfile: () -> Unit,
    onViewInsightGraph: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("DailyLog", fontWeight = FontWeight.Bold) }, actions = { IconButton(onClick = onViewProfile) { Icon(Icons.Filled.Person, "프로필") } }) }) { padding ->
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Text(if (nickname.isNullOrBlank()) "안녕하세요!" else "안녕하세요, ${nickname}님!", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                Text(LocalDate.now().format(DateTimeFormatter.ofPattern("M월 d일 EEEE", java.util.Locale.KOREAN)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), onClick = if (todayEntry == null) onStartCheckin else onViewDiary) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("오늘의 일기", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        if (todayEntry == null) {
                            Text("오늘 하루를 기록해보세요", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Button(onClick = onStartCheckin, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("일기 시작하기")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EmotionIcon(todayEntry.dominantEmotion, size = 24.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(todayEntry.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(todayEntry.content, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(modifier = Modifier.weight(1f), onClick = onViewCalendar) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("캘린더", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                    Card(modifier = Modifier.weight(1f), onClick = onViewFeedback) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Insights, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Text("피드백", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), onClick = onViewInsightGraph) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.BarChart, null, modifier = Modifier.size(28.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("웰니스 그래프", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("6가지 웰니스 지표 확인", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ── CheckinScreen ─────────────────────────────────────────────────────────────

@Composable
fun CheckinScreen(
    state: CheckinUiState,
    filledSlots: Set<String>,
    sttEnabled: Boolean,
    sttManager: SttManager,
    ttsManager: TtsManager,
    onAnswer: (Map<String, Any>) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onGenerateDiary: () -> Unit = {},
) {
    val slotNames = listOf("event","emotion","cause","highlight","challenge","tomorrow","reflection")
    var showGenConfirm by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var answerAck by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is CheckinUiState.Question) {
            answerAck = false
            ttsManager.speak(state.q.question ?: "")
        }
    }

    if (showGenConfirm) {
        AlertDialog(
            onDismissRequest = { showGenConfirm = false },
            title = { Text("일기 생성") },
            text = { Text("지금까지 답변한 내용으로 일기를 생성할까요?\n(${filledSlots.size}/7 슬롯 완료)") },
            confirmButton = { TextButton(onClick = { showGenConfirm = false; onGenerateDiary() }) { Text("생성하기") } },
            dismissButton = { TextButton(onClick = { showGenConfirm = false }) { Text("계속 답변하기") } },
        )
    }

    Scaffold(topBar = { TopAppBar(title = { Text("오늘의 체크인") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when (state) {
                is CheckinUiState.Idle, CheckinUiState.LoadingQuestion -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CircularProgressIndicator()
                        Text("질문을 불러오는 중...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                is CheckinUiState.Question -> {
                    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            slotNames.forEach { slot ->
                                Box(Modifier.size(10.dp).clip(CircleShape).background(if (slot in filledSlots) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(state.q.question ?: "", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium), textAlign = TextAlign.Center, lineHeight = 36.sp)
                            if (answerAck) Text("✓ 답변이 기록되었어요", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (sttEnabled) {
                                FloatingActionButton(
                                    onClick = {
                                        if (isListening) { sttManager.stopListening(); isListening = false }
                                        else { isListening = true; sttManager.startListening { text -> isListening = false; if (text.isNotBlank()) { answerAck = true; onAnswer(mapOf("text" to text)) } } }
                                    },
                                    containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(72.dp),
                                ) { Icon(if (isListening) Icons.Filled.Stop else Icons.Filled.Mic, null, modifier = Modifier.size(32.dp)) }
                                Text(if (isListening) "듣고 있어요... 탭하여 종료" else "마이크를 눌러 답변하세요", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                OutlinedTextField(value = textInput, onValueChange = { textInput = it }, label = { Text("답변 입력") }, modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(onSend = { if (textInput.isNotBlank()) { answerAck = true; onAnswer(mapOf("text" to textInput)); textInput = "" } }))
                                Button(onClick = { if (textInput.isNotBlank()) { answerAck = true; onAnswer(mapOf("text" to textInput)); textInput = "" } }, modifier = Modifier.fillMaxWidth()) { Text("답변 저장") }
                            }
                            if (filledSlots.size >= 5) {
                                OutlinedButton(onClick = { showGenConfirm = true }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                                    Text("일기 생성하기 (${filledSlots.size}/7)", style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }
                is CheckinUiState.GeneratingDiary -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        CircularProgressIndicator(Modifier.size(56.dp), strokeWidth = 4.dp)
                        Text("일기를 쓰고 있어요...", style = MaterialTheme.typography.titleMedium)
                        Text("AI가 오늘 하루를 정리하고 있습니다", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                is CheckinUiState.DiaryReady -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("일기가 완성되었어요!", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                is CheckinUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(24.dp)) {
                        Icon(Icons.Filled.ErrorOutline, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                        Text(state.msg, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                        if (state.canRetry) Button(onClick = onRetry) { Text("다시 시도") }
                    }
                }
            }
        }
    }
}

// ── DiaryScreen ───────────────────────────────────────────────────────────────

@Composable
fun DiaryScreen(
    entry: DiaryEntryRes,
    ttsManager: TtsManager,
    onFeedback: () -> Unit,
    onBack: () -> Unit,
    onEdit: (DiaryEditReq) -> Unit,
    onArchive: () -> Unit,
    diaryEditState: DiaryEditState,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showArchiveConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(diaryEditState) { if (diaryEditState is DiaryEditState.Success) showEditDialog = false }

    if (showEditDialog) DiaryEditDialog(entry = entry, onSave = onEdit, onDismiss = { showEditDialog = false })
    if (showArchiveConfirm) AlertDialog(
        onDismissRequest = { showArchiveConfirm = false },
        title = { Text("일기 보관") }, text = { Text("이 일기를 보관함으로 이동할까요?") },
        confirmButton = { TextButton(onClick = { showArchiveConfirm = false; onArchive() }) { Text("보관") } },
        dismissButton = { TextButton(onClick = { showArchiveConfirm = false }) { Text("취소") } },
    )

    Scaffold(topBar = { TopAppBar(
        title = { Text("일기") },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
        actions = {
            IconButton(onClick = { ttsManager.speak(entry.title + ". " + entry.content) }) { Icon(Icons.Filled.VolumeUp, "TTS") }
            IconButton(onClick = { showEditDialog = true }) { Icon(Icons.Filled.Edit, "수정") }
            IconButton(onClick = { showArchiveConfirm = true }) { Icon(Icons.Filled.Archive, "보관") }
        },
    ) }) { padding ->
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EmotionIcon(entry.dominantEmotion, size = 32.dp)
                    Column {
                        Text(runCatching { LocalDate.parse(entry.createdAt.take(10)).format(DateTimeFormatter.ofPattern("M월 d일 EEEE", java.util.Locale.KOREAN)) }.getOrDefault(entry.createdAt.take(10)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(EkmanKo[entry.dominantEmotion] ?: entry.dominantEmotion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item { Text(entry.title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)) }
            if (entry.wellnessMetrics.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("오늘의 웰니스", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            listOf("stability","achievement","energy","connection","joy","ease").forEach { axis ->
                                val value = (entry.wellnessMetrics[axis] ?: 0.5).coerceIn(0.0, 1.0)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(WellnessKo[axis] ?: axis, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(44.dp))
                                    LinearProgressIndicator(progress = { value.toFloat() }, modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)), color = WellnessColors[axis] ?: MaterialTheme.colorScheme.primary)
                                    Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp), textAlign = TextAlign.End)
                                }
                            }
                        }
                    }
                }
            }
            item { Text(entry.content, style = MaterialTheme.typography.bodyLarge, lineHeight = 28.sp) }
            if (entry.highlights.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✨ 오늘의 하이라이트", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            entry.highlights.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                }
            }
            if (entry.challenges.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("💪 어려웠던 점", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            entry.challenges.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                }
            }
            val tomorrowText = entry.tomorrowAction["text"]?.toString()
            if (!tomorrowText.isNullOrBlank()) {
                item {
                    Card {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.CalendarToday, null, tint = MaterialTheme.colorScheme.primary)
                            Column { Text("내일 할 일", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(tomorrowText, style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                }
            }
            if (entry.tags.isNotEmpty()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        entry.tags.forEach { SuggestionChip(onClick = {}, label = { Text("#$it") }) }
                    }
                }
            }
            item { Button(onClick = onFeedback, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Filled.Insights, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("피드백 & 추천 보기") } }
        }
    }
}

// ── DiaryEditDialog ────────────────────────────────────────────────────────────

@Composable
fun DiaryEditDialog(entry: DiaryEntryRes, onSave: (DiaryEditReq) -> Unit, onDismiss: () -> Unit) {
    var title   by remember { mutableStateOf(entry.title) }
    var content by remember { mutableStateOf(entry.content) }
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("일기 수정", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("제목") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("내용") }, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp), maxLines = 10)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("취소") }; Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(DiaryEditReq(title = title, content = content)) }) { Text("저장") }
                }
            }
        }
    }
}

// ── HexagonRadarChart ─────────────────────────────────────────────────────────

@Composable
fun HexagonRadarChart(metrics: Map<String, Double>, modifier: Modifier = Modifier) {
    val axes   = listOf("stability","achievement","energy","connection","joy","ease")
    val values = axes.map { (metrics[it] ?: 0.5).coerceIn(0.0, 1.0).toFloat() }
    val n = axes.size
    Canvas(modifier = modifier) {
        val cx = size.width / 2f; val cy = size.height / 2f
        val r  = minOf(cx, cy) * 0.65f
        val angleStep = (2 * PI / n).toFloat()
        val startAngle = -PI.toFloat() / 2f
        for (level in 1..3) {
            val lr = r * level / 3f
            val path = Path()
            for (i in 0 until n) { val a = startAngle + i * angleStep; val x = cx + lr * cos(a); val y = cy + lr * sin(a); if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
            path.close()
            drawPath(path, Color.Gray.copy(0.2f), style = Stroke(1.dp.toPx()))
        }
        for (i in 0 until n) { val a = startAngle + i * angleStep; drawLine(Color.Gray.copy(0.3f), Offset(cx, cy), Offset(cx + r * cos(a), cy + r * sin(a)), 1.dp.toPx()) }
        val dp = Path()
        for (i in 0 until n) { val a = startAngle + i * angleStep; val rv = r * values[i]; val x = cx + rv * cos(a); val y = cy + rv * sin(a); if (i == 0) dp.moveTo(x, y) else dp.lineTo(x, y) }
        dp.close()
        drawPath(dp, Color(0xFF4A90D9).copy(0.3f))
        drawPath(dp, Color(0xFF4A90D9), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        for (i in 0 until n) { val a = startAngle + i * angleStep; val rv = r * values[i]; drawCircle(Color(0xFF4A90D9), 4.dp.toPx(), Offset(cx + rv * cos(a), cy + rv * sin(a))) }
    }
}

// ── HalfStarRating ────────────────────────────────────────────────────────────

@Composable
fun HalfStarRating(value: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (star in 1..5) {
            val full = value >= star * 2; val half = value == star * 2 - 1
            Box(Modifier.size(36.dp).pointerInput(star) { detectTapGestures { offset -> onValueChange(if (offset.x < size.width / 2f) star * 2 - 1 else star * 2) } }, contentAlignment = Alignment.Center) {
                Text(if (full) "★" else if (half) "⯨" else "☆", color = if (full || half) Color(0xFFFFC107) else Color(0xFFBDBDBD), fontSize = 28.sp)
            }
        }
    }
}

// ── FeedbackScreen ─────────────────────────────────────────────────────────────

@Composable
fun FeedbackScreen(
    state: FeedbackUiState,
    onItemChosen: (String) -> Unit,
    onRating: (String, Int) -> Unit,
    onComplete: (String, Map<String, Double>?) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onSchedule: () -> Unit = {},
) {
    Scaffold(topBar = { TopAppBar(title = { Text("피드백 & 추천") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        when (state) {
            is FeedbackUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) { CircularProgressIndicator(); Text("피드백을 생성하고 있어요...") } }
            is FeedbackUiState.Error   -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(24.dp)) { Icon(Icons.Filled.ErrorOutline, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error); Text(state.msg, textAlign = TextAlign.Center); Button(onClick = onRetry) { Text("다시 시도") } } }
            is FeedbackUiState.Ready   -> {
                val res = state.res
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize().padding(padding)) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("오늘의 웰니스", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(res.insight.statement, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
                            }
                            HexagonRadarChart(metrics = res.wellnessMetrics.ifEmpty { mapOf("stability" to 0.5,"achievement" to 0.5,"energy" to 0.5,"connection" to 0.5,"joy" to 0.5,"ease" to 0.5) }, modifier = Modifier.size(140.dp))
                        }
                    }
                    if (res.wellnessMetrics.isNotEmpty()) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("stability","achievement","energy","connection","joy","ease").forEach { axis ->
                                        val pct = res.insight.wellnessPct[axis] ?: 50
                                        val value = (res.wellnessMetrics[axis] ?: 0.5).coerceIn(0.0, 1.0)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Box(Modifier.size(8.dp).clip(CircleShape).background(WellnessColors[axis] ?: Color.Gray))
                                            Text(WellnessKo[axis] ?: axis, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(40.dp))
                                            LinearProgressIndicator(progress = { value.toFloat() }, modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)), color = WellnessColors[axis] ?: MaterialTheme.colorScheme.primary)
                                            Text("상위 ${100 - pct}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(50.dp), textAlign = TextAlign.End)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Text("오늘의 추천 활동", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) }
                    items(res.recommendations) { rec -> RecItemCard(rec = rec, onChosen = { onItemChosen(rec.itemId) }, onRating = { r -> onRating(rec.itemId, r) }, onComplete = { onComplete(rec.itemId, null) }) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.Home, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("홈으로") }
                            Button(onClick = onSchedule, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.CalendarMonth, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("일정 추가") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecItemCard(rec: RecItem, onChosen: () -> Unit, onRating: (Int) -> Unit, onComplete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var userRating by remember { mutableStateOf(0) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(when (rec.category) { "exercise" -> "🏃"; "meditation" -> "🧘"; "social" -> "👥"; "creative" -> "🎨"; "learning" -> "📚"; "rest" -> "😴"; else -> "✨" }, fontSize = 24.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(rec.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    if (rec.desc.isNotBlank()) Text(rec.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                SuggestionChip(onClick = {}, label = { Text("${rec.duration}분") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onChosen(); expanded = !expanded }, modifier = Modifier.weight(1f)) { Text("선택") }
                if (expanded) OutlinedButton(onClick = onComplete, modifier = Modifier.weight(1f)) { Text("완료") }
            }
            if (expanded) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("평가:", style = MaterialTheme.typography.labelSmall)
                    for (i in 1..5) {
                        IconButton(onClick = { userRating = i; onRating(i) }, modifier = Modifier.size(28.dp)) {
                            Text(if (i <= userRating) "★" else "☆", color = if (i <= userRating) Color(0xFFFFC107) else Color.Gray, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

// ── CalendarScreen ─────────────────────────────────────────────────────────────

@Composable
fun CalendarScreen(
    month: YearMonth,
    entries: List<CalendarItem>,
    dayState: CalendarDayState,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDay: (String) -> Unit,
    onViewEntry: (String) -> Unit,
    onViewFeedback: () -> Unit,
    onAddEvent: (String) -> Unit,
    onCreateEvent: (CalendarEventReq) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedDate by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    val entryByDate = entries.groupBy { it.date }
    val today = LocalDate.now().toString()

    if (showAddDialog && selectedDate.isNotBlank()) {
        AddCalendarEventDialog(initialDate = selectedDate, onSave = { req -> onCreateEvent(req); showAddDialog = false }, onDismiss = { showAddDialog = false })
    }

    Scaffold(topBar = { TopAppBar(title = { Text("${month.year}년 ${month.monthValue}월") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrev) { Icon(Icons.Filled.ChevronLeft, "이전 달") }
                Text("${month.year}년 ${month.monthValue}월", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                IconButton(onClick = onNext) { Icon(Icons.Filled.ChevronRight, "다음 달") }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                listOf("일","월","화","수","목","금","토").forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            Divider()
            val firstDay = month.atDay(1).dayOfWeek.value % 7
            val daysInMonth = month.lengthOfMonth()
            LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                items(firstDay) { Box(Modifier.aspectRatio(1f)) }
                items(daysInMonth) { idx ->
                    val day = idx + 1
                    val dateStr = "${month.year}-${month.monthValue.toString().padStart(2,'0')}-${day.toString().padStart(2,'0')}"
                    val hasEntry = entryByDate.containsKey(dateStr)
                    val isToday = dateStr == today; val isSelected = dateStr == selectedDate
                    val emotion = entryByDate[dateStr]?.firstOrNull()?.dominantEmotion ?: ""
                    Box(Modifier.aspectRatio(1f).padding(2.dp).clip(CircleShape).background(when { isSelected -> MaterialTheme.colorScheme.primaryContainer; isToday -> MaterialTheme.colorScheme.secondaryContainer; else -> Color.Transparent }).clickable { selectedDate = dateStr; onDay(dateStr) }, contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(day.toString(), style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal))
                            if (hasEntry) EmotionIcon(emotion, size = 12.dp)
                        }
                    }
                }
            }
            Divider()
            if (selectedDate.isNotBlank()) {
                when (dayState) {
                    is CalendarDayState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    is CalendarDayState.Ready -> {
                        val dayRes = dayState.day
                        Column(Modifier.fillMaxWidth().weight(0.5f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val fmt = runCatching { LocalDate.parse(selectedDate).format(DateTimeFormatter.ofPattern("M월 d일 EEEE", java.util.Locale.KOREAN)) }.getOrDefault(selectedDate)
                            Text(fmt, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (dayRes.diaries.isNotEmpty()) {
                                    OutlinedButton(onClick = { onViewEntry(dayRes.diaries.first().entryId) }, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.Book, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("일기 보기", style = MaterialTheme.typography.labelMedium) }
                                    OutlinedButton(onClick = onViewFeedback, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.Insights, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("피드백", style = MaterialTheme.typography.labelMedium) }
                                }
                                OutlinedButton(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f)) { Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("일정 추가", style = MaterialTheme.typography.labelMedium) }
                            }
                            if (dayRes.events.isNotEmpty()) {
                                Text("일정", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                dayRes.events.forEach { ev ->
                                    Card(Modifier.fillMaxWidth()) {
                                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(ev.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                                                if (ev.startTime.isNotBlank()) Text(ev.startTime + if (ev.endTime.isNotBlank()) " ~ ${ev.endTime}" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                if (ev.source == "ai_auto") Text("AI 자동 생성", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            }
                                            IconButton(onClick = { onDeleteEvent(ev.eventId) }) { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

// ── AddCalendarEventDialog ────────────────────────────────────────────────────

@Composable
fun AddCalendarEventDialog(
    initialDate: String,
    initialTitle: String = "",
    initialPlace: String = "",
    initialHasSpecificTime: Boolean = false,
    initialHasAlarm: Boolean = false,
    initialStartTime: String = "",
    onDelete: (() -> Unit)? = null,
    onSave: (CalendarEventReq) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var place by remember(initialPlace) { mutableStateOf(initialPlace) }
    var hasSpecificTime by remember(initialHasSpecificTime) { mutableStateOf(initialHasSpecificTime) }
    var hasAlarm by remember(initialHasAlarm) { mutableStateOf(initialHasAlarm) }
    var startTime by remember(initialStartTime) { mutableStateOf(initialStartTime) }
    var showTimePicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val context = LocalContext.current
    val popupPaper = R.drawable.calendar_add_event_popup_background

    if (showTimePicker) {
        WheelTimePickerDialog(
            initialTime = startTime.ifBlank { "09:00" },
            onDismiss = { showTimePicker = false },
            onConfirm = {
                startTime = it
                showTimePicker = false
            },
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        AddCalendarEventDialogContent(
            initialDate = initialDate,
            title = title,
            onTitleChange = { title = it },
            place = place,
            onPlaceChange = { place = it },
            hasSpecificTime = hasSpecificTime,
            onHasSpecificTimeChange = {
                hasSpecificTime = it
                if (!it) startTime = ""
            },
            hasAlarm = hasAlarm,
            onHasAlarmChange = { hasAlarm = it },
            startTime = startTime,
            onStartTimeClick = { if (hasSpecificTime) showTimePicker = true },
            error = error,
            onDismiss = onDismiss,
            onDelete = onDelete,
            onSaveClick = {
                if (title.isBlank()) {
                    error = "제목을 입력해주세요."
                    return@AddCalendarEventDialogContent
                }
                if (hasSpecificTime && startTime.isBlank()) {
                    error = "시작 시간을 선택해주세요."
                    return@AddCalendarEventDialogContent
                }
                val metaDescription = buildString {
                    if (place.isNotBlank()) append("장소: $place")
                    if (hasAlarm) {
                        if (isNotBlank()) append("\n")
                        append("알람: 사용")
                    }
                }
                onSave(
                    CalendarEventReq(
                        dateLocal = initialDate,
                        title = title,
                        description = metaDescription.ifBlank { null },
                        startTime = startTime.takeIf { hasSpecificTime && it.isNotBlank() },
                        endTime = null,
                    )
                )
            },
            popupPaper = popupPaper,
        )
    }
}

@Composable
internal fun AddCalendarEventDialogContent(
    initialDate: String,
    title: String,
    onTitleChange: (String) -> Unit,
    place: String,
    onPlaceChange: (String) -> Unit,
    hasSpecificTime: Boolean,
    onHasSpecificTimeChange: (Boolean) -> Unit,
    hasAlarm: Boolean,
    onHasAlarmChange: (Boolean) -> Unit,
    startTime: String,
    onStartTimeClick: () -> Unit,
    error: String,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSaveClick: () -> Unit,
    popupPaper: Int = R.drawable.calendar_add_event_popup_background,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(847.dp),
        ) {
            Image(
                painter = painterResource(id = popupPaper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(start = 28.dp, end = 28.dp, top = 170.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    "일정 추가",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF5C4335),
                )
                Text(
                    initialDate,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily),
                    color = Color(0xFF9F7F6D),
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("제목", fontFamily = AppBodyFamily) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = AppBodyFamily),
                    shape = RoundedCornerShape(12.dp),
                )

                CalendarToggleRow(
                    label = "특정시간 일정",
                    checked = hasSpecificTime,
                    onCheckedChange = onHasSpecificTimeChange,
                )

                CalendarFieldBox(
                    label = "시작 시간",
                    value = if (hasSpecificTime) startTime.ifBlank { "시간 선택" } else "종일 일정",
                    enabled = hasSpecificTime,
                    onClick = onStartTimeClick,
                )

                OutlinedTextField(
                    value = place,
                    onValueChange = onPlaceChange,
                    label = { Text("장소 입력", fontFamily = AppBodyFamily) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontFamily = AppBodyFamily),
                    shape = RoundedCornerShape(12.dp),
                )

                CalendarToggleRow(
                    label = "알람 설정",
                    checked = hasAlarm,
                    onCheckedChange = onHasAlarmChange,
                )

                if (error.isNotBlank()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppBodyFamily),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 28.dp, bottom = 127.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("삭제", fontFamily = AppBodyFamily, color = Color(0xFFD06A62))
                    }
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss) {
                    Text("취소", fontFamily = AppBodyFamily, color = Color(0xFF8F6D5A))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onSaveClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD6A46B),
                        contentColor = Color.White,
                    ),
                ) {
                    Text("저장", fontFamily = AppBodyFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CalendarToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Medium,
            ),
            color = Color(0xFF5C4335),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFD6A46B),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE8D9CC),
            ),
        )
    }
}

@Composable
private fun CalendarFieldBox(
    label: String,
    value: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Medium,
            ),
            color = if (enabled) Color(0xFF5C4335) else Color(0xFFB49A89),
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick),
            color = if (enabled) Color(0xFFFFFCF8) else Color(0xFFF2ECE6),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFE0CDBF)),
        ) {
            Text(
                text = value,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                color = if (enabled) Color(0xFF6A5041) else Color(0xFFB49A89),
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AppBodyFamily),
            )
        }
    }
}

@Composable
private fun WheelTimePickerDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val parts = initialTime.split(":")
    var selectedHour by remember { mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull() ?: 9) }
    var selectedMinute by remember { mutableIntStateOf(parts.getOrNull(1)?.toIntOrNull() ?: 0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "시작 시간 설정",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color(0xFF5C4335),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CalendarNumberPicker(
                        value = selectedHour,
                        range = 0..23,
                        format = { "%02d".format(it) },
                        onValueChange = { selectedHour = it },
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AppBodyFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color(0xFF8B6754),
                    )
                    CalendarNumberPicker(
                        value = selectedMinute,
                        range = 0..59,
                        format = { "%02d".format(it) },
                        onValueChange = { selectedMinute = it },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("취소", fontFamily = AppBodyFamily)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm("%02d:%02d".format(selectedHour, selectedMinute)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD6A46B)),
                    ) {
                        Text("확인", fontFamily = AppBodyFamily, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarNumberPicker(
    value: Int,
    range: IntRange,
    format: (Int) -> String,
    onValueChange: (Int) -> Unit,
) {
    AndroidView(
        factory = { context ->
            NumberPicker(context).apply {
                minValue = range.first
                maxValue = range.last
                wrapSelectorWheel = true
                descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
                setOnValueChangedListener { _, _, newVal -> onValueChange(newVal) }
            }
        },
        update = { picker ->
            picker.minValue = range.first
            picker.maxValue = range.last
            picker.displayedValues = Array(range.last - range.first + 1) { index ->
                format(range.first + index)
            }
            if (picker.value != value) picker.value = value
        },
        modifier = Modifier.size(width = 92.dp, height = 140.dp),
    )
}

// ── ProfileScreen ─────────────────────────────────────────────────────────────

@Composable
fun ProfileScreen(
    profileState: ProfileUiState,
    updating: Boolean,
    onUpdateProfile: (String?, String?, String?, String?) -> Unit,
    onChangePassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: (onDone: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("프로필") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        when (profileState) {
            is ProfileUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is ProfileUiState.Error   -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(profileState.msg, color = MaterialTheme.colorScheme.error) }
            is ProfileUiState.Ready   -> {
                val profile = profileState.profile
                                var nickname by remember { mutableStateOf(profile.nickname.ifBlank { profile.username }) }
                var editMode by remember { mutableStateOf(false) }
                var showPwDialog by remember { mutableStateOf(false) }
                var showDeleteConfirm by remember { mutableStateOf(false) }
                var showLogoutConfirm by remember { mutableStateOf(false) }
                var pwMessage by remember { mutableStateOf("") }

                if (showPwDialog) ChangePasswordDialog(onSave = { cur, new -> onChangePassword(cur, new) { ok, msg -> pwMessage = msg; if (ok) showPwDialog = false } }, onDismiss = { showPwDialog = false; pwMessage = "" }, errorMsg = pwMessage)
                if (showDeleteConfirm) AlertDialog(onDismissRequest = { showDeleteConfirm = false }, title = { Text("회원 탈퇴") }, text = { Text("정말로 탈퇴하시겠습니까?\n모든 데이터가 삭제됩니다.") }, confirmButton = { TextButton(onClick = { showDeleteConfirm = false; onDeleteAccount {} }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("탈퇴") } }, dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("취소") } })
                if (showLogoutConfirm) AlertDialog(onDismissRequest = { showLogoutConfirm = false }, title = { Text("로그아웃") }, text = { Text("로그아웃 하시겠습니까?") }, confirmButton = { TextButton(onClick = { showLogoutConfirm = false; onLogout() }) { Text("로그아웃") } }, dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("취소") } })

                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize().padding(padding)) {
                    item {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                    Text(profile.nickname.ifBlank { profile.username }.take(1), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineMedium)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(profile.nickname.ifBlank { profile.username }, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                                Text(profile.username, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                if (!profile.username.isNullOrBlank()) Text("@${profile.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text("프로필 수정", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { if (editMode) onUpdateProfile(nickname.ifBlank { null }, null, null, null); editMode = !editMode }) { Text(if (editMode) "저장" else "편집") }
                                }
                                OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("닉네임") }, singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = editMode)
                                if (updating) LinearProgressIndicator(Modifier.fillMaxWidth())
                            }
                        }
                    }
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("계정 정보", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                if (!profile.username.isNullOrBlank()) ProfileInfoRow("아이디", profile.username)
                                if (profile.nickname.isNotBlank()) ProfileInfoRow("닉네임", profile.nickname)
                                if (!profile.birthDate.isNullOrBlank()) ProfileInfoRow("생년월일", profile.birthDate)
                                if (!profile.gender.isNullOrBlank()) ProfileInfoRow("성별", genderToDisplay(profile.gender))
                                if (!profile.job.isNullOrBlank()) ProfileInfoRow("직업", profile.job)
                                if (!profile.region.isNullOrBlank()) ProfileInfoRow("지역", profile.region)
                            }
                        }
                    }
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                ListItem(headlineContent = { Text("비밀번호 변경") }, leadingContent = { Icon(Icons.Filled.Lock, null) }, trailingContent = { Icon(Icons.Filled.ChevronRight, null) }, modifier = Modifier.clickable { showPwDialog = true })
                            }
                        }
                    }
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                ListItem(headlineContent = { Text("로그아웃") }, leadingContent = { Icon(Icons.Filled.Logout, null) }, modifier = Modifier.clickable { showLogoutConfirm = true })
                                Divider(Modifier.padding(horizontal = 16.dp))
                                ListItem(headlineContent = { Text("회원 탈퇴", color = MaterialTheme.colorScheme.error) }, leadingContent = { Icon(Icons.Filled.DeleteForever, null, tint = MaterialTheme.colorScheme.error) }, modifier = Modifier.clickable { showDeleteConfirm = true })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ChangePasswordDialog(onSave: (String, String) -> Unit, onDismiss: () -> Unit, errorMsg: String) {
    var current by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var curV by remember { mutableStateOf(false) }
    var newV by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("비밀번호 변경", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("현재 비밀번호") }, singleLine = true, modifier = Modifier.fillMaxWidth(), visualTransformation = if (curV) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { IconButton(onClick = { curV = !curV }) { Icon(if (curV) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } })
                OutlinedTextField(value = newPw, onValueChange = { newPw = it }, label = { Text("새 비밀번호") }, singleLine = true, modifier = Modifier.fillMaxWidth(), visualTransformation = if (newV) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { IconButton(onClick = { newV = !newV }) { Icon(if (newV) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null) } })
                if (errorMsg.isNotBlank()) Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("취소") }; Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(current, newPw) }) { Text("변경") }
                }
            }
        }
    }
}

// ── InsightGraphScreen ─────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightGraphScreen(
    state: InsightUiState,
    range: String,
    selectedAxis: String?,
    onRangeChange: (String) -> Unit,
    onAxisChange: (String?) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("웰니스 그래프") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("week" to "주간", "month" to "월간").forEach { (key, label) -> FilterChip(selected = range == key, onClick = { onRangeChange(key) }, label = { Text(label) }) }
            }
            val axisOptions = listOf(null to "전체") + listOf("stability","achievement","energy","connection","joy","ease").map { it to (WellnessKo[it] ?: it) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                axisOptions.forEach { (key, label) ->
                    FilterChip(selected = selectedAxis == key, onClick = { onAxisChange(key) }, label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = (if (key != null) WellnessColors[key] else MaterialTheme.colorScheme.primary) ?: MaterialTheme.colorScheme.primary, selectedLabelColor = Color.White))
                }
            }
            when (state) {
                is InsightUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is InsightUiState.Error   -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.msg, color = MaterialTheme.colorScheme.error) }
                is InsightUiState.Ready   -> {
                    val points = state.graph.toPoints()
                    if (points.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) { Text("아직 데이터가 없어요.\n일기를 작성하면 그래프가 표시됩니다.", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        val displayAxes = if (selectedAxis != null) listOf(selectedAxis) else listOf("stability","achievement","energy","connection","joy","ease")
                        Card(Modifier.fillMaxWidth()) {
                            Canvas(Modifier.fillMaxWidth().height(200.dp).padding(16.dp)) {
                                val padL = 32.dp.toPx(); val padR = 16.dp.toPx(); val padT = 16.dp.toPx(); val padB = 24.dp.toPx()
                                val chartW = size.width - padL - padR; val chartH = size.height - padT - padB
                                for (i in 0..4) { val y = padT + chartH * (1f - i / 4f); drawLine(Color.Gray.copy(0.2f), Offset(padL, y), Offset(padL + chartW, y), 1.dp.toPx()) }
                                if (points.size < 2) return@Canvas
                                val stepX = chartW / (points.size - 1).coerceAtLeast(1).toFloat()
                                displayAxes.forEach { axis ->
                                    val color = WellnessColors[axis] ?: Color.Blue
                                    val path = Path()
                                    points.forEachIndexed { i, pt ->
                                        val v = when (axis) { "stability" -> pt.stability; "achievement" -> pt.achievement; "energy" -> pt.energy; "connection" -> pt.connection; "joy" -> pt.joy; "ease" -> pt.ease; else -> 0.5 }.coerceIn(0.0, 1.0).toFloat()
                                        val x = padL + i * stepX; val y = padT + chartH * (1f - v)
                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                                    points.forEachIndexed { i, pt ->
                                        val v = when (axis) { "stability" -> pt.stability; "achievement" -> pt.achievement; "energy" -> pt.energy; "connection" -> pt.connection; "joy" -> pt.joy; "ease" -> pt.ease; else -> 0.5 }.coerceIn(0.0, 1.0).toFloat()
                                        drawCircle(color, 4.dp.toPx(), Offset(padL + i * stepX, padT + chartH * (1f - v)))
                                    }
                                }
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            displayAxes.forEach { axis -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Box(Modifier.size(10.dp).clip(CircleShape).background(WellnessColors[axis] ?: Color.Gray)); Text(WellnessKo[axis] ?: axis, style = MaterialTheme.typography.labelSmall) } }
                        }
                        LazyColumn(Modifier.weight(1f)) {
                            items(points.reversed()) { pt ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(pt.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (selectedAxis == null) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            listOf("stability","achievement","energy","connection","joy","ease").forEach { axis ->
                                                val v = when (axis) { "stability" -> pt.stability; "achievement" -> pt.achievement; "energy" -> pt.energy; "connection" -> pt.connection; "joy" -> pt.joy; "ease" -> pt.ease; else -> 0.5 }
                                                Box(Modifier.size(16.dp).clip(CircleShape).background((WellnessColors[axis] ?: Color.Gray).copy(v.toFloat().coerceIn(0.2f, 1f))))
                                            }
                                        }
                                    } else {
                                        val v = when (selectedAxis) { "stability" -> pt.stability; "achievement" -> pt.achievement; "energy" -> pt.energy; "connection" -> pt.connection; "joy" -> pt.joy; "ease" -> pt.ease; else -> 0.5 }
                                        Text("${(v * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Divider()
                            }
                        }
                    }
                }
            }
        }
    }
}

private val PreviewDiaryEntry = DiaryEntryRes(
    entryId = "entry-1",
    title = "비 오는 날의 기록",
    content = "오늘은 비가 와서 차분하게 하루를 정리했다. 오전에는 업무를 마무리했고 저녁에는 산책 대신 집에서 쉬었다.",
    tags = listOf("비", "휴식", "정리"),
    dominantEmotion = "happiness",
    ekmanEmotions = mapOf("happiness" to 0.72, "neutral" to 0.28),
    wellnessMetrics = mapOf(
        "stability" to 0.78,
        "achievement" to 0.64,
        "energy" to 0.52,
        "connection" to 0.58,
        "joy" to 0.74,
        "ease" to 0.81,
    ),
    highlights = listOf("회의 자료 정리 완료", "저녁에 책 30페이지 읽기"),
    challenges = listOf("오후 집중력이 잠시 떨어짐"),
    tomorrowAction = mapOf("text" to "점심 전에 산책 15분 하기"),
    createdAt = "2026-03-13T09:00:00",
)

private val PreviewFeedback = FeedbackRes(
    insight = InsightData(
        statement = "오늘은 안정감과 여유가 비교적 높게 나타났어요.",
        wellnessPct = mapOf(
            "stability" to 22,
            "achievement" to 40,
            "energy" to 55,
            "connection" to 48,
            "joy" to 31,
            "ease" to 18,
        ),
    ),
    recommendations = listOf(
        RecItem(itemId = "rec-1", title = "따뜻한 차 마시며 하루 정리", desc = "5분만 조용히 오늘을 돌아보세요.", category = "rest", duration = 5),
        RecItem(itemId = "rec-2", title = "가벼운 산책", desc = "기분 전환과 활력 회복에 도움이 됩니다.", category = "exercise", duration = 15),
    ),
    recId = 1,
    wellnessMetrics = mapOf(
        "stability" to 0.78,
        "achievement" to 0.64,
        "energy" to 0.52,
        "connection" to 0.58,
        "joy" to 0.74,
        "ease" to 0.81,
    ),
)

private val PreviewCalendarDay = CalendarDayRes(
    date = "2026-03-13",
    diaries = listOf(PreviewDiaryEntry),
    events = listOf(
        CalendarEventRes(
            eventId = "event-1",
            dateLocal = "2026-03-13",
            title = "팀 회고",
            startTime = "17:00",
            endTime = "18:00",
            source = "manual",
        )
    ),
)

private val PreviewProfile = ProfileRes(
    userId = "user-1",
    email = "preview@example.com",
    username = "dailylog_user",
    nickname = "하루",
    gender = "OTHER",
    birthDate = "1998-03-12",
    job = "개발자",
    region = "서울",
    createdAt = "2026-01-01T00:00:00",
    purposes = listOf(CommonCodeRes(codeId = "steady", codeName = "꾸준히 일기 써보기")),
    interests = listOf(
        CommonCodeRes(codeId = "book", codeName = "독서"),
        CommonCodeRes(codeId = "run", codeName = "러닝"),
    ),
)

private val PreviewInsightGraph = InsightGraphRes(
    entries = listOf(
        InsightGraphEntry(date = "03-07", wellnessScores = mapOf("stability" to 0.55, "achievement" to 0.48, "energy" to 0.44, "connection" to 0.60, "joy" to 0.52, "ease" to 0.57)),
        InsightGraphEntry(date = "03-08", wellnessScores = mapOf("stability" to 0.62, "achievement" to 0.58, "energy" to 0.49, "connection" to 0.63, "joy" to 0.56, "ease" to 0.61)),
        InsightGraphEntry(date = "03-09", wellnessScores = mapOf("stability" to 0.70, "achievement" to 0.66, "energy" to 0.51, "connection" to 0.59, "joy" to 0.64, "ease" to 0.68)),
        InsightGraphEntry(date = "03-10", wellnessScores = mapOf("stability" to 0.73, "achievement" to 0.60, "energy" to 0.57, "connection" to 0.62, "joy" to 0.69, "ease" to 0.72)),
        InsightGraphEntry(date = "03-11", wellnessScores = mapOf("stability" to 0.68, "achievement" to 0.63, "energy" to 0.54, "connection" to 0.58, "joy" to 0.66, "ease" to 0.70)),
        InsightGraphEntry(date = "03-12", wellnessScores = mapOf("stability" to 0.76, "achievement" to 0.69, "energy" to 0.59, "connection" to 0.65, "joy" to 0.71, "ease" to 0.78)),
        InsightGraphEntry(date = "03-13", wellnessScores = mapOf("stability" to 0.78, "achievement" to 0.64, "energy" to 0.52, "connection" to 0.58, "joy" to 0.74, "ease" to 0.81)),
    ),
)

@Preview(name = "Onboarding Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Onboarding Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Onboarding Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun OnboardingScreenPreview() {
    MaterialTheme {
        OnboardingScreen(
            initialPurpose = "꾸준히 일기 써보기",
            state = OnboardingUiState.Idle,
            onSubmit = { _, _ -> },
        )
    }
}

@Preview(name = "Home Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Home Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Home Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            todayEntry = PreviewDiaryEntry,
            nickname = "하루",
            onStartCheckin = {},
            onViewDiary = {},
            onViewFeedback = {},
            onViewCalendar = {},
            onViewProfile = {},
            onViewInsightGraph = {},
        )
    }
}

@Preview(name = "Diary Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Diary Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Diary Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun DiaryScreenPreview() {
    MaterialTheme {
        DiaryScreen(
            entry = PreviewDiaryEntry,
            ttsManager = com.dailylog.util.TtsManager(androidx.compose.ui.platform.LocalContext.current),
            onFeedback = {},
            onBack = {},
            onEdit = {},
            onArchive = {},
            diaryEditState = DiaryEditState.Idle,
        )
    }
}

@Preview(name = "Feedback Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Feedback Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Feedback Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun FeedbackScreenPreview() {
    MaterialTheme {
        FeedbackScreen(
            state = FeedbackUiState.Ready(PreviewFeedback),
            onItemChosen = {},
            onRating = { _, _ -> },
            onComplete = { _, _ -> },
            onRetry = {},
            onBack = {},
        )
    }
}

@Preview(name = "Calendar Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Calendar Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Calendar Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CalendarScreenPreview() {
    MaterialTheme {
        CalendarScreen(
            month = YearMonth.of(2026, 3),
            entries = listOf(
                CalendarItem(
                    date = "2026-03-13",
                    entryId = PreviewDiaryEntry.entryId,
                    title = PreviewDiaryEntry.title,
                    dominantEmotion = PreviewDiaryEntry.dominantEmotion,
                    wellnessMetrics = PreviewDiaryEntry.wellnessMetrics,
                )
            ),
            dayState = CalendarDayState.Ready(PreviewCalendarDay),
            onPrev = {},
            onNext = {},
            onDay = {},
            onViewEntry = {},
            onViewFeedback = {},
            onAddEvent = {},
            onCreateEvent = {},
            onDeleteEvent = {},
            onBack = {},
        )
    }
}

@Preview(name = "Calendar Screen With Add Event Popup (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Calendar Screen With Add Event Popup (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Calendar Screen With Add Event Popup (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun CalendarScreenWithAddEventPopupPreview() {
    MaterialTheme {
        Box {
            CalendarScreen(
                month = YearMonth.of(2026, 3),
                entries = listOf(
                    CalendarItem(
                        date = "2026-03-13",
                        entryId = PreviewDiaryEntry.entryId,
                        title = PreviewDiaryEntry.title,
                        dominantEmotion = PreviewDiaryEntry.dominantEmotion,
                        wellnessMetrics = PreviewDiaryEntry.wellnessMetrics,
                    )
                ),
                dayState = CalendarDayState.Ready(PreviewCalendarDay),
                onPrev = {},
                onNext = {},
                onDay = {},
                onViewEntry = {},
                onViewFeedback = {},
                onAddEvent = {},
                onCreateEvent = {},
                onDeleteEvent = {},
                onBack = {},
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                AddCalendarEventDialogContent(
                    initialDate = "2026-03-13",
                    title = "팀 회의",
                    onTitleChange = {},
                    place = "서울 강남구",
                    onPlaceChange = {},
                    hasSpecificTime = true,
                    onHasSpecificTimeChange = {},
                    hasAlarm = true,
                    onHasAlarmChange = {},
                    startTime = "09:30",
                    onStartTimeClick = {},
                    error = "",
                    onDismiss = {},
                    onSaveClick = {},
                    onDelete = null,
                )
            }
        }
    }
}

@Preview(name = "Profile Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Profile Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Profile Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreen(
            profileState = ProfileUiState.Ready(PreviewProfile),
            updating = false,
            onUpdateProfile = { _, _, _, _ -> },
            onChangePassword = { _, _, done -> done(true, "변경되었습니다.") },
            onLogout = {},
            onDeleteAccount = { done -> done(false) },
            onBack = {},
        )
    }
}

@Preview(name = "Insight Graph Screen (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Insight Graph Screen (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Insight Graph Screen (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun InsightGraphScreenPreview() {
    MaterialTheme {
        InsightGraphScreen(
            state = InsightUiState.Ready(PreviewInsightGraph),
            range = "week",
            selectedAxis = null,
            onRangeChange = {},
            onAxisChange = {},
            onBack = {},
        )
    }
}

@Preview(name = "Edit Diary Dialog (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Edit Diary Dialog (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Edit Diary Dialog (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun DiaryEditDialogPreview() {
    MaterialTheme {
        DiaryEditDialog(
            entry = PreviewDiaryEntry,
            onSave = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Add Event Dialog (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Add Event Dialog (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Add Event Dialog (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun AddCalendarEventDialogPreview() {
    MaterialTheme {
        AddCalendarEventDialogContent(
            initialDate = "2026-03-13",
            title = "팀 회의",
            onTitleChange = {},
            place = "서울 강남구",
            onPlaceChange = {},
            hasSpecificTime = true,
            onHasSpecificTimeChange = {},
            hasAlarm = true,
            onHasAlarmChange = {},
            startTime = "09:30",
            onStartTimeClick = {},
            error = "",
            onDismiss = {},
            onSaveClick = {},
            onDelete = null,
        )
    }
}
