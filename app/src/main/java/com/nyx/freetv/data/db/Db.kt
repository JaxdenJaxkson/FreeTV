package com.nyx.freetv.data.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val epgUrl: String? = null,
    val lastRefreshed: Long = 0
)

@Entity(tableName = "channels", indices = [Index("playlistId")])
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,
    val logo: String?,
    val groupName: String?,
    val tvgId: String?,
    val playlistId: Long
)

@Entity(tableName = "programs", indices = [Index("tvgId")])
data class ProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tvgId: String,
    val title: String,
    val description: String?,
    val startMs: Long,
    val stopMs: Long
)

@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val channelId: Long)

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name")
    fun observeAll(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun get(id: Long): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: PlaylistEntity): Long

    @Update
    suspend fun update(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels WHERE playlistId = :playlistId ORDER BY groupName, name")
    fun observeByPlaylist(playlistId: Long): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<ChannelEntity>)

    @Query("DELETE FROM channels WHERE playlistId = :playlistId")
    suspend fun deleteByPlaylist(playlistId: Long)
}

@Dao
interface ProgramDao {
    @Query("SELECT * FROM programs WHERE tvgId = :tvgId AND stopMs > :now ORDER BY startMs LIMIT 50")
    suspend fun upcomingForChannel(tvgId: String, now: Long): List<ProgramEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(programs: List<ProgramEntity>)

    @Query("DELETE FROM programs")
    suspend fun clear()
}

@Dao
interface FavoriteDao {
    @Query("SELECT channelId FROM favorites")
    fun observeIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(channelId: Long)

    @Query("DELETE FROM favorites WHERE channelId = :channelId")
    suspend fun remove(channelId: Long)
}

@Database(
    entities = [PlaylistEntity::class, ChannelEntity::class, ProgramEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun channelDao(): ChannelDao
    abstract fun programDao(): ProgramDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "freetv.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}