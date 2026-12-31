package com.labteto.dshmobile.ui.screens.code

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CodeTabScreen() {
    var hasProject by rememberSaveable { mutableStateOf(false) }
    var showAccountScreen by rememberSaveable { mutableStateOf(false) }

    var target by rememberSaveable { mutableStateOf(CodeTarget.OnPhone) }
    var model by rememberSaveable { mutableStateOf(CodeModel.Flash) }
    var currentTier by rememberSaveable { mutableStateOf(QuotaTier.Beta) }

    var dailyUsage by rememberSaveable { mutableFloatStateOf(0.28f) }
    var weeklyUsage by rememberSaveable { mutableFloatStateOf(0.14f) }

    var muteWarningToday by rememberSaveable { mutableStateOf(false) }
    var showKoryuuOverlay by rememberSaveable { mutableStateOf(false) }

    if (showAccountScreen) {
        AccountQuotaScreen(
            currentTier = currentTier,
            dailyUsage = dailyUsage,
            weeklyUsage = weeklyUsage,
            onSelectTier = { currentTier = it },
            onBack = { showAccountScreen = false },
        )
        return
    }

    if (!hasProject) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Button(
                onClick = { hasProject = true },
                modifier = Modifier.height(56.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("+ New Project", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    ProjectWorkspaceScreen(
        projectName = "portfolio-site",
        target = target,
        onToggleTarget = {
            target = if (target == CodeTarget.OnPhone) CodeTarget.RemoteVm else CodeTarget.OnPhone
        },
        model = model,
        onTapModelPill = {
            if (model == CodeModel.Flash && !muteWarningToday) {
                showKoryuuOverlay = true
            } else {
                model = if (model == CodeModel.Flash) CodeModel.Pro else CodeModel.Flash
            }
        },
        dailyUsage = dailyUsage,
        weeklyUsage = weeklyUsage,
        onOpenAccount = { showAccountScreen = true },
        onBumpMockUsage = {
            dailyUsage = (dailyUsage + 0.08f).coerceAtMost(1f)
            weeklyUsage = (weeklyUsage + 0.04f).coerceAtMost(1f)
        },
    )

    if (showKoryuuOverlay) {
        KoryuuWarningDialog(
            muteToday = muteWarningToday,
            onToggleMute = { muteWarningToday = it },
            onStaySafe = {
                model = CodeModel.Flash
                showKoryuuOverlay = false
            },
            onSwitchAnyway = {
                model = CodeModel.Pro
                showKoryuuOverlay = false
            },
        )
    }
}

@Composable
private fun ProjectWorkspaceScreen(
    projectName: String,
    target: CodeTarget,
    onToggleTarget: () -> Unit,
    model: CodeModel,
    onTapModelPill: () -> Unit,
    dailyUsage: Float,
    weeklyUsage: Float,
    onOpenAccount: () -> Unit,
    onBumpMockUsage: () -> Unit,
) {
    var promptText by rememberSaveable { mutableStateOf("") }
    var quickAsk by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top strip
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = projectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AssistChip(
                            onClick = onToggleTarget,
                            label = { Text(target.label) },
                        )
                        Spacer(Modifier.width(6.dp))
                        AssistChip(
                            onClick = onTapModelPill,
                            label = { Text("${model.label} · ${model.multiplier}") },
                        )
                        IconButton(onClick = onOpenAccount) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "Account & Quota",
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                QuotaMetersRow(dailyUsage = dailyUsage, weeklyUsage = weeklyUsage)
            }
        }

        // Main stage: scrollable mock steps
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item {
                MockStepCard(
                    title = "Step 1 - Edit file",
                    subtitle = "src/components/Hero.tsx",
                ) {
                    MockDiffBlock()
                }
            }
            item {
                MockStepCard(
                    title = "Step 2 - Preview",
                    subtitle = "Local dev server ready on :5173 (mock)",
                ) {
                    Text(
                        text = "Built 14 modules in 320ms. Tap Run below to simulate another step.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { Spacer(Modifier.height(4.dp)) }
        }

        HorizontalDivider()

        // Bottom prompt bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { /* non-functional mock */ }) {
                    Icon(Icons.Filled.AttachFile, contentDescription = "Attach")
                }
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    placeholder = { Text("Ask Bhola to edit code...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        promptText = ""
                        onBumpMockUsage()
                    },
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Run")
                }
            }
            Row(
                modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = quickAsk,
                    onClick = { quickAsk = !quickAsk },
                    label = { Text("Quick Ask") },
                )
            }
        }
    }
}

@Composable
private fun QuotaMetersRow(dailyUsage: Float, weeklyUsage: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Daily ${(dailyUsage * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(2.dp))
            LinearProgressIndicator(
                progress = { dailyUsage },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Weekly ${(weeklyUsage * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(2.dp))
            LinearProgressIndicator(
                progress = { weeklyUsage },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MockStepCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun MockDiffBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1E1E), RoundedCornerShape(6.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = "- <h1>Welcome</h1>",
            color = Color(0xFFFF8A80),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "+ <h1>Bhola Portfolio</h1>",
            color = Color(0xFFA5D6A7),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "+ <p>Built with Bhola Agent</p>",
            color = Color(0xFFA5D6A7),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun KoryuuWarningDialog(
    muteToday: Boolean,
    onToggleMute: (Boolean) -> Unit,
    onStaySafe: () -> Unit,
    onSwitchAnyway: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onStaySafe,
        title = { Text("🐉 Koryuu Burn Warning") },
        text = {
            Column {
                Text(
                    "Pro burns quota 3x faster than Flash. Use it for complex refactors, or stay on Flash for everyday edits.",
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onToggleMute(!muteToday) },
                ) {
                    Checkbox(
                        checked = muteToday,
                        onCheckedChange = onToggleMute,
                    )
                    Text("Mute this warning for today")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSwitchAnyway) {
                Text("Switch Anyway")
            }
        },
        dismissButton = {
            Button(onClick = onStaySafe) {
                Text("Stay on Safe Model")
            }
        },
    )
}

@Composable
private fun AccountQuotaScreen(
    currentTier: QuotaTier,
    dailyUsage: Float,
    weeklyUsage: Float,
    onSelectTier: (QuotaTier) -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Account & Quota",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            QuotaMetersRow(dailyUsage = dailyUsage, weeklyUsage = weeklyUsage)
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(QuotaTier.entries.size) { index ->
                val tier = QuotaTier.entries[index]
                val isCurrent = tier == currentTier
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tier.title} · ${tier.priceBdt}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = tier.description,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (isCurrent) {
                            OutlinedButton(onClick = {}, enabled = false) {
                                Text("Current")
                            }
                        } else {
                            Button(onClick = { onSelectTier(tier) }) {
                                Text("Unlock")
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
