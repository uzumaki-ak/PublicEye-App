// ui/screens/onboarding/OnboardingScreen.kt
// Permission onboarding flow — explains why Vouch needs special permissions.
// Non-technical, friendly explanations for each permission step.

package com.vouch.app.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vouch.app.ui.components.VouchButton
import com.vouch.app.ui.components.VouchCard

@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val hasUsage by viewModel.hasUsagePermission.collectAsState()
    val hasAccessibility by viewModel.hasAccessibilityPermission.collectAsState()
    val hasOverlay by viewModel.hasOverlayPermission.collectAsState()

    // Re-check permissions every time user comes back from Settings
    val lifecycle = LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.checkPermissions()
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(40.dp))

        Text("Let's get Vouch ready", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Vouch needs special permissions to block apps when you hit your limit.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(8.dp))

        // Usage Access permission card
        PermissionCard(
            icon = Icons.Filled.QueryStats,
            title = "Usage Access",
            description = "Lets Vouch see which apps you've been using and for how long. We only read app names — never any content.",
            granted = hasUsage,
            onGrantClick = { viewModel.openUsageSettings() }
        )

        // Accessibility permission card
        PermissionCard(
            icon = Icons.Filled.Block,
            title = "App Blocker",
            description = "Lets Vouch show a blocking screen when you hit your limit. No text or content is ever read from your screen.",
            granted = hasAccessibility,
            onGrantClick = { viewModel.openAccessibilitySettings() }
        )

        // Overlay permission card (fallback when accessibility is restricted)
        PermissionCard(
            icon = Icons.Filled.Layers,
            title = "Overlay Blocker",
            description = "Fallback blocker if Accessibility is restricted. Vouch shows a full-screen overlay when you open blocked apps.",
            granted = hasOverlay,
            onGrantClick = { viewModel.openOverlaySettings() }
        )

        Spacer(Modifier.weight(1f))

        VouchButton(
            text = if (hasUsage && (hasAccessibility || hasOverlay)) "All set — let's go!" else "Continue without full access",
            onClick = onNavigateToLogin,
        )

        if (!hasUsage || (!hasAccessibility && !hasOverlay)) {
            Text(
                "You can still use Vouch without full permissions, but app blocking won't work.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onGrantClick: () -> Unit
) {
    VouchCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (granted) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Granted", tint = MaterialTheme.colorScheme.primary)
            } else {
                TextButton(onClick = onGrantClick) { Text("Allow") }
            }
        }
    }
}
