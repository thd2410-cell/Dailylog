package com.dailylog.ui.screens

import android.graphics.Typeface
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.toColorInt
import com.dailylog.R
import com.dailylog.data.remote.dto.ProfileRes
import com.dailylog.ui.ProfileUiState
import com.dailylog.ui.components.AppBodyFamily

private const val profileEditWidth = 390f
private const val profileEditHeight = 845f
private const val profileEditContentShiftX = 28f
private const val profileEditContentShiftY = 54f
private const val profileEditPaperOffsetY = 20f
private const val profileEditBackButtonY = 26f
private val ProfilePurposeOptions = listOf(
    "steady" to "꾸준히 일기 써보기",
    "mood" to "나의 기분을 정리하기",
    "today" to "오늘있었던 일을 정리하기",
)
val ProfilePurposeCodeMap = mapOf(
    "steady" to "PURPOSE_STEADY",
    "mood" to "PURPOSE_MOOD",
    "today" to "PURPOSE_TODAY",
)
private val ProfileInterestOptions = listOf(
    "노래", "게임", "러닝", "웹툰",
    "반려동물", "SNS", "건강",
    "독서", "스타트업", "재테크",
    "커리어", "자기계발", "사진",
    "영상", "패션", "뷰티", "강좌",
    "테크", "창작", "인테리어",
    "드라마", "영화", "전시",
    "아이돌", "헬스", "요리",
)
val ProfileInterestCodeMap = mapOf(
    "노래" to "INTEREST_SING",
    "게임" to "INTEREST_GAME",
    "러닝" to "INTEREST_RUNNING",
    "웹툰" to "INTEREST_WEBTOON",
    "반려동물" to "INTEREST_PET",
    "SNS" to "INTEREST_SNS",
    "건강" to "INTEREST_HEALTH",
    "독서" to "INTEREST_READING",
    "스타트업" to "INTEREST_STARTUP",
    "재테크" to "INTEREST_FINANCE",
    "커리어" to "INTEREST_CAREER",
    "자기계발" to "INTEREST_SELFDEV",
    "사진" to "INTEREST_PHOTO",
    "영상" to "INTEREST_VIDEO",
    "패션" to "INTEREST_FASHION",
    "뷰티" to "INTEREST_BEAUTY",
    "강좌" to "INTEREST_LECTURE",
    "테크" to "INTEREST_TECH",
    "창작" to "INTEREST_CREATE",
    "인테리어" to "INTEREST_INTERIOR",
    "드라마" to "INTEREST_DRAMA",
    "영화" to "INTEREST_MOVIE",
    "전시" to "INTEREST_EXHIBIT",
    "아이돌" to "INTEREST_IDOL",
    "헬스" to "INTEREST_FITNESS",
    "요리" to "INTEREST_COOKING",
)

@Composable
fun CustomProfileEditScreen(
    profileState: ProfileUiState,
    updating: Boolean,
    onSaveProfile: (String?, String?, String?, (Boolean) -> Unit) -> Unit,
    onSavePageTwoSelections: ((String, List<String>, (Boolean) -> Unit) -> Unit)?,
    notificationEnabled: Boolean,
    notificationHour: Int,
    notificationMinute: Int,
    onEnableNotificationsRequest: ((() -> Unit) -> Unit),
    onSaveNotificationSettings: (Boolean, Int, Int) -> Unit,
    onChangePassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onDeleteAccount: (onDone: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit,
    initialPage: Int = 0,
) {
    when (profileState) {
        is ProfileUiState.Loading -> Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            Image(
                painter = painterResource(id = R.drawable.back_icon1),
                contentDescription = "뒤로가기",
                modifier = Modifier
                    .offset(x = 14.dp, y = 36.dp)
                    .width(60.dp)
                    .height(60.dp)
                    .clickable { onBack() },
            )
        }
        is ProfileUiState.Error -> Box(Modifier.fillMaxSize()) {
            Text(
                profileState.msg,
                fontFamily = AppBodyFamily,
                modifier = Modifier.align(Alignment.Center),
            )
            Image(
                painter = painterResource(id = R.drawable.back_icon1),
                contentDescription = "뒤로가기",
                modifier = Modifier
                    .offset(x = 14.dp, y = 36.dp)
                    .width(60.dp)
                    .height(60.dp)
                    .clickable { onBack() },
            )
        }
        is ProfileUiState.Ready -> CustomProfileEditContent(
            profile = profileState.profile,
            updating = updating,
            onSaveProfile = onSaveProfile,
            onSavePageTwoSelections = onSavePageTwoSelections,
            notificationEnabled = notificationEnabled,
            notificationHour = notificationHour,
            notificationMinute = notificationMinute,
            onEnableNotificationsRequest = onEnableNotificationsRequest,
            onSaveNotificationSettings = onSaveNotificationSettings,
            onChangePassword = onChangePassword,
            onDeleteAccount = onDeleteAccount,
            onBack = onBack,
            initialPage = initialPage,
        )
    }
}

