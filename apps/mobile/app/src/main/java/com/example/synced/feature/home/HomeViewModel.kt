package com.example.synced.feature.home

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private var application: Application,
    private var bleScanner: BleScanner,
    private var bluetoothRepository: BluetoothRepository
) : ViewModel() {
    @RequiresApi(Build.VERSION_CODES.S)
    val devices = bleScanner.devices
    val isBluetoothEnabled = bluetoothRepository.isEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )
}