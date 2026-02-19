// core/di/AppModule.kt
// Hilt dependency injection module.
// Tells Hilt HOW to create instances of classes that can't be constructor-injected
// (like Retrofit services, Room DB, etc.).

package com.vouch.app.core.di

import android.content.Context
import androidx.room.Room
import com.vouch.app.core.data.local.AppDatabase
import com.vouch.app.core.data.local.dao.QueuedRequestDao
import com.vouch.app.core.network.ApiClient
import com.vouch.app.core.network.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)  // Dependencies live for the whole app lifetime
object AppModule {

    // Provide the Room database singleton
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "vouch_db"
        ).build()
    }

    // Provide the QueuedRequest DAO from the database
    @Provides
    @Singleton
    fun provideQueuedRequestDao(db: AppDatabase): QueuedRequestDao = db.queuedRequestDao()

    // Provide the Retrofit API service
    @Provides
    @Singleton
    fun provideApiService(apiClient: ApiClient): ApiService =
        apiClient.create(ApiService::class.java)
}
