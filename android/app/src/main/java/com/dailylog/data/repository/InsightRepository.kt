package com.dailylog.data.repository

import com.dailylog.data.remote.api.ApiService
import com.dailylog.data.remote.dto.InsightGraphRes
import com.dailylog.data.remote.dto.toInsightGraphRes
import com.dailylog.data.remote.dto.requireData

class InsightRepository(
    private val api: ApiService,
) {
    suspend fun loadGraph(range: String): InsightGraphRes = api.insightGraph(range).requireData().toInsightGraphRes()
}