@Composable
private fun CustomProfileEditContent(
    profile: ProfileRes,
    updating: Boolean,
    onSaveProfile: (String?, String?, String?, (Boolean) -> Unit) -> Unit,
    onSavePageTwoSelections: ((String, List<String>, (Boolean) -> Unit) -> Unit)?,
    notificationEnabled: Boolean,
    notificationHour: Int,
    notificationMinute: Int,
    onEnableNotificationsRequest: ((() -> Unit) -> Unit),
    onSaveNotificationSettings: (Boolean, Int, Int) -> Unit,
    onChangePassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onDeleteAccount: (onDone: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit,
    initialPage: Int,
) {
    var page by rememberSaveable { mutableIntStateOf(initialPage.coerceIn(0, 1)) }
    var nickname by rememberSaveable(profile.userId) { mutableStateOf(profile.nickname) }
    var job by rememberSaveable(profile.userId) { mutableStateOf(profile.job.orEmpty()) }
    var region by rememberSaveable(profile.userId) { mutableStateOf(profile.region.orEmpty()) }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val showSavedMessage = { showMessage = "프로필 정보를 저장했어요." }
    val showEmptyPasswordMessage = { showMessage = "새 비밀번호를 입력해 주세요." }
    val showPasswordMismatchMessage = { showMessage = "새 비밀번호가 서로 다릅니다." }
    val showPasswordChangedMessage = { showMessage = "비밀번호를 변경했어요." }
    val showMessageText: (String) -> Unit = { message -> showMessage = message }
    val goToFirstPage = { page = 0 }
    val dismissMessage = { showMessage = null }

    LaunchedEffect(profile.userId) {
        nickname = profile.nickname
        job = profile.job.orEmpty()
        region = profile.region.orEmpty()
    }

    showMessage?.let { msg ->
        ProfileEditMessageDialog(
            message = msg,
            onDismiss = dismissMessage,
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("회원 탈퇴", fontFamily = AppBodyFamily) },
            text = { Text("정말로 탈퇴하시겠습니까?\n모든 데이터가 삭제됩니다.", fontFamily = AppBodyFamily) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount { ok ->
                            if (ok) onBack() else showMessageText("회원 탈퇴에 실패했어요.")
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("탈퇴", fontFamily = AppBodyFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("취소", fontFamily = AppBodyFamily)
                }
            },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val availableWidth = this.maxWidth
        val availableHeight = this.maxHeight
        fun sx(px: Float) = availableWidth * (px / profileEditWidth)
        fun sy(px: Float) = availableHeight * (px / profileEditHeight)

        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.wood_table_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )

            Image(
                painter = painterResource(id = R.drawable.signup1_page_sheet),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = sx(12f), y = sy(44f + profileEditPaperOffsetY))
                    .width(sx(365f))
                    .height(sy(676f)),
                contentScale = ContentScale.FillBounds,
            )

            if (page == 0) {
                ProfileEditPageOneOverlay(
                    nickname = nickname,
                    job = job,
                    region = region,
                    updating = updating,
                    onNicknameChange = { nickname = it },
                    onJobChange = { job = it },
                    onRegionChange = { region = it },
                    onSave = {
                        onSaveProfile(
                            nickname.ifBlank { null },
                            job.ifBlank { null },
                            region.ifBlank { null },
                            { ok ->
                            if (ok) showSavedMessage() else showMessageText("프로필 저장에 실패했어요.")
                            },
                        )
                    },
                    onNext = { page = 1 },
                    sx = ::sx,
                    sy = ::sy,
                )
            } else {
                ProfileEditPageTwoOverlay(
                    profile = profile,
                    updating = updating,
                    notificationEnabled = notificationEnabled,
                    notificationHour = notificationHour,
                    notificationMinute = notificationMinute,
                    onEnableNotificationsRequest = onEnableNotificationsRequest,
                    onSaveNotificationSettings = onSaveNotificationSettings,
                    onSaveSelections = if (onSavePageTwoSelections != null) {
                        { purpose, interests ->
                            onSavePageTwoSelections(purpose, interests) { ok ->
                                if (ok) showSavedMessage() else showMessageText("프로필 저장에 실패했어요.")
                            }
                        }
                    } else {
                        null
                    },
                    newPassword = newPassword,
                    confirmPassword = confirmPassword,
                    onNewPasswordChange = { newPassword = it },
                    onConfirmPasswordChange = { confirmPassword = it },
                    onChangePassword = {
                        if (newPassword.isBlank() || confirmPassword.isBlank()) {
                            showEmptyPasswordMessage()
                        } else if (newPassword != confirmPassword) {
                            showPasswordMismatchMessage()
                        } else {
                            onChangePassword("", newPassword) { ok, msg ->
                                if (ok) showPasswordChangedMessage() else showMessageText(msg)
                            }
                        }
                    },
                    onRequestDeleteAccount = { showDeleteConfirm = true },
                    onPrev = goToFirstPage,
                    sx = ::sx,
                    sy = ::sy,
                )
            }

            Image(
                painter = painterResource(id = R.drawable.back_icon1),
                contentDescription = "뒤로가기",
                modifier = Modifier
                    .offset(x = sx(14f), y = sy(profileEditBackButtonY))
                    .width(sx(60f))
                    .height(sy(60f))
                    .clickable { onBack() },
            )
        }
    }
}

