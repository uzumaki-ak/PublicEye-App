// core/utils/PermissionHelper.kt
// Checks whether the special Android permissions are granted.
// UsageStats and Accessibility permissions cannot be requested via the normal
// ActivityResultLauncher flow — they require sending the user to Settings manually.

package com.vouch.app.core.utils

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.provider.Settings
import android.text.TextUtils

object PermissionHelper {

    // Check if PACKAGE_USAGE_STATS permission is granted
    // This is required for UsageStatsManager to read which app is foreground
    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    // Check if the Accessibility Service is enabled
    // Checks the global accessibility settings for our service class name
    fun hasAccessibilityPermission(context: Context): Boolean {
        val component = ComponentName(
            context.packageName,
            "${context.packageName}.core.service.BlockingAccessibilityService"
        )
        val flattenedNames = setOf(
            component.flattenToString(),
            component.flattenToShortString()
        )
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val enabledService = colonSplitter.next()
            if (flattenedNames.any { it.equals(enabledService, ignoreCase = true) }) {
                return true
            }
        }
        return false
    }

    // Intent to open Usage Access settings so user can grant permission
    fun openUsageAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    // Intent to open Accessibility settings
    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    // Check if app can draw over other apps (overlay permission)
    fun hasOverlayPermission(context: Context): Boolean = Settings.canDrawOverlays(context)

    // Intent to open overlay permission settings
    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    // Check if all required permissions are granted
    fun allPermissionsGranted(context: Context): Boolean =
        hasUsageStatsPermission(context) && (hasAccessibilityPermission(context) || hasOverlayPermission(context))
}
