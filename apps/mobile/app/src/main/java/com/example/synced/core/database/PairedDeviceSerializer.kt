package com.example.synced.core.database

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream

object PairedDeviceSerializer : Serializer<PairedDevice> {
    override val defaultValue: PairedDevice
        get() = PairedDevice.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): PairedDevice {
        try {
            return PairedDevice.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto. ", exception)
        }
    }

    override suspend fun writeTo(t: PairedDevice, output: OutputStream) {
        return t.writeTo(output)
    }
}

val Context.pairedDeviceDataStore: DataStore<PairedDevice> by dataStore(
    fileName = "paired_device.pb",
    serializer = PairedDeviceSerializer
)