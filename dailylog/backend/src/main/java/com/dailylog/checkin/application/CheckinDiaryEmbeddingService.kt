package com.dailylog.checkin.application

import com.dailylog.infrastructure.ai.AiEmbedReq
import com.dailylog.infrastructure.ai.AiServerClient
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

@Service
class CheckinDiaryEmbeddingService(
    private val aiClient: AiServerClient,
) {
    @Async
    fun trigger(entryId: String, content: String, tags: List<String>) {
        aiClient.embedEntry(AiEmbedReq(entryId, content, tags))
    }
}

