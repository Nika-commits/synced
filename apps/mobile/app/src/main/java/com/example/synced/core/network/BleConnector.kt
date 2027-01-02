package com.example.synced.core.network

import android.app.Service
import android.bluetooth.BluetoothGatt
import android.content.Intent
import android.os.IBinder

class BleConnector : Service() {

    val bluetoothGatt: BluetoothGatt? = null

    override fun onBind(intent: Intent?): IBinder? {
        TODO("Not yet implemented")
    }
}