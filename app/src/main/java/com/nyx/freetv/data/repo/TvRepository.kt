package com.nyx.freetv.data.repo

import com.nyx.freetv.data.db.*
import com.nyx.freetv.data.model.Channel
import com.nyx.freetv.data.model.Playlist
import com.nyx.freetv.data.model.Program
import com.nyx.freetv.data.parser.M3UParser
import com.nyx.freetv.data.parser.XMLTVParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.URL

class TvRepository(
    private val playlistDao: PlaylistDao,
    private val channelDao: ChannelDao,
    private val programDao: ProgramDao,
    private val favoriteDao: FavoriteDao
) {

    fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.observeAll().map { list ->
            list.map { Playlist(it.id, it.name, it.url, it.epgUrl, it.lastRefreshed) }
        }

    fun observeChannels(playlistId: Long): Flow<List<Channel>> =
        combine(
            channelDao.observeByPlaylist(playlistId),
            favoriteDao.observeIds()
        ) { entities, favIds ->
            val favs = favIds.toSet()
            entities.map {
                Channel(
                    id = it.id,
                    name = it.name,
                    url = it.url,
                    logo = it.logo,
                    group = it.groupName,
                    tvgId = it.tvgId,
                    playlistId = it.playlistId,
                    isFavorite = it.id in favs
                )
            }
        }

    suspend fun addPlaylist(name: String, url: String, epgUrl: String? = null): Long =
        withContext(Dispatchers.IO) {
            playlistDao.insert(PlaylistEntity(name = name, url = url, epgUrl = epgUrl))
        }

    suspend fun deletePlaylist(id: Long) = withContext(Dispatchers.IO) {
        channelDao.deleteByPlaylist(id)
        playlistDao.delete(id)
    }

    suspend fun refreshPlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        val pl = playlistDao.get(playlistId) ?: return@withContext
        val text = fetch(pl.url)
        val parsed = M3UParser.parse(text, playlistId)

        channelDao.deleteByPlaylist(playlistId)
        channelDao.insertAll(parsed.map {
            ChannelEntity(
                name = it.name,
                url = it.url,
                logo = it.logo,
                groupName = it.group,
                tvgId = it.tvgId,
                playlistId = playlistId
            )
        })

        pl.epgUrl?.let { epg ->
            runCatching {
                val xml = fetch(epg)
                val programs = XMLTVParser.parse(xml)
                programDao.clear()
                programDao.insertAll(programs.map {
                    ProgramEntity(
                        tvgId = it.tvgId,
                        title = it.title,
                        description = it.description,
                        startMs = it.startMs,
                        stopMs = it.stopMs
                    )
                })
            }
        }

        playlistDao.update(pl.copy(lastRefreshed = System.currentTimeMillis()))
    }

    suspend fun getProgramsForChannel(tvgId: String): List<Program> =
        withContext(Dispatchers.IO) {
            programDao.upcomingForChannel(tvgId, System.currentTimeMillis()).map {
                Program(it.tvgId, it.title, it.description, it.startMs, it.stopMs)
            }
        }

    suspend fun toggleFavorite(channelId: Long, currentlyFav: Boolean) =
        withContext(Dispatchers.IO) {
            if (currentlyFav) favoriteDao.remove(channelId)
            else favoriteDao.add(channelId)
        }

    private fun fetch(url: String): String =
        URL(url).openStream().bufferedReader().use { it.readText() }
}