package com.dailylog.data.remote.dto

import com.fasterxml.jackson.databind.JsonNode

fun JsonNode.toProfileRes(): ProfileRes = ProfileRes(
    userId = text("user_id", "userId"),
    email = text("email"),
    username = text("username"),
    nickname = text("nickname"),
    gender = text("gender").ifBlank { "OTHER" },
    birthDate = text("birth_date", "birthDate").ifBlank { null },
    job = text("job").ifBlank { null },
    region = text("region").ifBlank { null },
    createdAt = text("created_at", "createdAt"),
    purposes = stringList("purposes"),
    interests = stringList("interests"),
)

fun JsonNode.toRegisterRes(): RegisterRes = RegisterRes(
    userId = text("user_id", "userId"),
    username = text("username"),
    accessToken = text("access_token", "accessToken"),
    refreshToken = text("refresh_token", "refreshToken").ifBlank { null },
    nickname = text("nickname"),
)

fun JsonNode.toLoginRes(): LoginRes = LoginRes(
    accessToken = text("access_token", "accessToken"),
    refreshToken = text("refresh_token", "refreshToken").ifBlank { null },
    userId = text("user_id", "userId"),
    nickname = text("nickname"),
    onboardingDone = bool("onboarding_done", "onboardingDone"),
)

fun JsonNode.toReissueRes(): ReissueRes = ReissueRes(
    accessToken = text("access_token", "accessToken"),
    refreshToken = text("refresh_token", "refreshToken").ifBlank { null },
)

fun JsonNode.toStartCheckinRes(): StartCheckinRes = StartCheckinRes(
    sessionId = text("session_id"),
    entryId = text("entry_id").ifBlank { null },
    sessionDate = text("session_date").ifBlank { null },
    status = text("status"),
    turnCount = int("turn_count"),
    turnLimit = int("turn_limit"),
)

fun JsonNode.toNextQuestionRes(): NextQuestionRes = NextQuestionRes(
    type = text("type"),
    slot = text("slot").ifBlank { null },
    question = text("question").ifBlank { null },
    inputType = text("input_type").ifBlank { null },
    choices = stringList("choices").ifEmpty { null },
    scale = intMap("scale").ifEmpty { null },
    reason = text("reason").ifBlank { null },
    modelVersion = text("model_version").ifBlank { null },
)

fun JsonNode.toAnswerRes(): AnswerRes = AnswerRes(
    ok = bool("ok"),
    turnCount = int("turn_count"),
    status = text("status"),
    filledCount = int("filled_count"),
)

fun JsonNode.toFinishRes(): FinishRes {
    val tomorrowNode = firstField("tomorrow_action", "tomorrowAction")
    val tomorrowFromDiary = firstField("diary")?.firstField("tomorrow_action", "tomorrowAction")
    val effectiveTomorrow = tomorrowNode ?: tomorrowFromDiary

    return FinishRes(
        entryId = text("entry_id"),
        diary = DiaryData(
            title = firstField("diary")?.text("title") ?: text("title"),
            content = firstField("diary")?.text("content") ?: text("content"),
            tags = firstField("diary")?.stringList("tags") ?: stringList("tags"),
            moodVector = firstField("diary")?.doubleMap("mood_vector") ?: doubleMap("mood_vector"),
            dominantEmotion = (firstField("diary")?.text("dominant_emotion")
                ?: text("dominant_emotion")).ifBlank { "neutral" },
            ekmanEmotions = firstField("diary")?.doubleMap("ekman_emotions") ?: doubleMap("ekman_emotions"),
            wellnessMetrics = firstField("diary")?.doubleMap("wellness_metrics")
                ?: doubleMap("wellness_metrics"),
            tomorrowAction = effectiveTomorrow?.let { node ->
                buildMap {
                    put("schedule_content", node.text("schedule_content", "content"))
                    put("has_schedule", node.bool("has_schedule", "hasSchedule"))
                    node.intOrNull("todo_id", "todoId")?.let { put("todo_id", it) }
                }
            } ?: emptyMap(),
            highlights = firstField("diary")?.stringList("highlights") ?: stringList("highlights"),
            challenges = firstField("diary")?.stringList("challenges") ?: stringList("challenges"),
            modelVersion = (firstField("diary")?.text("model_version") ?: text("model_version")).ifBlank { "diary-v2" },
        ),
        tomorrowAction = effectiveTomorrow?.let {
            TomorrowActionData(
                scheduleContent = it.text("schedule_content", "content"),
                hasSchedule = it.bool("has_schedule", "hasSchedule"),
                todoId = it.intOrNull("todo_id", "todoId"),
            )
        },
        activity_recommendation = firstField(
            "activity_recommendation",
            "activityRecommendation",
            "recommendation",
        )?.toRecommendationSummary(),
    )
}

