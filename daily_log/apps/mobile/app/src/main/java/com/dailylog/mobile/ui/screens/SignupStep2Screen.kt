package com.dailylog.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.dailylog.mobile.ui.components.AppBodyFamily

private data class SignupStep2PreviewState(
    val loading: Boolean,
    val message: String,
)

private class SignupStep2PreviewProvider : CollectionPreviewParameterProvider<SignupStep2PreviewState>(
    listOf(
        SignupStep2PreviewState(loading = false, message = "추가 정보를 입력해 주세요."),
        SignupStep2PreviewState(loading = true, message = "회원가입을 처리하는 중입니다."),
    ),
)

@Composable
fun SignupStep2Screen(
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
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7F7))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "회원가입 2단계",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AppBodyFamily),
            )
            Text(
                text = "추가 정보를 입력해 주세요.",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily),
            )

            OutlinedTextField(
                value = nameValue,
                onValueChange = onNameChange,
                enabled = !isLoading,
                singleLine = true,
                label = { Text("이름", fontFamily = AppBodyFamily) },
                textStyle = TextStyle(fontFamily = AppBodyFamily),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = birthDateValue,
                onValueChange = onBirthDateChange,
                enabled = !isLoading,
                singleLine = true,
                label = { Text("생년월일", fontFamily = AppBodyFamily) },
                placeholder = { Text("YYYY-MM-DD", fontFamily = AppBodyFamily) },
                textStyle = TextStyle(fontFamily = AppBodyFamily),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    RadioButton(
                        selected = gender == "남",
                        onClick = { onGenderChange("남") },
                        enabled = !isLoading,
                    )
                    Text("남", modifier = Modifier.padding(top = 12.dp), fontFamily = AppBodyFamily)
                }
                Row {
                    RadioButton(
                        selected = gender == "여",
                        onClick = { onGenderChange("여") },
                        enabled = !isLoading,
                    )
                    Text("여", modifier = Modifier.padding(top = 12.dp), fontFamily = AppBodyFamily)
                }
            }

            OutlinedTextField(
                value = jobValue,
                onValueChange = onJobChange,
                enabled = !isLoading,
                singleLine = true,
                label = { Text("직업", fontFamily = AppBodyFamily) },
                textStyle = TextStyle(fontFamily = AppBodyFamily),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = regionValue,
                onValueChange = onRegionChange,
                enabled = !isLoading,
                singleLine = true,
                label = { Text("지역", fontFamily = AppBodyFamily) },
                textStyle = TextStyle(fontFamily = AppBodyFamily),
                modifier = Modifier.fillMaxWidth(),
            )

            if (statusMessage.isNotBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppBodyFamily),
                )
            }

            if (isLoading) {
                CircularProgressIndicator()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onPrev,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text("이전", fontFamily = AppBodyFamily)
                }

                Button(
                    onClick = onNext,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text("회원가입", fontFamily = AppBodyFamily)
                }
            }
        }
    }
}

@Composable
private fun SignupStep2ScreenPreviewFallback(state: SignupStep2PreviewState) {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7F7))
                .padding(24.dp),
        ) {
            Text(text = "회원가입 2단계", style = MaterialTheme.typography.headlineMedium)
            Text(text = "이름 / 생년월일 / 성별 / 직업 / 지역", modifier = Modifier.padding(top = 12.dp))
            Text(text = state.message, modifier = Modifier.padding(top = 16.dp))
            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 20.dp))
            }
        }
    }
}

@Preview(name = "Signup Step2 Preview Fallback", showBackground = true)
@Composable
private fun SignupStep2ScreenPreview(
    @PreviewParameter(SignupStep2PreviewProvider::class) state: SignupStep2PreviewState,
) {
    SignupStep2ScreenPreviewFallback(state)
}

@Preview(name = "Signup Step2 Preview Actual", showBackground = true)
@Composable
private fun SignupStep2ScreenActualPreview() {
    SignupStep2Screen(
        nameValue = "",
        birthDateValue = "",
        gender = "남",
        jobValue = "",
        regionValue = "",
        isLoading = false,
        statusMessage = "",
        onNameChange = {},
        onBirthDateChange = {},
        onGenderChange = {},
        onJobChange = {},
        onRegionChange = {},
        onPrev = {},
        onNext = {},
    )
}
