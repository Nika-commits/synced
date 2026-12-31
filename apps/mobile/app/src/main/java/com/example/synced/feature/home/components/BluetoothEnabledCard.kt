package com.example.synced.feature.home.components

import android.content.res.Configuration
import androidx.annotation.DrawableRes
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
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.synced.R
import com.example.synced.feature.home.ConnectionState

@Composable
fun BluetoothEnabledCard(
    state: ConnectionState,
    modifier: Modifier = Modifier
) {
    val title = when (state) {
        is ConnectionState.Connected -> "Connected"
        ConnectionState.Idle -> "Connect to a Device"
        ConnectionState.Scanning -> "Scanning for Device"
    }

    val subtitle = when (state) {
        is ConnectionState.Connected -> "Synced services working"
        ConnectionState.Idle -> "No devices connected"
        ConnectionState.Scanning -> "Looking for nearby compatible device"
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.extraLargeIncreased,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatusBadge(state)

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLargeEmphasized
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ActionButton(state)

        }
    }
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

        ConnectionState.Idle -> ShapedIcon(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            icon = R.drawable.bluetooth_24px,
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer
        )

        ConnectionState.Scanning -> {
            Box(
                modifier = Modifier
                    .size(64.dp),
                contentAlignment = Alignment.Center
            ){
                ContainedLoadingIndicator(Modifier.size(56.dp))
                Icon(
                    painter = painterResource(R.drawable.bluetooth_searching_24px),
                    contentDescription = null,
                    tint = colors.onPrimary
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
            .size(56.dp)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = content
        )
    }
}

@Composable
private fun ActionButton(
    state: ConnectionState
) {
    val buttonText = when (state) {
        is ConnectionState.Connected -> "Disconnect"
        ConnectionState.Idle -> "Scan for devices"
        ConnectionState.Scanning -> "Stop scanning"
    }

    val color = MaterialTheme.colorScheme

    val buttonColor = when (state) {
        is ConnectionState.Connected -> ButtonColors(
            containerColor = color.error,
            contentColor = color.onError,
            disabledContainerColor = color.errorContainer,
            disabledContentColor = color.onErrorContainer
        )

        ConnectionState.Idle -> ButtonColors(
            containerColor = color.secondary,
            contentColor = color.onSecondary,
            disabledContainerColor = color.errorContainer,
            disabledContentColor = color.onErrorContainer

        )

        ConnectionState.Scanning -> ButtonColors(
            containerColor = color.primary,
            contentColor = color.onPrimary,
            disabledContainerColor = color.errorContainer,
            disabledContentColor = color.onErrorContainer

        )
    }

    FilledTonalButton(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ButtonDefaults.MediumContainerHeight),
        onClick = {},
        colors = buttonColor,
        shapes = ButtonDefaults.shapes(),
    ) {
        Text(
            text = buttonText
        )
    }
}


@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BluetoothModulePreview() {
    BluetoothEnabledCard(
        state = ConnectionState.Connected("Pixel 8"),
    )
}