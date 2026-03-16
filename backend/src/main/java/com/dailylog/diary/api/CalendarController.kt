package com.dailylog.diary.api

import com.dailylog.diary.application.CalendarService
import com.dailylog.diary.application.TodoEventCommand
import com.dailylog.diary.application.UpdateTodoCommand
import com.dailylog.infrastructure.security.SecurityUtils
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/calendar")
class CalendarController(
    private val calendarService: CalendarService,
) {

    @GetMapping
    fun month(@RequestParam month: String): List<Map<String, Any>> =
        calendarService.month(SecurityUtils.currentUserId(), month)

    @GetMapping("/day")
    fun day(@RequestParam date: String): Map<String, Any> =
        calendarService.day(SecurityUtils.currentUserId(), date)

    @GetMapping("/events")
    fun listTodos(
        @RequestParam(required = false) date: String?,
        @RequestParam(required = false) from: String?,
        @RequestParam(required = false) to: String?,
    ): List<Map<String, Any>> = calendarService.listTodos(SecurityUtils.currentUserId(), date, from, to)

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    fun createTodo(@Valid @RequestBody req: TodoItemReq): Map<String, Any> =
        calendarService.createTodo(TodoEventCommand(SecurityUtils.currentUserId(), req.title, req.dateLocal))

    @PutMapping("/events/{todoId}")
    fun updateTodo(@PathVariable todoId: String, @Valid @RequestBody req: TodoItemReq): Map<String, Any> =
        calendarService.updateTodo(UpdateTodoCommand(SecurityUtils.currentUserId(), todoId, req.title, req.dateLocal))

    @DeleteMapping("/events/{todoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteTodo(@PathVariable todoId: String) {
        calendarService.deleteTodo(SecurityUtils.currentUserId(), todoId)
    }
}

