package com.dailylog.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.dailylog.R
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.components.AppBodyFamily
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val diaryEditWidth = 390f
private const val diaryEditHeight = 845f
private const val diaryEditBookTop = 90f
private const val diaryEditBookHeight = 580.92f

@Composable
fun DiaryEditScreen(
    entry: DiaryEntryRes,
    isSaving: Boolean,
    onBack: () -> Unit,
    onAttachPhoto: (File) -> Unit,
    onMicTap: () -> Unit = {},
    onSave: (String) -> Unit,
) {
    val context = LocalContext.current
    val content = rememberSaveable(entry.entryId, entry.updatedAt, entry.content) {
        mutableStateOf(entry.content)
    }
    val showPhotoSourceDialog = remember { mutableStateOf(false) }
    val pendingCameraUri = remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            copyDiaryEditUriToTempFile(context, uri)?.let(onAttachPhoto)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success) {
            pendingCameraUri.value?.let { uri ->
                copyDiaryEditUriToTempFile(context, uri)?.let(onAttachPhoto)
            }
        }
        pendingCameraUri.value = null
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = createDiaryEditPhotoTempUri(context)
            pendingCameraUri.value = uri
            cameraLauncher.launch(uri)
        }
    }

    if (showPhotoSourceDialog.value) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog.value = false },
            confirmButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog.value = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("갤러리", fontFamily = AppBodyFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog.value = false
                    val uri = createDiaryEditPhotoTempUri(context)
                    pendingCameraUri.value = uri
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("카메라", fontFamily = AppBodyFamily)
                }
            },
            title = { Text("사진 추가", fontFamily = AppBodyFamily) },
            text = { Text("사진을 가져올 방식을 선택하세요.", fontFamily = AppBodyFamily) },
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        fun sx(px: Float): Dp = (availableWidth.value * (px / diaryEditWidth)).dp
        fun sy(px: Float): Dp = (availableHeight.value * (px / diaryEditHeight)).dp

        Image(
            painter = painterResource(id = R.drawable.wood_table_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Image(
            painter = painterResource(id = R.drawable.back_icon1),
            contentDescription = "뒤로가기",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = sx(14f), y = sy(36f))
                .width(sx(60f))
                .height(sy(60f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack,
                ),
        )

        Image(
            painter = painterResource(id = R.drawable.diary_book_open),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = sx(10f), y = sy(diaryEditBookTop))
                .width(sx(412f))
                .height(sy(diaryEditBookHeight)),
        )

        Text(
            text = runCatching {
                LocalDate.parse(entry.createdAt.take(10))
                    .format(DateTimeFormatter.ofPattern("yyyy년 M월 d일", Locale.KOREAN))
            }.getOrDefault(entry.createdAt.take(10)),
            color = Color(0xFF7A5540),
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            ),
            modifier = Modifier.offset(x = sx(102f), y = sy(118f)),
        )

        Text(
            text = entry.title.ifBlank { "오늘의 일기" },
            color = Color(0xFF8A6247),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = AppBodyFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
            ),
            modifier = Modifier.offset(x = sx(64f), y = sy(164f)),
        )

        Box(
            modifier = Modifier
                .offset(x = sx(56f), y = sy(198f))
                .width(sx(275f))
                .height(sy(381f)),
        ) {
            val scrollState = rememberScrollState()
            val lineHeight = 34.sp
            val horizontalPadding = 6.dp
            val verticalPadding = 2.dp
            val bottomContentPadding = 34.dp

            BasicTextField(
                value = content.value,
                onValueChange = { content.value = it },
                textStyle = TextStyle(
                    color = Color(0xFF6F503D),
                    fontSize = 20.sp,
                    lineHeight = lineHeight,
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        DiaryEditStraightLines(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = horizontalPadding,
                                    top = verticalPadding,
                                    end = horizontalPadding,
                                    bottom = bottomContentPadding,
                                ),
                            lineHeight = lineHeight,
                            horizontalPadding = 0.dp,
                            verticalPadding = verticalPadding,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = horizontalPadding,
                                    top = verticalPadding,
                                    end = horizontalPadding,
                                    bottom = bottomContentPadding,
                                ),
                        ) {
                        if (content.value.isBlank()) {
                            Text(
                                text = "오늘의 감정과 기억을 적어보세요.",
                                color = Color(0xFFA8907E),
                                style = TextStyle(
                                    fontSize = 20.sp,
                                    lineHeight = lineHeight,
                                    fontFamily = AppBodyFamily,
                                ),
                            )
                        }
                        innerTextField()
                        }
                    }
                },
            )
        }

        Text(
            text = "첨부 사진 ${entry.photos.size}장",
            color = Color(0xFF8E6C55),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = AppBodyFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            ),
            modifier = Modifier.offset(
                x = sx(61f),
                y = sy(diaryEditBookTop + diaryEditBookHeight - (diaryEditBookHeight * 0.15f)),
            ),
        )

        DiaryEditIconButton(
            drawableId = R.drawable.diary_photo_button,
            contentDescription = "사진 추가",
            x = sx(68f),
            y = 0.dp,
            width = sx(78f),
            height = sy(78f),
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = { showPhotoSourceDialog.value = true },
        )

        DiaryEditIconButton(
            drawableId = R.drawable.diary_edit_mic_button,
            contentDescription = "마이크",
            x = sx(157f),
            y = 0.dp,
            width = sx(78f),
            height = sy(78f),
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = onMicTap,
        )

        DiaryEditIconButton(
            drawableId = R.drawable.diary_edit_save_action_button,
            contentDescription = "저장",
            x = sx(247f),
            y = 0.dp,
            width = sx(78f),
            height = sy(78f),
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomStart)
                .padding(bottom = sy(42f)),
            onClick = { onSave(content.value.trimEnd()) },
        )

        if (isSaving) {
            CircularProgressIndicator(
                color = Color(0xFFC28A63),
                modifier = Modifier
                    .offset(x = sx(175f), y = sy(758f))
                    .size(sx(28f)),
            )
        }
    }
}

