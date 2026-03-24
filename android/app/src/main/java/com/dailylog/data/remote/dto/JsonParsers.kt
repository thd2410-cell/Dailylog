package com.dailylog.data.remote.dto

import com.fasterxml.jackson.databind.JsonNode

fun JsonNode.toProfileRes(): ProfileRes = ProfileRes(
    userId = text("userId", "user_id"),
    email = text("email"),
    username = text("username"),
    nickname = text("nickname"),
    gender = text("gender").ifBlank { "OTHER" },
    birthDate = text("birthDate", "birth_date").ifBlank { null },
    job = text("job").ifBlank { null },
    region = text("region").ifBlank { null },
    createdAt = text("createdAt", "created_at"),
    purposes = stringList("purposes", "purposeCodeIds", "purpose_code_ids"),
    interests = stringList("interests", "interestCodeIds", "interest_code_ids"),
)

fun JsonNode.toRegisterRes(): RegisterRes = RegisterRes(
    userId = text("userId", "user_id"),
    username = text("username"),
    accessToken = text("accessToken", "access_token"),
    refreshToken = text("refreshToken", "refresh_token").ifBlank { null },
    nickname = text("nickname"),
)

fun JsonNode.toLoginRes(): LoginRes = LoginRes(
    accessToken = text("accessToken", "access_token"),
    refreshToken = text("refreshToken", "refresh_token").ifBlank { null },
    userId = text("userId", "user_id"),
    nickname = text("nickname"),
    onboardingDone = bool("onboardingDone", "onboarding_done"),
)

fun JsonNode.toStartCheckinRes(): StartCheckinRes = StartCheckinRes(
    sessionId = text("sessionId", "session_id"),
    entryId = text("entryId", "entry_id").ifBlank { null },
    status = text("status"),
    turnCount = int("turnCount", "turn_count"),
    turnLimit = int("turnLimit", "turn_limit"),
)

fun JsonNode.toNextQuestionRes(): NextQuestionRes = NextQuestionRes(
    type = text("type"),
    slot = text("slot").ifBlank { null },
    question = text("question").ifBlank { null },
    inputType = text("inputType", "input_type").ifBlank { null },
    choices = stringList("choices").ifEmpty { null },
    scale = intMap("scale").ifEmpty { null },
    reason = text("reason").ifBlank { null },
    modelVersion = text("modelVersion", "model_version").ifBlank { null },
)

fun JsonNode.toAnswerRes(): AnswerRes = AnswerRes(
    ok = bool("ok"),
    turnCount = int("turnCount", "turn_count"),
    status = text("status"),
    filledCount = int("filledCount", "filled_count"),
)

fun JsonNode.toFinishRes(): FinishRes = FinishRes(
    entryId = text("entryId", "entry_id"),
    diary = DiaryData(
        title = firstField("diary")?.text("title") ?: text("title"),
        content = firstField("diary")?.text("content", "body") ?: text("content", "body"),
        tags = firstField("diary")?.stringList("tags") ?: stringList("tags"),
        moodVector = firstField("diary")?.doubleMap("moodVector", "mood_vector") ?: doubleMap("moodVector", "mood_vector"),
        dominantEmotion = (firstField("diary")?.text("dominantEmotion", "dominant_emotion")
            ?: text("dominantEmotion", "dominant_emotion")).ifBlank { "neutral" },
        ekmanEmotions = firstField("diary")?.doubleMap("ekmanEmotions", "ekman_emotions") ?: doubleMap("ekmanEmotions", "ekman_emotions"),
        wellnessMetrics = firstField("diary")?.doubleMap("wellnessMetrics", "wellness_metrics", "wellnessScores", "wellness_scores")
            ?: doubleMap("wellnessMetrics", "wellness_metrics", "wellnessScores", "wellness_scores"),
        tomorrowAction = firstField("diary")?.anyMap("tomorrowAction", "tomorrow_action") ?: anyMap("tomorrowAction", "tomorrow_action"),
        highlights = firstField("diary")?.stringList("highlights") ?: stringList("highlights"),
        challenges = firstField("diary")?.stringList("challenges") ?: stringList("challenges"),
        modelVersion = (firstField("diary")?.text("modelVersion", "model_version") ?: text("modelVersion", "model_version")).ifBlank { "diary-v2" },
    ),
)

fun JsonNode.toDiaryPhotoRes(): DiaryPhotoRes = DiaryPhotoRes(
    photoId = text("photoId", "photo_id"),
    url = text("url", "imageUrl", "image_url"),
    imageUrl = text("imageUrl", "image_url", "url"),
    sortOrder = int("sortOrder", "sort_order"),
    displayOrder = int("displayOrder", "display_order"),
    positionX = int("positionX", "position_x"),
    positionY = int("positionY", "position_y"),
    uploadedAt = text("uploadedAt", "uploaded_at"),
    createdAt = text("createdAt", "created_at"),
    fileSize = long("fileSize", "file_size"),
    metadata = anyMap("metadata"),
)

