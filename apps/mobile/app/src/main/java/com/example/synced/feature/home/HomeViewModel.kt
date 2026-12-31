package com.example.synced.feature.home

import android.app.Application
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
    val isScanningForDevices = bleScanner.isScanning

    val uiState: StateFlow<HomeUiState> =
        combine(
            bluetoothRepository.isEnabled,
            isScanningForDevices,
            bleScanner.devices,
        ) { isOn, scanning, devices ->
            if (!isOn) {
                HomeUiState.BluetoothDisabled
            } else {
                HomeUiState.BluetoothEnabled(
                    connection = if (scanning) ConnectionState.Scanning else ConnectionState.Idle,
                    devices = devices
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )


}