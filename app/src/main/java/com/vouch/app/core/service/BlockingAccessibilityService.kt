package com.vouch.app.core.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.vouch.app.ui.BlockingActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BlockingAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val foregroundPackage = event.packageName?.toString() ?: return
        if (foregroundPackage == packageName) return

        val shouldBlock = synchronized(UsageMonitorService.lockedApps) {
            UsageMonitorService.lockedApps.contains(foregroundPackage)
        }

        if (shouldBlock) {
            val intent = Intent(this, BlockingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("BLOCKED_PACKAGE", foregroundPackage)
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
