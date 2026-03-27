package com.dailylog.data.worker

import android.content.Context
import androidx.room.*
import androidx.work.*
import com.dailylog.data.remote.api.RetrofitProvider  // Fix 8: import 추가
import com.dailylog.data.remote.dto.BulkEventsReq
import com.dailylog.data.remote.dto.EventItem
import com.dailylog.data.remote.dto.requireSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit

// ── Room Entity ───────────────────────────────────────────────────────────────
@Entity(tableName = "offline_events")
data class OfflineEventEntity(
    @PrimaryKey val idempotencyKey: String = UUID.randomUUID().toString(),
    val userId: String,
    val timestamp: String,
    val eventType: String,
    val itemId: String? = null,
    val modelVersion: String? = null,
    val payloadJson: String = "{}",
    val synced: Boolean = false,
)

@Dao
interface OfflineEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueue(event: OfflineEventEntity): Long

    @Query("SELECT * FROM offline_events WHERE synced = 0 ORDER BY timestamp ASC LIMIT 200")
    suspend fun getPending(): List<OfflineEventEntity>

    @Query("UPDATE offline_events SET synced = 1 WHERE idempotencyKey IN (:keys)")
    suspend fun markSynced(keys: List<String>): Int

    @Query("DELETE FROM offline_events WHERE synced = 1")
    suspend fun clearSynced(): Int
}

// ── WorkManager Worker ────────────────────────────────────────────────────────
class EventSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val db      = AppDatabase.getInstance(applicationContext)
        val api     = RetrofitProvider.get(applicationContext)  // Fix 8: import로 접근
        val pending = db.offlineEventDao().getPending()
        if (pending.isEmpty()) return@withContext Result.success()

        return@withContext try {
            val req = pending.map { e ->
                EventItem(
                    idempotencyKey = e.idempotencyKey,
                    timestamp      = e.timestamp,
                    eventType      = e.eventType,
                    itemId         = e.itemId,
                    modelVersion   = e.modelVersion,
                    // Fix 7: JSONObject로 Map 복원 (kotlinx.serialization은 Map<String,Any> 미지원)
                    payload        = jsonToMap(e.payloadJson),
                )
            }
            api.eventsBulk(BulkEventsReq(events = req)).requireSuccess()
            db.offlineEventDao().markSynced(pending.map { it.idempotencyKey })
            db.offlineEventDao().clearSynced()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }
}

// ── OfflineQueue public API ───────────────────────────────────────────────────
object OfflineQueue {

    suspend fun enqueue(
        context: Context,
        userId: String,
        eventType: String,
        itemId: String? = null,
        modelVersion: String? = null,
        payload: Map<String, Any> = emptyMap(),
    ) {
        val db = AppDatabase.getInstance(context)
        db.offlineEventDao().enqueue(
            OfflineEventEntity(
                userId       = userId,
                timestamp    = Instant.now().toString(),
                eventType    = eventType,
                itemId       = itemId,
                modelVersion = modelVersion,
                // Fix 7: Map<String,Any>는 kotlinx.serialization 직접 직렬화 불가.
                // org.json.JSONObject 사용 (Android 기본 포함, 추가 의존성 불필요)
                payloadJson  = mapToJson(payload),
            )
        )
        scheduleSync(context)
    }

    fun scheduleSync(context: Context) {
        val req = OneTimeWorkRequestBuilder<EventSyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork("event_sync", ExistingWorkPolicy.KEEP, req)
    }
}

// ── JSON 유틸 ─────────────────────────────────────────────────────────────────
internal fun mapToJson(map: Map<String, Any>): String = runCatching {
    JSONObject(map).toString()
}.getOrDefault("{}")

internal fun jsonToMap(json: String): Map<String, Any> = runCatching {
    val obj = JSONObject(json)
    val result = mutableMapOf<String, Any>()
    obj.keys().forEach { key -> result[key] = obj.get(key) }
    result
}.getOrDefault(emptyMap())
