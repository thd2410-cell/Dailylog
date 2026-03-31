package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.AnswerRes
import com.dailylog.data.remote.dto.CheckinAnswerRequest
import com.dailylog.data.remote.dto.FinishReq
import com.dailylog.data.remote.dto.FinishRes
import com.dailylog.data.remote.dto.NextQuestionRes
import com.dailylog.data.remote.dto.StartCheckinReq
import com.dailylog.data.remote.dto.StartCheckinRes
import com.dailylog.data.remote.dto.toAnswerRes
import com.dailylog.data.remote.dto.toFinishRes
import com.dailylog.data.remote.dto.toNextQuestionRes
import com.dailylog.data.remote.dto.toStartCheckinRes
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.worker.OfflineQueue

class CheckinRepository(
    private val api: ApiService,
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun start(dateLocal: String, forceNew: Boolean = false): StartCheckinRes {
        return api.checkinStart(
            StartCheckinReq(
                dateLocal = dateLocal,
                forceNew = forceNew.takeIf { it },
            )
        ).requireData().toStartCheckinRes()
    }

    suspend fun loadGeneratedDiary(): FinishRes {
        return api.diaryToday().requireData().toFinishRes()
    }

    suspend fun nextQuestion(sessionId: String): NextQuestionRes {
        return api.checkinNext(sessionId).requireData().toNextQuestionRes()
    }

    suspend fun submitAnswer(
        userId: String,
        sessionId: String,
        question: NextQuestionRes,
        answerPayload: Map<String, Any>,
        turnCount: Int? = null,
    ): AnswerRes {
        val interactionPayload = buildMap<String, Any> {
            put("slot", question.slot ?: "")
            put("session_id", sessionId)
            turnCount?.let { put("turn_count", it) }
        }
        OfflineQueue.enqueue(
            appContext,
            userId,
            "interaction",
            payload = interactionPayload,
        )
        val content = answerPayload["text"]?.toString()?.trim().orEmpty()
        return api.checkinAnswer(
            CheckinAnswerRequest(
                sessionId = sessionId,
                slot = question.slot ?: "",
                content = content,
            )
        ).requireData().toAnswerRes()
    }

    suspend fun finish(sessionId: String): FinishRes {
        return api.checkinFinish(FinishReq(sessionId)).requireData().toFinishRes()
    }
}
