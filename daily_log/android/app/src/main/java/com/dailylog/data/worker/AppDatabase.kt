package com.dailylog.data.worker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dailylog.data.local.RagEntryDao
import com.dailylog.data.local.RagEntryEntity

@Database(
    entities = [OfflineEventEntity::class, RagEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun offlineEventDao(): OfflineEventDao
    abstract fun ragEntryDao(): RagEntryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dailylog.db",
                )
                    // Fix 9: fallbackToDestructiveMigration 제거
                    // 버전업 시 MIGRATION_X_Y 추가 (예시는 아래 참고)
                    // .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        // 미래 마이그레이션 예시 (schema 변경 시 추가):
        // val MIGRATION_1_2 = object : Migration(1, 2) {
        //     override fun migrate(database: SupportSQLiteDatabase) {
        //         database.execSQL("ALTER TABLE offline_events ADD COLUMN priority INTEGER NOT NULL DEFAULT 0")
        //     }
        // }
    }
}
