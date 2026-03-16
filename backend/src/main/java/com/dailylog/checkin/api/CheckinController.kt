package com.dailylog.checkin.api

import com.dailylog.checkin.application.AnswerCheckinCommand
import com.dailylog.checkin.application.CheckinFacade
import com.dailylog.checkin.application.FinishCheckinCommand
import com.dailylog.checkin.application.NextCheckinQuery
import com.dailylog.checkin.application.StartCheckinCommand
import com.dailylog.checkin.application.StartCheckinResult
import com.dailylog.checkin.application.AnswerCheckinResult
import com.dailylog.infrastructure.ai.AiCheckinNextRes
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate

data class StartCheckinReq(val dateLocal: String = LocalDate.now().toString(), val mode: String = "default")

data class AnswerReq(val sessionId: String, val slot: String, val questionText: String, val answerPayload: Map<String, Any>)

data class FinishReq(
    val sessionId: String,
    val ragSnippets: List<String> = emptyList(),
    val stylePrefs: Map<String, String> = mapOf("tone" to "warm"),
)

@RestController
@RequestMapping("/checkin")
class CheckinController(
    private val checkinFacade: CheckinFacade,
) {
    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    fun start(@Valid @RequestBody req: StartCheckinReq): StartCheckinResult {
        return checkinFacade.start(
            StartCheckinCommand(
                userId = SecurityUtils.currentUserId(),
                dateLocal = req.dateLocal,
                mode = req.mode,
            ),
        )
    }

    @GetMapping("/next")
    fun next(
        @RequestParam(required = false) sessionId: String?,
        @RequestParam(name = "session_id", required = false) sessionIdSnake: String?,
    ): AiCheckinNextRes {
        val sessionIdValue = sessionId ?: sessionIdSnake
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "sessionId is required")
        return checkinFacade.next(
            NextCheckinQuery(
                userId = SecurityUtils.currentUserId(),
                sessionId = sessionIdValue,
            ),
        )
    }

    @PostMapping("/answer")
    fun answer(@Valid @RequestBody req: AnswerReq): AnswerCheckinResult {
        return checkinFacade.answer(
            AnswerCheckinCommand(
                userId = SecurityUtils.currentUserId(),
                sessionId = req.sessionId,
                slot = req.slot,
                questionText = req.questionText,
                answerPayload = req.answerPayload,
            ),
        )
    }

    @PostMapping("/finish")
    fun finish(@Valid @RequestBody req: FinishReq): Map<String, Any> {
        return checkinFacade.finish(
            FinishCheckinCommand(
                userId = SecurityUtils.currentUserId(),
                sessionId = req.sessionId,
                ragSnippets = req.ragSnippets,
                stylePrefs = req.stylePrefs,
            ),
        )
    }

    @GetMapping("/yesterday-todos")
    fun yesterdayTodos(): Map<String, Any> {
        return checkinFacade.yesterdayTodos(SecurityUtils.currentUserId())
    }
}

