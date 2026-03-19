package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.AnswerRes
import com.dailylog.data.remote.dto.CheckinAnswerRequest
import com.dailylog.data.remote.dto.DiaryData
import com.dailylog.data.remote.dto.FinishReq
import com.dailylog.data.remote.dto.FinishRes
import com.dailylog.data.remote.dto.NextQuestionRes
import com.dailylog.data.remote.dto.StartCheckinReq
import com.dailylog.data.remote.dto.StartCheckinRes
import com.dailylog.data.remote.dto.YesterdayTodosRes
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.worker.OfflineQueue

class CheckinRepository(
    private val api: ApiService,
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun start(dateLocal: String): StartCheckinRes {
        val payload = api.checkinStart(StartCheckinReq(dateLocal = dateLocal)).requireData()
        return StartCheckinRes(
            sessionId = payload.sessionId.toString(),
            status = payload.status,
            turnCount = payload.turnCount,
            turnLimit = payload.turnLimit,
        )
    }

    suspend fun loadGeneratedDiary(): FinishRes {
        val entry = api.diaryToday().requireData()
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
        val payload = api.checkinNext(sessionId.toInt()).requireData()
        return NextQuestionRes(
            type = "question",
            slot = payload.slot,
            question = payload.question,
            inputType = "text",
            choices = null,
            scale = null,
            reason = null,
            modelVersion = null,
        )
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
        val content = answerPayload["text"]?.toString()?.trim().orEmpty()
        val payload = api.checkinAnswer(
            CheckinAnswerRequest(
                sessionId = sessionId.toInt(),
                slot = question.slot ?: "",
                content = content,
            )
        ).requireData()
        return AnswerRes(
            ok = true,
            turnCount = payload.filledSlots,
            status = if (payload.sessionCompleted) "finished" else "active",
            filledCount = payload.filledSlots,
        )
    }

    suspend fun finish(sessionId: String): FinishRes {
        val payload = api.checkinFinish(FinishReq(sessionId.toInt())).requireData()
        return FinishRes(
            entryId = payload.diaryId.toString(),
            diary = DiaryData(
                title = payload.title,
                content = payload.body,
                tags = payload.tags,
            )
        )
    }

    suspend fun yesterdayTodos(): YesterdayTodosRes {
        return api.yesterdayTodos().requireData()
    }
}
