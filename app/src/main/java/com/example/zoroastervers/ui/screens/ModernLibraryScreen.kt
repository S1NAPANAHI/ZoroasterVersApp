package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernLibraryScreen(onOpenDrawer: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Zoroastervers") })
        }
    ) { paddingValues ->
        LazyColumn(contentPadding = paddingValues) {
            item {
                Box(modifier = Modifier.fillMaxSize()) {
                    Text("Continue Reading")
                }
            }
        }
    }
}
