package com.example.synced.core.repositories

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.example.synced.core.broadcasts.BluetoothBroadcastReceiver
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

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
}