@Composable
private fun ProfileEditPageOneOverlay(
    nickname: String,
    job: String,
    region: String,
    updating: Boolean,
    onNicknameChange: (String) -> Unit,
    onJobChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSave: () -> Unit,
    onNext: () -> Unit,
    sx: (Float) -> androidx.compose.ui.unit.Dp,
    sy: (Float) -> androidx.compose.ui.unit.Dp,
) {
    fun dx(px: Float) = sx(px + profileEditContentShiftX)
    fun dy(px: Float) = sy(px + profileEditContentShiftY)
    Column(
        modifier = Modifier.offset(x = dx(42f), y = dy(132f)),
        verticalArrangement = Arrangement.spacedBy(sy(22f)),
    ) {
        ProfileEditFieldBlock(
            label = "닉네임",
            value = nickname,
            onValueChange = onNicknameChange,
            fieldWidth = sx(212f),
            underlineWidth = sx(234f),
        )
        ProfileEditFieldBlock(
            label = "직업",
            value = job,
            onValueChange = onJobChange,
            fieldWidth = sx(212f),
            underlineWidth = sx(234f),
        )
        ProfileEditFieldBlock(
            label = "지역",
            value = region,
            onValueChange = onRegionChange,
            fieldWidth = sx(212f),
            underlineWidth = sx(234f),
        )
    }

    if (updating) {
        Text(
            text = "저장 중...",
            modifier = Modifier.offset(x = dx(248f), y = dy(525f)),
            fontFamily = AppBodyFamily,
            fontSize = 14.sp,
            color = Color(0xFF8B633B),
        )
    }

    ActionButton(
        modifier = Modifier
            .offset(x = dx(74f), y = dy(578f))
            .width(sx(86f))
            .height(sy(50f)),
        label = "저장",
        onClick = onSave,
    )

    WoodNavButton(
        modifier = Modifier
            .offset(x = dx(180f), y = dy(722f))
            .width(sx(154f))
            .height(sy(58f)),
        imageRes = R.drawable.wood_right,
        label = "다음",
        onClick = onNext,
    )
}

