// ui/screens/leaderboard/LeaderboardScreen.kt
// Weekly friend group leaderboard — shows ranks, streaks, unlock counts.
// Top 3 get medal colors matching the reference bento-card UI style.

package com.vouch.app.ui.screens.leaderboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vouch.app.core.network.LeaderboardEntryDto
import com.vouch.app.ui.components.UserAvatar
import com.vouch.app.ui.components.VouchCard
import com.vouch.app.ui.components.VouchLoader
import com.vouch.app.ui.theme.*

@Composable
fun LeaderboardScreen(viewModel: LeaderboardViewModel = hiltViewModel()) {
    val entries by viewModel.entries.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Leaderboard", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp))
        Text("This week — fewer unlocks = better 📵", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp))

        if (isLoading) { VouchLoader(); return@Column }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(entries) { _, entry ->
                LeaderboardRow(entry)
            }
        }
    }
}

@Composable
private fun LeaderboardRow(entry: LeaderboardEntryDto) {
    val medalColor = when (entry.rank) {
        1 -> VouchGold
        2 -> VouchSilver
        3 -> VouchBronze
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    VouchCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Rank
            Text(
                text = if (entry.rank <= 3) "" else "#${entry.rank}",
                style = MaterialTheme.typography.titleLarge,
                color = medalColor,
                modifier = Modifier.width(40.dp)
            )
            if (entry.rank <= 3) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = "Medal", tint = medalColor, modifier = Modifier.size(28.dp))
            }

            Spacer(Modifier.width(12.dp))

            UserAvatar(avatarUrl = entry.avatar_url, name = entry.display_name, size = 44.dp)

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(entry.display_name, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${entry.unlock_count} unlocks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("🔥 ${entry.streak_days}d streak", style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                text = "${entry.minutes_saved}m saved",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
