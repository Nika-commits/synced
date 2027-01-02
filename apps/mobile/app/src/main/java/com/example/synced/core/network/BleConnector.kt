package com.example.synced.core.network

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattConnectionSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.synced.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executor

class BleConnector : Service() {
    private var bluetoothGatt: BluetoothGatt? = null

    companion object {
        const val EXTRA_DEVICE_ADDRESS = "extra_device_address"
        private val _connectedDevice = MutableStateFlow<BluetoothDevice?>(null)
        val connectedDevice = _connectedDevice.asStateFlow()

        internal fun clearConnectedDevice() {
            _connectedDevice.value = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("MissingPermission")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundService()

        val address = intent?.getStringExtra(EXTRA_DEVICE_ADDRESS) ?: return START_NOT_STICKY
        val adapter = getSystemService(BluetoothManager::class.java)?.adapter
        val device = adapter?.getRemoteDevice(address)

        bluetoothGatt?.close()
        bluetoothGatt = device?.connectGattCompat(
            this,
            autoConnect = false,
            callback = gattCallback
        )

        return START_NOT_STICKY
    }

    private fun startForegroundService() {
        val channelId = "synced_connection_channel"
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                channelId,
                "Synced Connection",
                NotificationManager.IMPORTANCE_LOW
            )
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Connected to device")
            .setSmallIcon(R.drawable.bluetooth_connected_24px)
            .build()

        val serviceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE

        ServiceCompat.startForeground(this, 1, notification, serviceType)
    }

    @SuppressLint("MissingPermission")
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            Log.d("BleConnector", "onConnectionStateChange: status=$status, newState=$newState")
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                _connectedDevice.value = gatt.device
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                _connectedDevice.value = null
                gatt.close()
                stopSelf()
            }
        }
    }


    @SuppressLint("MissingPermission")
    override fun onDestroy() {
        _connectedDevice.value = null
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        super.onDestroy()
    }
}

@SuppressLint("MissingPermission")
fun BluetoothDevice.connectGattCompat(
    context: Context,
    autoConnect: Boolean,
    callback: BluetoothGattCallback,
    executor: Executor = ContextCompat.getMainExecutor(context)
): BluetoothGatt? {
    return if (Build.VERSION.SDK_INT >= 37) {
        val settings = BluetoothGattConnectionSettings.Builder()
            .setTransport(BluetoothDevice.TRANSPORT_LE)
            .setAutoConnectEnabled(autoConnect)
            .build()
        connectGatt(settings, executor, callback)
    } else {
        connectGatt(context, autoConnect, callback, BluetoothDevice.TRANSPORT_LE)
    }
}