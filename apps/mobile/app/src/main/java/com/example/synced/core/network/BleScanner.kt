package com.example.synced.core.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

const val SCAN_PERIOD: Long = 1000 * 60

@RequiresApi(Build.VERSION_CODES.S)
class BleScanner(context: Context) {
    private val _devices = MutableStateFlow<List<ScanResult>>(emptyList())
    val devices = _devices.asStateFlow()
    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()
    private val bluetoothAdapter = context
        .getSystemService(BluetoothManager::class.java)
        .adapter
    private val bluetoothLeScanner get() = bluetoothAdapter.bluetoothLeScanner
    private val handler = Handler(Looper.getMainLooper())


    @SuppressLint("MissingPermission")
    private fun scanLeDevices() {
        if (!_isScanning.value) {
            handler.postDelayed({
                _isScanning.value = false
                bluetoothLeScanner?.stopScan(leScanCallback)
            }, SCAN_PERIOD)
            _isScanning.value = true
            bluetoothLeScanner?.startScan(leScanCallback)
        } else {
            _isScanning.value = false
            bluetoothLeScanner?.stopScan(leScanCallback)
        }
    }

    val leScanCallback: ScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            super.onScanResult(callbackType, result)
            _devices.value += result
        }
    }
}