package com.example.synced.feature.home

import android.bluetooth.le.ScanResult

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object BluetoothDisabled : HomeUiState
    data class BluetoothEnabled(
        val connection: ConnectionState,
        val devices: List<ScanResult>
    ) : HomeUiState
}

sealed interface ConnectionState {
    data object Idle : ConnectionState
    data object Scanning : ConnectionState
    data class Pairing(
        val deviceName: String,
        val macAddress: String
    ) : ConnectionState

    data class Connected(
        val device: ConnectedBleDevice
    ) : ConnectionState
}

data class ConnectedBleDevice(
    val deviceName: String,
    val macAddress: String
)