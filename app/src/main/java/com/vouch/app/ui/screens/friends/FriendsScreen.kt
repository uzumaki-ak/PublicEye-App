// ui/screens/friends/FriendsScreen.kt
// Friends list with pending requests and invite link button.

package com.vouch.app.ui.screens.friends

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vouch.app.ui.components.UserAvatar
import com.vouch.app.ui.components.VouchButton
import com.vouch.app.ui.components.VouchCard
import com.vouch.app.ui.components.VouchLoader

@Composable
fun FriendsScreen(viewModel: FriendsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Share invite link when it's generated
    LaunchedEffect(state.inviteUrl) {
        state.inviteUrl?.let { url ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Join me on Vouch! $url")
            }
            context.startActivity(Intent.createChooser(intent, "Invite to Vouch"))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Friends", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp))

        if (state.isLoading) { VouchLoader(); return@Column }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Invite button
            item {
                VouchButton(text = "Invite a friend", onClick = { viewModel.generateInviteLink() })
            }

            // Pending requests
            if (state.pending.isNotEmpty()) {
                item { Text("Pending requests", style = MaterialTheme.typography.titleLarge) }
                items(state.pending) { pending ->
                    VouchCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UserAvatar(avatarUrl = null, name = pending.requester.display_name, size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(pending.requester.display_name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = { viewModel.respondToRequest(pending.id, true) }) { Text("Accept") }
                            TextButton(onClick = { viewModel.respondToRequest(pending.id, false) }) { Text("Decline") }
                        }
                    }
                }
            }

            // Friends list
            item { Text("Your friends (${state.friends.size})", style = MaterialTheme.typography.titleLarge) }
            if (state.friends.isEmpty()) {
                item {
                    VouchCard {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text("No friends yet", style = MaterialTheme.typography.titleMedium)
                            Text("Invite your friends to get started", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(state.friends) { friendship ->
                    VouchCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            UserAvatar(avatarUrl = friendship.friend.avatar_url, name = friendship.friend.display_name, size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(friendship.friend.display_name, style = MaterialTheme.typography.titleMedium)
                                Text(friendship.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
