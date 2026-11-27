package com.nyx.freetv.data.parser

import com.nyx.freetv.data.model.Channel

object M3UParser {

    private val attrRegex = Regex("""([\w-]+)="([^"]*)"""")

    fun parse(input: String, playlistId: Long = 0): List<Channel> {
        val channels = mutableListOf<Channel>()
        var pending: Pending? = null

        input.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { line ->
                when {
                    line.startsWith("#EXTM3U") -> Unit
                    line.startsWith("#EXTINF:") -> {
                        val attrs = attrRegex.findAll(line).associate {
                            it.groupValues[1].lowercase() to it.groupValues[2]
                        }
                        val name = line.substringAfterLast(",", "").trim()
                            .ifBlank { attrs["tvg-name"] ?: "Unknown" }
                        pending = Pending(
                            name = name,
                            logo = attrs["tvg-logo"],
                            tvgId = attrs["tvg-id"],
                            group = attrs["group-title"]
                        )
                    }
                    line.startsWith("#EXTGRP:") -> {
                        pending?.let { p ->
                            if (p.group == null) pending = p.copy(group = line.removePrefix("#EXTGRP:").trim())
                        }
                    }
                    line.startsWith("#") -> Unit
                    else -> {
                        pending?.let { p ->
                            channels += Channel(
                                name = p.name,
                                url = line,
                                logo = p.logo,
                                group = p.group,
                                tvgId = p.tvgId,
                                playlistId = playlistId
                            )
                        }
                        pending = null
                    }
                }
            }
        return channels
    }

    private data class Pending(
        val name: String,
        val logo: String?,
        val tvgId: String?,
        val group: String?
    )
}