package com.example.synced.core.repositories

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.example.synced.core.broadcasts.BluetoothBroadcastReceiver
import com.example.synced.core.database.PairedDevice
import com.example.synced.core.database.pairedDeviceDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

class BluetoothRepository(
    private val context: Context,
) {
    private val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter

    val isEnabled: Flow<Boolean> = callbackFlow {
        val receiver = BluetoothBroadcastReceiver { trySend(it) }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        trySend(adapter?.isEnabled == true)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    val pairedDevice: Flow<PairedDevice?> = context.pairedDeviceDataStore.data
        .map { device -> device.takeIf { it.macAddress.isNotBlank() } }

    suspend fun savePairedDevice(
        macAddress: String,
        name: String,
        associationId: Int? = null
    ) {
        context.pairedDeviceDataStore.updateData { current ->
            current.toBuilder()
                .setMacAddress(macAddress)
                .setName(name)
                .apply {
                    if (associationId != null) setAssociationId(associationId)
                }
                .build()
        }
    }


    suspend fun clearPairedDevice() {
        context.pairedDeviceDataStore.updateData { PairedDevice.getDefaultInstance() }
    }
}