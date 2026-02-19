package com.vouch.app.core.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.vouch.app.MainActivity
import com.vouch.app.R
import com.vouch.app.VouchApp
import com.vouch.app.core.data.prefs.SessionManager
import com.vouch.app.core.network.ApiService
import com.vouch.app.core.network.DeviceRegisterRequest
import com.vouch.app.core.network.HeartbeatRequest
import com.vouch.app.core.network.LimitExceededRequest
import com.vouch.app.core.network.TamperEventRequest
import com.vouch.app.core.utils.PermissionHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.security.MessageDigest
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
class UsageMonitorService : Service() {

    @Inject lateinit var apiService: ApiService
    @Inject lateinit var sessionManager: SessionManager
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var lastAccessibilityEnabled: Boolean? = null
    private var lastOverlayEnabled: Boolean? = null
    private var lastUsageEnabled: Boolean? = null
    private var lastHeartbeatAt: Long = 0L
    private var deviceRegistered = false
    private var cachedFingerprint: String? = null
    private var lastDayKey: String? = null

    companion object {
        private const val TAG = "UsageMonitorService"
        private const val HEARTBEAT_INTERVAL_MS = 60_000L
        var isRunning = false
        var isLocked = false
        val lockedApps = ConcurrentHashMap.newKeySet<String>()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())
        isRunning = true
        if (lastAccessibilityEnabled == null) {
            lastAccessibilityEnabled = PermissionHelper.hasAccessibilityPermission(this)
            lastOverlayEnabled = PermissionHelper.hasOverlayPermission(this)
            lastUsageEnabled = PermissionHelper.hasUsageStatsPermission(this)
        }
        startMonitoring()
        return START_STICKY
    }

    private fun startMonitoring() {
        serviceScope.launch {
            while (isRunning) {
                try {
                    // 1. Ensure we have a valid session before talking to backend
                    val token = sessionManager.getToken()
                    if (token == null) {
                        Log.w(TAG, "No auth token found. Skipping check.")
                        delay(10000)
                        continue
                    }

                    ensureDeviceRegistered()
                    sendHeartbeatIfDue()
                    resetIfNewDay()

                    // 2. Fetch active limits from backend
                    val response = apiService.getActiveLimits()
                    if (!response.isSuccessful) {
                        Log.e(TAG, "Failed to fetch limits: ${response.code()}")
                        delay(5000)
                        continue
                    }

                    val limits = response.body()?.data ?: emptyList()
                    checkTamper()
                    val todayIndex = getTodayIndex()

                    // 3. Check usage for each limited app
                    limits.forEach { limit ->
                        if (!limit.active_days.contains(todayIndex)) return@forEach
                        limit.target_apps.forEach { pkg ->
                            val currentUsageSeconds = getUsageForPackage(pkg)
                            
                            // Log tracking status
                            Log.d(TAG, "App: $pkg | Used: ${currentUsageSeconds}s | Limit: ${limit.daily_limit_seconds}s")
                            
                            if (currentUsageSeconds >= limit.daily_limit_seconds) {
                                if (lockedApps.add(pkg)) {
                                    isLocked = true
                                    Log.i(TAG, "LIMIT EXCEEDED for $pkg! Locking locally and notifying backend...")
                                    apiService.notifyLimitExceeded(LimitExceededRequest(pkg))
                                }
                            } else if (lockedApps.remove(pkg)) {
                                // Self-heal: if stats drop below limit, clear stale locks
                                if (lockedApps.isEmpty()) {
                                    isLocked = false
                                    OverlayBlocker.hide()
                                }
                            }
                        }
                    }

                    handleOverlayBlocking()
                } catch (e: Exception) {
                    Log.e(TAG, "Error in monitoring loop: ${e.message}")
                }
                delay(5000) // Check every 5 seconds
            }
        }
    }

    private suspend fun checkTamper() {
        val accessibility = PermissionHelper.hasAccessibilityPermission(this)
        val overlay = PermissionHelper.hasOverlayPermission(this)
        val usage = PermissionHelper.hasUsageStatsPermission(this)

        if (lastAccessibilityEnabled == true && !accessibility) {
            reportTamper("accessibility_disabled")
        }
        if (lastOverlayEnabled == true && !overlay) {
            reportTamper("overlay_disabled")
        }
        if (lastUsageEnabled == true && !usage) {
            reportTamper("usage_access_disabled")
        }

        lastAccessibilityEnabled = accessibility
        lastOverlayEnabled = overlay
        lastUsageEnabled = usage
    }

    private suspend fun reportTamper(type: String) {
        try {
            apiService.reportTamper(TamperEventRequest(type, "permission_changed"))
        } catch (_: Exception) { }
    }

    private suspend fun ensureDeviceRegistered() {
        if (deviceRegistered) return
        val fingerprint = getFingerprintHash() ?: return
        try {
            apiService.registerDevice(DeviceRegisterRequest(fingerprint))
            deviceRegistered = true
        } catch (_: Exception) { }
    }

    private suspend fun sendHeartbeatIfDue() {
        val now = System.currentTimeMillis()
        if (now - lastHeartbeatAt < HEARTBEAT_INTERVAL_MS) return
        val fingerprint = getFingerprintHash() ?: return
        try {
            apiService.sendHeartbeat(
                HeartbeatRequest(fingerprint, isLocked, lockedApps.toList())
            )
        } catch (_: Exception) { }
        lastHeartbeatAt = now
    }

    private fun handleOverlayBlocking() {
        val foregroundPackage = getForegroundPackage() ?: return
        if (foregroundPackage == packageName) {
            OverlayBlocker.hide()
            return
        }

        val isLockedNow = lockedApps.contains(foregroundPackage)
        val accessibilityEnabled = PermissionHelper.hasAccessibilityPermission(this)

        if (accessibilityEnabled) {
            OverlayBlocker.hide()
            return
        }

        if (isLockedNow && PermissionHelper.hasOverlayPermission(this)) {
            OverlayBlocker.show(this, foregroundPackage)
        } else {
            OverlayBlocker.hide()
        }
    }

    private fun getForegroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 10000
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
            ?: return null

        if (stats.isEmpty()) return null
        return stats.maxByOrNull { it.lastTimeUsed }?.packageName
    }

    private fun getUsageForPackage(packageName: String): Long {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        val events = usm.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var totalTime = 0L
        var lastResume = -1L
        var lastTimeUsed = 0L

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.packageName != packageName) continue

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED,
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    lastResume = event.timeStamp
                    if (event.timeStamp > lastTimeUsed) lastTimeUsed = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (lastResume > 0) {
                        totalTime += event.timeStamp - lastResume
                        lastResume = -1L
                    }
                    if (event.timeStamp > lastTimeUsed) lastTimeUsed = event.timeStamp
                }
            }
        }

        if (lastResume > 0) {
            totalTime += endTime - lastResume
        }

        if (lastTimeUsed < startTime) return 0
        return totalTime / 1000
    }

    private fun getTodayIndex(): Int {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        return (day + 6) % 7 // 0=Sun..6=Sat
    }

    private fun getFingerprintHash(): String? {
        if (cachedFingerprint != null) return cachedFingerprint
        val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(androidId.toByteArray())
        val hash = digest.joinToString("") { "%02x".format(it) }
        cachedFingerprint = hash
        return hash
    }

    private fun resetIfNewDay() {
        val now = Calendar.getInstance()
        val key = "${now.get(Calendar.YEAR)}-${now.get(Calendar.DAY_OF_YEAR)}"
        if (lastDayKey == null) {
            lastDayKey = key
            return
        }
        if (lastDayKey != key) {
            lastDayKey = key
            lockedApps.clear()
            isLocked = false
            OverlayBlocker.hide()
            Log.i(TAG, "New day detected. Cleared lock state.")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        OverlayBlocker.hide()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, VouchApp.CHANNEL_MONITOR)
            .setContentTitle("Vouch is active")
            .setContentText("Monitoring app usage to help you focus.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
}