@Composable
private fun ProfileEditFieldBlock(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    fieldWidth: androidx.compose.ui.unit.Dp,
    underlineWidth: androidx.compose.ui.unit.Dp,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            fontFamily = AppBodyFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F140B),
        )
        ProfileLineField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .padding(start = 2.dp)
                .width(fieldWidth),
        )
        Underline(
            modifier = Modifier
                .padding(start = 2.dp)
                .width(underlineWidth),
        )
    }
}

@Composable
private fun ProfileEditPageTwoOverlay(
    profile: ProfileRes,
    updating: Boolean,
    notificationEnabled: Boolean,
    notificationHour: Int,
    notificationMinute: Int,
    onEnableNotificationsRequest: ((() -> Unit) -> Unit),
    onSaveNotificationSettings: (Boolean, Int, Int) -> Unit,
    onSaveSelections: ((String, List<String>) -> Unit)?,
    newPassword: String,
    confirmPassword: String,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onPrev: () -> Unit,
    sx: (Float) -> androidx.compose.ui.unit.Dp,
    sy: (Float) -> androidx.compose.ui.unit.Dp,
) {
    fun dx(px: Float) = sx(px + profileEditContentShiftX)
    fun dy(px: Float) = sy(px + profileEditContentShiftY)
    var alarmEnabled by rememberSaveable(profile.userId) { mutableStateOf(notificationEnabled) }
    var alarmHour by rememberSaveable(profile.userId) { mutableIntStateOf(notificationHour) }
    var alarmMinute by rememberSaveable(profile.userId) { mutableIntStateOf(notificationMinute) }
    var showAlarmPicker by rememberSaveable { mutableStateOf(false) }
    var selectedPurpose by rememberSaveable(profile.userId) {
        mutableStateOf(profile.purposes.firstOrNull()?.let { current ->
            ProfilePurposeOptions.firstOrNull { it.second == current }?.first
        } ?: "steady")
    }
    var selectedInterests by rememberSaveable(profile.userId) {
        mutableStateOf(profile.interests.filter { it in ProfileInterestOptions })
    }
    var showPurposePicker by rememberSaveable { mutableStateOf(false) }
    var showInterestPicker by rememberSaveable { mutableStateOf(false) }
    val openAlarmPicker = { showAlarmPicker = true }
    val closeAlarmPicker = { showAlarmPicker = false }
    val openPurposePicker = { showPurposePicker = true }
    val closePurposePicker = { showPurposePicker = false }
    val openInterestPicker = { showInterestPicker = true }
    val closeInterestPicker = { showInterestPicker = false }
    val updateAlarmHour: (Int) -> Unit = { value -> alarmHour = value }
    val updateAlarmMinute: (Int) -> Unit = { value -> alarmMinute = value }
    val updateSelectedPurpose: (String) -> Unit = { value -> selectedPurpose = value }
    val alarmTime = "${alarmHour.toString().padStart(2, '0')}:${alarmMinute.toString().padStart(2, '0')}"
    val purposeLabel = ProfilePurposeOptions.firstOrNull { it.first == selectedPurpose }?.second ?: "꾸준히 일기 써보기"
    val interestsLabel = selectedInterests.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "관심사를 선택해 주세요"
    LaunchedEffect(notificationEnabled, notificationHour, notificationMinute) {
        alarmEnabled = notificationEnabled
        alarmHour = notificationHour
        alarmMinute = notificationMinute
    }

    if (showAlarmPicker) {
        AlarmTimePickerDialog(
            hour = alarmHour,
            minute = alarmMinute,
            onHourChange = updateAlarmHour,
            onMinuteChange = updateAlarmMinute,
            onDismiss = closeAlarmPicker,
            onConfirm = {
                closeAlarmPicker()
                onSaveNotificationSettings(alarmEnabled, alarmHour, alarmMinute)
            },
        )
    }
    if (showPurposePicker) {
        PurposeSelectionDialog(
            selectedPurpose = selectedPurpose,
            onSelect = {
                updateSelectedPurpose(it)
                closePurposePicker()
                onSaveSelections?.invoke(it, selectedInterests)
            },
            onDismiss = closePurposePicker,
        )
    }
    if (showInterestPicker) {
        InterestSelectionDialog(
            selectedInterests = selectedInterests,
            onToggle = { interest ->
                selectedInterests =
                    if (interest in selectedInterests) selectedInterests - interest else selectedInterests + interest
            },
            onDismiss = closeInterestPicker,
            onConfirm = {
                closeInterestPicker()
                onSaveSelections?.invoke(selectedPurpose, selectedInterests)
            },
        )
    }

    Column(
        modifier = Modifier.offset(x = dx(42f), y = dy(120f)),
        verticalArrangement = Arrangement.spacedBy(sy(28f)),
    ) {
        ProfileEditSection(
            label = "비밀번호 변경",
            actionLabel = "변경",
            onAction = onChangePassword,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileLineField(
                    value = newPassword,
                    onValueChange = onNewPasswordChange,
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .width(sx(212f)),
                )
                Underline(modifier = Modifier.padding(start = 2.dp).width(sx(234f)))
                ProfileLineField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .width(sx(212f)),
                )
                Underline(modifier = Modifier.padding(start = 2.dp).width(sx(234f)))
            }
        }

        ProfileEditSection(
            label = "관심사",
            actionLabel = "변경",
            onAction = openInterestPicker,
        ) {
            ProfileSectionValue(value = interestsLabel)
        }

        ProfileEditSection(
            label = "사용 목적",
            actionLabel = "변경",
            onAction = openPurposePicker,
        ) {
            ProfileSectionValue(value = purposeLabel)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.width(280.dp),
            ) {
                Text(
                    text = "일기 알람",
                    fontFamily = AppBodyFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F140B),
                )
                Box(
                    modifier = Modifier
                        .padding(end = 24.dp)
                        .align(Alignment.CenterEnd),
                ) {
                    AlarmToggle(
                        enabled = alarmEnabled,
                        onToggle = {
                            val nextEnabled = !alarmEnabled
                            if (!nextEnabled) {
                                alarmEnabled = false
                                onSaveNotificationSettings(false, alarmHour, alarmMinute)
                            } else {
                                onEnableNotificationsRequest {
                                    alarmEnabled = true
                                    onSaveNotificationSettings(true, alarmHour, alarmMinute)
                                }
                            }
                        },
                    )
                }
            }
            Row(
                modifier = Modifier.width(280.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = alarmTime,
                    fontFamily = AppBodyFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alarmEnabled) Color(0xFF4A3418) else Color(0xFF9C8C7A),
                )
                ActionButton(
                    modifier = Modifier
                        .width(72.dp)
                        .height(32.dp),
                    label = "변경",
                    enabled = alarmEnabled,
                    onClick = openAlarmPicker,
                )
            }
        }
    }

    if (updating) {
        Text(
            text = "처리 중...",
            modifier = Modifier.offset(x = dx(270f), y = dy(100f)),
            fontFamily = AppBodyFamily,
            fontSize = 13.sp,
            color = Color(0xFF8B633B),
        )
    }

    WoodNavButton(
        modifier = Modifier
            .offset(x = dx(172f), y = dy(722f))
            .width(sx(160f))
            .height(sy(58f)),
        imageRes = R.drawable.wood_left,
        label = "이전",
        onClick = onPrev,
    )

    Row(
        modifier = Modifier
            .offset(x = dx(67f), y = dy(578f))
            .width(sx(98f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DangerActionButton(
            modifier = Modifier
                .width(sx(98f))
                .height(sy(38f)),
            label = "회원탈퇴",
            onClick = onRequestDeleteAccount,
        )
    }
}

@Composable
private fun ProfileEditSection(
    label: String,
    actionLabel: String,
    onAction: () -> Unit,
    actionEnabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.width(280.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontFamily = AppBodyFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F140B),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (trailing != null) {
                    trailing()
                }
                ActionButton(
                    modifier = Modifier
                        .width(72.dp)
                        .height(32.dp),
                    label = actionLabel,
                    enabled = actionEnabled,
                    onClick = onAction,
                )
            }
        }
        content()
    }
}

