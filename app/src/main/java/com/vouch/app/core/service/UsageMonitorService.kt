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
import com.vouch.app.core.network.*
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
    private var lastDayKey: String? = null
    private var monitorJob: Job? = null
    private var cachedActiveLimits: List<LimitDto> = emptyList()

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
        startMonitoring()
        return START_STICKY
    }

    private fun startMonitoring() {
        if (monitorJob?.isActive == true) return

        monitorJob = serviceScope.launch {
            while (isActive && isRunning) {
                val foregroundPackage = getForegroundPackage()
                handleOverlayBlocking(foregroundPackage)

                try {
                    val token = sessionManager.getToken()
                    if (token != null) {
                        ensureDeviceRegistered()
                        sendHeartbeatIfDue()
                        resetIfNewDay()

                        val limits = withTimeoutOrNull(3000) { fetchActiveLimits() } ?: cachedActiveLimits
                        val todayIndex = getTodayIndex()

                        limits.forEach { limit ->
                            if (!limit.active_days.contains(todayIndex)) return@forEach
                            
                            limit.target_apps.forEach { pkg ->
                                val currentUsageSeconds = getUsageForPackage(pkg)
                                
                                Log.d(TAG, "Checking $pkg | Used: ${currentUsageSeconds}s | Limit: ${limit.daily_limit_seconds}s")

                                if (currentUsageSeconds >= limit.daily_limit_seconds) {
                                    if (lockedApps.add(pkg)) {
                                        isLocked = true
                                        Log.i(TAG, "!!! BLOCK TRIGGERED for $pkg !!!")
                                        handleOverlayBlocking(foregroundPackage)
                                        serviceScope.launch { notifyLimitExceededSafely(pkg) }
                                    }
                                } else {
                                    if (lockedApps.remove(pkg)) {
                                        if (lockedApps.isEmpty()) {
                                            isLocked = false
                                            OverlayBlocker.hide()
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Loop error: ${e.message}")
                }
                
                delay(2000)
            }
        }
    }

    private suspend fun fetchActiveLimits(): List<LimitDto> {
        return try {
            val response = apiService.getActiveLimits()
            if (response.isSuccessful) {
                val limits = response.body()?.data ?: emptyList()
                cachedActiveLimits = limits
                limits
            } else cachedActiveLimits
        } catch (e: Exception) { cachedActiveLimits }
    }

    private suspend fun notifyLimitExceededSafely(packageName: String) {
        try { apiService.notifyLimitExceeded(LimitExceededRequest(packageName)) } catch (_: Exception) {}
    }

    private suspend fun ensureDeviceRegistered() {
        if (deviceRegistered) return
        try {
            val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            val digest = MessageDigest.getInstance("SHA-256").digest(androidId.toByteArray())
            val fingerprint = digest.joinToString("") { "%02x".format(it) }
            apiService.registerDevice(DeviceRegisterRequest(fingerprint))
            deviceRegistered = true
        } catch (_: Exception) {}
    }

    private suspend fun sendHeartbeatIfDue() {
        val now = System.currentTimeMillis()
        if (now - lastHeartbeatAt < HEARTBEAT_INTERVAL_MS) return
        try {
            val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            val digest = MessageDigest.getInstance("SHA-256").digest(androidId.toByteArray())
            val fingerprint = digest.joinToString("") { "%02x".format(it) }
            apiService.sendHeartbeat(HeartbeatRequest(fingerprint, isLocked, lockedApps.toList()))
            lastHeartbeatAt = now
        } catch (_: Exception) {}
    }

    private fun handleOverlayBlocking(foregroundPackage: String?) {
        if (foregroundPackage == null || foregroundPackage == packageName) {
            OverlayBlocker.hide()
            return
        }

        if (lockedApps.contains(foregroundPackage)) {
            if (PermissionHelper.hasOverlayPermission(this)) {
                OverlayBlocker.show(this, foregroundPackage)
            }
        } else {
            OverlayBlocker.hide()
        }
    }

    private fun getForegroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 10000
        val events = usm.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var lastPkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    private fun getUsageForPackage(packageName: String): Long {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        val stats = usm.queryAndAggregateUsageStats(startTime, endTime)
        val usage = stats[packageName]?.totalTimeInForeground ?: 0L
        return usage / 1000
    }

    private fun getTodayIndex(): Int {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return day - 1
    }

    private fun resetIfNewDay() {
        val now = Calendar.getInstance()
        val key = "${now.get(Calendar.YEAR)}-${now.get(Calendar.DAY_OF_YEAR)}"
        if (lastDayKey != null && lastDayKey != key) {
            lockedApps.clear()
            isLocked = false
            OverlayBlocker.hide()
        }
        lastDayKey = key
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        OverlayBlocker.hide()
        monitorJob?.cancel()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, VouchApp.CHANNEL_MONITOR)
            .setContentTitle("FocusPact Active")
            .setContentText("Helping you stay productive.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
}
