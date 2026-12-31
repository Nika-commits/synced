package com.example.synced.feature.home.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

fun LazyListScope.homeScreenFeatureList() {
    items(200) { i ->
        Text("$i item")

    }
}


@Preview
@Composable
fun HomeScreenFeatureListPreview() {
    LazyColumn {
        homeScreenFeatureList()
    }
}