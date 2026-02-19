// core/service/BootReceiver.kt
// BroadcastReceiver that restarts the UsageMonitorService when the device reboots
// or when our app is updated. Without this, limits stop being enforced after a reboot.

package com.vouch.app.core.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val serviceIntent = Intent(context, UsageMonitorService::class.java)
            context.startService(serviceIntent)
        }
    }
}
