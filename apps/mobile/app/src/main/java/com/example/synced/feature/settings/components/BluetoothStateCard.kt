package com.example.synced.feature.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.synced.feature.home.ConnectionState

@Composable
fun BluetoothStateCard(
    state: ConnectionState,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),

        ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) { }
    }
}


@Preview(showBackground = true)
@Composable
fun BluetoothModulePreview() {
    BluetoothStateCard(
        state = ConnectionState.Scanning,

    )
}