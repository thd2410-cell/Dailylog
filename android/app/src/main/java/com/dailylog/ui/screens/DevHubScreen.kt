package com.dailylog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class DevHubDestination(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
fun DevHubScreen(
    destinations: List<DevHubDestination>,
    onOpenDiaryLookup: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("임시 페이지 이동") })
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onOpenDiaryLookup != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "일기 ID 조회",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                            Button(
                                onClick = onOpenDiaryLookup,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("이동")
                            }
                        }
                    }
                }
            }
            items(destinations) { destination ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        Button(
                            onClick = destination.onClick,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("이동")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DevHubDiaryLookupScreen(
    onBack: () -> Unit,
    onOpenDiary: (String) -> Unit,
) {
    var entryId by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("일기 확인 이동") })
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "일기 ID를 입력하면 일기 확인 페이지로 이동합니다.",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = entryId,
                onValueChange = { entryId = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("일기 ID") },
            )
            Button(
                onClick = { onOpenDiary(entryId.trim()) },
                enabled = entryId.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("일기 확인 열기")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("데브 허브로 돌아가기")
            }
        }
    }
}
