package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.FeedbackRes
import com.dailylog.data.remote.dto.PendingFeedbackRes
import com.dailylog.data.remote.dto.RecItem
import com.dailylog.data.remote.dto.RateReq
import com.dailylog.data.remote.dto.toFeedbackRes
import com.dailylog.data.remote.dto.toPendingFeedbackRes
import com.dailylog.data.remote.dto.requireSuccess
import com.dailylog.data.worker.OfflineQueue

class FeedbackRepository(
    private val api: ApiService,
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun loadToday(): FeedbackRes {
        val envelope = api.feedbackToday()
        if (!envelope.success) {
            throw IllegalStateException(envelope.error?.message?.ifBlank { null } ?: "피드백 로딩 실패")
        }
        val data = envelope.data?.toFeedbackRes() ?: return FeedbackRes()
        val synthesizedRecommendations = if (data.recommendations.isNotEmpty() || data.title.isBlank()) {
            data.recommendations
        } else {
            listOf(
                RecItem(
                    activityId = data.activityId,
                    title = data.title,
                    desc = data.description,
                    targetAxis = data.selectedAxis,
                    itemId = data.activityId.takeIf { it != 0 }?.toString().orEmpty(),
                )
            )
        }
        return data.copy(recommendations = synthesizedRecommendations)
    }

    suspend fun loadPending(): PendingFeedbackRes {
        val response = api.feedbackPending()
        if (!response.success) {
            throw IllegalStateException(response.error?.message?.ifBlank { null } ?: "Request failed")
        }
        return response.data?.toPendingFeedbackRes() ?: PendingFeedbackRes()
    }

    suspend fun trackItemChosen(userId: String, recId: String, itemId: String) {
        OfflineQueue.enqueue(
            appContext,
            userId,
            "interaction",
            itemId,
            payload = mapOf("rec_id" to recId, "action" to "chosen")
        )
    }

    suspend fun submitRating(userId: String, recId: Int, score: Int) {
        try {
            api.feedbackRate(RateReq(recId, score)).requireSuccess()
        } catch (e: Exception) {
            OfflineQueue.enqueue(
                appContext,
                userId,
                "rating",
                payload = mapOf("score" to score, "rec_id" to recId)
            )
        }
    }

    suspend fun completeItem(userId: String, itemId: String, moodAfter: Map<String, Double>?) {
        OfflineQueue.enqueue(
            appContext,
            userId,
            "completion",
            itemId,
            payload = mapOf("mood_after" to (moodAfter ?: emptyMap<String, Double>()))
        )
    }
}
