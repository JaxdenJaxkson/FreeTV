package com.nyx.freetv.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyx.freetv.vm.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit, onOpenSources: () -> Unit) {
    val playlists by vm.playlists.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            Button(
                onClick = onOpenSources,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CloudDownload, null)
                Spacer(Modifier.width(8.dp))
                Text("Browse Sources")
            }
            Spacer(Modifier.height(24.dp))
            Text("Playlists", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (playlists.isEmpty()) {
                Text("No playlists yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            playlists.forEach { pl ->
                ListItem(
                    headlineContent = { Text(pl.name) },
                    supportingContent = { Text(pl.url, maxLines = 1) },
                    trailingContent = {
                        TextButton(onClick = { vm.deletePlaylist(pl.id) }) { Text("Delete") }
                    }
                )
            }
            Spacer(Modifier.height(24.dp))
            Text("FreeTV v1.0",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}