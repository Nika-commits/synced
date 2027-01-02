package com.example.synced.feature.home.components

import android.annotation.SuppressLint
import android.bluetooth.BluetoothClass
import android.bluetooth.le.ScanResult
import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.synced.R
import com.example.synced.core.network.BLE_SCAN_PERIOD
import com.example.synced.core.theme.SyncedTheme
import com.example.synced.feature.home.ConnectedBleDevice
import com.example.synced.feature.home.ConnectionState
import com.example.synced.feature.home.HomeUiState

@Composable
fun BluetoothEnabledCard(
    state: HomeUiState.BluetoothEnabled,
    modifier: Modifier = Modifier,
    onConnectBleDevice: (ScanResult) -> Unit,
    onClick: (ConnectionState) -> Unit,
) {
    val title = when (state.connection) {
        is ConnectionState.Connected -> "Connected"
        ConnectionState.Idle -> "Connect to a Device"
        ConnectionState.Scanning -> "Scanning for Device"
        is ConnectionState.Pairing -> "Pairing wth ${state.connection.deviceName}"
    }

    val subtitle = when (state.connection) {
        is ConnectionState.Connected -> "Synced services working"
        ConnectionState.Idle -> "No devices connected"
        ConnectionState.Scanning -> "Looking for nearby compatible device"
        is ConnectionState.Pairing -> "Pairing with ${state.connection.deviceName}"
    }

    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .animateContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedContent(
                    targetState = state.connection, label = "Badge", transitionSpec = {
                        scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut()
                    }) { target -> StatusBadge(target) }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title, style = MaterialTheme.typography.titleLargeEmphasized
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (state.connection) {
                is ConnectionState.Connected -> {
                    ConnectedDevice(
                        name = state.connection.device.deviceName,
                        macAddress = state.connection.device.macAddress
                    )
                }

                ConnectionState.Idle -> {

                }

                ConnectionState.Scanning -> {
                    ScanningDeviceList(devices = state.devices) {
                        onConnectBleDevice(it)
                    }
                }

                is ConnectionState.Pairing -> {

                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            ActionButton(
                state = state.connection, onClick = {
                    onClick(state.connection)
                })

        }
    }
}

@Composable
fun ScanProgress() {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f, animationSpec = tween(
                durationMillis = BLE_SCAN_PERIOD.toInt(), easing = LinearEasing
            )
        )
    }

    LinearWavyProgressIndicator(
        progress = { progress.value }, modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusBadge(
    state: ConnectionState
) {
    val colors = MaterialTheme.colorScheme

    when (state) {
        is ConnectionState.Connected -> ShapedIcon(
            shape = MaterialShapes.Sunny.toShape(),
            icon = R.drawable.bluetooth_connected_24px,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer
        )
        is ConnectionState.Pairing,
        ConnectionState.Idle -> ShapedIcon(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            icon = R.drawable.bluetooth_24px,
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer
        )

        ConnectionState.Scanning -> {
            Box(
                modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center
            ) {
                ContainedLoadingIndicator(Modifier.fillMaxSize())
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(R.drawable.bluetooth_searching_24px),
                    contentDescription = null,
                    tint = colors.primaryContainer
                )
            }
        }
    }
}

@Composable
private fun ShapedIcon(
    shape: androidx.compose.ui.graphics.Shape,
    @DrawableRes icon: Int,
    container: Color,
    content: Color,
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(shape)
            .background(container), contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(28.dp), painter = painterResource(icon), contentDescription = null, tint = content
        )
    }
}

@Composable
private fun ScanningDeviceList(
    devices: List<ScanResult>, onDeviceClick: (ScanResult) -> Unit
) {

    ScanProgress()

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
    ) {
        itemsIndexed(devices, key = { _, it -> it.device.address }) { index, device ->
            DeviceRow(
                modifier = Modifier.animateItem(),
                index = index,
                count = devices.size,
                device = device,
                onDeviceClick = { onDeviceClick(device) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@SuppressLint("MissingPermission")
@Composable
private fun DeviceRow(
    modifier: Modifier = Modifier, index: Int, count: Int, device: ScanResult, onDeviceClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    SegmentedListItem(
        modifier = modifier,
        onClick = onDeviceClick,
        overlineContent = { Text(text = device.scanRecord?.deviceName ?: device.device.name ?: "Unknown") },
        colors = ListItemDefaults.colors(),
        shapes = ListItemDefaults.segmentedShapes(
            index = index, count = count
        ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialShapes.Cookie6Sided.toShape())
                    .background(colors.secondaryContainer), contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(getDeviceIcon(device)),
                    contentDescription = null,
                    tint = colors.onSecondaryContainer
                )
            }
        },
        trailingContent = {
            Text(
                text = when {
                    device.rssi >= -60 -> "Strong"
                    device.rssi >= -80 -> "Fair"
                    else -> "Weak"
                }, style = MaterialTheme.typography.labelMedium
            )
        },
        supportingContent = {
            Text(
                text = device.device.address
            )
        },
    ) {
        Text(
            text = device.scanRecord?.deviceName ?: device.device.name ?: "Unknown",
            style = MaterialTheme.typography.titleMediumEmphasized
        )
    }
}

@Composable
private fun ConnectedDevice(
    modifier: Modifier = Modifier,
    name: String,
    macAddress: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.primaryContainer
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineMediumEmphasized
                )
                Text(
                    text = macAddress,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Column(

            ) { }
        }
    }

}


@SuppressLint("MissingPermission")
@DrawableRes
private fun getDeviceIcon(result: ScanResult): Int {
    val btnClass = result.device.bluetoothClass ?: return R.drawable.bluetooth_24px
    return when (btnClass.majorDeviceClass) {
        BluetoothClass.Device.Major.PHONE -> R.drawable.mobile_24px
        BluetoothClass.Device.Major.AUDIO_VIDEO -> R.drawable.directions_car_24px
        BluetoothClass.Device.Major.COMPUTER -> R.drawable.laptop_chromebook_24px
        else -> R.drawable.bluetooth_24px
    }
}

@Composable
private fun ActionButton(
    state: ConnectionState, onClick: () -> Unit
) {
    val buttonText = when (state) {
        is ConnectionState.Connected -> "Disconnect"
        ConnectionState.Idle -> "Scan for devices"
        ConnectionState.Scanning -> "Stop scanning"
        is ConnectionState.Pairing -> "Stop Pairing"
    }
    val shapes = ButtonDefaults.shapes()
    val buttonModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = ButtonDefaults.MediumContainerHeight)

    when (state) {
        is ConnectionState.Connected -> Button(onClick, shapes, buttonModifier) { Text(buttonText) }

        ConnectionState.Idle -> FilledTonalButton(onClick, shapes, buttonModifier) { Text(buttonText) }

        ConnectionState.Scanning -> OutlinedButton(onClick, shapes, buttonModifier) { Text(buttonText) }
        is ConnectionState.Pairing -> FilledTonalButton(onClick, shapes, buttonModifier) { Text(buttonText) }
    }
}


@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BluetoothModulePreview() {
//    val device = BluetoothDevice()
    SyncedTheme {
        BluetoothEnabledCard(
            state = HomeUiState.BluetoothEnabled(
                connection = ConnectionState.Connected(
                    ConnectedBleDevice("Pixel 8", "02:4A:8F:1C:93:D4")
                ), devices = emptyList()
            ), onConnectBleDevice = {}, onClick = {})
    }
}