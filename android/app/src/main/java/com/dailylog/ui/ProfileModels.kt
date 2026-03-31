package com.dailylog.ui

import java.time.LocalDate

val ProfileFilterKeys = listOf(
    "sad",
    "fearful",
    "angry",
    "happy",
    "disgust",
    "surprised",
    "stability",
    "achievement",
    "energy",
    "connection",
    "joy",
    "ease",
)

val ProfileFilterLabels = mapOf(
    "sad" to "슬픔",
    "fearful" to "공포",
    "angry" to "분노",
    "happy" to "행복",
    "disgust" to "역겨움",
    "surprised" to "놀람",
    "stability" to "안정감",
    "achievement" to "성취감",
    "energy" to "활력",
    "connection" to "유대감",
    "joy" to "즐거움",
    "ease" to "여유",
)

val ProfileFilterColors = mapOf(
    "sad" to 0xFF7B9ACC,
    "fearful" to 0xFF8A78C9,
    "angry" to 0xFFD66A5E,
    "happy" to 0xFFF2B84B,
    "disgust" to 0xFF7FA26B,
    "surprised" to 0xFFF19B56,
    "stability" to 0xFF7DA6E8,
    "achievement" to 0xFF8ABC6A,
    "energy" to 0xFFF0A046,
    "connection" to 0xFFC78BCF,
    "joy" to 0xFFF3C95B,
    "ease" to 0xFF7BC7BE,
)

data class ProfileGraphPoint(
    val date: LocalDate,
    val values: Map<String, Float>,
    val hasEntry: Boolean = false,
)

data class ProfileDashboardData(
    val representativeEmotion: String = "",
    val streakDays: Int = 0,
    val weeklyTitle: String = "",
    val monthlyTitle: String = "",
    val weeklyPoints: List<ProfileGraphPoint> = emptyList(),
    val monthlyPoints: List<ProfileGraphPoint> = emptyList(),
    val weeklyFilters: List<String> = emptyList(),
    val monthlyFilters: List<String> = emptyList(),
    val hasAnyDiaryData: Boolean = false,
)
