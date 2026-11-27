package com.nyx.freetv.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyx.freetv.data.model.Channel
import com.nyx.freetv.data.model.Program
import com.nyx.freetv.vm.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(vm: AppViewModel, onBack: () -> Unit, onPlay: (Channel) -> Unit) {
    val channels by vm.channels.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<Channel?>(null) }
    var programs by remember { mutableStateOf<List<Program>>(emptyList()) }

    LaunchedEffect(channels) {
        if (selected == null) selected = channels.firstOrNull()
    }
    LaunchedEffect(selected) {
        programs = selected?.let { vm.programsFor(it) } ?: emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TV Guide") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { pad ->
        Row(Modifier.padding(pad).fillMaxSize()) {
            LazyColumn(Modifier.width(140.dp).fillMaxHeight()) {
                items(channels) { ch ->
                    ListItem(
                        headlineContent = { Text(ch.name, maxLines = 2) },
                        modifier = Modifier.fillMaxWidth().clickable { selected = ch },
                        colors = ListItemDefaults.colors(
                            containerColor = if (ch == selected)
                                MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
            LazyColumn(Modifier.weight(1f).fillMaxHeight()) {
                if (programs.isEmpty()) {
                    item {
                        Text(
                            "No EPG for this channel. Add an XMLTV URL when adding the playlist.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(programs) { p -> ProgramRow(p) }
                }
            }
        }
    }
}

private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

@Composable
private fun ProgramRow(p: Program) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(p.title, style = MaterialTheme.typography.titleSmall)
        Text(
            "${timeFmt.format(Date(p.startMs))} - ${timeFmt.format(Date(p.stopMs))}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        p.description?.let {
            Text(it, maxLines = 2, style = MaterialTheme.typography.bodySmall)
        }
        HorizontalDivider(Modifier.padding(top = 8.dp))
    }
}