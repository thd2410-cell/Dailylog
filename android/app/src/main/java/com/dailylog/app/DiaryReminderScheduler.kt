package com.dailylog.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dailylog.R
import com.dailylog.data.local.NotificationSettings
import com.dailylog.data.repository.NotificationSettingsRepository
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val DIARY_REMINDER_CHANNEL_ID = "daily_diary_reminder"
private const val DIARY_REMINDER_CHANNEL_NAME = "일기 알림"
private const val DIARY_REMINDER_NOTIFICATION_ID = 1001
private const val EXTRA_USER_ID = "extra_user_id"
private const val DIARY_REMINDER_TITLE = "오늘 하루를 기록해보세요"
private const val DIARY_REMINDER_BODY = "오늘의 감정과 기억을 DailyLog에 남겨보세요."

object DiaryReminderScheduler {
    fun schedule(context: Context, settings: NotificationSettings) {
        createNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildAlarmPendingIntent(context, settings.userId))
        if (!settings.notificationsEnabled) return

        val zoneId = runCatching { ZoneId.of(settings.timezone) }.getOrDefault(ZoneId.systemDefault())
        val now = ZonedDateTime.now(zoneId)
        var scheduledAt = now.withHour(settings.hour).withMinute(settings.minute).withSecond(0).withNano(0)
        if (!scheduledAt.isAfter(now)) {
            scheduledAt = scheduledAt.plusDays(1)
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            scheduledAt.toInstant().toEpochMilli(),
            buildAlarmPendingIntent(context, settings.userId),
        )
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                DIARY_REMINDER_CHANNEL_ID,
                DIARY_REMINDER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
    }

    fun showReminderNotification(context: Context) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, DIARY_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setLargeIcon(
                BitmapFactory.decodeResource(
                    context.resources,
                    R.drawable.chatgpt_image_20260317_172517,
                ),
            )
            .setContentTitle(DIARY_REMINDER_TITLE)
            .setContentText(DIARY_REMINDER_BODY)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(DIARY_REMINDER_BODY),
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(DIARY_REMINDER_NOTIFICATION_ID, notification)
    }

    private fun buildAlarmPendingIntent(context: Context, userId: String): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            userId.hashCode(),
            Intent(context, DiaryReminderReceiver::class.java).putExtra(EXTRA_USER_ID, userId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class DiaryReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        DiaryReminderScheduler.createNotificationChannel(appContext)
        DiaryReminderScheduler.showReminderNotification(appContext)

        val userId = intent.getStringExtra(EXTRA_USER_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                NotificationSettingsRepository(appContext).getSettings(userId)?.let {
                    DiaryReminderScheduler.schedule(appContext, it)
                }
            }
            pendingResult.finish()
        }
    }
}

class DiaryReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (
            intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_TIME_CHANGED &&
            intent.action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                NotificationSettingsRepository(appContext).getEnabledSettings().forEach {
                    DiaryReminderScheduler.schedule(appContext, it)
                }
            }
            pendingResult.finish()
        }
    }
}
