package com.dailylog.mobile.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class CheckinRepository(
    private val api: ApiClient = ApiClient(),
) {
    suspend fun createSession(userId: String): Session = withContext(Dispatchers.IO) {
        val response = api.post(path = "/checkin/sessions", userId = userId)
        parseSession(response.getJSONObject("session"))
    }

    suspend fun getSession(sessionId: String, userId: String): Session = withContext(Dispatchers.IO) {
        val response = api.get(path = "/checkin/sessions/$sessionId", userId = userId)
        parseSession(response.getJSONObject("session"))
    }

    suspend fun addTurn(sessionId: String, userId: String, text: String): TurnUpdate = withContext(Dispatchers.IO) {
        val payload = JSONObject().put("text", text)
        val response = api.post(path = "/checkin/sessions/$sessionId/turns", userId = userId, payload = payload)

        TurnUpdate(
            sessionId = response.getString("sessionId"),
            latestAssistantQuestion = response.optString("latestAssistantQuestion"),
            turns = parseTurns(response.getJSONArray("turns")),
        )
    }

    suspend fun finishSession(sessionId: String, userId: String): FinishResult = withContext(Dispatchers.IO) {
        val response = api.post(path = "/checkin/sessions/$sessionId/finish", userId = userId)
        FinishResult(
            message = response.optString("message", "세션 종료"),
            diaryEntryId = response.optString("diaryEntryId"),
            moodScore = response.optInt("moodScore"),
        )
    }

    suspend fun cancelSession(sessionId: String, userId: String): String = withContext(Dispatchers.IO) {
        val response = api.delete(path = "/checkin/sessions/$sessionId", userId = userId)
        response.optString("message", "세션 취소 완료")
    }

    private fun parseSession(session: JSONObject): Session {
        return Session(
            id = session.getString("id"),
            userId = session.getString("userId"),
            status = session.getString("status"),
            createdAt = session.getString("createdAt"),
            finishedAt = session.optString("finishedAt").takeIf { it.isNotBlank() },
            diaryEntryId = session.optString("diaryEntryId").takeIf { it.isNotBlank() },
            turns = parseTurns(session.optJSONArray("turns") ?: JSONArray()),
        )
    }

    private fun parseTurns(turnArray: JSONArray): List<Turn> {
        val turns = mutableListOf<Turn>()
        for (index in 0 until turnArray.length()) {
            val item = turnArray.getJSONObject(index)
            turns += Turn(
                id = item.optString("id"),
                role = item.optString("role"),
                text = item.optString("text"),
                createdAt = item.optString("createdAt"),
            )
        }
        return turns
    }
}

data class Session(
    val id: String,
    val userId: String,
    val status: String,
    val createdAt: String,
    val finishedAt: String?,
    val diaryEntryId: String?,
    val turns: List<Turn>,
)

data class Turn(
    val id: String,
    val role: String,
    val text: String,
    val createdAt: String,
)

data class TurnUpdate(
    val sessionId: String,
    val latestAssistantQuestion: String,
    val turns: List<Turn>,
)

data class FinishResult(
    val message: String,
    val diaryEntryId: String,
    val moodScore: Int,
)
