package com.example.synced.core.components.navigation

import com.example.synced.R

sealed interface NavigationScreen {
    val label: String
    val icon: Int
    val activeIcon: Int

    data object HomeScreen : NavigationScreen {
        override val label = "Home"
        override val icon = R.drawable.home_24px
        override val activeIcon = R.drawable.home_fill1_24px
    }

    data object SettingsScreen : NavigationScreen {
        override val label = "Settings"
        override val icon = R.drawable.settings_24px
        override val activeIcon = R.drawable.settings_fill1_24px

    }
}

val NavigationScreenList = listOf(
    NavigationScreen.HomeScreen, NavigationScreen.SettingsScreen
)