package com.example.synced.core.companionService

import android.companion.CompanionDeviceManager
import android.companion.CompanionDeviceService
import android.companion.DevicePresenceEvent
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.synced.core.network.BleConnector

@RequiresApi(Build.VERSION_CODES.S)
class BleCompanionService : CompanionDeviceService() {
    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    override fun onDevicePresenceEvent(event: DevicePresenceEvent) {
        when (event.event) {
            DevicePresenceEvent.EVENT_BLE_APPEARED -> {
                val manager = getSystemService(CompanionDeviceManager::class.java)
                val macAddress = manager.myAssociations
                    .firstOrNull { it.id == event.associationId }
                    ?.deviceMacAddress
                    ?.toString() ?: return

                startConnector(macAddress)
            }

            DevicePresenceEvent.EVENT_BLE_DISAPPEARED -> {
                stopService(Intent(this, BleConnector::class.java))
            }
        }
    }

    private fun startConnector(macAddress: String) {
        val intent = Intent(this, BleConnector::class.java)
            .apply {
                putExtra(BleConnector.EXTRA_DEVICE_ADDRESS, macAddress)
            }
        ContextCompat.startForegroundService(this, intent)
    }

}