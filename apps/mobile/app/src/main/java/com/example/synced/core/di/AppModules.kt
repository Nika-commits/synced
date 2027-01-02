package com.example.synced.core.di

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import com.example.synced.feature.home.HomeViewModel
import com.example.synced.feature.settings.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

@RequiresApi(Build.VERSION_CODES.S)
val appModules = module {
    // Custom Classes
    singleOf(::BleScanner)

    // Repositories
    singleOf(::BluetoothRepository)

    // Services

    // View Models
    viewModelOf(::HomeViewModel)
    viewModelOf(::SettingsViewModel)
}