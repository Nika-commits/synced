package com.example.synced.core.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

const val BLE_SCAN_PERIOD: Long = 1000 * 30

@SuppressLint("MissingPermission")
class BleScanner(context: Context) {
    private val _devices = MutableStateFlow<Map<String, ScanResult>>(emptyMap())
    val devices = _devices.asStateFlow()
    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()
    private val bluetoothAdapter = context.getSystemService(BluetoothManager::class.java).adapter
    private val bluetoothLeScanner get() = bluetoothAdapter.bluetoothLeScanner
    private val handler = Handler(Looper.getMainLooper())

    private val stopRunnable = Runnable { stopScan() }

    fun startScan() {
        val scanner = bluetoothLeScanner ?: return
        if (_isScanning.value) return

        _isScanning.value = true
        handler.postDelayed(stopRunnable, BLE_SCAN_PERIOD)
        scanner.startScan(leScanCallback)
    }

    fun stopScan() {
        handler.removeCallbacks(stopRunnable)
        bluetoothLeScanner?.stopScan(leScanCallback)
        _isScanning.value = false
    }

    private val leScanCallback: ScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            super.onScanResult(callbackType, result)
            val deviceAddress = result.device.address
            val deviceName = result.scanRecord?.deviceName ?: result.device.name
            if (deviceName.isNullOrBlank()) return
            _devices.update { it + (deviceAddress to result) }
        }
    }
}