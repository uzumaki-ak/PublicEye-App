// core/service/FcmService.kt
// Receives Firebase Cloud Messaging push notifications.

package com.vouch.app.core.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.vouch.app.MainActivity
import com.vouch.app.R
import com.vouch.app.VouchApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.data.prefs.SessionManager
import com.vouch.app.core.network.AckRequest
import com.vouch.app.core.network.FcmTokenRequest
import com.vouch.app.core.utils.PermissionHelper

@AndroidEntryPoint
class FcmService : FirebaseMessagingService() {

    @Inject lateinit var apiService: ApiService
    @Inject lateinit var sessionManager: SessionManager

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"]

        when (type) {
            "unlock_request" -> {
                val requestId = data["requestId"] ?: return
                showUnlockRequestNotification(
                    title = message.notification?.title ?: "Someone needs more time",
                    body = message.notification?.body ?: "",
                    requestId = requestId
                )
            }
            "vote_result" -> {
                val approved = data["approved"]?.toBoolean() ?: false
                showVoteResultNotification(
                    title = message.notification?.title ?: if (approved) "Request approved ✅" else "Request denied ❌",
                    body = message.notification?.body ?: "",
                )
            }
            "device_command" -> {
                val action = data["action"]
                val commandId = data["commandId"]
                val packageName = data["packageName"]

                when (action) {
                    "lock" -> {
                        if (packageName != null) {
                            UsageMonitorService.lockedApps.add(packageName)
                            UsageMonitorService.isLocked = true
                        }
                    }
                    "unlock" -> {
                        if (packageName != null) {
                            UsageMonitorService.lockedApps.remove(packageName)
                            if (UsageMonitorService.lockedApps.isEmpty()) {
                                UsageMonitorService.isLocked = false
                                OverlayBlocker.hide()
                            }
                        } else {
                            UsageMonitorService.lockedApps.clear()
                            UsageMonitorService.isLocked = false
                            OverlayBlocker.hide()
                        }
                    }
                }
                
                if (commandId != null) {
                    handleAck(commandId)
                }
            }
        }
    }

    private fun handleAck(commandId: String) {
        serviceScope.launch {
            try {
                val userId = sessionManager.getUserId() ?: return@launch
                apiService.ackCommand(AckRequest(commandId, userId))
            } catch (_: Exception) { }
        }
    }

    override fun onNewToken(token: String) {
        serviceScope.launch {
            try {
                apiService.updateFcmToken(FcmTokenRequest(token))
            } catch (_: Exception) { }
        }
    }

    private fun showUnlockRequestNotification(title: String, body: String, requestId: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("NAVIGATE_TO", "requests")
            putExtra("REQUEST_ID", requestId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, requestId.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, VouchApp.CHANNEL_REQUESTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(requestId.hashCode(), notification)
    }

    private fun showVoteResultNotification(title: String, body: String) {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            },
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, VouchApp.CHANNEL_RESULTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(System.currentTimeMillis().toInt(), notification)
    }
}
