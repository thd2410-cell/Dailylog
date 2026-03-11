package com.dailylog.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.dailylog.data.remote.dto.*
import com.dailylog.util.SttManager
import com.dailylog.util.TtsManager
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// ── 디자인 토큰 ──────────────────────────────────────────────────────────────
object DL {
    val Cream   = Color(0xFFF7F3EE)
    val Ink     = Color(0xFF1A1614)
    val Soft    = Color(0xFF7A6F68)
    val Line    = Color(0xFFE4DDD6)
    val Accent  = Color(0xFFC26A3D)
    val Accent2 = Color(0xFF4A7C8E)
    val Green   = Color(0xFF4A8C6A)
    val CardBg  = Color(0xFFFFFFFF)
}

// ─────────────────────────────────────────────────────────────────────────────
// HomeScreen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HomeScreen(
    todayEntry: DiaryEntryRes?,
    nickname: String? = null,
    onStartCheckin: () -> Unit,
    onViewDiary: () -> Unit,
    onViewFeedback: () -> Unit,
    onViewCalendar: () -> Unit,
    onViewProfile: () -> Unit = {},
) {
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy년 M월 d일 (EEE)", java.util.Locale.KOREAN))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DL.Cream)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 88.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(24.dp, 32.dp, 16.dp, 0.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(20.dp), color = DL.Ink) {
                    Text("📅  $today", color = DL.Cream, fontSize = 12.sp,
                        fontWeight = FontWeight.Medium, modifier = Modifier.padding(12.dp, 6.dp))
                }
                Spacer(Modifier.height(16.dp))
                val greet = if (!nickname.isNullOrBlank()) "안녕하세요, ${nickname}님!\n오늘 하루 어떠셨나요?"
                            else "안녕하세요,\n오늘 하루 어떠셨나요?"
                Text(greet, fontSize = 28.sp, fontWeight = FontWeight.Light, lineHeight = 38.sp, color = DL.Ink)
                Text("잠깐 대화하며 오늘을 기록해보세요.",
                    fontSize = 14.sp, color = DL.Soft, modifier = Modifier.padding(top = 6.dp))
            }
            IconButton(onClick = onViewProfile) {
                Icon(Icons.Default.AccountCircle, contentDescription = "프로필", tint = DL.Soft,
                    modifier = Modifier.size(32.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        HomeCard(
            icon   = "✍️",
            title  = if (todayEntry == null) "오늘 일기 작성하기" else "오늘 일기 다시 보기",
            desc   = if (todayEntry == null) "AI와 대화하며 오늘의 하루를 일기로 남겨보세요." else todayEntry.title,
            accent = true,
            onClick = if (todayEntry == null) onStartCheckin else onViewDiary,
        )

        if (todayEntry != null) {
            HomeCard("💡", "오늘의 피드백", "인사이트와 추천 활동을 확인하세요.", onClick = onViewFeedback)
        }

        HomeCard("📖", "일기 작성 시작", "새로운 체크인을 시작합니다.", onClick = onStartCheckin)

        // Fix 11: 캘린더 카드 추가 — 기존에 진입 방법이 없었음
        HomeCard("📅", "일기 캘린더", "지난 기록을 날짜별로 돌아보세요.", onClick = onViewCalendar)
    }
}

@Composable
private fun HomeCard(icon: String, title: String, desc: String, accent: Boolean = false, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp).clickable(onClick = onClick),
        shape  = RoundedCornerShape(16.dp),
        color  = if (accent) DL.Ink else DL.CardBg,
        border = if (!accent) BorderStroke(1.dp, DL.Line) else null,
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(icon, fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                color = if (accent) DL.Cream else DL.Ink)
            Spacer(Modifier.height(4.dp))
            Text(desc, fontSize = 13.sp, color = if (accent) DL.Cream.copy(alpha = .6f) else DL.Soft,
                lineHeight = 20.sp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CheckinScreen
// ─────────────────────────────────────────────────────────────────────────────
private val SLOTS   = listOf("event","cause","highlight","challenge","tomorrow","reflection")
private val SLOT_KO = mapOf(
    "event" to "오늘의 사건", "cause" to "원인",
    "highlight" to "하이라이트", "challenge" to "어려움",
    "tomorrow" to "내일 계획", "reflection" to "돌아보기",
)

@Composable
fun CheckinScreen(
    state: CheckinUiState,
    filledSlots: Set<String>,
    sttEnabled: Boolean,       // Fix 6: 권한 상태 파라미터
    sttManager: SttManager,
    ttsManager: TtsManager,
    onAnswer: (Map<String, Any>) -> Unit,
    onRetry: () -> Unit,       // Fix 10: 재시도 콜백
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(DL.Cream)) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "뒤로", tint = DL.Ink) }
            Spacer(Modifier.weight(1f))
            if (state is CheckinUiState.Question) {
                Text("턴 ${filledSlots.size + 1} / 7", fontSize = 13.sp, color = DL.Soft)
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }

        Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            SLOTS.forEach { slot ->
                Box(
                    Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp))
                        .background(when {
                            slot in filledSlots -> DL.Accent
                            state is CheckinUiState.Question && state.q.slot == slot -> DL.Accent.copy(.4f)
                            else -> DL.Line
                        })
                )
            }
        }

        when (state) {
            CheckinUiState.Idle,
            CheckinUiState.LoadingQuestion -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(color = DL.Accent)
                    Text("질문 준비 중…", color = DL.Soft)
                }
            }

            CheckinUiState.GeneratingDiary -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(color = DL.Accent)
                    Text("일기를 작성하고 있어요…", fontSize = 18.sp, color = DL.Ink)
                    Text("잠시만 기다려주세요", color = DL.Soft)
                }
            }

            is CheckinUiState.Question ->
                QuestionCard(q = state.q, sttEnabled = sttEnabled,
                    sttManager = sttManager, ttsManager = ttsManager, onAnswer = onAnswer)

            is CheckinUiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("⚠️ ${state.msg}", color = DL.Ink, textAlign = TextAlign.Center)
                    if (state.canRetry) {
                        // Fix 10: onClick = {} → onRetry 연결
                        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = DL.Accent)) {
                            Text("다시 시도")
                        }
                    }
                }
            }

            is CheckinUiState.DiaryReady -> {} // MainActivity에서 화면 전환 처리
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionCard(
    q: NextQuestionRes,
    sttEnabled: Boolean,
    sttManager: SttManager,
    ttsManager: TtsManager,
    onAnswer: (Map<String, Any>) -> Unit,
) {
    var textAnswer  by remember(q.slot) { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Surface(modifier = Modifier.padding(start = 24.dp), shape = RoundedCornerShape(6.dp), color = DL.Accent.copy(alpha = .1f)) {
            Text(SLOT_KO[q.slot] ?: q.slot ?: "", color = DL.Accent, fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(9.dp, 4.dp))
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(24.dp, 12.dp),
            shape  = RoundedCornerShape(16.dp), color = DL.CardBg, border = BorderStroke(1.dp, DL.Line),
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                Text(q.question ?: "", fontSize = 18.sp, fontWeight = FontWeight.Light,
                    lineHeight = 28.sp, color = DL.Ink, modifier = Modifier.weight(1f))
                IconButton(onClick = { ttsManager.speak(q.question ?: "") }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "읽기", tint = DL.Soft)
                }
            }
        }

        OutlinedTextField(
                    value = textAnswer, onValueChange = { textAnswer = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 96.dp),
                    placeholder = { Text("자유롭게 적어보세요…", color = DL.Soft) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DL.Accent, unfocusedBorderColor = DL.Line),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        // Fix 6: 마이크 권한 없으면 버튼 비활성화
                        IconButton(
                            enabled = sttEnabled,
                            onClick = {
                                if (isListening) { sttManager.stop(); isListening = false }
                                else {
                                    isListening = true
                                    scope.launch {
                                        sttManager.listen().collect { result ->
                                            when (result) {
                                                is com.dailylog.util.SttResult.Partial -> textAnswer = result.text
                                                is com.dailylog.util.SttResult.Final   -> { textAnswer = result.text; isListening = false }
                                                is com.dailylog.util.SttResult.Error   -> isListening = false
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            Icon(
                                if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "음성 입력",
                                tint = when {
                                    !sttEnabled  -> DL.Line
                                    isListening  -> DL.Accent
                                    else         -> DL.Soft
                                },
                            )
                        }
                    }
        )

        Spacer(Modifier.height(20.dp))

        val isEnabled = textAnswer.isNotBlank()
        Button(
            onClick = {
                val payload = mapOf("text" to textAnswer)
                onAnswer(payload)
            },
            enabled  = isEnabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = DL.Ink, disabledContainerColor = DL.Line),
        ) {
            Text("답하기 →", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DiaryScreen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun DiaryScreen(
    entry: DiaryEntryRes,
    ttsManager: TtsManager,
    onFeedback: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(DL.Cream).verticalScroll(rememberScrollState()).padding(bottom = 32.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "뒤로", tint = DL.Ink) }
            Spacer(Modifier.weight(1f))
            Text("오늘의 일기", fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { ttsManager.speakDiarySummary(entry.title, entry.content) }) {
                Icon(Icons.Default.VolumeUp, contentDescription = "읽기", tint = DL.Soft)
            }
        }

        Column(Modifier.padding(24.dp, 0.dp)) {
            Text(entry.createdAt.take(10), fontSize = 12.sp, color = DL.Soft, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Text(entry.title, fontSize = 24.sp, fontWeight = FontWeight.Light, lineHeight = 32.sp)
            Spacer(Modifier.height(12.dp))

            // Fix 13: toInt() + toInt().coerceIn 으로 소수점 제거
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val mv = entry.moodVector
                fun pct(v: Double?) = (((v ?: 0.0) + 1.0) * 50.0).toInt().coerceIn(0, 100)
                MoodChip("안정 ${pct(mv["stability"])}%", DL.Accent2.copy(.12f), DL.Accent2)
                MoodChip("활력 ${pct(mv["vitality"])}%",  DL.Green.copy(.12f),   DL.Green)
                MoodChip("만족 ${pct(mv["satisfaction"])}%", DL.Accent.copy(.12f), DL.Accent)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(24.dp, 16.dp),
            shape  = RoundedCornerShape(16.dp), color = DL.CardBg, border = BorderStroke(1.dp, DL.Line),
        ) {
            Text(entry.content, fontSize = 15.sp, lineHeight = 26.sp, color = Color(0xFF2C2521),
                modifier = Modifier.padding(20.dp))
        }

        val tomorrow = entry.tomorrowAction["text"]?.toString()
        if (!tomorrow.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                shape  = RoundedCornerShape(12.dp), color = DL.Accent2.copy(.08f),
            ) {
                Text("🌅 내일의 다짐: $tomorrow", fontSize = 13.sp, color = DL.Accent2,
                    fontWeight = FontWeight.Medium, modifier = Modifier.padding(16.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            entry.tags.forEach { tag ->
                Surface(shape = RoundedCornerShape(6.dp), color = DL.Line) {
                    Text("#$tag", fontSize = 12.sp, color = DL.Soft, modifier = Modifier.padding(9.dp, 3.dp))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick  = onFeedback,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp),
            shape    = RoundedCornerShape(14.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = DL.Accent),
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("오늘의 피드백 보기", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun MoodChip(text: String, bg: Color, textColor: Color) {
    Surface(shape = RoundedCornerShape(20.dp), color = bg) {
        Text(text, fontSize = 12.sp, color = textColor, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(12.dp, 5.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// FeedbackScreen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FeedbackScreen(
    state: FeedbackUiState,
    onItemChosen: (String) -> Unit,
    onRating: (String, Int) -> Unit,
    onComplete: (String) -> Unit,
    onRetry: () -> Unit,   // Fix 11: retry 콜백
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(DL.Cream)) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "뒤로", tint = DL.Ink) }
            Spacer(Modifier.weight(1f))
            Text("오늘의 피드백", fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }

        when (state) {
            FeedbackUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(color = DL.Accent)
                    Text("인사이트를 분석하고 있어요…", color = DL.Soft)
                }
            }
            is FeedbackUiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("⚠️ ${state.msg}", color = DL.Soft, textAlign = TextAlign.Center)
                    // Fix 11: Error에 retry 버튼 추가
                    Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = DL.Accent)) {
                        Text("다시 시도")
                    }
                }
            }
            is FeedbackUiState.Ready -> FeedbackContent(state.res, onItemChosen, onRating, onComplete)
        }
    }
}

@Composable
private fun FeedbackContent(
    res: FeedbackRes,
    onItemChosen: (String) -> Unit,
    onRating: (String, Int) -> Unit,
    onComplete: (String) -> Unit,
) {
    LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 0.dp, 24.dp, 16.dp),
                shape  = RoundedCornerShape(18.dp), color = DL.Ink,
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("💡 인사이트",
                        fontSize = 11.sp, color = DL.Cream.copy(.5f),
                        fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(res.insight.statement.ifBlank { "오늘의 감정을 분석했습니다." },
                        fontSize = 18.sp, color = DL.Cream, fontWeight = FontWeight.Light, lineHeight = 26.sp)
                    Spacer(Modifier.height(8.dp))
                    // Fix 4: stabilityPct 등 없는 필드 제거 → percentile만 표시
                    Text("샘플 ${res.insight.sampleN}명 중 ${res.insight.percentile}번째",
                        fontSize = 12.sp, color = DL.Cream.copy(.5f))
                }
            }
        }

        item {
            Text("추천 활동", fontSize = 20.sp, fontWeight = FontWeight.Light,
                modifier = Modifier.padding(24.dp, 0.dp, 24.dp, 12.dp))
        }

        itemsIndexed(res.recommendations) { idx, rec ->
            var rating   by remember { mutableStateOf(0) }
            var expanded by remember { mutableStateOf(false) }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 5.dp)
                    .clickable { expanded = !expanded; if (expanded) onItemChosen(rec.itemId) },
                shape  = RoundedCornerShape(14.dp), color = DL.CardBg,
                border = if (idx == 0) BorderStroke(1.5.dp, DL.Accent) else BorderStroke(1.dp, DL.Line),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(rec.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.height(3.dp))
                            Text(rec.desc.ifBlank { rec.moodTarget }, fontSize = 13.sp, color = DL.Soft, lineHeight = 19.sp)
                        }
                        if (idx == 0) Surface(shape = RoundedCornerShape(6.dp), color = DL.Accent.copy(.1f)) {
                            Text("추천 1위", fontSize = 11.sp, color = DL.Accent,
                                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(8.dp, 3.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RecChip("${rec.duration}분")
                        if (rec.place.isNotBlank() && rec.place != "any") RecChip(rec.place, blue = true)
                        if (rec.reasonCode.isNotBlank()) RecChip(rec.reasonCode.replace("_", " "))
                    }
                    AnimatedVisibility(expanded) {
                        Column(Modifier.padding(top = 12.dp)) {
                            Button(
                                onClick  = { onComplete(rec.itemId) },
                                modifier = Modifier.fillMaxWidth(),
                                colors   = ButtonDefaults.buttonColors(containerColor = DL.Green),
                                shape    = RoundedCornerShape(10.dp),
                            ) { Text("완료했어요 ✓") }
                            Spacer(Modifier.height(8.dp))
                            Text("어떠셨나요?", fontSize = 13.sp, color = DL.Soft)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { n ->
                                    IconButton(onClick = { rating = n; onRating(rec.itemId, n) }) {
                                        Text(if (n <= rating) "⭐" else "☆", fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecChip(text: String, blue: Boolean = false) {
    Surface(shape = RoundedCornerShape(5.dp), color = if (blue) DL.Accent2.copy(.1f) else DL.Accent.copy(.1f)) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            color = if (blue) DL.Accent2 else DL.Accent, modifier = Modifier.padding(8.dp, 3.dp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CalendarScreen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun CalendarScreen(
    month: YearMonth,
    entries: List<CalendarItem>,
    selected: DiaryEntryRes?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDay: (String) -> Unit,
    onViewEntry: (String) -> Unit,
    onBack: () -> Unit,  // Fix 11: 뒤로가기 추가
) {
    val entryDates = entries.map { it.date }.toSet()

    Column(Modifier.fillMaxSize().background(DL.Cream).padding(bottom = 88.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp, 20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "뒤로", tint = DL.Ink) }
            Text("${month.year}년 ${month.monthValue}월",
                fontSize = 20.sp, fontWeight = FontWeight.Light,
                modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Row {
                IconButton(onClick = onPrev) { Icon(Icons.Default.ChevronLeft,  contentDescription = "이전", tint = DL.Ink) }
                IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, contentDescription = "다음", tint = DL.Ink) }
            }
        }

        Row(Modifier.padding(horizontal = 24.dp)) {
            listOf("일","월","화","수","목","금","토").forEach {
                Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DL.Soft)
            }
        }
        Spacer(Modifier.height(8.dp))

        val firstDow = month.atDay(1).dayOfWeek.value % 7
        val days     = month.lengthOfMonth()
        val today    = LocalDate.now()

        val cells = buildList {
            repeat(firstDow) { add(null) }
            (1..days).forEach { add(it) }
        }

        cells.chunked(7).forEach { week ->
            Row(Modifier.padding(horizontal = 24.dp)) {
                week.forEach { day ->
                    if (day == null) {
                        Box(Modifier.weight(1f))
                    } else {
                        val dateStr = "%d-%02d-%02d".format(month.year, month.monthValue, day)
                        val isToday  = dateStr == today.toString()
                        val hasDiary = dateStr in entryDates

                        Box(
                            Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isToday) DL.Ink else Color.Transparent)
                                .clickable { onDay(dateStr) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$day", fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                    color = if (isToday) DL.Cream else DL.Ink)
                                if (hasDiary) Box(
                                    Modifier.size(4.dp).clip(CircleShape)
                                        .background(if (isToday) DL.Cream else DL.Accent)
                                )
                            }
                        }
                    }
                }
                repeat(7 - week.size) { Box(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(4.dp))
        }

        selected?.let { e ->
            Spacer(Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).clickable { onViewEntry(e.entryId) },
                shape  = RoundedCornerShape(14.dp), color = DL.CardBg, border = BorderStroke(1.dp, DL.Line),
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(e.createdAt.take(10), fontSize = 12.sp, color = DL.Soft)
                    Spacer(Modifier.height(4.dp))
                    Text(e.title, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Text(e.content.take(100) + if (e.content.length > 100) "…" else "",
                        fontSize = 13.sp, color = DL.Soft, lineHeight = 20.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        e.tags.take(3).forEach { tag ->
                            Surface(shape = RoundedCornerShape(5.dp), color = DL.Line) {
                                Text("#$tag", fontSize = 11.sp, color = DL.Soft, modifier = Modifier.padding(8.dp, 3.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Auth Screens
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = leadingIcon,
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
        trailingIcon = if (isPassword) ({
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
            }
        }) else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DL.Accent,
            focusedLabelColor  = DL.Accent,
        ),
    )
}

@Composable
fun LoginScreen(
    state: AuthUiState,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(DL.Cream).verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(64.dp))
        Text("DailyLog", fontSize = 36.sp, fontWeight = FontWeight.Light, color = DL.Ink)
        Text("오늘 하루를 기록하세요", fontSize = 14.sp, color = DL.Soft, modifier = Modifier.padding(top = 4.dp))

        Spacer(Modifier.height(48.dp))

        AuthTextField(email, { email = it }, "이메일", keyboardType = KeyboardType.Email,
            leadingIcon = { Icon(Icons.Default.Email, null, tint = DL.Soft) })
        Spacer(Modifier.height(12.dp))
        AuthTextField(password, { password = it }, "비밀번호", isPassword = true,
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = DL.Soft) })

        Spacer(Modifier.height(24.dp))

        if (state is AuthUiState.Error) {
            Text(state.msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp))
        }

        Button(
            onClick = { onLogin(email.trim(), password) },
            enabled = state !is AuthUiState.Loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
            shape = RoundedCornerShape(12.dp),
        ) {
            if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = DL.Cream, strokeWidth = 2.dp)
            else Text("로그인", fontSize = 16.sp)
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onForgotPassword) {
            Text("비밀번호를 잊으셨나요?", color = DL.Soft, fontSize = 13.sp)
        }

        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("계정이 없으신가요?", color = DL.Soft, fontSize = 13.sp)
            TextButton(onClick = onRegister) { Text("회원가입", color = DL.Accent, fontSize = 13.sp) }
        }
    }
}

@Composable
fun RegisterScreen(
    state: AuthUiState,
    onRegister: (email: String, password: String, nickname: String, ageGroup: String, gender: String?) -> Unit,
    onBack: () -> Unit,
) {
    var email     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var confirm   by remember { mutableStateOf("") }
    var nickname  by remember { mutableStateOf("") }
    var ageGroup  by remember { mutableStateOf("20s") }
    var gender    by remember { mutableStateOf<String?>(null) }
    var pwError   by remember { mutableStateOf("") }

    val ageGroups = listOf("10s", "20s", "30s", "40s", "50s+")
    val genders   = listOf("남성" to "male", "여성" to "female", "기타" to "other")

    Column(
        Modifier.fillMaxSize().background(DL.Cream).verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = DL.Ink) }
            Text("회원가입", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = DL.Ink)
        }

        Spacer(Modifier.height(24.dp))

        AuthTextField(email, { email = it }, "이메일", keyboardType = KeyboardType.Email,
            leadingIcon = { Icon(Icons.Default.Email, null, tint = DL.Soft) })
        Spacer(Modifier.height(12.dp))
        AuthTextField(password, { password = it; pwError = "" }, "비밀번호 (6자 이상)", isPassword = true,
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = DL.Soft) })
        Spacer(Modifier.height(12.dp))
        AuthTextField(confirm, { confirm = it; pwError = "" }, "비밀번호 확인", isPassword = true,
            leadingIcon = { Icon(Icons.Default.Lock, null, tint = DL.Soft) })
        Spacer(Modifier.height(12.dp))
        AuthTextField(nickname, { nickname = it }, "닉네임",
            leadingIcon = { Icon(Icons.Default.Person, null, tint = DL.Soft) })

        Spacer(Modifier.height(20.dp))

        Text("연령대", fontSize = 14.sp, color = DL.Soft, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ageGroups.forEach { ag ->
                FilterChip(
                    selected = ageGroup == ag,
                    onClick = { ageGroup = ag },
                    label = { Text(ag, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DL.Ink,
                        selectedLabelColor     = DL.Cream,
                    ),
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("성별 (선택)", fontSize = 14.sp, color = DL.Soft, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            genders.forEach { (label, value) ->
                FilterChip(
                    selected = gender == value,
                    onClick = { gender = if (gender == value) null else value },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DL.Accent2,
                        selectedLabelColor     = Color.White,
                    ),
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        if (pwError.isNotBlank()) {
            Text(pwError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp))
        }
        if (state is AuthUiState.Error) {
            Text(state.msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp))
        }

        Button(
            onClick = {
                if (password != confirm) { pwError = "비밀번호가 일치하지 않습니다."; return@Button }
                if (password.length < 6) { pwError = "비밀번호는 6자 이상이어야 합니다."; return@Button }
                onRegister(email.trim(), password, nickname.trim(), ageGroup, gender)
            },
            enabled = state !is AuthUiState.Loading,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
            shape = RoundedCornerShape(12.dp),
        ) {
            if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = DL.Cream, strokeWidth = 2.dp)
            else Text("가입하기", fontSize = 16.sp)
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun ForgotPasswordScreen(
    state: AuthUiState,
    onSendCode: (email: String, onResult: (String, String?) -> Unit) -> Unit,
    onResetPassword: (token: String, newPassword: String, onDone: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    var email       by remember { mutableStateOf("") }
    var resetToken  by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPw   by remember { mutableStateOf("") }
    var message     by remember { mutableStateOf("") }
    var codeSent    by remember { mutableStateOf(false) }
    var pwError     by remember { mutableStateOf("") }
    var resetDone   by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(DL.Cream).verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = DL.Ink) }
            Text("비밀번호 찾기", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = DL.Ink)
        }

        Spacer(Modifier.height(32.dp))

        if (resetDone) {
            Text("비밀번호가 재설정되었습니다.\n로그인 화면으로 돌아가세요.",
                fontSize = 16.sp, color = DL.Green, lineHeight = 26.sp,
                modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(24.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
                shape = RoundedCornerShape(12.dp)) { Text("로그인으로 돌아가기") }
        } else if (!codeSent) {
            Text("가입한 이메일을 입력하면\n재설정 코드를 받을 수 있습니다.",
                fontSize = 14.sp, color = DL.Soft, lineHeight = 22.sp,
                modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(24.dp))

            AuthTextField(email, { email = it }, "이메일", keyboardType = KeyboardType.Email,
                leadingIcon = { Icon(Icons.Default.Email, null, tint = DL.Soft) })
            Spacer(Modifier.height(16.dp))

            if (message.isNotBlank()) Text(message, fontSize = 13.sp, color = DL.Soft)
            if (state is AuthUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    onSendCode(email.trim()) { msg, token ->
                        message = msg
                        if (token != null) { resetToken = token; codeSent = true }
                    }
                },
                enabled = state !is AuthUiState.Loading && email.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = DL.Cream, strokeWidth = 2.dp)
                else Text("코드 받기", fontSize = 16.sp)
            }
        } else {
            Text("재설정 코드가 발급되었습니다.\n아래에 코드와 새 비밀번호를 입력하세요.",
                fontSize = 14.sp, color = DL.Soft, lineHeight = 22.sp,
                modifier = Modifier.align(Alignment.Start))
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = resetToken, onValueChange = { resetToken = it },
                label = { Text("재설정 코드") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DL.Accent, focusedLabelColor = DL.Accent),
            )
            Spacer(Modifier.height(12.dp))
            AuthTextField(newPassword, { newPassword = it; pwError = "" }, "새 비밀번호 (6자 이상)", isPassword = true)
            Spacer(Modifier.height(12.dp))
            AuthTextField(confirmPw, { confirmPw = it; pwError = "" }, "새 비밀번호 확인", isPassword = true)
            Spacer(Modifier.height(16.dp))

            if (pwError.isNotBlank()) Text(pwError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            if (state is AuthUiState.Error) Text(state.msg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (newPassword != confirmPw) { pwError = "비밀번호가 일치하지 않습니다."; return@Button }
                    if (newPassword.length < 6)   { pwError = "비밀번호는 6자 이상이어야 합니다."; return@Button }
                    onResetPassword(resetToken.trim(), newPassword) { ok -> if (ok) resetDone = true }
                },
                enabled = state !is AuthUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (state is AuthUiState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = DL.Cream, strokeWidth = 2.dp)
                else Text("비밀번호 재설정", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profileState: ProfileUiState,
    updating: Boolean,
    onUpdateProfile: (nickname: String?, ageGroup: String?, gender: String?, locale: String?) -> Unit,
    onChangePassword: (current: String, new: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
) {
    when (profileState) {
        is ProfileUiState.Loading -> Box(Modifier.fillMaxSize().background(DL.Cream), Alignment.Center) {
            CircularProgressIndicator(color = DL.Accent)
        }
        is ProfileUiState.Error -> Box(Modifier.fillMaxSize().background(DL.Cream), Alignment.Center) {
            Text(profileState.msg, color = DL.Soft)
        }
        is ProfileUiState.Ready -> ProfileReadyContent(
            profile = profileState.profile,
            updating = updating,
            onUpdateProfile = onUpdateProfile,
            onChangePassword = onChangePassword,
            onLogout = onLogout,
            onBack = onBack,
        )
    }
}

@Composable
private fun ProfileReadyContent(
    profile: ProfileRes,
    updating: Boolean,
    onUpdateProfile: (nickname: String?, ageGroup: String?, gender: String?, locale: String?) -> Unit,
    onChangePassword: (current: String, new: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
) {
    var nickname  by remember { mutableStateOf(profile.nickname ?: "") }
    var ageGroup  by remember { mutableStateOf(profile.ageGroup) }
    var gender    by remember { mutableStateOf(profile.gender) }

    var curPw     by remember { mutableStateOf("") }
    var newPw     by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var pwMsg     by remember { mutableStateOf("") }
    var pwSuccess by remember { mutableStateOf(false) }

    var showLogoutDialog by remember { mutableStateOf(false) }
    val snackHost = remember { SnackbarHostState() }
    val scope     = rememberCoroutineScope()

    val ageGroups = listOf("10s", "20s", "30s", "40s", "50s+")
    val genders   = listOf("남성" to "male", "여성" to "female", "기타" to "other")

    Scaffold(snackbarHost = { SnackbarHost(snackHost) }, containerColor = DL.Cream) { pad ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(pad).padding(24.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = DL.Ink) }
                Text("프로필", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = DL.Ink)
            }

            Spacer(Modifier.height(24.dp))

            Surface(shape = RoundedCornerShape(16.dp), color = DL.CardBg,
                border = BorderStroke(1.dp, DL.Line)) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountCircle, null, tint = DL.Accent,
                            modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(profile.nickname ?: "닉네임 없음", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text(profile.email ?: "이메일 없음", fontSize = 13.sp, color = DL.Soft)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("프로필 수정", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = DL.Ink)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = nickname, onValueChange = { nickname = it },
                label = { Text("닉네임") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DL.Accent, focusedLabelColor = DL.Accent))
            Spacer(Modifier.height(12.dp))

            Text("연령대", fontSize = 14.sp, color = DL.Soft)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ageGroups.forEach { ag ->
                    FilterChip(selected = ageGroup == ag, onClick = { ageGroup = ag },
                        label = { Text(ag, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DL.Ink, selectedLabelColor = DL.Cream))
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("성별 (선택)", fontSize = 14.sp, color = DL.Soft)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                genders.forEach { (label, value) ->
                    FilterChip(selected = gender == value, onClick = { gender = if (gender == value) null else value },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DL.Accent2, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    onUpdateProfile(nickname.trim().ifBlank { null }, ageGroup, gender, null)
                    scope.launch { snackHost.showSnackbar("프로필이 저장되었습니다.") }
                },
                enabled = !updating,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DL.Accent),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (updating) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("저장")
            }

            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = DL.Line)
            Spacer(Modifier.height(24.dp))

            Text("비밀번호 변경", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = DL.Ink)
            Spacer(Modifier.height(12.dp))

            AuthTextField(curPw, { curPw = it; pwMsg = ""; pwSuccess = false }, "현재 비밀번호", isPassword = true)
            Spacer(Modifier.height(10.dp))
            AuthTextField(newPw, { newPw = it; pwMsg = "" }, "새 비밀번호", isPassword = true)
            Spacer(Modifier.height(10.dp))
            AuthTextField(confirmPw, { confirmPw = it; pwMsg = "" }, "새 비밀번호 확인", isPassword = true)

            if (pwMsg.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(pwMsg, fontSize = 13.sp,
                    color = if (pwSuccess) DL.Green else MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (newPw != confirmPw) { pwMsg = "새 비밀번호가 일치하지 않습니다."; return@Button }
                    if (newPw.length < 6)   { pwMsg = "비밀번호는 6자 이상이어야 합니다."; return@Button }
                    onChangePassword(curPw, newPw) { ok, msg -> pwMsg = msg; pwSuccess = ok
                        if (ok) { curPw = ""; newPw = ""; confirmPw = "" }
                    }
                },
                enabled = !updating,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DL.Ink),
                shape = RoundedCornerShape(12.dp),
            ) { Text("비밀번호 변경") }

            Spacer(Modifier.height(32.dp))
            HorizontalDivider(color = DL.Line)
            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text("로그아웃") }

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("로그아웃") },
            text  = { Text("정말 로그아웃 하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("로그아웃", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("취소") }
            },
        )
    }
}
