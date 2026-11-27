package com.nyx.freetv.data

data class SourcePreset(
    val name: String,
    val description: String,
    val m3uUrl: String,
    val epgUrl: String? = null,
    val category: String
)

object SourcePresets {
    val all: List<SourcePreset> = listOf(
        SourcePreset(
            name = "iptv-org (All)",
            description = "Thousands of publicly-listed channels, grouped by country.",
            m3uUrl = "https://iptv-org.github.io/iptv/index.m3u",
            category = "General"
        ),
        SourcePreset(
            name = "iptv-org (Movies)",
            description = "Just the movie channels from the iptv-org index.",
            m3uUrl = "https://iptv-org.github.io/iptv/categories/movies.m3u",
            category = "Categories"
        ),
        SourcePreset(
            name = "iptv-org (News)",
            description = "News channels only, worldwide.",
            m3uUrl = "https://iptv-org.github.io/iptv/categories/news.m3u",
            category = "Categories"
        ),
        SourcePreset(
            name = "iptv-org (Sports)",
            description = "Sports channels from the index.",
            m3uUrl = "https://iptv-org.github.io/iptv/categories/sports.m3u",
            category = "Categories"
        ),
        SourcePreset(
            name = "Free-TV / IPTV",
            description = "Curated legal free channels, hand-maintained on GitHub.",
            m3uUrl = "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8",
            category = "Curated"
        )
    )
}