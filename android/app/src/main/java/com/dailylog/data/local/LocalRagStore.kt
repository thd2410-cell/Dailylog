package com.dailylog.data.local

import androidx.room.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.sqrt

@Entity(tableName = "rag_entries")
data class RagEntryEntity(
    @PrimaryKey val entryId: String,
    val dateLocal: String,
    val summary: String,
    val tagsJson: String,           // JSON array
    val embeddingJson: String,      // JSON float array
)

@Dao
interface RagEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(e: RagEntryEntity): Long
    @Query("SELECT * FROM rag_entries ORDER BY dateLocal DESC LIMIT 100") suspend fun getAll(): List<RagEntryEntity>
    @Query("DELETE FROM rag_entries WHERE entryId = :id") suspend fun delete(id: String): Int
}

class LocalRagStore(private val dao: RagEntryDao) {

    // Fix 14: @Serializable 활용으로 builtins.ListSerializer 장황한 코드 제거
    suspend fun save(entryId: String, dateLocal: String, summary: String, tags: List<String>, vector: List<Double>) =
        withContext(Dispatchers.IO) {
            dao.upsert(RagEntryEntity(
                entryId       = entryId,
                dateLocal     = dateLocal,
                summary       = summary.take(150),
                tagsJson      = Json.encodeToString(tags),      // List<String> 직렬화
                embeddingJson = Json.encodeToString(vector),    // List<Double> 직렬화
            ))
        }

    suspend fun search(queryVector: List<Double>, topK: Int = 5): List<String> =
        withContext(Dispatchers.Default) {
            dao.getAll()
                .mapNotNull { e ->
                    val vec = runCatching { Json.decodeFromString<List<Double>>(e.embeddingJson) }.getOrNull()
                        ?: return@mapNotNull null
                    val sim = if (queryVector.isEmpty()) 0.0 else cosine(queryVector, vec)
                    e to sim
                }
                .sortedByDescending { it.second }
                .take(topK)
                .map { (e, _) -> "[${e.dateLocal}] ${e.summary}" }
        }

    private fun cosine(a: List<Double>, b: List<Double>): Double {
        if (a.size != b.size) return 0.0
        var dot = 0.0; var na = 0.0; var nb = 0.0
        a.indices.forEach { i -> dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i] }
        return if (na == 0.0 || nb == 0.0) 0.0 else dot / (sqrt(na) * sqrt(nb))
    }
}
