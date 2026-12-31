package com.example.synced.feature.settings.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.synced.R

@Composable
fun SettingsTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    onMoreClick: () -> Unit,
    onBackClick: () -> Unit
) {
    LargeFlexibleTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLargeEmphasized
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                shape = RoundedCornerShape(100),
                colors = IconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    disabledContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                content = {
                    Icon(
                        painter = painterResource(R.drawable.arrow_left_alt_24px),
                        contentDescription = "Go Back",
                    )
                }
            )
        },
        actions = {
            IconButton(
                onClick = onMoreClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.more_vert_24px),
                    contentDescription = "More Options"
                )
            }
        },
    )
}

@Preview
@Composable
fun HomeTopBarPreview() {
    SettingsTopBar(
        scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
        onMoreClick = {},
        onBackClick = {}
    )
}