fun JsonNode.toDiaryPhotoRes(): DiaryPhotoRes = DiaryPhotoRes(
    photoId = text("photo_id"),
    url = text("url"),
    imageUrl = text("image_url"),
    sortOrder = int("sort_order"),
    displayOrder = int("display_order"),
    positionX = int("position_x"),
    positionY = int("position_y"),
    uploadedAt = text("uploaded_at"),
    createdAt = text("created_at"),
    fileSize = long("file_size"),
    metadata = anyMap("metadata"),
)

fun JsonNode.toDiaryEntry(): DiaryEntryRes = DiaryEntryRes(
    entryId = text("entry_id", "entryId"),
    title = text("title"),
    content = text("content", "body"),
    body = text("body", "content"),
    tags = stringList("tags"),
    moodVector = doubleMap("mood_vector", "moodVector"),
    dominantEmotion = text("dominant_emotion", "dominantEmotion").ifBlank { "neutral" },
    ekmanEmotions = doubleMap("ekman_emotions", "ekmanEmotions"),
    wellnessMetrics = doubleMap("wellness_metrics", "wellnessMetrics"),
    selectedAxis = text("selected_axis", "selectedAxis"),
    highlights = stringList("highlights"),
    challenges = stringList("challenges"),
    tomorrowAction = anyMap("tomorrow_action", "tomorrowAction"),
    isArchived = bool("is_archived", "isArchived"),
    photos = objectList("photos").map { it.toDiaryPhotoRes() },
    sessionDate = text("session_date", "sessionDate").ifBlank { null },
    createdAt = text("created_at", "createdAt"),
    updatedAt = text("updated_at", "updatedAt"),
    activity_recommendation = firstField(
        "activity_recommendation",
        "activityRecommendation",
        "recommendation",
    )?.toRecommendationSummary(),
)

fun JsonNode.toRecommendationSummary(): RecommendationSummary = RecommendationSummary(
    recId = int("rec_id"),
    activityId = int("activity_id"),
    title = text("title"),
    description = text("description"),
    selectedAxis = text("selected_axis"),
    reasonText = text("reason_text"),
    recommendationMessage = text("recommendation_message", "recommendationMessage")
        .ifBlank { text("reason_text") },
)

fun JsonNode.toFeedbackRes(): FeedbackRes = FeedbackRes(
    recId = int("rec_id"),
    activityId = int("activity_id"),
    title = text("title"),
    description = text("description"),
    selectedAxis = text("selected_axis"),
    reasonText = text("reason_text"),
    recommendationMessage = text("recommendation_message", "recommendationMessage")
        .ifBlank { text("reason_text") },
    insight = firstField("insight")?.toInsightData() ?: InsightData(),
    recommendations = objectList("recommendations").map { it.toRecItem() },
    wellnessMetrics = doubleMap("wellness_metrics"),
)

fun JsonNode.toPendingFeedbackRes(): PendingFeedbackRes = PendingFeedbackRes(
    pending = bool("pending"),
    yesterdayRecId = int("yesterday_rec_id").takeIf { it != 0 },
)

fun JsonNode.toInsightData(): InsightData = InsightData(
    metric = text("metric"),
    percentile = int("percentile"),
    sampleN = int("sample_n"),
    statement = text("statement"),
    wellnessPct = intMap("wellness_pct"),
)

fun JsonNode.toRecItem(): RecItem = RecItem(
    activityId = int("activity_id"),
    title = text("title"),
    desc = text("description"),
    targetAxis = text("target_axis"),
    itemId = text("item_id"),
    category = text("category"),
    duration = int("duration").takeIf { it != 0 } ?: 15,
)

fun JsonNode.toInsightGraphRes(): InsightGraphRes = InsightGraphRes(
    entries = objectList("entries").map { entry ->
        InsightGraphEntry(
            date = entry.text("date"),
            ekmanEmotions = entry.doubleMap("ekman_emotions"),
            wellnessScores = entry.doubleMap("wellness_scores"),
        )
    },
)

fun JsonNode.toCalendarMonthRes(): CalendarMonthRes = CalendarMonthRes(
    days = objectList("days").map { it.toCalendarMonthItemRes() },
)

