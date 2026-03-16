package com.dailylog.recommendation.application

import com.dailylog.checkin.domain.repository.ConversationSessionRepository
import com.dailylog.recommendation.domain.repository.DailyInsightRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class InsightService(
    private val insightRepo: DailyInsightRepository,
    private val sessionRepo: ConversationSessionRepository,
) {
    fun graph(userId: UUID, range: String): Map<String, Any> {
        val days = when (range) {
            "month" -> 30L
            else -> 7L
        }
        val since = LocalDate.now().minusDays(days)
        val points = sessionRepo.findByUserIdAndDateRange(userId, since, LocalDate.now()).mapNotNull { session ->
            val insight = insightRepo.findByUserIdAndSessionId(userId, session.sessionId) ?: return@mapNotNull null
            val wellness = insight.wellnessScores
            mapOf(
                "date" to session.sessionDate.toString(),
                "stability" to (wellness["stability"] ?: 0.5),
                "achievement" to (wellness["achievement"] ?: 0.5),
                "energy" to (wellness["energy"] ?: 0.5),
                "connection" to (wellness["connection"] ?: 0.5),
                "joy" to (wellness["joy"] ?: 0.5),
                "ease" to (wellness["ease"] ?: 0.5),
                "vitality" to (wellness["energy"] ?: 0.5),
                "satisfaction" to (wellness["joy"] ?: 0.5),
            )
        }
        return mapOf("range" to range, "points" to points, "count" to points.size)
    }
}

