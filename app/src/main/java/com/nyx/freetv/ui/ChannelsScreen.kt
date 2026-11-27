package com.nyx.freetv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.nyx.freetv.data.model.Channel
import com.nyx.freetv.vm.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelsScreen(
    vm: AppViewModel,
    onPlay: (Channel) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val grouped by vm.groupedChannels.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val search by vm.search.collectAsStateWithLifecycle()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val selectedPlaylist by vm.selectedPlaylistId.collectAsStateWithLifecycle()
    val refreshing by vm.refreshing.collectAsStateWithLifecycle()

    var showPlaylistMenu by remember { mutableStateOf(false) }

    LaunchedEffect(playlists, selectedPlaylist) {
        if (selectedPlaylist == null && playlists.isNotEmpty()) {
            vm.selectPlaylist(playlists.first().id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FreeTV") },
                actions = {
                    IconButton(onClick = onOpenGuide) {
                        Icon(Icons.Default.CalendarMonth, "Guide")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showPlaylistMenu = true }) {
                Icon(Icons.Default.List, "Playlists")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = vm::setSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                placeholder = { Text("Search channels") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )

            if (refreshing) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            if (grouped.isEmpty() && !refreshing) {
                EmptyState(
                    hasPlaylists = playlists.isNotEmpty(),
                    onAddPlaylist = { showPlaylistMenu = true }
                )
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    if (favorites.isNotEmpty()) {
                        item { GroupHeader("\u2605 Favorites") }
                        items(favorites, key = { "fav_${it.id}" }) { ch ->
                            ChannelRow(ch, onClick = { onPlay(ch) }, onFav = { vm.toggleFavorite(ch) })
                        }
                    }
                    grouped.forEach { (group, chans) ->
                        item(key = "g_$group") { GroupHeader(group) }
                        items(chans, key = { "${group}_${it.id}" }) { ch ->
                            ChannelRow(ch, onClick = { onPlay(ch) }, onFav = { vm.toggleFavorite(ch) })
                        }
                    }
                }
            }
        }
    }

    if (showPlaylistMenu) {
        PlaylistSheet(vm = vm, onDismiss = { showPlaylistMenu = false })
    }
}

@Composable
private fun GroupHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun ChannelRow(channel: Channel, onClick: () -> Unit, onFav: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = channel.logo,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            channel.group?.let {
                Text(it, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onFav) {
            Icon(
                imageVector = if (channel.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (channel.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyState(hasPlaylists: Boolean, onAddPlaylist: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Tv, null, modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            if (hasPlaylists) "Select a playlist and refresh" else "No playlists yet",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        Text("Add an M3U URL to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAddPlaylist) { Text("Add Playlist") }
    }
}