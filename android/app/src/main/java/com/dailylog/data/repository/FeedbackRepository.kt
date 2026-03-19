package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.CompleteReq
import com.dailylog.data.remote.dto.FeedbackRes
import com.dailylog.data.remote.dto.RateReq
import com.dailylog.data.remote.dto.requireData
import com.dailylog.data.remote.dto.requireSuccess
import com.dailylog.data.worker.OfflineQueue

class FeedbackRepository(
    private val api: ApiService,
    context: Context,
) {
    private val appContext = context.applicationContext

    suspend fun loadToday(): FeedbackRes = api.feedbackToday().requireData()

    suspend fun trackItemChosen(userId: String, recId: String, itemId: String) {
        OfflineQueue.enqueue(
            appContext,
            userId,
            "interaction",
            itemId,
            payload = mapOf("rec_id" to recId, "action" to "chosen")
        )
    }

    suspend fun submitRating(userId: String, recId: String, itemId: String, rating: Int) {
        try {
            api.feedbackRate(RateReq(recId, itemId, rating)).requireSuccess()
        } catch (e: Exception) {
            OfflineQueue.enqueue(
                appContext,
                userId,
                "rating",
                itemId,
                payload = mapOf("rating" to rating, "rec_id" to recId)
            )
        }
    }

    suspend fun completeItem(userId: String, itemId: String, moodAfter: Map<String, Double>?) {
        try {
            api.feedbackComplete(CompleteReq(itemId, moodAfter)).requireSuccess()
        } catch (e: Exception) {
            OfflineQueue.enqueue(
                appContext,
                userId,
                "completion",
                itemId,
                payload = mapOf("mood_after" to (moodAfter ?: emptyMap<String, Double>()))
            )
        }
    }
}
