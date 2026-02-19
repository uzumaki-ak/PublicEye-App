// VouchApp.kt
// Application class — the first thing Android creates when the app launches.
// Responsibilities:
//   1. Hilt dependency injection initialization
//   2. Notification channel creation (required before sending any notifications on API 26+)
//   3. Coil image loader configuration

package com.vouch.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

// @HiltAndroidApp triggers Hilt code generation for the entire app
@HiltAndroidApp
class VouchApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        createNotificationChannels()
    }

    // Create notification channels on app startup.
    // Must be created before sending any notification — safe to call multiple times.
    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        // Channel for incoming unlock requests from friends
        val requestsChannel = NotificationChannel(
            CHANNEL_REQUESTS,
            getString(R.string.channel_requests_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.channel_requests_desc)
            enableVibration(true)
        }

        // Channel for vote results (your request was approved/denied)
        val resultsChannel = NotificationChannel(
            CHANNEL_RESULTS,
            getString(R.string.channel_results_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.channel_results_desc)
        }

        // Channel for the persistent foreground service notification
        val monitorChannel = NotificationChannel(
            CHANNEL_MONITOR,
            getString(R.string.channel_monitor_name),
            NotificationManager.IMPORTANCE_LOW  // LOW = no sound, stays in status bar quietly
        ).apply {
            description = getString(R.string.channel_monitor_desc)
        }

        notificationManager.createNotificationChannels(
            listOf(requestsChannel, resultsChannel, monitorChannel)
        )
    }

    companion object {
        const val CHANNEL_REQUESTS = "vouch_requests"
        const val CHANNEL_RESULTS = "vouch_results"
        const val CHANNEL_MONITOR = "vouch_monitor"
    }
}
