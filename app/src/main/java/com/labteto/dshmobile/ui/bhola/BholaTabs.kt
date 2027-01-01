package com.labteto.dshmobile.ui.bhola

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.labteto.dshmobile.ui.screens.main.MainScreen

@Composable
fun WorkspacesTab(
    onNewHarnessTask: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    val state = LocalSessionState.current
    val sampleWorkspaces = remember {
        listOf(
            "portfolio-site" to "Next.js + Tailwind · 2m ago",
            "bhola-api-proxy" to "Node.js + Express · 1h ago",
            "android-notes" to "Kotlin Compose · Yesterday",
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BholaColors.Background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Workspaces",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = BholaColors.TextPrimary,
                )
                AssistChip(
                    onClick = { state.toggleTarget() },
                    label = { Text(state.target.label, color = BholaColors.Cyan) },
                    border = BorderStroke(1.dp, BholaColors.Border),
                    colors = AssistChipDefaults.assistChipColors(containerColor = BholaColors.Card),
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
                border = BorderStroke(1.dp, BholaColors.Border),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "API Pacing & Quota",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = BholaColors.TextPrimary,
                            )
                            Text(
                                text = "Plan: ${state.currentTier.title} (${state.currentTier.priceBdt})",
                                style = MaterialTheme.typography.bodySmall,
                                color = BholaColors.Cyan,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenPlans,
                            border = BorderStroke(1.dp, BholaColors.Border),
                        ) {
                            Text("Upgrade / Plans", color = BholaColors.TextPrimary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Daily usage ${(state.dailyPercent * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = BholaColors.TextMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { state.dailyPercent },
                        modifier = Modifier.fillMaxWidth(),
                        color = BholaColors.Cyan,
                        trackColor = BholaColors.Border,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Weekly usage ${(state.weeklyPercent * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = BholaColors.TextMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { state.weeklyPercent },
                        modifier = Modifier.fillMaxWidth(),
                        color = BholaColors.Amber,
                        trackColor = BholaColors.Border,
                    )
                }
            }
        }

        item {
            Button(
                onClick = onNewHarnessTask,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BholaColors.Cyan,
                    contentColor = BholaColors.Background,
                ),
            ) {
                Text("+ New Harness Task", fontWeight = FontWeight.SemiBold)
            }
        }

        item {
            Text(
                text = "Recent Workspaces",
                style = MaterialTheme.typography.titleSmall,
                color = BholaColors.TextMuted,
            )
        }

        items(sampleWorkspaces) { (name, meta) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNewHarnessTask() },
                colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
                border = BorderStroke(1.dp, BholaColors.Border),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(name, fontWeight = FontWeight.SemiBold, color = BholaColors.TextPrimary)
                    Spacer(Modifier.height(2.dp))
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = BholaColors.TextMuted)
                }
            }
        }
    }
}

@Composable
fun HarnessTab(
    onOpenSettings: () -> Unit,
    onOpenPlans: () -> Unit,
    onRequestModelSwitch: (ModelInfo) -> Unit,
) {
    val state = LocalSessionState.current

    Column(modifier = Modifier.fillMaxSize().background(BholaColors.Background)) {
        Surface(color = BholaColors.Card, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "portfolio-site",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = BholaColors.TextPrimary,
                    )
                    Text(
                        text = state.target.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = BholaColors.Cyan,
                    )
                }
                val nextModel = if (state.selectedModel.id == BholaModels.Flash.id) {
                    BholaModels.Reasoning
                } else {
                    BholaModels.Flash
                }
                AssistChip(
                    onClick = { onRequestModelSwitch(nextModel) },
                    label = {
                        Text(
                            text = state.selectedModel.pillLabel,
                            color = if (state.selectedModel.costMultiplier >= 2) BholaColors.Amber else BholaColors.Cyan,
                        )
                    },
                    border = BorderStroke(1.dp, BholaColors.Border),
                )
            }
        }
        HorizontalDivider(color = BholaColors.Border)

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Existing harness / agent UI wrapped unchanged underneath
            MainScreen(onOpenSettings = onOpenSettings)

            if (state.currentTier == BholaPlanTier.Free) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BholaColors.Background.copy(alpha = 0.86f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
                        border = BorderStroke(1.dp, BholaColors.Cyan),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Harness Locked on Free Tier",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BholaColors.TextPrimary,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Unlock Beta (৳99/mo) or use Dev Mock Unlock to run the full on-phone PRoot & Remote VM harness.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BholaColors.TextMuted,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onOpenPlans,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BholaColors.Cyan,
                                    contentColor = BholaColors.Background,
                                ),
                            ) {
                                Text("Unlock Beta (৳99) / View Plans", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArtifactsTab() {
    var selectedSegment by remember { mutableIntStateOf(0) }
    val segments = listOf("Files", "Artifacts", "Log")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BholaColors.Background)
            .padding(16.dp),
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            segments.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedSegment == index,
                    onClick = { selectedSegment = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = segments.size),
                ) {
                    Text(label)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
            border = BorderStroke(1.dp, BholaColors.Border),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = when (selectedSegment) {
                        0 -> "Changed Files Preview"
                        1 -> "Generated Artifacts"
                        else -> "Harness Run Log"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BholaColors.TextPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = when (selectedSegment) {
                        0 -> "src/components/Hero.tsx (+2 / -1)\npackage.json (unchanged)"
                        1 -> "No build artifacts yet. Run a harness task to inspect outputs."
                        else -> "[ready] PRoot runtime standby · waiting for task"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = BholaColors.TextMuted,
                )
            }
        }
    }
}

@Composable
fun TerminalTab() {
    val state = LocalSessionState.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BholaColors.Background)
            .padding(16.dp),
    ) {
        Text(
            text = "Terminal (${state.target.label})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = BholaColors.TextPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0D12), RoundedCornerShape(12.dp))
                .padding(14.dp),
        ) {
            Text(
                text = "root@bhola-proot:/workspaces/portfolio-site# dsh status\n" +
                    "harness: standby (PRoot + Node.js)\n" +
                    "target: ${state.target.label}\n" +
                    "model: ${state.selectedModel.pillLabel}\n" +
                    "root@bhola-proot:/workspaces/portfolio-site# _",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodySmall,
                color = BholaColors.Cyan,
            )
        }
    }
}
