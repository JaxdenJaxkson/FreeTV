package com.nyx.freetv.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyx.freetv.data.model.Channel
import com.nyx.freetv.di.ServiceLocator
import com.nyx.freetv.ui.theme.FreeTvTheme
import com.nyx.freetv.vm.AppViewModel

private sealed interface Screen {
    data object Channels : Screen
    data object Guide : Screen
    data object Sources : Screen
    data object Settings : Screen
    data class Player(val channel: Channel) : Screen
}

@Composable
fun App() {
    FreeTvTheme {
        val vm: AppViewModel = viewModel(factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppViewModel(ServiceLocator.repository) as T
        })

        var screen by remember { mutableStateOf<Screen>(Screen.Channels) }

        when (val s = screen) {
            is Screen.Player -> PlayerScreen(
                channel = s.channel,
                onBack = { screen = Screen.Channels }
            )
            is Screen.Channels -> ChannelsScreen(
                vm = vm,
                onPlay = { screen = Screen.Player(it) },
                onOpenGuide = { screen = Screen.Guide },
                onOpenSettings = { screen = Screen.Settings }
            )
            is Screen.Guide -> GuideScreen(
                vm = vm,
                onBack = { screen = Screen.Channels },
                onPlay = { screen = Screen.Player(it) }
            )
            is Screen.Sources -> SourcesScreen(
                vm = vm,
                onBack = { screen = Screen.Settings }
            )
            is Screen.Settings -> SettingsScreen(
                vm = vm,
                onBack = { screen = Screen.Channels },
                onOpenSources = { screen = Screen.Sources }
            )
        }
    }
}