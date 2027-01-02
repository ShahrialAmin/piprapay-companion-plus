package com.piprapay.companionplus.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sms_queue", indices = [Index(value = ["contentHash"], unique = true)])
data class QueuedSms(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contentHash: String,
    val sender: String,
    val message: String,
    val simSlot: String,
    val timestamp: Long,
    val status: String = STATUS_PENDING,
    val attempts: Int = 0,
    /** Parsed client-side for the card UI; server re-parses authoritatively. */
    val amount: String? = null,
    val payerNumber: String? = null,
    val trxId: String? = null,
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_SYNCED = "synced"
        const val STATUS_FAILED = "failed"
    }
}

@Dao
interface SmsDao {
    /** IGNORE + unique contentHash index = dedup across both capture paths. Returns -1 for a duplicate. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(sms: QueuedSms): Long

    /**
     * TrxID-level dedupe: one row per payment even when the capture paths
     * disagree on timestamp or body encoding. Empty TrxIDs never match.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM sms_queue WHERE trxId = :trxId AND trxId <> '')")
    suspend fun existsByTrxId(trxId: String): Boolean

    @Query("SELECT * FROM sms_queue WHERE status = 'pending' ORDER BY timestamp ASC LIMIT 1")
    suspend fun nextPending(): QueuedSms?

    @Query("SELECT * FROM sms_queue ORDER BY timestamp DESC, id DESC LIMIT 200")
    fun observeRecent(): Flow<List<QueuedSms>>

    @Query("UPDATE sms_queue SET status = 'synced' WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("UPDATE sms_queue SET attempts = attempts + 1 WHERE id = :id")
    suspend fun bumpAttempt(id: Long)

    @Query("UPDATE sms_queue SET status = 'failed' WHERE id = :id")
    suspend fun markFailed(id: Long)

    /** Re-queues every failed message (server regex updated, token re-paired, etc). */
    @Query("UPDATE sms_queue SET status = 'pending', attempts = 0 WHERE status = 'failed'")
    suspend fun retryAllFailed(): Int

    /** Backfill: only rows the inbox scan actually added (ids > lastKnownId). */
    @Query("SELECT COUNT(*) FROM sms_queue WHERE id > :lastKnownId")
    suspend fun countAfter(lastKnownId: Long): Int
}

// v3: queue wiped on upgrade so rows imported before the whitelist gate are re-evaluated
@Database(entities = [QueuedSms::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun smsDao(): SmsDao
}
