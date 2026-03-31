package com.dailylog.data.worker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dailylog.data.local.NotificationSettingsDao
import com.dailylog.data.local.NotificationSettingsEntity
import com.dailylog.data.local.RagEntryDao
import com.dailylog.data.local.RagEntryEntity

@Database(
    entities = [OfflineEventEntity::class, RagEntryEntity::class, NotificationSettingsEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun offlineEventDao(): OfflineEventDao
    abstract fun ragEntryDao(): RagEntryDao
    abstract fun notificationSettingsDao(): NotificationSettingsDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dailylog.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notification_settings (
                        user_id TEXT NOT NULL PRIMARY KEY,
                        notifications_enabled INTEGER NOT NULL,
                        notification_time TEXT,
                        timezone TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
