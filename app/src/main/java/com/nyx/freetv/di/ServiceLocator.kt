package com.nyx.freetv.di

import android.content.Context
import com.nyx.freetv.data.db.AppDatabase
import com.nyx.freetv.data.repo.TvRepository

object ServiceLocator {
    lateinit var repository: TvRepository
        private set

    fun init(context: Context) {
        val db = AppDatabase.build(context)
        repository = TvRepository(db.playlistDao(), db.channelDao(), db.programDao(), db.favoriteDao())
    }
}