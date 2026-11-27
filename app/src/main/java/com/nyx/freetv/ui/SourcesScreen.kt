package com.nyx.freetv.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyx.freetv.data.SourcePreset
import com.nyx.freetv.data.SourcePresets
import com.nyx.freetv.vm.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val existingUrls = playlists.map { it.url }.toSet()
    val grouped = SourcePresets.all.groupBy { it.category }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sources") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize()) {
            item {
                Text(
                    "Tap to add as a playlist. All sources are free, publicly listed streams.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
            grouped.forEach { (category, presets) ->
                item {
                    Text(
                        category,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                items(presets, key = { it.m3uUrl }) { preset ->
                    SourceRow(
                        preset = preset,
                        added = preset.m3uUrl in existingUrls,
                        onAdd = {
                            vm.addPlaylist(
                                name = preset.name,
                                url = preset.m3uUrl,
                                epgUrl = preset.epgUrl
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceRow(preset: SourcePreset, added: Boolean, onAdd: () -> Unit) {
    ListItem(
        headlineContent = { Text(preset.name) },
        supportingContent = {
            Column {
                Text(preset.description, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    preset.m3uUrl,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        },
        trailingContent = {
            if (added) {
                Icon(Icons.Default.Check, "Added", tint = MaterialTheme.colorScheme.primary)
            } else {
                FilledTonalIconButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, "Add")
                }
            }
        },
        modifier = Modifier.clickable(enabled = !added, onClick = onAdd)
    )
}