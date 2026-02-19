// core/data/local/entity/QueuedRequestEntity.kt
// Room entity for storing unlock requests that were created while offline.
// These get synced to the server when connectivity is restored.

package com.vouch.app.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "queued_requests")
data class QueuedRequestEntity(
    @PrimaryKey val local_id: String,    // UUID generated locally
    val photo_path: String,               // Local file path of the photo
    val message: String,
    val tags: String,                     // JSON array stored as string
    val is_emergency: Boolean = false,
    val queued_at: Long = System.currentTimeMillis(),
    val retry_count: Int = 0,
    val synced: Boolean = false
)
