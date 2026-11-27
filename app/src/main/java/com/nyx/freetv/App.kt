package com.nyx.freetv

import android.app.Application
import com.nyx.freetv.di.ServiceLocator

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}