@Composable
private fun ProfileSectionValue(value: String) {
    Text(
        text = value,
        fontFamily = AppBodyFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4A3418),
    )
}

@Composable
private fun PurposeSelectionDialog(
    selectedPurpose: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "사용 목적 선택",
                    fontFamily = AppBodyFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A3418),
                )
                ProfilePurposeOptions.forEach { (key, label) ->
                    PurposeOptionCard(
                        text = label,
                        selected = selectedPurpose == key,
                        onClick = { onSelect(key) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestSelectionDialog(
    selectedInterests: List<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.login_background2),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "관심사 선택",
                    fontFamily = AppBodyFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A3418),
                )
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 4,
                ) {
                    ProfileInterestOptions.forEach { interest ->
                        ProfileInterestChip(
                            text = interest,
                            selected = interest in selectedInterests,
                            onClick = { onToggle(interest) },
                        )
                    }
                }
                ActionButton(
                    modifier = Modifier
                        .width(92.dp)
                        .height(42.dp),
                    label = "완료",
                    onClick = onConfirm,
                )
            }
        }
    }
}

@Composable
private fun PurposeOptionCard(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .background(
                color = if (selected) Color(0xFFFFFCF6) else Color(0xFFFFFBF7),
                shape = shape,
            )
            .border(2.dp, if (selected) Color(0xFFB18259) else Color(0xFFE6D4C0), shape)
            .clickable { onClick() }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            fontFamily = AppBodyFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2B1F15),
        )
    }
}

