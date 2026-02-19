// ui/BlockingActivity.kt
// This activity is launched by the UsageMonitorService to block access to apps.

package com.vouch.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.vouch.app.ui.screens.unlock.BlockScreen
import com.vouch.app.ui.screens.unlock.UnlockRequestScreen
import com.vouch.app.ui.theme.VouchTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BlockingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val blockedPackage = intent?.getStringExtra("BLOCKED_PACKAGE") ?: ""
        val openRequest = intent?.getBooleanExtra("OPEN_UNLOCK_REQUEST", false) ?: false
        val emergency = intent?.getBooleanExtra("EMERGENCY_UNLOCK", false) ?: false
        setContent {
            VouchTheme {
                var showRequestScreen by remember { mutableStateOf(openRequest) }
                var isEmergency by remember { mutableStateOf(emergency) }

                if (!showRequestScreen) {
                    BlockScreen(
                        blockedPackage = blockedPackage,
                        onRequestMoreTime = {
                            isEmergency = false
                            showRequestScreen = true
                        },
                        onEmergencyUnlock = {
                            isEmergency = true
                            showRequestScreen = true
                        }
                    )
                } else {
                    UnlockRequestScreen(
                        blockedPackage = blockedPackage,
                        isEmergency = isEmergency,
                        onRequestSent = { showRequestScreen = false },
                        onBack = { showRequestScreen = false }
                    )
                }
            }
        }
    }
}
