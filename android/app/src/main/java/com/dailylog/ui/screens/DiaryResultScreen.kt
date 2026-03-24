package com.dailylog.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.dailylog.R
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.data.remote.dto.DiaryPhotoRes
import com.dailylog.ui.components.AppBodyFamily
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class DiaryResultItem(
    val title: String,
    val emotion: String,
    val content: String,
    val metrics: Map<String, Double>,
    val recommendedTodo: String,
    val photoCount: Int,
)

@Composable
fun DiaryResultScreen(
    entry: DiaryEntryRes?,
    onHome: () -> Unit,
    onCalendar: () -> Unit,
    onGraph: () -> Unit,
    onAttachPhoto: (File) -> Unit,
    onEdit: () -> Unit = {},
    onSave: () -> Unit = {},
    onShare: () -> Unit = {},
) {
    val context = LocalContext.current
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showGraphPopup by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val background = R.drawable.wood_table_background

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            copyUriToTempFile(context, uri)?.let(onAttachPhoto)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            pendingCameraUri?.let { uri ->
                copyUriToTempFile(context, uri)?.let(onAttachPhoto)
            }
        }
        pendingCameraUri = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = createDiaryPhotoTempUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    val dateText = remember(entry) { entry?.createdAt.toDiaryResultDate() }
    val emotionKey = remember(entry) { entry?.dominantEmotion.normalizeEmotionKey() }
    val emotionLabel = remember(entry) { diaryEmotionLabel(entry?.dominantEmotion.orEmpty()) }
    val metrics = remember(entry) { entry?.resultMetrics().orEmpty() }
    val recommendation = remember(entry) { entry?.resultRecommendation().orEmpty() }
    val content = remember(entry) { entry?.content.orEmpty().ifBlank { entry?.body.orEmpty() } }
    val photoCount = entry?.photos?.size ?: 0
    val emotionIcon = remember(emotionKey) {
        when (emotionKey) {
            "happy" -> R.drawable.emotion_happy
            "surprised" -> R.drawable.emotion_surprised
            "angry" -> R.drawable.emotion_angry
            "sad" -> R.drawable.emotion_sad
            "disgust" -> R.drawable.emotion_disgust
            "fearful" -> R.drawable.emotion_fearful
            else -> R.drawable.emotion_happy
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("사진 첨부") },
            text = { Text("사진을 가져올 방식을 선택하세요.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoSourceDialog = false
                        galleryLauncher.launch("image/*")
                    },
                ) { Text("갤러리") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPhotoSourceDialog = false
                        val uri = createDiaryPhotoTempUri(context)
                        pendingCameraUri = uri
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                ) { Text("카메라") }
            },
        )
    }

    if (showGraphPopup && entry != null) {
        AlertDialog(
            onDismissRequest = { showGraphPopup = false },
            title = { Text("감정 분석") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("오늘의 감정: $emotionLabel")
                    diaryMetricOrder.forEach { key ->
                        val score = ((metrics[key] ?: 0.0) * 100).toInt()
                        Text("${diaryMetricKoMap[key] ?: key}: $score")
                    }
                    if (recommendation.isNotBlank()) {
                        Text("내일 할 일 추천", fontWeight = FontWeight.Bold)
                        Text(recommendation)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGraphPopup = false }) {
                    Text("닫기")
                }
            },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float) = (maxWidth.value * (px / 390f)).dp
        fun sy(px: Float) = (maxHeight.value * (px / 845f)).dp

        Image(
            painter = painterResource(id = background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        if (entry == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color(0xFF8A6247))
            }
            return@BoxWithConstraints
        }

        DiaryPhotoStickerSection(
            photos = entry.photos,
            x = sx(28f),
            y = sy(126f),
            cardWidth = sx(334f),
            cardHeight = sy(122f),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .padding(top = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AppBodyFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        color = Color(0xFF7A5540),
                    )
                    Text(
                        text = entry.title.ifBlank { "오늘의 일기" },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AppBodyFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color(0xFF8A6247),
                    )
                    Text(
                        text = "첨부 사진 ${photoCount}장",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily),
                        color = Color(0xFF8E6C55),
                    )
                }

                Image(
                    painter = painterResource(id = emotionIcon),
                    contentDescription = "감정",
                    modifier = Modifier
                        .size(72.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { showGraphPopup = true },
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F1E7)),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = content.ifBlank { "작성된 일기 내용이 없습니다." },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AppBodyFamily,
                            lineHeight = 28.sp,
                        ),
                        color = Color(0xFF5A4334),
                    )

                    if (entry.highlights.isNotEmpty()) {
                        Text("하이라이트", fontWeight = FontWeight.Bold, color = Color(0xFF6F4B37))
                        Text(entry.highlights.joinToString("\n") { "• $it" }, color = Color(0xFF6F4B37))
                    }

                    if (entry.challenges.isNotEmpty()) {
                        Text("어려웠던 점", fontWeight = FontWeight.Bold, color = Color(0xFF6F4B37))
                        Text(entry.challenges.joinToString("\n") { "• $it" }, color = Color(0xFF6F4B37))
                    }
                }
            }

            if (recommendation.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E6D8)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("내일 할 일 추천", fontWeight = FontWeight.Bold, color = Color(0xFF6F4B37))
                        Text(recommendation, color = Color(0xFF6F4B37))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { showPhotoSourceDialog = true },
                    modifier = Modifier.weight(1f),
                ) { Text("사진") }
                OutlinedButton(
                    onClick = { showGraphPopup = true },
                    modifier = Modifier.weight(1f),
                ) { Text("그래프") }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                ) { Text("편집") }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onHome, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("홈")
                }
                Button(onClick = onCalendar, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("캘린더")
                }
                OutlinedButton(onClick = onGraph, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("인사이트")
                }
            }

            if (entry.tags.isNotEmpty()) {
                Text(
                    text = entry.tags.joinToString("  ") { "#$it" },
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color(0xFF8E6C55),
                )
            }
        }
    }
}

