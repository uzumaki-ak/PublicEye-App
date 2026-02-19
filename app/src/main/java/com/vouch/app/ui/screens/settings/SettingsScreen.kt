// ui/screens/settings/SettingsScreen.kt
// Settings screen — notification preferences, privacy controls, about.

package com.vouch.app.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vouch.app.ui.components.VouchCard

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var showOnLeaderboard by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }

        Text("Privacy", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))

        VouchCard {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show me on leaderboard", style = MaterialTheme.typography.titleMedium)
                    Text("Your friends can see your ranking", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = showOnLeaderboard, onCheckedChange = { showOnLeaderboard = it })
            }
        }

        Text("Notifications", style = MaterialTheme.typography.titleLarge)

        VouchCard {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Push notifications", style = MaterialTheme.typography.titleMedium)
                    Text("Receive friend requests and vote results", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
            }
        }

        Text("About", style = MaterialTheme.typography.titleLarge)

        VouchCard {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Vouch v1.0.0", style = MaterialTheme.typography.titleMedium)
                Text("Real friends don't let friends doomscroll.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
