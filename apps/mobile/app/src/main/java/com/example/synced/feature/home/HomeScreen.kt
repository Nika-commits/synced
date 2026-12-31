package com.example.synced.feature.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.synced.feature.home.components.BluetoothNotEnabledCard
import com.example.synced.feature.home.components.BluetoothEnabledCard
import com.example.synced.feature.home.components.HomeTopBar
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            HomeTopBar(
                scrollBehavior = scrollBehavior,
                onMoreClick = {}
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(),
            contentPadding = innerPadding,
        ) {
            when (val state = uiState) {
                HomeUiState.Loading -> {}

                HomeUiState.BluetoothDisabled -> {
                    item { BluetoothNotEnabledCard { } }
                }

                is HomeUiState.BluetoothEnabled -> {
                    item { BluetoothEnabledCard(state.connection) }
                }

            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}