// core/data/local/dao/QueuedRequestDao.kt
// Data Access Object for the queued requests table.
// Provides suspend functions for all DB operations — safe to call from coroutines.

package com.vouch.app.core.data.local.dao

import androidx.room.*
import com.vouch.app.core.data.local.entity.QueuedRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QueuedRequestDao {

    // Insert a new queued request (called when offline)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(request: QueuedRequestEntity)

    // Get all un-synced requests to retry on reconnect
    @Query("SELECT * FROM queued_requests WHERE synced = 0 ORDER BY queued_at ASC")
    fun getUnsynced(): Flow<List<QueuedRequestEntity>>

    // Mark a request as synced after successful upload
    @Query("UPDATE queued_requests SET synced = 1 WHERE local_id = :localId")
    suspend fun markSynced(localId: String)

    // Increment retry count (stop retrying after too many failures)
    @Query("UPDATE queued_requests SET retry_count = retry_count + 1 WHERE local_id = :localId")
    suspend fun incrementRetry(localId: String)

    // Delete synced requests to free space
    @Query("DELETE FROM queued_requests WHERE synced = 1")
    suspend fun deleteSynced()

    // Get count of pending items (for UI badge)
    @Query("SELECT COUNT(*) FROM queued_requests WHERE synced = 0")
    fun getUnsyncedCount(): Flow<Int>
}
