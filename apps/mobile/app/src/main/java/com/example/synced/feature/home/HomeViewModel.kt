package com.example.synced.feature.home

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synced.core.network.BleConnector
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val context: Context,
    val bleScanner: BleScanner,
    bluetoothRepository: BluetoothRepository,
) : ViewModel() {
    @SuppressLint("MissingPermission")
    val uiState: StateFlow<HomeUiState> =
        combine(
            bluetoothRepository.isEnabled,
            bleScanner.isScanning,
            bleScanner.devices.map { it.values.toList() },
            BleConnector.connectedDevice
        ) { isOn, scanning, devices, connectedDevice ->
            if (!isOn) {
                HomeUiState.BluetoothDisabled
            } else {
                val connectionState = when {
                    connectedDevice != null -> ConnectionState.Connected(
                        device = ConnectedBleDevice(
                            deviceName = connectedDevice.name,
                            macAddress = connectedDevice.address
                        )
                    )

                    scanning -> ConnectionState.Scanning
                    else -> ConnectionState.Idle
                }
                HomeUiState.BluetoothEnabled(
                    connection = connectionState,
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
    fun connect(address: String) = context.startService(
        Intent(context, BleConnector::class.java).apply {
            putExtra(BleConnector.EXTRA_DEVICE_ADDRESS, address)
        }
    )

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun pairDevice(device: BluetoothDevice) {
        bleScanner.stopScan()
        when (device.bondState) {
            BluetoothDevice.BOND_BONDED -> connect(device.address)

            BluetoothDevice.BOND_NONE -> {

            }

        }
    }


    fun disconnect() {
        context.stopService(Intent(context, BleConnector::class.java))
        BleConnector.cl
    }
}