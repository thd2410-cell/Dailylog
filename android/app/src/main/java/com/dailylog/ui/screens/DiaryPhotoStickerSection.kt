package com.dailylog.ui.screens

import android.graphics.BitmapFactory
import com.dailylog.BuildConfig
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dailylog.data.remote.dto.DiaryPhotoRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

@Composable
fun BoxScope.DiaryPhotoStickerSection(
    photos: List<DiaryPhotoRes>,
    x: Dp,
    y: Dp,
    cardWidth: Dp,
    cardHeight: Dp,
) {
    val density = LocalDensity.current
    val maxXPx = with(density) { (cardWidth - 104.dp).coerceAtLeast(0.dp).toPx() }
    val maxYPx = with(density) { (cardHeight - 104.dp).coerceAtLeast(0.dp).toPx() }
    val stickerPhotos = photos
        .sortedBy { if (it.displayOrder != 0) it.displayOrder else it.sortOrder }
        .filter { it.url.isNotBlank() || it.imageUrl.isNotBlank() }
        .take(3)

    if (stickerPhotos.isEmpty()) {
        return
    }

    val placements = listOf(
        StickerPlacement(0.dp, 16.dp, (-8f)),
        StickerPlacement(84.dp, 0.dp, 7f),
        StickerPlacement(162.dp, 24.dp, (-4f)),
    )

    Box(
        modifier = Modifier
            .offset(x = x, y = y)
            .width(cardWidth)
            .height(cardHeight),
    ) {
        stickerPhotos.forEachIndexed { index, photo ->
            val placement = placements.getOrElse(index) { placements.last() }
            val storedPosition = photo.toStickerOffset(maxXPx, maxYPx)
            DiaryPhotoStickerCard(
                photo = photo,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = storedPosition?.x?.toInt() ?: with(density) { placement.x.roundToPx() },
                            y = storedPosition?.y?.toInt() ?: with(density) { placement.y.roundToPx() },
                        )
                    }
                    .rotate(placement.rotation)
                    .align(Alignment.TopStart),
            )
        }
    }
}

private data class StickerPlacement(
    val x: Dp,
    val y: Dp,
    val rotation: Float,
)

@Composable
fun DiaryPhotoStickerCard(
    photo: DiaryPhotoRes,
    modifier: Modifier = Modifier,
    width: Dp = 104.dp,
    height: Dp = 104.dp,
    cornerRadius: Dp = 18.dp,
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, photo.url, photo.imageUrl) {
        val source = normalizePhotoUrl(photo.url.ifBlank { photo.imageUrl })
        value = if (source.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    val connection = (URL(source).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5000
                        readTimeout = 5000
                        doInput = true
                    }
                    connection.inputStream.use { input ->
                        BitmapFactory.decodeStream(input)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color(0xFFFFF8EF))
            .border(2.dp, Color(0xFFE6D2BE), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap!!,
                contentDescription = "첨부 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF4E8DA)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = Color(0xFFC28A63),
                    strokeWidth = 2.dp,
                    modifier = Modifier.width(24.dp).height(24.dp),
                )
            }
        }
    }
}

private fun normalizePhotoUrl(raw: String): String {
    if (raw.isBlank()) return raw
    if (raw.startsWith("/")) {
        return BuildConfig.API_BASE_URL.trimEnd('/') + raw
    }

    return runCatching {
        val rawUri = URI(raw)
        if (rawUri.host.isNullOrBlank()) return raw
        if (rawUri.host != "localhost" && rawUri.host != "127.0.0.1") return raw

        val apiUri = URI(BuildConfig.API_BASE_URL)
        URI(
            apiUri.scheme ?: rawUri.scheme,
            rawUri.userInfo,
            apiUri.host ?: rawUri.host,
            if (apiUri.port != -1) apiUri.port else rawUri.port,
            rawUri.path,
            rawUri.query,
            rawUri.fragment,
        ).toString()
    }.getOrDefault(raw)
}

private fun DiaryPhotoRes.toStickerOffset(maxXPx: Float, maxYPx: Float): Offset? {
    if (positionX == 0 && positionY == 0) return null
    return Offset(
        x = (maxXPx * (positionX.coerceIn(0, 1000) / 1000f)),
        y = (maxYPx * (positionY.coerceIn(0, 1000) / 1000f)),
    )
}
