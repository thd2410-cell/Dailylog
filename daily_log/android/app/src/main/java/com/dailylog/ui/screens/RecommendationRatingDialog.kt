package com.dailylog.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.dailylog.R
import com.dailylog.ui.components.AppBodyFamily

@Composable
fun RecommendationRatingDialog(
    onSubmit: (Int) -> Unit,
) {
    BackHandler(enabled = true) {}

    var selectedScore by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = {}) {
        RecommendationRatingDialogContent(
            selectedScore = selectedScore,
            onSelectScore = { selectedScore = it },
            onSubmit = { selectedScore?.let(onSubmit) },
        )
    }
}

@Composable
private fun RecommendationRatingDialogContent(
    selectedScore: Int?,
    onSelectScore: (Int) -> Unit,
    onSubmit: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(320.dp)
            .height(430.dp),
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
                .padding(horizontal = 28.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "어제 추천하여 선택한\n활동을 했는지?",
                modifier = Modifier.padding(top = 56.dp),
                fontFamily = AppBodyFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier.padding(top = 75.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (starIndex in 0 until 5) {
                    ScoreStar(
                        score = selectedScore ?: 0,
                        starIndex = starIndex,
                        onSelect = onSelectScore,
                    )
                }
            }

            if (selectedScore != null) {
                Box(
                    modifier = Modifier
                        .padding(top = 32.dp)
                        .width(214.dp)
                        .height(42.dp)
                        .clickable { onSubmit() },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lightbrownbox),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds,
                    )
                    Text(
                        text = "제출",
                        fontFamily = AppBodyFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreStar(
    score: Int,
    starIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val fillState = when {
        score >= (starIndex + 1) * 2 -> R.drawable.star_full
        score == starIndex * 2 + 1 -> R.drawable.star_half
        else -> R.drawable.star_empty
    }

    Box(
        modifier = Modifier.size(46.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = fillState),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable { onSelect(starIndex * 2 + 1) },
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clickable { onSelect((starIndex + 1) * 2) },
            )
        }
    }
}

@Preview(name = "Recommendation Rating (19.5:9)", showBackground = true, device = "spec:width=411dp,height=891dp,dpi=560")
@Preview(name = "Recommendation Rating (20:9)", showBackground = true, device = "spec:width=412dp,height=915dp,dpi=420")
@Preview(name = "Recommendation Rating (360x780)", showBackground = true, device = "spec:width=360dp,height=780dp,dpi=420")
@Composable
private fun RecommendationRatingDialogPreview() {
    RecommendationRatingDialogContent(
        selectedScore = 7,
        onSelectScore = {},
        onSubmit = {},
    )
}
