package com.example.synced.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    val bleScanner: BleScanner,
    bluetoothRepository: BluetoothRepository
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(
            bluetoothRepository.isEnabled,
            bleScanner.isScanning,
            bleScanner.devices.map { it.values.toList() },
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

    fun startBleScan() = bleScanner.startScan()
    fun stopBleScan() = bleScanner.stopScan()
//    fun disconnect() = bleScanne
}