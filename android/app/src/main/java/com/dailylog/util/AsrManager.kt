package com.dailylog.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import androidx.core.content.ContextCompat
import com.k2fsa.sherpa.onnx.*
import kotlinx.coroutines.*

data class AsrResult(
    val text: String,
    val emotion: String  // HAPPY, SAD, ANGRY, NEUTRAL, FEARFUL, DISGUSTED, SURPRISED
)

/**
 * 온디바이스 ASR 매니저 (sherpa-onnx + SenseVoice)
 * SenseVoice는 ASR + 감정 인식을 동시에 제공
 *
 * 모델 파일: assets/sense-voice/model.int8.onnx, assets/sense-voice/tokens.txt
 */
class AsrManager(private val context: Context) {

    private var recognizer: OfflineRecognizer? = null
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val recordingScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    var onResult: ((AsrResult) -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    var onRecordingStateChanged: ((Boolean) -> Unit)? = null

    companion object {
        private const val TAG = "AsrManager"
        private const val SAMPLE_RATE = 16000
        private const val MODEL_DIR = "sense-voice"

        private val EMOTION_REGEX = Regex("<\\|([A-Z]+)\\|>")
        private val EMOTION_TAGS = setOf(
            "HAPPY", "SAD", "ANGRY", "NEUTRAL",
            "FEARFUL", "DISGUSTED", "SURPRISED"
        )
    }

    fun init(): Boolean {
        if (!hasMicPermission()) {
            onError?.invoke("마이크 권한이 없습니다.")
            return false
        }
        return try {
            val config = OfflineRecognizerConfig(
                featConfig = FeatureConfig(
                    sampleRate = SAMPLE_RATE,
                    featureDim = 80,
                ),
                modelConfig = OfflineModelConfig(
                    senseVoice = OfflineSenseVoiceModelConfig(
                        model = "$MODEL_DIR/model.int8.onnx",
                        language = "ko",
                        useInverseTextNormalization = true,
                    ),
                    tokens = "$MODEL_DIR/tokens.txt",
                    numThreads = 4,
                    debug = false,
                ),
            )
            recognizer = OfflineRecognizer(
                assetManager = context.assets,
                config = config,
            )
            Log.d(TAG, "ASR 초기화 완료")
            true
        } catch (e: Exception) {
            Log.e(TAG, "ASR 초기화 실패: ${e.message}")
            onError?.invoke("ASR 초기화 실패: ${e.message}")
            false
        }
    }

    fun startRecording() {
        if (isRecording) return
        if (!hasMicPermission()) {
            onError?.invoke("마이크 권한이 없습니다.")
            return
        }
        val rec = recognizer ?: run {
            onError?.invoke("ASR가 초기화되지 않았습니다.")
            return
        }

        val bufferSize = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (bufferSize <= 0) {
            onError?.invoke("오디오 버퍼 초기화에 실패했습니다.")
            return
        }

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2,
            )
        } catch (e: SecurityException) {
            onError?.invoke("마이크 권한이 없습니다.")
            return
        } catch (e: Exception) {
            onError?.invoke("녹음기 생성 실패: ${e.message}")
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            onError?.invoke("녹음기 초기화에 실패했습니다.")
            return
        }

        audioRecord = recorder

        isRecording = true
        onRecordingStateChanged?.invoke(true)

        recordingScope.launch {
            val audioBuffer = mutableListOf<Short>()
            val readBuffer = ShortArray(SAMPLE_RATE / 10)

            try {
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                    throw IllegalStateException("녹음을 시작하지 못했습니다.")
                }
                Log.d(TAG, "녹음 시작")

                while (isRecording) {
                    val read = recorder.read(readBuffer, 0, readBuffer.size)
                    if (read > 0) {
                        audioBuffer.addAll(readBuffer.take(read))
                    } else if (read < 0) {
                        throw IllegalStateException("오디오 읽기 실패: $read")
                    }
                }

                if (audioBuffer.isNotEmpty()) {
                    val floatArray = FloatArray(audioBuffer.size) {
                        audioBuffer[it] / 32768.0f
                    }
                    transcribe(rec, floatArray)
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "녹음 권한 오류: ${e.message}")
                onError?.invoke("마이크 권한이 없습니다.")
            } catch (e: Exception) {
                Log.e(TAG, "녹음 시작 실패: ${e.message}")
                onError?.invoke("녹음을 시작할 수 없습니다: ${e.message}")
            } finally {
                safelyStopRecorder(recorder)
                releaseRecorder()
                isRecording = false
                onRecordingStateChanged?.invoke(false)
            }
        }
    }

    fun stopRecording() {
        if (!isRecording) return
        isRecording = false
        safelyStopRecorder(audioRecord)
        Log.d(TAG, "녹음 중지")
    }

    private fun transcribe(rec: OfflineRecognizer, floatArray: FloatArray) {
        try {
            val stream = rec.createStream()
            stream.acceptWaveform(floatArray, sampleRate = SAMPLE_RATE)
            rec.decode(stream)
            val result = rec.getResult(stream)
            stream.release()

            val rawText = result.text.trim()

            val emotionMatch = EMOTION_REGEX.find(rawText)
            val emotion = emotionMatch?.groupValues?.get(1)
                ?.takeIf { it in EMOTION_TAGS }
                ?: "NEUTRAL"
            val text = rawText.replace(EMOTION_REGEX, "").trim()

            Log.d(TAG, "인식: \"$text\" | 감정: $emotion")

            if (text.isNotEmpty()) {
                onResult?.invoke(AsrResult(text, emotion))
            } else {
                onError?.invoke("인식된 텍스트가 없습니다.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "인식 오류: ${e.message}")
            onError?.invoke("인식 오류: ${e.message}")
        }
    }

    fun release() {
        stopRecording()
        recordingScope.cancel()
        releaseRecorder()
        recognizer = null
    }

    // ── SttManager 호환 API ────────────────────────────────────────────────────

    /** SttManager.startListening 대체 — 자동으로 init 후 녹음 시작 */
    fun startListening(onResult: (String) -> Unit) {
        if (!hasMicPermission()) {
            this.onError = { onResult("") }
            onError?.invoke("마이크 권한이 없습니다.")
            return
        }
        if (recognizer == null && !init()) {
            this.onError = { onResult("") }
            return
        }
        this.onResult = { result -> onResult(result.text) }
        this.onError  = { onResult("") }
        startRecording()
    }

    /** SttManager.stopListening 대체 */
    fun stopListening() = stopRecording()

    /** SttManager.destroy 대체 */
    fun destroy() = release()

    private fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    private fun safelyStopRecorder(recorder: AudioRecord?) {
        if (recorder == null) return
        runCatching {
            if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                recorder.stop()
            }
        }
    }

    private fun releaseRecorder() {
        audioRecord?.release()
        audioRecord = null
    }
}
