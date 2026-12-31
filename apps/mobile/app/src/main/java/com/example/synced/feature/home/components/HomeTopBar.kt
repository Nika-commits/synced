package com.example.synced.feature.home.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.synced.R

@Composable
fun HomeTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    onMoreClick: () -> Unit
) {
    MediumFlexibleTopAppBar(
        scrollBehavior = scrollBehavior,
        title = {
            Text(
                text = "Home",
                style = MaterialTheme.typography.titleLargeEmphasized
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
    HomeTopBar(
        scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
        onMoreClick = {}
    )
}