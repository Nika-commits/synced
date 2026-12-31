package com.example.synced.core.components.navigation

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun BottomNavigationBar(
    selected: NavigationScreen,
    onNavigate: (NavigationScreen) -> Unit
) {
    BottomAppBar {
        NavigationScreenList.forEachIndexed { _, screen ->
            NavigationBarItem(
                selected = screen == selected,
                onClick = {
                    onNavigate(screen)
                },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (selected == screen) screen.activeIcon else screen.icon

                        ),
                        contentDescription = screen.label
                    )
                },
                label = {
                    Text(
                        text = screen.label,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BottomNavigationPreview() {
    BottomNavigationBar(
        selected = NavigationScreen.HomeScreen,
        onNavigate = {}
    )
}