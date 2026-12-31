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
import com.example.synced.feature.home.components.BluetoothNotEnabled
import com.example.synced.feature.home.components.HomeTopBar
import com.example.synced.feature.home.components.homeScreenFeatureList
import org.koin.compose.viewmodel.koinViewModel

@RequiresApi(Build.VERSION_CODES.S)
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
            when (uiState) {
                HomeUiState.Loading -> {}

                HomeUiState.BluetoothDisabled -> {
                    item { BluetoothNotEnabled { } }
                }

                HomeUiState.Ready -> {
                    homeScreenFeatureList()
                }

                HomeUiState.Scanning -> {}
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