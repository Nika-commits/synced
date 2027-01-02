package com.example.synced.core.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

const val BLE_SCAN_PERIOD: Long = 60_000L
private const val DEVICE_TIMEOUT_NANOS: Long = 5_000_000_000L // 5s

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
    private val pruneRunnable = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtimeNanos()
            _devices.update { map -> map.filterValues { now - it.timestampNanos <= DEVICE_TIMEOUT_NANOS } }
            handler.postDelayed(this, 2_000L)
        }
    }

    fun startScan() {
        val scanner = bluetoothLeScanner ?: return
        if (_isScanning.value) return

        _devices.value = emptyMap()
        _isScanning.value = true
        handler.postDelayed(stopRunnable, BLE_SCAN_PERIOD)
        handler.postDelayed(pruneRunnable, 2_000L)
        scanner.startScan(leScanCallback)
    }

    fun stopScan() {
        handler.removeCallbacks(pruneRunnable)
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