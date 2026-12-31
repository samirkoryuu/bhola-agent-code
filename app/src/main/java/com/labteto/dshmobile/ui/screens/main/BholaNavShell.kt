package com.labteto.dshmobile.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

enum class BholaTab {
    Chat,
    Code,
}

/**
 * Top-level 2-tab navigation shell shown after harness setup/connection completes.
 */
@Composable
fun BholaNavShell(onOpenSettings: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(BholaTab.Chat) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == BholaTab.Chat,
                    onClick = { selectedTab = BholaTab.Chat },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat") },
                    label = { Text("Chat") },
                )
                NavigationBarItem(
                    selected = selectedTab == BholaTab.Code,
                    onClick = { selectedTab = BholaTab.Code },
                    icon = { Icon(Icons.Filled.Code, contentDescription = "Code") },
                    label = { Text("Code") },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selectedTab) {
                BholaTab.Chat -> MainScreen(onOpenSettings = onOpenSettings)
                BholaTab.Code -> CodePlaceholderScreen()
            }
        }
    }
}

@Composable
fun CodePlaceholderScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text("Code tab — coming soon")
    }
}
