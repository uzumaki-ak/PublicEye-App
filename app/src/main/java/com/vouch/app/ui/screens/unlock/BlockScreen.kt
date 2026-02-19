// ui/screens/unlock/BlockScreen.kt
// The screen shown when the user has reached their daily limit.
// Displayed ON TOP of the blocked app by BlockingAccessibilityService.
// Calm, non-judgmental tone — matches Vouch's UX copy guidelines.

package com.vouch.app.ui.screens.unlock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vouch.app.ui.components.VouchButton
import com.vouch.app.ui.components.VouchOutlinedButton
import com.vouch.app.ui.theme.VouchLockRed

@Composable
fun BlockScreen(
    blockedPackage: String,
    onRequestMoreTime: () -> Unit,
    onEmergencyUnlock: () -> Unit,
) {
    val appName = if (blockedPackage.isBlank()) {
        "this app"
    } else {
        blockedPackage.substringAfterLast(".").replaceFirstChar { it.uppercase() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Lock icon
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    color = VouchLockRed.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.extraLarge
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = VouchLockRed
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "You reached your $appName limit",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Need more time? Ask your friends — they'll decide if it's worth it.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(48.dp))

        VouchButton(
            text = "Request more time",
            onClick = onRequestMoreTime
        )

        Spacer(Modifier.height(12.dp))

        VouchOutlinedButton(
            text = "Emergency unlock",
            onClick = onEmergencyUnlock
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "📵 Your friends are watching. Make it count.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
