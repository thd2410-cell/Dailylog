package com.dailylog.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

// ── STT — 음성 입력 ──────────────────────────────────────────────────────────
sealed class SttResult {
    data class Partial(val text: String) : SttResult()
    data class Final(val text: String)   : SttResult()
    data class Error(val code: Int)      : SttResult()
}

class SttManager(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    /**
     * 음성 인식 Flow — collect하면 시작, cancel하면 자동 중지.
     * 권한: RECORD_AUDIO 필요 (호출 전 확인)
     */
    fun listen(): Flow<SttResult> = callbackFlow {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            trySend(SttResult.Error(-1))
            close()
            return@callbackFlow
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onPartialResults(p: Bundle) {
                    val arr = p.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    arr?.firstOrNull()?.let { trySend(SttResult.Partial(it)) }
                }
                override fun onResults(p: Bundle) {
                    val arr = p.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    arr?.firstOrNull()?.let { trySend(SttResult.Final(it)) }
                    close()
                }
                override fun onError(error: Int) { trySend(SttResult.Error(error)); close() }
                override fun onReadyForSpeech(p: Bundle) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(v: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(t: Int, p: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer?.startListening(intent)

        awaitClose { recognizer?.destroy(); recognizer = null }
    }

    /** Screens.kt 등에서 사용하는 콜백 기반 API */
    fun startListening(onResult: (String) -> Unit) {
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onResults(p: Bundle) {
                    val arr = p.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    onResult(arr?.firstOrNull() ?: "")
                }
                override fun onError(error: Int) { onResult("") }
                override fun onReadyForSpeech(p: Bundle) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(v: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(p: Bundle) {}
                override fun onEvent(t: Int, p: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
        }
        recognizer?.startListening(intent)
    }

    fun stopListening() { recognizer?.stopListening() }
    fun stop() { recognizer?.stopListening() }
    fun destroy() { recognizer?.destroy(); recognizer = null }
}

// ── TTS — 질문 읽어주기 ───────────────────────────────────────────────────────
class TtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        try {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.KOREAN
                    tts?.setSpeechRate(0.95f)
                    ready = true
                }
            }
        } catch (_: Throwable) {
            // Compose Preview/layoutlib can lack the Android TTS runtime.
            tts = null
            ready = false
        }
    }

    /** 텍스트를 음성으로 읽기. 이전 발화 중단 후 시작. */
    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (!ready) return
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) {}
            override fun onDone(id: String)  { onDone?.invoke() }
            override fun onError(id: String) {}
        })
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dl_tts")
    }

    /** 일기 요약 읽기 (긴 텍스트) */
    fun speakDiarySummary(title: String, content: String) {
        val summary = "$title. ${content.take(200)}"
        speak(summary)
    }

    fun stop()    { tts?.stop() }
    fun destroy() { tts?.stop(); tts?.shutdown(); tts = null }
}
