package com.example.synced

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.synced.core.components.navigation.BottomNavigationBar
import com.example.synced.core.components.navigation.NavigationScreen
import com.example.synced.feature.home.HomeScreen
import com.example.synced.feature.settings.SettingsScreen

@Composable
fun App() {
    val backStack = rememberSaveable { mutableStateListOf<NavigationScreen>(NavigationScreen.HomeScreen) }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavigationBar(
                selected = backStack.last(), onNavigate = {
                    backStack.remove(it)
                    backStack.add(it)
                })
        },
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<NavigationScreen.HomeScreen> { HomeScreen() }
                entry<NavigationScreen.SettingsScreen> { SettingsScreen() }
            })
    }
}




@Preview
@Composable
fun AppPreview() {
    App()
}