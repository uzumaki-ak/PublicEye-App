// ui/screens/feed/WalkOfShameScreen.kt
// Shows the user's own history of unlock requests — approved, denied, and expired.
// Non-judgemental, reflective tone as per Vouch UX guidelines.

package com.vouch.app.ui.screens.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.vouch.app.core.network.UnlockRequestDto
import com.vouch.app.core.network.UsageEventDto
import com.vouch.app.core.utils.toReadableDuration
import com.vouch.app.core.utils.toRelativeTime
import com.vouch.app.ui.components.VouchCard
import com.vouch.app.ui.components.VouchLoader
import com.vouch.app.ui.theme.VouchError
import com.vouch.app.ui.theme.VouchSecondary
import com.vouch.app.ui.theme.VouchWarning

@Composable
fun WalkOfShameScreen(
    onBack: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val requests by viewModel.requests.collectAsState()
    val usageEvents by viewModel.usageEvents.collectAsState()
    val period by viewModel.period.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            Column {
                Text("Walk of Shame", style = MaterialTheme.typography.headlineMedium)
                Text("Your unlock request history", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (isLoading) { VouchLoader(); return@Column }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = period == "week",
                onClick = { viewModel.setPeriod("week") },
                label = { Text("Week") }
            )
            FilterChip(
                selected = period == "month",
                onClick = { viewModel.setPeriod("month") },
                label = { Text("Month") }
            )
            FilterChip(
                selected = period == "all",
                onClick = { viewModel.setPeriod("all") },
                label = { Text("All") }
            )
        }

        if (requests.isEmpty() && usageEvents.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No requests yet!\nKeep up the focus 💪", style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            return@Column
        }

        val tamperEvents = usageEvents
            .filter { it.type == "TAMPER" }
            .sortedByDescending { it.reported_at }
        val otherUsageEvents = usageEvents
            .filter { it.type != "TAMPER" }
            .sortedByDescending { it.reported_at }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (tamperEvents.isNotEmpty()) {
                item { SectionHeader("Tamper alerts") }
                items(tamperEvents) { event -> UsageEventCard(event) }
            }
            if (otherUsageEvents.isNotEmpty()) {
                item { SectionHeader("Limit blocks") }
                items(otherUsageEvents) { event -> UsageEventCard(event) }
            }
            if (requests.isNotEmpty()) {
                item { SectionHeader("Unlock requests") }
                items(requests) { req -> FeedRequestCard(req) }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun UsageEventCard(event: UsageEventDto) {
    val isTamper = event.type == "TAMPER"
    val appName = event.app_id.substringAfterLast(".").replaceFirstChar { it.uppercase() }
    val duration = event.duration_seconds.toReadableDuration()
    val title = when (event.type) {
        "TAMPER" -> "Tamper detected"
        "LIMIT_EXCEEDED" -> "$appName blocked"
        else -> "$appName usage"
    }
    val subtitle = when (event.type) {
        "TAMPER" -> tamperDescription(event.details ?: event.type)
        "LIMIT_EXCEEDED" -> "Limit reached • $duration"
        else -> "Usage • $duration"
    }

    VouchCard {
        Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                event.reported_at.toRelativeTime(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(
                if (isTamper) Icons.Filled.Warning else Icons.Filled.Timer,
                contentDescription = if (isTamper) "Tamper alert" else "Limit reached",
                tint = if (isTamper) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }

        if (isTamper) {
            TamperBadge()
            Spacer(Modifier.height(6.dp))
        }

        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TamperBadge() {
    Surface(
        color = MaterialTheme.colorScheme.error,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "TAMPER",
                color = MaterialTheme.colorScheme.onError,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
@Suppress("unused")
private fun LegacyTamperBadge() {
    Surface(
        color = MaterialTheme.colorScheme.error,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            "🚨 TAMPER",
            color = MaterialTheme.colorScheme.onError,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private fun tamperDescription(raw: String): String {
    return when {
        raw.contains("accessibility", ignoreCase = true) -> "Permissions were disabled (Accessibility)"
        raw.contains("overlay", ignoreCase = true) -> "Permissions were disabled (Overlay)"
        raw.contains("usage_access", ignoreCase = true) -> "Permissions were disabled (Usage access)"
        raw.contains("heartbeat", ignoreCase = true) -> "App was force-stopped"
        else -> "Blocking settings were changed"
    }
}

@Composable
private fun FeedRequestCard(req: UnlockRequestDto) {
    val statusColor = when (req.status) {
        "approved" -> VouchSecondary
        "denied" -> VouchError
        "expired" -> VouchWarning
        else -> androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusIcon = when (req.status) {
        "approved" -> Icons.Filled.Check
        "denied" -> Icons.Filled.Close
        else -> Icons.Filled.Timer
    }

    VouchCard {
        Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(req.created_at.toRelativeTime(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Icon(statusIcon, contentDescription = req.status, tint = statusColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(req.status.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = statusColor)
        }

        AsyncImage(
            model = req.photo_url,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(140.dp).clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(8.dp))
        Text(req.message, style = MaterialTheme.typography.bodyMedium)

        // Show votes if any
        req.votes?.takeIf { it.isNotEmpty() }?.let { votes ->
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            votes.forEach { vote ->
                val color = if (vote.vote == "approve") VouchSecondary else VouchError
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (vote.vote == "approve") Icons.Filled.Check else Icons.Filled.Close, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(vote.comment ?: vote.vote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
