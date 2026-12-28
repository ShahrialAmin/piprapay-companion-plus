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

    @Query("SELECT * FROM sms_queue WHERE status = 'pending' ORDER BY id ASC LIMIT 1")
    suspend fun nextPending(): QueuedSms?

    @Query("SELECT * FROM sms_queue ORDER BY id DESC LIMIT 100")
    fun observeRecent(): Flow<List<QueuedSms>>

    @Query("UPDATE sms_queue SET status = 'synced' WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("UPDATE sms_queue SET attempts = attempts + 1 WHERE id = :id")
    suspend fun bumpAttempt(id: Long)

    @Query("UPDATE sms_queue SET status = 'failed' WHERE id = :id")
    suspend fun markFailed(id: Long)
}

@Database(entities = [QueuedSms::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun smsDao(): SmsDao
}
