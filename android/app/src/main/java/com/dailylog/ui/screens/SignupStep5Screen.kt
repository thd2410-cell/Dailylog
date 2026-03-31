package com.dailylog.ui.screens

import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.graphics.toColorInt
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily
import com.dailylog.ui.components.SignupStepNavButton
import com.dailylog.ui.components.fontScale

private const val SignupStep5WidthPx = 380f
private const val SignupStep5HeightPx = 760f

@Composable
fun SignupStep5Screen(
    notificationsEnabled: Boolean,
    meridiem: String,
    hour: Int,
    minute: Int,
    onNotificationToggle: () -> Unit,
    onMeridiemChange: (String) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE0B183)),
            contentAlignment = Alignment.TopCenter,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val availableWidth = this.maxWidth
                SignupStep5Stage(
                    stageWidth = availableWidth,
                    notificationsEnabled = notificationsEnabled,
                    meridiem = meridiem,
                    hour = hour,
                    minute = minute,
                    onNotificationToggle = onNotificationToggle,
                    onMeridiemChange = onMeridiemChange,
                    onHourChange = onHourChange,
                    onMinuteChange = onMinuteChange,
                    onPrev = onPrev,
                    onNext = onNext,
                )
            }
        }
    }
}

@Composable
private fun SignupStep5Stage(
    stageWidth: Dp,
    notificationsEnabled: Boolean,
    meridiem: String,
    hour: Int,
    minute: Int,
    onNotificationToggle: () -> Unit,
    onMeridiemChange: (String) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val baseStageHeight = stageWidth * (SignupStep5HeightPx / SignupStep5WidthPx)
    val titleSize = fontScale(20f, stageWidth)
    val bodySize = fontScale(16f, stageWidth)
    val navTextSize = fontScale(22f, stageWidth)

    fun sx(value: Float): Dp = stageWidth * (value / SignupStep5WidthPx)
    fun sy(value: Float): Dp = baseStageHeight * (value / SignupStep5HeightPx)

    val paperContentOffsetX = sx(19f)
    val paperContentOffsetY = sy(38f)

    Box(
        modifier = Modifier
            .width(stageWidth)
            .height(baseStageHeight),
    ) {
        Image(
            painter = painterResource(id = R.drawable.signup_composite_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        SignupStep5ProgressHeader(
            modifier = Modifier
                .offset(x = sx(36f), y = sy(36f))
                .width(sx(304f))
                .height(sy(80f)),
        )

        Text(
            text = "알림을 켤까요?",
            color = Color(0xFF2C231B),
            fontFamily = AppBodyFamily,
            fontSize = titleSize,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
                .offset(x = sx(34f) + paperContentOffsetX, y = sy(150f) + paperContentOffsetY)
                .zIndex(1f)
                .width(sx(190f)),
        )

        Box(
            modifier = Modifier
                .offset(x = sx(244f) + paperContentOffsetX, y = sy(145f) + paperContentOffsetY)
                .zIndex(1f)
                .size(sx(30f))
                .background(
                    color = if (notificationsEnabled) Color(0xFFD1B39A) else Color(0xFFE8D9CA),
                    shape = CircleShape,
                )
                .clickable(onClick = onNotificationToggle),
            contentAlignment = Alignment.Center,
        ) {
            if (notificationsEnabled) {
                Canvas(
                    modifier = Modifier
                        .size(sx(20f))
                        .offset(x = 1.dp, y = (-2).dp),
                ) {
                    val stroke = size.minDimension * 0.16f
                    drawLine(
                        color = Color.Black,
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.54f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.82f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.Black,
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.40f, size.height * 0.82f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.20f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        NotificationPreviewCard(
            modifier = Modifier
                .offset(x = sx(42f) + paperContentOffsetX, y = sy(186f) + paperContentOffsetY)
                .zIndex(1f)
                .width(sx(248f))
                .height(sy(152f)),
            titleSize = bodySize,
            bodySize = fontScale(14f, stageWidth),
        )

        Box(
            modifier = Modifier
                .offset(x = sx(58f) + paperContentOffsetX, y = sy(406f) + paperContentOffsetY)
                .zIndex(1f)
                .width(sx(220f))
                .height(sy(132f))
                .clip(RoundedCornerShape(4.dp))
                .alpha(if (notificationsEnabled) 1f else 0.45f)
                .background(Color.Transparent)
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            NotificationWheelPicker(
                enabled = notificationsEnabled,
                meridiem = meridiem,
                hour = hour,
                minute = minute,
                onMeridiemChange = onMeridiemChange,
                onHourChange = onHourChange,
                onMinuteChange = onMinuteChange,
            )
        }

        SignupStepNavButton(
            text = "이전",
            textSize = navTextSize,
            isLoading = false,
            modifier = Modifier
                .offset(x = sx(30f), y = sy(714f))
                .zIndex(1f)
                .width(sx(118f))
                .height(56.dp),
            onClick = onPrev,
        )

        SignupStepNavButton(
            text = "다음",
            textSize = navTextSize,
            isLoading = false,
            modifier = Modifier
                .offset(x = sx(230f), y = sy(714f))
                .zIndex(1f)
                .width(sx(118f))
                .height(56.dp),
            onClick = onNext,
        )
    }
}

@Composable
private fun NotificationPreviewCard(
    modifier: Modifier = Modifier,
    titleSize: androidx.compose.ui.unit.TextUnit,
    bodySize: androidx.compose.ui.unit.TextUnit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF3F2F6))
            .border(1.dp, Color(0xFFE2E0E8), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFFE9D3B7)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.chatgpt_image_20260317_172517),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = "DailyLog",
                    color = Color(0xFF222126),
                    fontFamily = AppBodyFamily,
                    fontSize = titleSize,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "지금",
                    color = Color(0xFF78757F),
                    fontFamily = AppBodyFamily,
                    fontSize = bodySize,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "오늘 하루를 기록해보세요",
                color = Color(0xFF1F1D24),
                fontFamily = AppBodyFamily,
                fontSize = bodySize,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "오늘의 감정과 기억을 DailyLog에 남겨보세요.",
                color = Color(0xFF5D5A65),
                fontFamily = AppBodyFamily,
                fontSize = bodySize,
                lineHeight = bodySize * 1.35f,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SignupStep5ProgressHeader(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.signup1_progress_bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(6) { index ->
                Image(
                    painter = painterResource(
                        id = if (index == 4) R.drawable.active_footprint else R.drawable.deactive_footprint,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(if (index == 4) 38.dp else 34.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationWheelPicker(
    enabled: Boolean,
    meridiem: String,
    hour: Int,
    minute: Int,
    onMeridiemChange: (String) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    val context = LocalContext.current

    AndroidView(
        factory = {
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isEnabled = enabled

                addView(
                    buildNumberPicker(
                        context = context,
                        enabled = enabled,
                        displayedValues = arrayOf("오전", "오후"),
                        initialValue = if (meridiem == "오전") 0 else 1,
                        onValueChanged = { onMeridiemChange(if (it == 0) "오전" else "오후") },
                    ),
                )

                addView(
                    buildNumberPicker(
                        context = context,
                        enabled = enabled,
                        displayedValues = (1..12).map { it.toString() }.toTypedArray(),
                        initialValue = hour - 1,
                        onValueChanged = { onHourChange(it + 1) },
                    ),
                )

                addView(
                    buildNumberPicker(
                        context = context,
                        enabled = enabled,
                        displayedValues = (0..59).map { it.toString().padStart(2, '0') }.toTypedArray(),
                        initialValue = minute,
                        onValueChanged = onMinuteChange,
                    ),
                )
            }
        },
        update = { container ->
            container.isEnabled = enabled
            repeat(container.childCount) { index ->
                (container.getChildAt(index) as? NumberPicker)?.let { picker ->
                    picker.isEnabled = enabled
                    applyPickerTextStyle(picker, enabled)
                }
            }
            (container.getChildAt(0) as? NumberPicker)?.value = if (meridiem == "오전") 0 else 1
            (container.getChildAt(1) as? NumberPicker)?.value = hour - 1
            (container.getChildAt(2) as? NumberPicker)?.value = minute
        },
    )
}

private fun buildNumberPicker(
    context: android.content.Context,
    enabled: Boolean,
    displayedValues: Array<String>,
    initialValue: Int,
    onValueChanged: (Int) -> Unit,
): NumberPicker {
    return NumberPicker(context).apply {
        minValue = 0
        maxValue = displayedValues.lastIndex
        value = initialValue.coerceIn(minValue, maxValue)
        wrapSelectorWheel = true
        descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        setDisplayedValues(displayedValues)
        setOnValueChangedListener { picker, _, newVal ->
            picker.post { applyPickerTextStyle(picker, enabled) }
            onValueChanged(newVal)
        }
        setBackgroundColor(AndroidColor.TRANSPARENT)
        isEnabled = enabled

        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = 8
            marginEnd = 8
        }

        post { applyPickerTextStyle(this, enabled) }
    }
}

private fun applyPickerTextStyle(
    picker: NumberPicker,
    enabled: Boolean,
) {
    for (i in 0 until picker.childCount) {
        val child = picker.getChildAt(i)
        if (child is EditText) {
            child.setBackgroundColor(AndroidColor.TRANSPARENT)
            child.setTextColor("#120C08".toColorInt())
            child.textSize = 20f
            child.typeface = Typeface.DEFAULT
            child.isEnabled = enabled
        }
    }
    picker.invalidate()
}