private fun createDiaryEditPhotoTempFile(context: Context): File {
    val dir = File(context.cacheDir, "diary_edit_photos").apply { mkdirs() }
    return File.createTempFile("diary_edit_photo_", ".jpg", dir)
}

@Suppress("SpellCheckingInspection")
private fun createDiaryEditPhotoTempUri(context: Context): Uri {
    val file = createDiaryEditPhotoTempFile(context)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun copyDiaryEditUriToTempFile(context: Context, uri: Uri): File? = runCatching {
    val target = createDiaryEditPhotoTempFile(context)
    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(target).use { output -> input.copyTo(output) }
    }
    target
}.getOrNull()

@Composable
private fun DiaryEditStraightLines(
    modifier: Modifier = Modifier,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    horizontalPadding: Dp,
    verticalPadding: Dp,
) {
    val density = LocalDensity.current
    val lineGapPx = with(density) { lineHeight.toPx() }
    val topInsetPx = with(density) { verticalPadding.toPx() }
    val startX = with(density) { horizontalPadding.toPx() }

    Canvas(modifier = modifier) {
        val strokeColor = Color(0xFFD8B8A7)
        var yPx = topInsetPx + (lineGapPx * 0.5f)
        while (yPx < size.height) {
            drawLine(
                color = strokeColor,
                start = androidx.compose.ui.geometry.Offset(startX, yPx),
                end = androidx.compose.ui.geometry.Offset(size.width - startX, yPx),
                strokeWidth = 1.dp.toPx(),
            )
            yPx += lineGapPx
        }
    }
}

@Composable
private fun DiaryEditIconButton(
    drawableId: Int,
    contentDescription: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = modifier
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    )
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,dpi=420")
@Composable
private fun DiaryEditScreenPreview() {
    DiaryEditScreen(
        entry = DiaryEntryRes(
            entryId = "entry-1",
            title = "샘플 일기",
            content = "오늘 하루를 차분히 돌아보면서 편집 화면 구성을 맞추는 중이다.\n\n버튼은 하단에 사진, 마이크, 저장 순서로 배치한다.",
            dominantEmotion = "happiness",
            createdAt = "2026-03-18T20:00:00",
        ),
        isSaving = false,
        onBack = {},
        onAttachPhoto = {},
        onSave = {},
    )
}
