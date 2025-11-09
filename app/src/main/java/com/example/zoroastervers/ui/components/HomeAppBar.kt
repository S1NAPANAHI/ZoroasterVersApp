package com.example.zoroastervers.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.res.stringResource
import com.example.zoroastervers.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeAppBar(
    onOpenDrawer: () -> Unit,
    tabIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    TopAppBar(
        title = { Text(text = stringResource(id = R.string.app_name)) },
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Drawer"
                )
            }
        },
        actions = {
            TabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { onTabSelected(0) },
                    text = { Text(text = "My Library") }
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { onTabSelected(1) },
                    text = { Text(text = "Author's Hub") }
                )
            }
        }
    )
}