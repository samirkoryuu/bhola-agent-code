package com.labteto.dshmobile.ui.bhola

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

enum class BholaMainTab(val label: String) {
    Workspaces("Workspaces"),
    Harness("Harness"),
    Artifacts("Artifacts"),
    Terminal("Terminal"),
}

@Composable
fun BholaShell(onOpenSettings: () -> Unit) {
    val appState = rememberMockAppState()
    var selectedTab by rememberSaveable { mutableStateOf(BholaMainTab.Workspaces) }
    var showPlansSheet by rememberSaveable { mutableStateOf(false) }
    var pendingHeavyModel by rememberSaveable { mutableStateOf<String?>(null) }

    BholaTheme {
        CompositionLocalProvider(LocalSessionState provides appState) {
            if (!appState.isSignedIn) {
                BholaSignInGate(onSignedIn = { appState.signInMock() })
                return@CompositionLocalProvider
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = BholaColors.Background,
                    bottomBar = {
                        NavigationBar(containerColor = BholaColors.Card) {
                            NavigationBarItem(
                                selected = selectedTab == BholaMainTab.Workspaces,
                                onClick = { selectedTab = BholaMainTab.Workspaces },
                                icon = { Icon(Icons.Filled.Home, contentDescription = "Workspaces") },
                                label = { Text("Workspaces") },
                            )
                            NavigationBarItem(
                                selected = selectedTab == BholaMainTab.Harness,
                                onClick = { selectedTab = BholaMainTab.Harness },
                                icon = { Icon(Icons.Filled.Build, contentDescription = "Harness") },
                                label = { Text("Harness") },
                            )
                            NavigationBarItem(
                                selected = selectedTab == BholaMainTab.Artifacts,
                                onClick = { selectedTab = BholaMainTab.Artifacts },
                                icon = { Icon(Icons.Filled.Folder, contentDescription = "Artifacts") },
                                label = { Text("Artifacts") },
                            )
                            NavigationBarItem(
                                selected = selectedTab == BholaMainTab.Terminal,
                                onClick = { selectedTab = BholaMainTab.Terminal },
                                icon = { Icon(Icons.Filled.Terminal, contentDescription = "Terminal") },
                                label = { Text("Terminal") },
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
                            BholaMainTab.Workspaces -> WorkspacesTab(
                                onNewHarnessTask = { selectedTab = BholaMainTab.Harness },
                                onOpenPlans = { showPlansSheet = true },
                            )
                            BholaMainTab.Harness -> HarnessTab(
                                onOpenSettings = onOpenSettings,
                                onOpenPlans = { showPlansSheet = true },
                                onRequestModelSwitch = { targetModel ->
                                    if (targetModel.costMultiplier >= 2 && !appState.isWarningMutedToday) {
                                        pendingHeavyModel = targetModel.id
                                    } else {
                                        appState.selectModel(targetModel)
                                    }
                                },
                            )
                            BholaMainTab.Artifacts -> ArtifactsTab()
                            BholaMainTab.Terminal -> TerminalTab()
                        }
                    }
                }

                val heavyModel = BholaModels.All.firstOrNull { it.id == pendingHeavyModel }
                if (heavyModel != null) {
                    KoryuuBurnOverlay(
                        pendingModel = heavyModel,
                        onStayOnFlash = {
                            appState.selectModel(BholaModels.Flash)
                            pendingHeavyModel = null
                        },
                        onSwitchAnyway = { muteToday ->
                            if (muteToday) appState.setWarningMutedToday(true)
                            appState.selectModel(heavyModel)
                            appState.recordWarningSwitch()
                            pendingHeavyModel = null
                        },
                    )
                }

                if (showPlansSheet) {
                    BholaPlansSheet(
                        currentTier = appState.currentTier,
                        onUnlockMockTier = { tier ->
                            appState.unlockTier(tier)
                            showPlansSheet = false
                        },
                        onDismiss = { showPlansSheet = false },
                    )
                }
            }
        }
    }
}
