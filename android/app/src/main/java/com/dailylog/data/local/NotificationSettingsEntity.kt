package com.dailylog.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import java.time.LocalTime

@Entity(tableName = "notification_settings")
data class NotificationSettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,
    @ColumnInfo(name = "notifications_enabled")
    val notificationsEnabled: Boolean,
    @ColumnInfo(name = "notification_time")
    val notificationTime: String?,
    @ColumnInfo(name = "timezone")
    val timezone: String,
)

data class NotificationSettings(
    val userId: String,
    val notificationsEnabled: Boolean,
    val hour: Int,
    val minute: Int,
    val timezone: String,
)

fun NotificationSettingsEntity.toModel(): NotificationSettings {
    val parsedTime = notificationTime
        ?.let(::parseNotificationTime)
        ?: LocalTime.of(21, 0)
    return NotificationSettings(
        userId = userId,
        notificationsEnabled = notificationsEnabled,
        hour = parsedTime.hour,
        minute = parsedTime.minute,
        timezone = timezone,
    )
}

private fun parseNotificationTime(raw: String): LocalTime? {
    return runCatching { LocalTime.parse(raw) }.getOrNull()
        ?: runCatching {
            val timePart = raw.substringBefore('.')
            val segments = timePart.split(':')
            if (segments.size < 2) return@runCatching null
            val hour = segments[0].toInt()
            val minuteDigits = segments[1].take(2)
            val minute = minuteDigits.toInt()
            val second = segments.getOrNull(2)?.take(2)?.toIntOrNull() ?: 0
            LocalTime.of(hour, minute, second)
        }.getOrNull()
}

@Dao
interface NotificationSettingsDao {
    @Query("SELECT * FROM notification_settings WHERE user_id = :userId LIMIT 1")
    suspend fun getByUserId(userId: String): NotificationSettingsEntity?

    @Query("SELECT * FROM notification_settings WHERE notifications_enabled = 1")
    suspend fun getEnabledSettings(): List<NotificationSettingsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: NotificationSettingsEntity)
}
