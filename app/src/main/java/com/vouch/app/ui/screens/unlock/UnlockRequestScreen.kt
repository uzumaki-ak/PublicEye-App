// ui/screens/unlock/UnlockRequestScreen.kt
// The form where a user takes a photo and writes a justification
// before their friends decide if they get more screen time.

package com.vouch.app.ui.screens.unlock

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.vouch.app.ui.components.VouchButton
import com.vouch.app.ui.components.VouchCard

@Composable
fun UnlockRequestScreen(
    blockedPackage: String,
    isEmergency: Boolean = false,
    onRequestSent: () -> Unit,
    onBack: () -> Unit,
    viewModel: UnlockViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var message by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> photoUri = uri }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        // For simplicity, we use gallery in this implementation
        // In production, save bitmap to a temp file and set photoUri
    }

    LaunchedEffect(state) {
        if (state is UnlockState.Success) {
            viewModel.resetState()
            onRequestSent()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                if (isEmergency) "Emergency unlock" else "Request more time",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Text(
            if (isEmergency)
                "Emergency requests are limited. Add a clear reason and a photo."
            else
                "Your friends will see this photo and your reason. Make it convincing!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Photo capture area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    width = 2.dp,
                    color = if (photoUri != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = MaterialTheme.shapes.large
                )
                .clickable { photoLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (photoUri != null) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Your photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Tap to take or pick a photo", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Message input
        OutlinedTextField(
            value = message,
            onValueChange = { if (it.length <= 280) message = it },
            label = { Text("Why do you need more time?") },
            placeholder = { Text("Be honest with your friends...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = MaterialTheme.shapes.medium,
            supportingText = { Text("${message.length}/280") }
        )

        // Tag chips
        Text("Add context (optional):", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("urgent", "study", "work").forEach { tag ->
                val selected = tag in selectedTags
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedTags = if (selected) selectedTags - tag else selectedTags + tag
                    },
                    label = { Text(tag) }
                )
            }
        }

        if (state is UnlockState.Error) {
            Text((state as UnlockState.Error).message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.weight(1f))

        VouchButton(
            text = "Send to friends",
            onClick = {
                photoUri?.let {
                    viewModel.submitRequest(
                        context = context,
                        photoUri = it,
                        message = message,
                        tags = selectedTags.toList(),
                        isEmergency = isEmergency
                    )
                }
            },
            loading = state is UnlockState.Loading,
            enabled = photoUri != null && message.length >= 10
        )
    }
}
