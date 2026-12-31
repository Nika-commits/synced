package com.example.synced.feature.home

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private var application: Application,
    private var bleScanner: BleScanner,
    private var bluetoothRepository: BluetoothRepository
) : ViewModel() {
    @RequiresApi(Build.VERSION_CODES.S)
    val devices = bleScanner.devices

    @RequiresApi(Build.VERSION_CODES.S)
    val isScanningForDevices = bleScanner.isScanning

    @RequiresApi(Build.VERSION_CODES.S)
    val uiState: StateFlow<HomeUiState> =
        combine(bluetoothRepository.isEnabled, isScanningForDevices) { isOn, scanning ->
            when {
                !isOn -> HomeUiState.BluetoothDisabled
                scanning -> HomeUiState.Scanning
                else -> HomeUiState.Ready
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

}