fun JsonNode.toDiaryEntry(): DiaryEntryRes = DiaryEntryRes(
    entryId = text("entryId", "entry_id", "diaryId", "diary_id"),
    title = text("title"),
    content = text("content", "body"),
    body = text("body", "content"),
    tags = stringList("tags"),
    moodVector = doubleMap("moodVector", "mood_vector"),
    dominantEmotion = text("dominantEmotion", "dominant_emotion").ifBlank { "neutral" },
    ekmanEmotions = doubleMap("ekmanEmotions", "ekman_emotions"),
    wellnessMetrics = doubleMap("wellnessMetrics", "wellness_metrics", "wellnessScores", "wellness_scores"),
    selectedAxis = text("selectedAxis", "selected_axis"),
    highlights = stringList("highlights"),
    challenges = stringList("challenges"),
    tomorrowAction = anyMap("tomorrowAction", "tomorrow_action"),
    isArchived = bool("isArchived", "is_archived"),
    photos = objectList("photos").map { it.toDiaryPhotoRes() },
    createdAt = text("createdAt", "created_at"),
    updatedAt = text("updatedAt", "updated_at"),
)

fun JsonNode.toFeedbackRes(): FeedbackRes = FeedbackRes(
    recId = int("recId", "rec_id"),
    activityId = int("activityId", "activity_id"),
    title = text("title"),
    description = text("description", "desc"),
    selectedAxis = text("selectedAxis", "selected_axis"),
    reasonText = text("reasonText", "reason_text"),
    insight = firstField("insight")?.toInsightData() ?: InsightData(),
    recommendations = objectList("recommendations").map { it.toRecItem() },
    wellnessMetrics = doubleMap("wellnessMetrics", "wellness_metrics", "wellnessScores", "wellness_scores"),
)

fun JsonNode.toPendingFeedbackRes(): PendingFeedbackRes = PendingFeedbackRes(
    pending = bool("pending"),
    yesterdayRecId = int("yesterdayRecId", "yesterday_rec_id").takeIf { it != 0 },
)

fun JsonNode.toInsightData(): InsightData = InsightData(
    metric = text("metric"),
    percentile = int("percentile"),
    sampleN = int("sampleN", "sample_n"),
    statement = text("statement"),
    wellnessPct = intMap("wellnessPct", "wellness_pct"),
)

fun JsonNode.toRecItem(): RecItem = RecItem(
    activityId = int("activityId", "activity_id"),
    title = text("title"),
    desc = text("desc", "description"),
    targetAxis = text("targetAxis", "target_axis"),
    itemId = text("itemId", "item_id"),
    category = text("category"),
    duration = int("duration").takeIf { it != 0 } ?: 15,
)

fun JsonNode.toInsightGraphRes(): InsightGraphRes = InsightGraphRes(
    entries = objectList("entries").map { entry ->
        InsightGraphEntry(
            date = entry.text("date"),
            ekmanEmotions = entry.doubleMap("ekmanEmotions", "ekman_emotions"),
            wellnessScores = entry.doubleMap("wellnessScores", "wellness_scores", "wellnessMetrics", "wellness_metrics"),
        )
    },
)

fun JsonNode.toCalendarMonthRes(): CalendarMonthRes = CalendarMonthRes(
    days = objectList("days").map { it.toCalendarMonthItemRes() },
)

fun JsonNode.toCalendarMonthItemRes(): CalendarMonthItemRes = CalendarMonthItemRes(
    date = text("date"),
    hasDiary = bool("hasDiary", "has_diary"),
    entryId = text("entryId", "entry_id"),
    title = text("title").ifBlank { null },
    moodVector = doubleMap("moodVector", "mood_vector"),
    dominantEmotion = text("dominantEmotion", "dominant_emotion").ifBlank { null },
    wellnessMetrics = doubleMap("wellnessMetrics", "wellness_metrics"),
    wellnessScores = doubleMap("wellnessScores", "wellness_scores"),
)

fun JsonNode.toCalendarDayRes(): CalendarDayRes = CalendarDayRes(
    date = text("date"),
    diaries = objectList("diaries").map { it.toDiaryEntry() },
    events = objectList("events").map { it.toCalendarEventRes() },
)

fun JsonNode.toCalendarEventRes(): CalendarEventRes = CalendarEventRes(
    eventId = text("eventId", "event_id", "todoId", "todo_id"),
    todoId = text("todoId", "todo_id"),
    dateLocal = text("dateLocal", "date_local", "date", "dueDate", "due_date"),
    title = text("title"),
    description = text("description"),
    startTime = text("startTime", "start_time"),
    endTime = text("endTime", "end_time"),
    source = text("source").ifBlank { "manual" },
    entryId = text("entryId", "entry_id"),
    createdAt = text("createdAt", "created_at"),
    updatedAt = text("updatedAt", "updated_at"),
    dueDate = text("dueDate", "due_date"),
)

fun JsonNode.text(vararg names: String): String = scalarText(*names)

fun JsonNode.scalarText(vararg names: String): String {
    val node = firstField(*names) ?: return ""
    return if (node.isValueNode && !node.isNull) node.asText() else node.toString()
}

fun JsonNode.bool(vararg names: String): Boolean = firstField(*names)?.asBoolean() ?: false

fun JsonNode.int(vararg names: String): Int = firstField(*names)?.asInt() ?: 0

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