fun JsonNode.toCalendarMonthItemRes(): CalendarMonthItemRes = CalendarMonthItemRes(
    date = text("date"),
    hasDiary = bool("has_diary", "hasDiary"),
    entryId = text("entry_id", "entryId"),
    title = text("title").ifBlank { null },
    moodVector = doubleMap("mood_vector", "moodVector").ifEmpty {
        doubleMap("ekman_emotions", "ekmanEmotions")
    },
    ekmanEmotions = doubleMap("ekman_emotions", "ekmanEmotions"),
    dominantEmotion = text("dominant_emotion", "dominantEmotion").ifBlank { null },
    wellnessMetrics = doubleMap("wellness_metrics", "wellnessMetrics"),
    wellnessScores = doubleMap("wellness_scores", "wellnessScores"),
)

fun JsonNode.toCalendarDayRes(): CalendarDayRes = CalendarDayRes(
    date = text("date"),
    diaries = objectList("diaries").map { diary ->
        diary.toDiaryEntry().copy(
            sessionDate = diary.text("session_date").ifBlank { text("date").ifBlank { null } }
        )
    },
    events = objectList("events").map { it.toCalendarEventRes() },
)

fun JsonNode.toCalendarEventRes(): CalendarEventRes = CalendarEventRes(
    eventId = text("event_id"),
    todoId = text("todo_id"),
    dateLocal = text("date_local"),
    title = text("title"),
    description = text("description"),
    startTime = text("start_time"),
    endTime = text("end_time"),
    source = text("source").ifBlank { "manual" },
    entryId = text("entry_id"),
    createdAt = text("created_at"),
    updatedAt = text("updated_at"),
    dueDate = text("due_date"),
)

fun JsonNode.text(vararg names: String): String = scalarText(*names)

fun JsonNode.scalarText(vararg names: String): String {
    val node = firstField(*names) ?: return ""
    return if (node.isValueNode && !node.isNull) node.asText() else node.toString()
}

fun JsonNode.bool(vararg names: String): Boolean = firstField(*names)?.asBoolean() ?: false

fun JsonNode.int(vararg names: String): Int = firstField(*names)?.asInt() ?: 0

fun JsonNode.intOrNull(vararg names: String): Int? = firstField(*names)?.asInt()

fun JsonNode.long(vararg names: String): Long = firstField(*names)?.asLong() ?: 0L

fun JsonNode.stringList(vararg names: String): List<String> {
    val node = firstField(*names) ?: return emptyList()
    if (!node.isArray) return emptyList()
    return node.mapNotNull { child -> child.takeIf { !it.isNull }?.asText()?.takeIf(String::isNotBlank) }
}

fun JsonNode.doubleMap(vararg names: String): Map<String, Double> {
    val node = firstField(*names) ?: return emptyMap()
    if (!node.isObject) return emptyMap()
    val result = linkedMapOf<String, Double>()
    node.fields().forEach { (key, value) -> result[key] = value.asDouble() }
    return result
}

fun JsonNode.intMap(vararg names: String): Map<String, Int> {
    val node = firstField(*names) ?: return emptyMap()
    if (!node.isObject) return emptyMap()
    val result = linkedMapOf<String, Int>()
    node.fields().forEach { (key, value) -> result[key] = value.asInt() }
    return result
}

fun JsonNode.anyMap(vararg names: String): Map<String, Any> {
    val node = firstField(*names) ?: return emptyMap()
    if (!node.isObject) return emptyMap()
    val result = linkedMapOf<String, Any>()
    node.fields().forEach { (key, value) ->
        result[key] = when {
            value.isTextual -> value.asText()
            value.isBoolean -> value.asBoolean()
            value.isInt || value.isLong -> value.asLong()
            value.isFloat || value.isDouble || value.isBigDecimal -> value.asDouble()
            value.isArray -> value.map { if (it.isValueNode) it.asText() else it.toString() }
            value.isObject -> value.fields().asSequence().associate { (childKey, childValue) ->
                childKey to if (childValue.isValueNode) childValue.asText() else childValue.toString()
            }
            else -> value.toString()
        }
    }
    return result
}

fun JsonNode.objectList(vararg names: String): List<JsonNode> {
    val node = if (names.isEmpty()) this else firstField(*names)
    if (node == null && isArray) return filter { !it.isNull }
    if (node == null) return emptyList()
    if (!node.isArray) return emptyList()
    return node.filter { !it.isNull }
}

fun JsonNode.firstField(vararg names: String): JsonNode? =
    names.firstNotNullOfOrNull { name -> takeIf { has(name) }?.get(name) }
