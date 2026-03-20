package com.dailylog.util

import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * GMS OpenAI TTS 플레이어 (MP3 방식)
 * instructions 파라미터로 감정 기반 톤 조절 지원
 */
class TtsStreamPlayer {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private val playScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/audio/speech"
    private val GMS_API_KEY = "S14P22C108-a0d37f9e-d454-49ae-9019-00701aae90a0"

    var onPlaybackStarted: (() -> Unit)? = null
    var onPlaybackFinished: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    companion object {
        private const val TAG = "TtsStreamPlayer"
    }

    /**
     * @param text 읽을 텍스트
     * @param voice 음성 (nova, alloy, echo, fable, onyx, shimmer 등)
     * @param instructions 감정/톤 지시 (예: "Speak in a warm and cheerful tone")
     */
    fun speak(
        text: String,
        voice: String = "nova",
        instructions: String = "Speak naturally",
    ) {
        if (text.isBlank()) return
        stopPlaying()

        playScope.launch {
            val t0 = System.currentTimeMillis()
            Log.d(TAG, "▶ TTS 요청 | \"${text.take(20)}\" | 톤: $instructions")

            try {
                val json = """
                    {
                        "model": "gpt-4o-mini-tts",
                        "input": "${text.replace("\"", "\\\"")}",
                        "voice": "$voice",
                        "instructions": "${instructions.replace("\"", "\\\"")}",
                        "response_format": "mp3"
                    }
                """.trimIndent()

                val request = Request.Builder()
                    .url(GMS_API_URL)
                    .addHeader("Authorization", "Bearer $GMS_API_KEY")
                    .post(json.toRequestBody("application/json".toMediaType()))
                    .build()

                client.newCall(request).execute().use { response ->
                    val t1 = System.currentTimeMillis()
                    Log.d(TAG, "◆ API 응답: ${t1 - t0}ms | 상태: ${response.code}")

                    if (!response.isSuccessful) {
                        val errorBody = response.body?.string() ?: ""
                        onError?.invoke("API 오류 ${response.code}: $errorBody")
                        return@use
                    }

                    val audioBytes = response.body!!.bytes()
                    Log.d(TAG, "◆ MP3 수신: ${System.currentTimeMillis() - t0}ms | ${audioBytes.size} bytes")

                    if (audioBytes.isEmpty()) {
                        onError?.invoke("빈 오디오 응답")
                        return@use
                    }

                    playMp3Bytes(audioBytes, t0)
                }
            } catch (e: Exception) {
                Log.e(TAG, "TTS 오류: ${e.message}")
                onError?.invoke("TTS 오류: ${e.message}")
            }
        }
    }

    private fun playMp3Bytes(audioBytes: ByteArray, t0: Long) {
        try {
            val tempFile = File.createTempFile("tts_", ".mp3")
            tempFile.writeBytes(audioBytes)

            mediaPlayer?.release()
            mediaPlayer = null

            mediaPlayer = MediaPlayer()
            mediaPlayer?.setDataSource(tempFile.absolutePath)
            mediaPlayer?.setOnCompletionListener { mp ->
                tempFile.delete()
                mp.release()
                mediaPlayer = null
                Log.d(TAG, "■ 재생 완료 | ${System.currentTimeMillis() - t0}ms")
                onPlaybackFinished?.invoke()
            }
            mediaPlayer?.setOnErrorListener { _, what, extra ->
                tempFile.delete()
                Log.e(TAG, "재생 오류: what=$what extra=$extra")
                onError?.invoke("재생 오류: what=$what")
                true
            }
            mediaPlayer?.prepare()
            Log.d(TAG, "◆ 첫 소리까지: ${System.currentTimeMillis() - t0}ms")
            onPlaybackStarted?.invoke()
            mediaPlayer?.start()
        } catch (e: Exception) {
            Log.e(TAG, "재생 오류: ${e.message}")
            onError?.invoke("재생 오류: ${e.message}")
        }
    }

    fun stopPlaying() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun release() {
        stopPlaying()
        playScope.cancel()
        client.dispatcher.executorService.shutdown()
    }
}
