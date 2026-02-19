package com.vouch.app.ui.screens.limits

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vouch.app.core.utils.toReadableDuration
import com.vouch.app.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LimitsScreen(
    onBack: () -> Unit,
    viewModel: LimitsViewModel = hiltViewModel()
) {
    val limits by viewModel.limits.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    // Identify apps that already have limits
    val limitedPackages = remember(limits) {
        limits.flatMap { it.target_apps }.toSet()
    }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically, 
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            Text("App Limits", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            
            IconButton(onClick = { viewModel.load() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
            }
            
            IconButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add limit", tint = MaterialTheme.colorScheme.primary)
            }
        }

        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { viewModel.load() },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (limits.isEmpty() && !isLoading) {
                    item {
                        VouchCard {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(16.dp)
                            ) {
                                Text("No limits yet", style = MaterialTheme.typography.titleLarge)
                                Text("Tap + to add your first app limit", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(12.dp))
                                VouchButton(text = "Add first limit", onClick = { showCreateDialog = true })
                            }
                        }
                    }
                } else {
                    items(limits) { limit ->
                        VouchCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = limit.target_apps.joinToString(", ") { 
                                            appNameFromPackage(it, installedApps) 
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${limit.daily_limit_seconds.toReadableDuration()}/day",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteLimit(limit.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateLimitDialog(
            installedApps = installedApps,
            alreadyLimitedApps = limitedPackages,
            onDismiss = { showCreateDialog = false },
            onCreate = { apps, seconds ->
                viewModel.createLimit(apps, seconds, listOf(1, 2, 3, 4, 5))
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateLimitDialog(
    installedApps: List<AppInfo>,
    alreadyLimitedApps: Set<String>,
    onDismiss: () -> Unit,
    onCreate: (List<String>, Int) -> Unit
) {
    var selectedApps by remember { mutableStateOf(setOf<String>()) }
    var sliderValue by remember { mutableStateOf(60f) }
    var searchQuery by remember { mutableStateOf("") }

    // Filter out apps that are already limited and apply search
    val availableApps = installedApps.filter { it.packageName !in alreadyLimitedApps }
    val filteredApps = availableApps.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || it.packageName.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        modifier = Modifier.heightIn(max = 600.dp),
        onDismissRequest = onDismiss,
        title = { Text("Add App Limit") },
        text = {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search for an app") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                
                if (filteredApps.isEmpty() && availableApps.isNotEmpty()) {
                    Text("No apps found matching \"$searchQuery\"", style = MaterialTheme.typography.bodyMedium)
                } else if (availableApps.isEmpty()) {
                    Text("All installed apps already have limits!", style = MaterialTheme.typography.bodyMedium)
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredApps) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = app.packageName in selectedApps, onCheckedChange = {
                                selectedApps = if (it) selectedApps + app.packageName else selectedApps - app.packageName
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(app.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Daily limit: ${sliderValue.toInt()} minutes", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = 5f..240f,
                    steps = 46
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (selectedApps.isNotEmpty()) onCreate(selectedApps.toList(), sliderValue.toInt() * 60) },
                enabled = selectedApps.isNotEmpty()
            ) { Text("Add Limit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun appNameFromPackage(packageName: String, apps: List<AppInfo>): String {
    return apps.find { it.packageName == packageName }?.name ?: packageName
}
