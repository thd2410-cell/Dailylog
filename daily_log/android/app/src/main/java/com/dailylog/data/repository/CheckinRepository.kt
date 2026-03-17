package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.AnswerReq
import com.dailylog.data.remote.dto.AnswerRes
import com.dailylog.data.remote.dto.DiaryData
import com.dailylog.data.remote.dto.FinishReq
import com.dailylog.data.remote.dto.FinishRes
import com.dailylog.data.remote.dto.NextQuestionRes
import com.dailylog.data.remote.dto.StartCheckinReq
import com.dailylog.data.remote.dto.StartCheckinRes
import com.dailylog.data.remote.dto.YesterdayTodosRes
import com.dailylog.data.worker.OfflineQueue

class CheckinRepository(
    private val api: ApiService,
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun start(dateLocal: String): StartCheckinRes {
        return api.checkinStart(StartCheckinReq(dateLocal = dateLocal))
    }

    suspend fun loadGeneratedDiary(): FinishRes {
        val entry = api.diaryToday()
        return FinishRes(
            entryId = entry.entryId,
            diary = DiaryData(
                title = entry.title,
                content = entry.content,
                tags = entry.tags,
                moodVector = entry.moodVector,
                dominantEmotion = entry.dominantEmotion,
                ekmanEmotions = entry.ekmanEmotions,
                wellnessMetrics = entry.wellnessMetrics,
                tomorrowAction = entry.tomorrowAction,
                highlights = entry.highlights,
                challenges = entry.challenges,
                modelVersion = "diary-v2",
            )
        )
    }

    suspend fun nextQuestion(sessionId: String): NextQuestionRes {
        return api.checkinNext(sessionId)
    }

    suspend fun submitAnswer(
        userId: String,
        sessionId: String,
        question: NextQuestionRes,
        answerPayload: Map<String, Any>,
    ): AnswerRes {
        OfflineQueue.enqueue(
            appContext,
            userId,
            "interaction",
            payload = mapOf("slot" to (question.slot ?: ""), "session_id" to sessionId)
        )
        return api.checkinAnswer(
            AnswerReq(sessionId, question.slot ?: "", question.question ?: "", answerPayload)
        )
    }

    suspend fun finish(sessionId: String): FinishRes {
        return api.checkinFinish(FinishReq(sessionId))
    }

    suspend fun yesterdayTodos(): YesterdayTodosRes {
        return api.yesterdayTodos()
    }
}
