// core/data/local/AppDatabase.kt
// Room database for offline-first features.
// Stores queued unlock requests that need to be synced when back online.

package com.vouch.app.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vouch.app.core.data.local.dao.QueuedRequestDao
import com.vouch.app.core.data.local.entity.QueuedRequestEntity

@Database(
    entities = [QueuedRequestEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun queuedRequestDao(): QueuedRequestDao
}