private val diaryMetricOrder = listOf(
    "stability",
    "achievement",
    "energy",
    "connection",
    "joy",
    "ease",
)

private val diaryMetricKoMap = mapOf(
    "stability" to "안정감",
    "achievement" to "성취감",
    "energy" to "활력",
    "connection" to "유대감",
    "joy" to "즐거움",
    "ease" to "여유",
)

private fun diaryEmotionLabel(emotion: String): String = when (emotion.lowercase()) {
    "happy", "happiness" -> "기쁨"
    "surprised", "surprise" -> "놀람"
    "angry", "anger" -> "분노"
    "sad", "sadness" -> "슬픔"
    "disgust" -> "혐오"
    "fearful", "fear" -> "두려움"
    else -> emotion.ifBlank { "중립" }
}

private fun DiaryEntryRes.resultRecommendation(): String {
    return listOf("text", "todo", "content", "recommendation")
        .firstNotNullOfOrNull { key ->
            tomorrowAction[key]?.toString()?.trim()?.takeIf(String::isNotBlank)
        }
        .orEmpty()
}

private fun DiaryEntryRes.resultMetrics(): Map<String, Double> {
    return when {
        wellnessMetrics.isNotEmpty() -> wellnessMetrics
        moodVector.isNotEmpty() -> moodVector
        else -> emptyMap()
    }
}

private fun String?.normalizeEmotionKey(): String = when (this?.lowercase()) {
    "happiness", "happy" -> "happy"
    "surprise", "surprised" -> "surprised"
    "anger", "angry" -> "angry"
    "sadness", "sad" -> "sad"
    "fear", "fearful" -> "fearful"
    "disgust" -> "disgust"
    else -> "happy"
}

private fun DiaryEntryRes.toDiaryResultDateText(): String {
    val rawDate = createdAt.take(10).takeIf { it.length == 10 } ?: return ""
    return runCatching {
        LocalDate.parse(rawDate).format(DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN))
    }.getOrDefault(rawDate)
}

private fun String?.toDiaryResultDate(): String {
    val rawDate = this?.take(10)?.takeIf { it.length == 10 } ?: return ""
    return runCatching {
        LocalDate.parse(rawDate).format(DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN))
    }.getOrDefault(rawDate)
}

private fun DiaryEntryRes.toDiaryResultItem(): DiaryResultItem {
    return DiaryResultItem(
        title = title.ifBlank { "오늘의 일기" },
        emotion = dominantEmotion.normalizeEmotionKey(),
        content = content.ifBlank { body }.ifBlank { "작성된 일기 내용이 없습니다." },
        metrics = resultMetrics(),
        recommendedTodo = resultRecommendation(),
        photoCount = photos.size,
    )
}

private fun createDiaryPhotoTempUri(context: Context): Uri {
    val directory = File(context.cacheDir, "diary_result_photos").apply { mkdirs() }
    val file = File.createTempFile("diary_result_", ".jpg", directory)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
    )
}

private fun copyUriToTempFile(context: Context, uri: Uri): File? {
    val directory = File(context.cacheDir, "diary_result_imports").apply { mkdirs() }
    val file = File.createTempFile("import_", ".jpg", directory)
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output -> input.copyTo(output) }
        }
        file
    }.getOrNull()
}

@Preview(showBackground = true)
@Composable
private fun DiaryResultScreenPreview() {
    DiaryResultScreen(
        entry = DiaryEntryRes(
            entryId = "1",
            title = "낮잠 후 흘러간 오후",
            content = "점심 후 짧게 쉰 뒤 다시 작업 흐름을 찾았다. 오늘은 작은 회복이 큰 차이를 만든 날이었다.",
            tags = listOf("개발", "낮잠"),
            dominantEmotion = "happiness",
            wellnessMetrics = mapOf(
                "stability" to 0.7,
                "achievement" to 0.6,
                "energy" to 0.6,
                "connection" to 0.3,
                "joy" to 0.5,
                "ease" to 0.6,
            ),
            tomorrowAction = mapOf("text" to "튜토리얼 페이지 마무리하기"),
            highlights = listOf("낮잠으로 컨디션 회복", "백엔드 연동 진행"),
            challenges = listOf("API 연동 난이도"),
            photos = listOf(DiaryPhotoRes(photoId = "1", url = "https://example.com/photo.jpg")),
            createdAt = "2026-03-25T00:10:00",
        ),
        onHome = {},
        onCalendar = {},
        onGraph = {},
        onAttachPhoto = {},
    )
}
