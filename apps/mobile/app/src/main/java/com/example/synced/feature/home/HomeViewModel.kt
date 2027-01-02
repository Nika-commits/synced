package com.example.synced.feature.home

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.synced.core.network.BleConnector
import com.example.synced.core.network.BleScanner
import com.example.synced.core.repositories.BluetoothRepository
import com.example.synced.core.repositories.BondEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@SuppressLint("MissingPermission")
class HomeViewModel(
    context: Context,
    val bleScanner: BleScanner,
    bluetoothRepository: BluetoothRepository,
) : ViewModel() {
    private val appContext = context.applicationContext
    private val _pairingDevice = MutableStateFlow<BluetoothDevice?>(null)
    private val _bondEvents = MutableSharedFlow<BondEvent>(extraBufferCapacity = 1)
    val bondEvents = _bondEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            bluetoothRepository.bondEvents.collect { event ->
                when (event) {
                    is BondEvent.Bonded -> {
                        _pairingDevice.value = null
                        bluetoothRepository.savePairedDevice(
                            macAddress = event.device.address, name = event.device.name ?: "Unknown"
                        )
                        connect(event.device.address)
                        _bondEvents.emit(BondEvent.Bonded(event.device))
                    }

                    is BondEvent.Failed -> {
                        _pairingDevice.value = null
                        _bondEvents.emit(BondEvent.Failed(event.address))
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    val uiState: StateFlow<HomeUiState> = combine(
        bluetoothRepository.isEnabled,
        bleScanner.isScanning,
        bleScanner.devices.map { it.values.toList() },
        BleConnector.connectedDevice,
        _pairingDevice
    ) { isOn, scanning, devices, connectedDevice, pairingDevice ->
        if (!isOn) {
            HomeUiState.BluetoothDisabled
        } else {
            val connectionState = when {
                connectedDevice != null -> ConnectionState.Connected(
                    device = ConnectedBleDevice(
                        deviceName = connectedDevice.name, macAddress = connectedDevice.address
                    )
                )

                pairingDevice != null -> ConnectionState.Pairing(
                    deviceName = pairingDevice.name,
                    macAddress = pairingDevice.address
                )

                scanning -> ConnectionState.Scanning
                else -> ConnectionState.Idle
            }
            HomeUiState.BluetoothEnabled(
                connection = connectionState, devices = devices
            )

        }
    }.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5_000), initialValue = HomeUiState.Loading
    )

    fun startBleScan() = bleScanner.startScan()
    fun stopBleScan() = bleScanner.stopScan()
    fun connect(address: String) = appContext.startForegroundService(
        Intent(appContext, BleConnector::class.java).apply {
            putExtra(BleConnector.EXTRA_DEVICE_ADDRESS, address)
        })

    fun pairDevice(device: BluetoothDevice) {
        bleScanner.stopScan()
        when (device.bondState) {
            BluetoothDevice.BOND_BONDED -> connect(device.address)
            BluetoothDevice.BOND_BONDING -> _pairingDevice.value = device
            BluetoothDevice.BOND_NONE -> {
                if (!device.createBond()) {
                    _bondEvents.tryEmit(BondEvent.Failed(device.address))
                }
            }
        }
    }


    fun disconnect() {
        appContext.stopService(Intent(appContext, BleConnector::class.java))
        BleConnector.clearConnectedDevice()
    }
}