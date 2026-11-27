package com.nyx.freetv.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyx.freetv.vm.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSheet(vm: AppViewModel, onDismiss: () -> Unit) {
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Playlists", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
            Spacer(Modifier.height(8.dp))
            if (playlists.isEmpty()) {
                Text("No playlists yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(playlists, key = { it.id }) { pl ->
                        ListItem(
                            headlineContent = { Text(pl.name) },
                            supportingContent = { Text(pl.url, maxLines = 1) },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = {
                                        vm.selectPlaylist(pl.id)
                                        vm.refreshSelected()
                                        onDismiss()
                                    }) { Icon(Icons.Default.Refresh, "Refresh") }
                                    IconButton(onClick = { vm.deletePlaylist(pl.id) }) {
                                        Icon(Icons.Default.Delete, "Delete")
                                    }
                                }
                            },
                            modifier = Modifier.clickable {
                                vm.selectPlaylist(pl.id)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddPlaylistDialog(
            onDismiss = { showAdd = false },
            onAdd = { name, url, epg ->
                vm.addPlaylist(name, url, epg)
                showAdd = false
                onDismiss()
            }
        )
    }
}

@Composable
fun AddPlaylistDialog(onDismiss: () -> Unit, onAdd: (String, String, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var epg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Playlist") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(url, { url = it }, label = { Text("M3U URL") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(epg, { epg = it }, label = { Text("XMLTV URL (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && url.isNotBlank(),
                onClick = { onAdd(name, url, epg.ifBlank { null }) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}