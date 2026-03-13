package com.dailylog.recommendation.api

import com.dailylog.recommendation.application.InsightService
import com.dailylog.infrastructure.security.SecurityUtils
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/insight")
class InsightController(
    private val insightService: InsightService,
) {

    @GetMapping("/graph")
    fun graph(@RequestParam(defaultValue = "week") range: String): Map<String, Any> =
        insightService.graph(SecurityUtils.currentUserId(), range)
}

