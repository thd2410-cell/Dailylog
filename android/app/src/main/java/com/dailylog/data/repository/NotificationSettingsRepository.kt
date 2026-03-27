package com.dailylog.data.repository

import android.content.Context
import com.dailylog.data.local.NotificationSettings
import com.dailylog.data.local.NotificationSettingsEntity
import com.dailylog.data.local.toModel
import com.dailylog.data.worker.AppDatabase
import java.time.LocalTime
import java.time.ZoneId

class NotificationSettingsRepository(
    private val context: Context,
) {
    private val db: AppDatabase
        get() = AppDatabase.getInstance(context)

    suspend fun getSettings(userId: String): NotificationSettings? {
        return db.notificationSettingsDao().getByUserId(userId)?.toModel()
    }

    suspend fun getEnabledSettings(): List<NotificationSettings> {
        return db.notificationSettingsDao().getEnabledSettings().map { it.toModel() }
    }

    suspend fun saveSettings(
        userId: String,
        notificationsEnabled: Boolean,
        hour: Int,
        minute: Int,
        timezone: String = ZoneId.systemDefault().id,
    ) {
        db.notificationSettingsDao().upsert(
            NotificationSettingsEntity(
                userId = userId,
                notificationsEnabled = notificationsEnabled,
                notificationTime = if (notificationsEnabled) {
                    LocalTime.of(hour, minute).withSecond(0).toString().padEnd(8, '0')
                } else {
                    null
                },
                timezone = timezone,
            ),
        )
    }
}
