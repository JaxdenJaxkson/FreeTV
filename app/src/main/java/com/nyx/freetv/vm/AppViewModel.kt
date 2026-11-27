package com.nyx.freetv.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyx.freetv.data.SourcePresets
import com.nyx.freetv.data.model.Channel
import com.nyx.freetv.data.model.Playlist
import com.nyx.freetv.data.model.Program
import com.nyx.freetv.data.repo.TvRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(private val repo: TvRepository) : ViewModel() {

    val playlists: StateFlow<List<Playlist>> = repo.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    val channels: StateFlow<List<Channel>> = _selectedPlaylistId
        .filterNotNull()
        .flatMapLatest { repo.observeChannels(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()

    val visibleChannels: StateFlow<List<Channel>> =
        combine(channels, _search) { list, q ->
            if (q.isBlank()) list
            else list.filter {
                it.name.contains(q, ignoreCase = true) ||
                (it.group?.contains(q, ignoreCase = true) == true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val groupedChannels: StateFlow<Map<String, List<Channel>>> =
        visibleChannels.map { list ->
            list.groupBy { it.group ?: "Ungrouped" }.toSortedMap()
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val favorites: StateFlow<List<Channel>> =
        channels.map { list -> list.filter { it.isFavorite } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            if (playlists.value.isEmpty()) {
                val first = SourcePresets.all.firstOrNull() ?: return@launch
                val id = repo.addPlaylist(first.name, first.m3uUrl, first.epgUrl)
                _selectedPlaylistId.value = id
                _refreshing.value = true
                runCatching { repo.refreshPlaylist(id) }
                _refreshing.value = false
            }
        }
    }

    fun selectPlaylist(id: Long) { _selectedPlaylistId.value = id }
    fun setSearch(q: String) { _search.value = q }

    fun addPlaylist(name: String, url: String, epgUrl: String?) = viewModelScope.launch {
        val id = repo.addPlaylist(name, url, epgUrl)
        _selectedPlaylistId.value = id
        _refreshing.value = true
        runCatching { repo.refreshPlaylist(id) }
        _refreshing.value = false
    }

    fun refreshSelected() = viewModelScope.launch {
        val id = _selectedPlaylistId.value ?: return@launch
        _refreshing.value = true
        runCatching { repo.refreshPlaylist(id) }
        _refreshing.value = false
    }

    fun deletePlaylist(id: Long) = viewModelScope.launch {
        repo.deletePlaylist(id)
        if (_selectedPlaylistId.value == id) _selectedPlaylistId.value = playlists.value.firstOrNull()?.id
    }

    fun toggleFavorite(channel: Channel) = viewModelScope.launch {
        repo.toggleFavorite(channel.id, channel.isFavorite)
    }

    suspend fun programsFor(channel: Channel): List<Program> =
        channel.tvgId?.let { repo.getProgramsForChannel(it) } ?: emptyList()
}