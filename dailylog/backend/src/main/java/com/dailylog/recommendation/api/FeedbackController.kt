package com.dailylog.recommendation.api

import com.dailylog.recommendation.application.FeedbackService
import com.dailylog.infrastructure.security.SecurityUtils
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

data class RateReq(val recId: String, val itemId: String, val rating: Int)
data class CompleteReq(val itemId: String, val moodAfter: Map<String, Double>? = null)

@RestController
@RequestMapping("/feedback")
class FeedbackController(
    private val feedbackService: FeedbackService,
) {
    @GetMapping("/today")
    fun feedbackToday(@RequestParam(required = false) dateLocal: String?): Map<String, Any> =
        feedbackService.feedbackToday(SecurityUtils.currentUserId(), dateLocal)

    @PostMapping("/rate")
    fun rate(@RequestBody req: RateReq): Map<String, Boolean> =
        feedbackService.rate(SecurityUtils.currentUserId(), req.recId, req.rating)

    @PostMapping("/complete")
    fun complete(@RequestBody req: CompleteReq): Map<String, Boolean> =
        feedbackService.complete(SecurityUtils.currentUserId(), req.itemId)
}

