package com.example.synced

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.synced.core.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

@RequiresApi(Build.VERSION_CODES.S)
class SyncedApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@SyncedApplication)
            modules(appModules)
        }
    }
}