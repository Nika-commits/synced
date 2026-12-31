package com.example.synced.feature.home

sealed class HomeUiState {
    data object BluetoothDisabled : HomeUiState()
    data object Ready : HomeUiState()
    data object Scanning : HomeUiState()
    data object Loading : HomeUiState()
}

sealed interface BluetoothEnabled {
    data object Ready : HomeUiState()
    data object Scanning : HomeUiState()
    data object Connected : HomeUiState()
}