@Composable
private fun ProfileInterestChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .height(40.dp)
            .background(
                color = if (selected) Color(0xFFF8F0E4) else Color(0xFFFFFBF6),
                shape = shape,
            )
            .border(2.dp, if (selected) Color(0xFFB18259) else Color(0xFFD8C0A4), shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color(0xFF221A14),
            fontFamily = AppBodyFamily,
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun ProfileLineField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        textStyle = TextStyle(
            fontFamily = AppBodyFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F140B),
        ),
        singleLine = true,
    )
}

@Composable
private fun Underline(modifier: Modifier) {
    Image(
        painter = painterResource(id = R.drawable.signup1_line),
        contentDescription = null,
        modifier = modifier.height(2.dp),
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
private fun ActionButton(
    modifier: Modifier,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val fontSize = when (label) {
        "저장" -> 21.sp
        else -> 16.sp
    }
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .background(Color(0xFFF9F2E4), RoundedCornerShape(18.dp))
            .border(2.dp, Color(0xFFB88454), RoundedCornerShape(18.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = AppBodyFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A3418),
        )
    }
}

@Composable
private fun DangerActionButton(
    modifier: Modifier,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .background(Color(0xFFF3CFCB), RoundedCornerShape(18.dp))
            .border(2.dp, Color(0xFFC4473D), RoundedCornerShape(18.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = AppBodyFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFA52117),
        )
    }
}

