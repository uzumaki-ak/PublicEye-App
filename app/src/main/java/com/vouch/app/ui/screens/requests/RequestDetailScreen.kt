// ui/screens/requests/RequestDetailScreen.kt
// Full-screen detail view for a specific unlock request with larger photo and vote history.

package com.vouch.app.ui.screens.requests

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Simple placeholder — in a full build this would load the specific request by ID
@Composable
fun RequestDetailScreen(
    requestId: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Request details", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(Modifier.height(16.dp))
        Text("Request: $requestId", style = MaterialTheme.typography.bodyMedium)
        Text("(Full detail view loads request by ID from API)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
