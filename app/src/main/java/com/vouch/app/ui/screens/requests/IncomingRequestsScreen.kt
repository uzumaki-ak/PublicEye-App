// ui/screens/requests/IncomingRequestsScreen.kt
// Lists all pending unlock requests from friends that need a vote.
// Shows photo, message, requester info, and quick approve/deny actions.

package com.vouch.app.ui.screens.requests

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.vouch.app.core.network.UnlockRequestDto
import com.vouch.app.core.utils.toRelativeTime
import com.vouch.app.ui.components.*
import com.vouch.app.ui.theme.VouchError
import com.vouch.app.ui.theme.VouchSecondary

@Composable
fun IncomingRequestsScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: RequestsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Text(
            text = "Requests",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
        )

        if (state.isLoading) {
            VouchLoader()
        } else if (state.requests.isEmpty()) {
            // Empty state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    Text("No pending requests", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    Text("Your friends are staying focused!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.requests) { request ->
                    RequestCard(
                        request = request,
                        isVoting = state.votingRequestId == request.id,
                        onApprove = { viewModel.vote(request.id, approve = true) },
                        onDeny = { viewModel.vote(request.id, approve = false) },
                        onClick = { onNavigateToDetail(request.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestCard(
    request: UnlockRequestDto,
    isVoting: Boolean,
    onApprove: () -> Unit,
    onDeny: () -> Unit,
    onClick: () -> Unit
) {
    VouchCard(onClick = onClick) {
        // User info row
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
            UserAvatar(
                avatarUrl = request.user?.avatar_url,
                name = request.user?.display_name ?: "?",
                size = 40.dp
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(request.user?.display_name ?: "Unknown", style = MaterialTheme.typography.titleMedium)
                Text(request.created_at.toRelativeTime(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (request.is_emergency) {
                Spacer(Modifier.weight(1f))
                AssistChip(
                    onClick = {},
                    label = { Text("Emergency") },
                    leadingIcon = { Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
        }

        // Photo
        AsyncImage(
            model = request.photo_url,
            contentDescription = "Request photo",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(12.dp))

        // Message
        Text(request.message, style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(16.dp))

        // Quick action buttons
        if (isVoting) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDeny,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VouchError),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Deny")
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = VouchSecondary),
                    shape = MaterialTheme.shapes.large
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Approve")
                }
            }
        }
    }
}