@Composable
private fun AlarmToggle(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.selectable(selected = enabled, onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = if (enabled) Color(0xFFD1B39A) else Color(0xFFE8D9CA),
                    shape = androidx.compose.foundation.shape.CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (enabled) {
                Canvas(
                    modifier = Modifier
                        .requiredSize(34.dp)
                        .offset(x = 2.dp, y = (-2).dp),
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
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.18f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmTimePickerDialog(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "알람 시간 설정",
                    fontFamily = AppBodyFamily,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A3418),
                )
                AlarmTimeWheelPicker(
                    hour = hour,
                    minute = minute,
                    onHourChange = onHourChange,
                    onMinuteChange = onMinuteChange,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ActionButton(
                        modifier = Modifier
                            .width(86.dp)
                            .height(42.dp),
                        label = "취소",
                        onClick = onDismiss,
                    )
                    ActionButton(
                        modifier = Modifier
                            .width(86.dp)
                            .height(42.dp),
                        label = "확인",
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmTimeWheelPicker(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
) {
    val context = LocalContext.current

    AndroidView(
        factory = {
            LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                setBackgroundColor(android.graphics.Color.TRANSPARENT)

                addView(
                    buildAlarmNumberPicker(
                        context = context,
                        displayedValues = (0..23).map { it.toString().padStart(2, '0') }.toTypedArray(),
                        initialValue = hour,
                        onValueChanged = onHourChange,
                    ),
                )

                addView(
                    buildAlarmNumberPicker(
                        context = context,
                        displayedValues = (0..59).map { it.toString().padStart(2, '0') }.toTypedArray(),
                        initialValue = minute,
                        onValueChanged = onMinuteChange,
                    ),
                )
            }
        },
        update = { container ->
            (container.getChildAt(0) as? NumberPicker)?.value = hour
            (container.getChildAt(1) as? NumberPicker)?.value = minute
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
    )
}

private fun buildAlarmNumberPicker(
    context: android.content.Context,
    displayedValues: Array<String>,
    initialValue: Int,
    onValueChanged: (Int) -> Unit,
): NumberPicker {
    val pickerTypeface = ResourcesCompat.getFont(context, R.font.memoment_kkukkukk) ?: Typeface.DEFAULT

    return NumberPicker(context).apply {
        minValue = 0
        maxValue = displayedValues.lastIndex
        value = initialValue.coerceIn(minValue, maxValue)
        wrapSelectorWheel = true
        descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        setDisplayedValues(displayedValues)
        setOnValueChangedListener { _, _, newVal -> onValueChanged(newVal) }
        setBackgroundColor(android.graphics.Color.TRANSPARENT)

        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = 8
            marginEnd = 8
        }

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is EditText) {
                child.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                child.setTextColor("#4A3418".toColorInt())
                child.textSize = 20f
                child.typeface = pickerTypeface
            }
        }
    }
}

@Composable
private fun WoodNavButton(
    modifier: Modifier,
    imageRes: Int,
    label: String,
    onClick: () -> Unit,
) {
    val labelOffset = when (label) {
        "다음" -> DpOffset((-10).dp, (-3).dp)
        else -> DpOffset(0.dp, 0.dp)
    }
    Box(
        modifier = modifier.clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = label,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Text(
            text = label,
            modifier = Modifier.offset(x = labelOffset.x, y = labelOffset.y),
            fontFamily = AppBodyFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A3418),
        )
    }
}

@Composable
private fun ProfileEditMessageDialog(
    message: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.calendar_event_popup_paper),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AppBodyFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                    color = Color(0xFF4A3418),
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.padding(top = 18.dp),
                ) {
                    Text("확인", fontFamily = AppBodyFamily)
                }
            }
        }
    }
}
