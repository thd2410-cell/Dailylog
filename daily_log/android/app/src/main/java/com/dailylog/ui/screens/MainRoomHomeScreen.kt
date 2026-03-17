package com.dailylog.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.dailylog.R
import com.dailylog.data.remote.dto.DiaryEntryRes
import com.dailylog.ui.components.AppBodyFamily

private const val figmaHomeCanvasWidth = 390f
private const val figmaHomeCanvasHeight = 844f

@Composable
fun MainRoomHomeScreen(
    todayEntry: DiaryEntryRes?,
    nickname: String?,
    onViewProfile: () -> Unit,
    onViewTutorial: () -> Unit,
    onOpenTempPage: () -> Unit,
    onOpenRecommendationRating: () -> Unit,
    onStartCheckin: () -> Unit,
    onViewDiary: () -> Unit,
    onViewCalendar: () -> Unit,
) {
    var isMenuExpanded by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF7)),
    ) {
        fun sx(px: Float): Dp = (maxWidth.value * (px / figmaHomeCanvasWidth)).dp
        fun sy(px: Float): Dp = (maxHeight.value * (px / figmaHomeCanvasHeight)).dp

        Image(
            painter = painterResource(id = R.drawable.room_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .offset(x = sx(182f), y = sy(40f))
                .width(sx(178f))
                .zIndex(3f),
            horizontalAlignment = Alignment.End,
        ) {
            SceneObject(
                drawableId = if (isMenuExpanded) R.drawable.arrow_up_button else R.drawable.arrow_down_button,
                contentDescription = "메뉴 열기",
                x = 0.dp,
                y = 0.dp,
                width = sx(64f),
                height = sy(64f),
                onClick = { isMenuExpanded = !isMenuExpanded },
            )

            if (isMenuExpanded) {
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "프로필",
                    iconId = R.drawable.profile_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onViewProfile()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "튜토리얼",
                    iconId = R.drawable.tutorial_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onViewTutorial()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "임시 페이지",
                    iconId = R.drawable.tutorial_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onOpenTempPage()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "추천 평가하기",
                    iconId = R.drawable.diary_view_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onOpenRecommendationRating()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "일기 작성",
                    iconId = R.drawable.diary_write_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onStartCheckin()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "일기 보기",
                    iconId = R.drawable.diary_view_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        if (todayEntry != null) onViewDiary()
                    },
                )
                Spacer(modifier = Modifier.height(sy(8f)))
                HomeMenuButton(
                    label = "캘린더",
                    iconId = R.drawable.calendar_menu_icon,
                    width = sx(178f),
                    height = sy(56f),
                    onClick = {
                        isMenuExpanded = false
                        onViewCalendar()
                    },
                )
            }
        }

        SceneObject(
            drawableId = R.drawable.wall_calendar,
            contentDescription = "캘린더로 이동",
            x = sx(33f),
            y = sy(116f),
            width = sx(118f),
            height = sy(163f),
            onClick = onViewCalendar,
        )

        Box(
            modifier = Modifier
                .offset(x = sx(193f), y = sy(141f))
                .width(sx(142f))
                .height(sy(140f)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.moonlit_garden_background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = sy(3f))
                    .width(sx(104f))
                    .height(sy(102f)),
            )
            Image(
                painter = painterResource(id = R.drawable.window_culten),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Image(
            painter = painterResource(id = R.drawable.rug),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = -sy(30f))
                .width(sx(461f))
                .height(sy(162f)),
        )

        SceneObject(
            drawableId = R.drawable.flowerpot,
            contentDescription = null,
            x = sx(9f),
            y = sy(637f),
            width = sx(45f),
            height = sy(66f),
        )

        SceneObject(
            drawableId = R.drawable.circular_sofa,
            contentDescription = null,
            x = sx(253f),
            y = sy(619f),
            width = sx(134.2f),
            height = sy(86.9f),
        )

        SceneObject(
            drawableId = R.drawable.cat,
            contentDescription = "고양이와 대화하기",
            x = sx(38f),
            y = sy(584f),
            width = sx(120.06f),
            height = sy(168.36f),
            onClick = onStartCheckin,
        )

        SceneObject(
            drawableId = R.drawable.wood_table,
            contentDescription = null,
            x = sx(168f),
            y = sy(648f),
            width = sx(136.4f),
            height = sy(77f),
        )

        SceneObject(
            drawableId = R.drawable.diary,
            contentDescription = "최근 일기 보기",
            x = sx(187f),
            y = sy(644f),
            width = sx(92f),
            height = sy(43.7f),
            onClick = if (todayEntry != null) onViewDiary else null,
            zIndex = 1f,
        )
    }
}

@Composable
private fun HomeMenuButton(
    label: String,
    iconId: Int,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Image(
            painter = painterResource(id = R.drawable.wood_end),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 28.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = iconId),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(28.dp)
                    .height(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = Color(0xFF8D5B23),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = AppBodyFamily,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun SceneObject(
    drawableId: Int,
    contentDescription: String?,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onClick: (() -> Unit)? = null,
    zIndex: Float = 0f,
) {
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Image(
        painter = painterResource(id = drawableId),
        contentDescription = contentDescription,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .zIndex(zIndex)
            .offset(x = x, y = y)
            .width(width)
            .height(height)
            .then(clickableModifier),
    )
}

@Preview(name = "Main Room Home (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Main Room Home (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Main Room Home (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun MainRoomHomeScreenPreview() {
    MaterialTheme {
        MainRoomHomeScreen(
            todayEntry = null,
            nickname = "하루",
            onViewProfile = {},
            onViewTutorial = {},
            onOpenTempPage = {},
            onOpenRecommendationRating = {},
            onStartCheckin = {},
            onViewDiary = {},
            onViewCalendar = {},
        )
    }
}
