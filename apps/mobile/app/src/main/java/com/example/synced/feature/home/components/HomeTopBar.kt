package com.example.synced.feature.home.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.synced.R

@Composable
fun HomeTopBar(
    onMoreClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    LargeFlexibleTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                "Home"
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
    HomeTopBar {}
}