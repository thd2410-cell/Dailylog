package com.dailylog.diary.application

import com.dailylog.checkin.domain.model.ConversationSession
import com.dailylog.checkin.domain.repository.ConversationSessionRepository
import com.dailylog.diary.domain.model.TodoItem
import com.dailylog.diary.domain.repository.DiaryPhotoRepository
import com.dailylog.diary.domain.repository.DiaryRepository
import com.dailylog.diary.domain.repository.TodoItemRepository
import com.dailylog.recommendation.domain.repository.DailyInsightRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.util.UUID

data class TodoEventCommand(val userId: UUID, val title: String, val dateLocal: String?)
data class UpdateTodoCommand(val userId: UUID, val todoId: String, val title: String, val dateLocal: String?)

@Service
class CalendarService(
    private val diaryRepo: DiaryRepository,
    private val photoRepo: DiaryPhotoRepository,
    private val sessionRepo: ConversationSessionRepository,
    private val todoRepo: TodoItemRepository,
    private val insightRepo: DailyInsightRepository,
) {
    fun month(userId: UUID, month: String): List<Map<String, Any>> {
        val yearMonth = YearMonth.parse(month)
        val from = yearMonth.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        val to = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
        return diaryRepo.findByUserIdAndMonth(userId, from, to).map {
            val insight = insightRepo.findByUserIdAndSessionId(userId, it.sessionId)
            mapOf(
                "date" to it.createdAt.toLocalDate().toString(),
                "entry_id" to it.diaryId.toString(),
                "title" to it.title,
                "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { emotion -> emotion.value }?.key ?: "neutral"),
                "mood_vector" to emptyMap<String, Double>(),
            )
        }
    }

    fun day(userId: UUID, date: String): Map<String, Any> {
        val localDate = LocalDate.parse(date)
        val from = localDate.atStartOfDay().atOffset(ZoneOffset.UTC)
        val to = localDate.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)

        val diaries = diaryRepo.findByUserIdAndMonth(userId, from, to).map { diary ->
            val insight = insightRepo.findByUserIdAndSessionId(userId, diary.sessionId)
            mapOf(
                "entry_id" to diary.diaryId.toString(),
                "title" to diary.title,
                "content" to (diary.body ?: ""),
                "ekman_emotions" to (insight?.ekmanEmotions ?: emptyMap<String, Double>()),
                "wellness_metrics" to (insight?.wellnessScores ?: emptyMap<String, Double>()),
                "dominant_emotion" to (insight?.ekmanEmotions?.maxByOrNull { it.value }?.key ?: "neutral"),
                "selected_axis" to (insight?.selectedAxis ?: ""),
                "photos" to photoRepo.findByDiaryIdOrderByDisplayOrder(diary.diaryId).map { photo ->
                    mapOf(
                        "photo_id" to photo.photoId.toString(),
                        "url" to photo.imageUrl,
                        "sort_order" to photo.displayOrder,
                    )
                },
                "created_at" to diary.createdAt.toString(),
                "updated_at" to (diary.updatedAt?.toString() ?: diary.createdAt.toString()),
                "tags" to diary.tags,
                "highlights" to diary.highlights,
                "challenges" to diary.challenges,
                "tomorrow_action" to emptyMap<String, Any>(),
                "mood_vector" to emptyMap<String, Double>(),
                "is_archived" to false,
            )
        }

        val todos = todoRepo.findByUserIdAndDateRange(userId, from, to).map { todoToMap(it) }
        return mapOf("date" to date, "diaries" to diaries, "events" to todos)
    }

    fun listTodos(userId: UUID, date: String?, from: String?, to: String?): List<Map<String, Any>> {
        return when {
            date != null -> {
                val localDate = LocalDate.parse(date)
                todoRepo.findByUserIdAndDateRange(
                    userId,
                    localDate.atStartOfDay().atOffset(ZoneOffset.UTC),
                    localDate.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC),
                )
            }

            from != null && to != null -> {
                todoRepo.findByUserIdAndDateRange(
                    userId,
                    LocalDate.parse(from).atStartOfDay().atOffset(ZoneOffset.UTC),
                    LocalDate.parse(to).plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC),
                )
            }

            else -> todoRepo.findByUserIdOrderByDueDateAsc(userId)
        }.map { todoToMap(it) }
    }

    fun createTodo(command: TodoEventCommand): Map<String, Any> {
        val localDate = command.dateLocal?.let { LocalDate.parse(it) } ?: LocalDate.now()
        val session = sessionRepo.findByUserIdAndSessionDate(command.userId, localDate)
            ?: sessionRepo.save(ConversationSession(userId = command.userId, sessionDate = localDate))
        val todo = todoRepo.save(
            TodoItem(
                userId = command.userId,
                sessionId = session.sessionId,
                content = command.title,
                dueDate = command.dateLocal?.let {
                    runCatching { LocalDate.parse(it).atStartOfDay().atOffset(ZoneOffset.UTC) }.getOrNull()
                },
            ),
        )
        return todoToMap(todo)
    }

    fun updateTodo(command: UpdateTodoCommand): Map<String, Any> {
        val todoIdLong = command.todoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val todo = todoRepo.findById(todoIdLong).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(todo, command.userId)
        todo.content = command.title
        command.dateLocal?.let {
            todo.dueDate = runCatching { LocalDate.parse(it).atStartOfDay().atOffset(ZoneOffset.UTC) }.getOrNull()
        }
        return todoToMap(todoRepo.save(todo))
    }

    fun deleteTodo(userId: UUID, todoId: String) {
        val todoIdLong = todoId.toLongOrNull() ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST)
        val todo = todoRepo.findById(todoIdLong).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND) }
        ensureOwner(todo, userId)
        todoRepo.delete(todo)
    }

    private fun ensureOwner(todo: TodoItem, userId: UUID) {
        if (todo.userId != userId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
    }

    private fun todoToMap(todo: TodoItem) = mapOf(
        "event_id" to todo.todoId.toString(),
        "todo_id" to todo.todoId.toString(),
        "date_local" to (todo.dueDate?.toLocalDate()?.toString() ?: ""),
        "title" to todo.content,
        "description" to "",
        "start_time" to "",
        "end_time" to "",
        "source" to "manual",
        "entry_id" to "",
        "created_at" to "",
        "updated_at" to "",
        "due_date" to (todo.dueDate?.toString() ?: ""),
        "google_event_id" to todo.googleEventId,
    )
}

