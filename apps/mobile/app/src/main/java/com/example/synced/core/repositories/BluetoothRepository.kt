package com.example.synced.core.repositories

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import com.example.synced.core.broadcasts.BluetoothBroadcastReceiver
import com.example.synced.core.database.PairedDevice
import com.example.synced.core.database.pairedDeviceDataStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map

sealed interface BondEvent {
    data class Bonded(val device: BluetoothDevice) : BondEvent
    data class Failed(val address: String) : BondEvent
}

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

    val bondEvents: Flow<BondEvent> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action != BluetoothDevice.ACTION_BOND_STATE_CHANGED) return

                val device = IntentCompat.getParcelableExtra(
                    intent,
                    BluetoothDevice.EXTRA_DEVICE,
                    BluetoothDevice::class.java
                ) ?: return

                val bondState = intent.getIntExtra(
                    BluetoothDevice.EXTRA_BOND_STATE,
                    BluetoothDevice.ERROR
                )

                val prevState = intent.getIntExtra(
                    BluetoothDevice.EXTRA_PREVIOUS_BOND_STATE,
                    BluetoothDevice.ERROR
                )

                when (bondState) {
                    BluetoothDevice.BOND_BONDED -> {
                        trySend(BondEvent.Bonded(device))
                    }

                    BluetoothDevice.BOND_NONE -> {
                        if (prevState == BluetoothDevice.BOND_BONDING) {
                            trySend(BondEvent.Failed(device.address))
                        }
                    }
                }
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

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