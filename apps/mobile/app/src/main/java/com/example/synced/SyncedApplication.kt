package com.example.synced

import android.app.Application
import com.example.synced.core.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SyncedApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@SyncedApplication)
            modules(appModules)
        }
    }
}