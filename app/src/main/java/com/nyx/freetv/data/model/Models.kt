package com.nyx.freetv.data.model

data class Channel(
    val id: Long = 0,
    val name: String,
    val url: String,
    val logo: String? = null,
    val group: String? = null,
    val tvgId: String? = null,
    val playlistId: Long = 0,
    val isFavorite: Boolean = false
)

data class Program(
    val tvgId: String,
    val title: String,
    val description: String? = null,
    val startMs: Long,
    val stopMs: Long
)

data class Playlist(
    val id: Long = 0,
    val name: String,
    val url: String,
    val epgUrl: String? = null,
    val lastRefreshed: Long = 0
)