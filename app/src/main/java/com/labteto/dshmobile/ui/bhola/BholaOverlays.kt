package com.labteto.dshmobile.ui.bhola

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.labteto.dshmobile.R
import kotlinx.coroutines.launch

@Composable
fun KoryuuBurnOverlay(
    pendingModel: ModelInfo,
    onStayOnFlash: () -> Unit,
    onSwitchAnyway: (muteToday: Boolean) -> Unit,
) {
    var muteToday by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
                border = BorderStroke(1.5.dp, BholaColors.Amber),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Koryuu Says: Wait!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BholaColors.TextPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = BholaColors.Amber.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, BholaColors.Amber),
                    ) {
                        Text(
                            text = "${pendingModel.costMultiplier}x Usage Burn",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = BholaColors.Amber,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "This model drains your Daily and Weekly quota ${pendingModel.costMultiplier}x faster.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BholaColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { muteToday = !muteToday },
                    ) {
                        Checkbox(
                            checked = muteToday,
                            onCheckedChange = { muteToday = it },
                            colors = CheckboxDefaults.colors(checkedColor = BholaColors.Amber),
                        )
                        Text(
                            text = "Don't warn again today",
                            style = MaterialTheme.typography.bodySmall,
                            color = BholaColors.TextMuted,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onSwitchAnyway(muteToday) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, BholaColors.Border),
                        ) {
                            Text("Switch Anyway", color = BholaColors.TextPrimary)
                        }
                        Button(
                            onClick = onStayOnFlash,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BholaColors.Cyan,
                                contentColor = BholaColors.Background,
                            ),
                        ) {
                            Text("Stay on Flash", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.koryuu_mascot),
                contentDescription = "Koryuu",
                modifier = Modifier
                    .size(84.dp)
                    .offset(y = (-4).dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BholaPlansSheet(
    currentTier: BholaPlanTier,
    onUnlockMockTier: (BholaPlanTier) -> Unit,
    onDismiss: () -> Unit,
) {
    val checkoutLauncher = remember { MockCheckoutLauncher() }
    val scope = rememberCoroutineScope()
    var lastCheckoutUrl by remember { mutableStateOf<String?>(null) }

    val paidTiers = remember {
        listOf(
            BholaPlanTier.Beta,
            BholaPlanTier.Plus,
            BholaPlanTier.Pro,
            BholaPlanTier.Premium,
            BholaPlanTier.Ultra,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BholaColors.Background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Bhola Code Plans",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BholaColors.TextPrimary,
            )
            Text(
                text = "Current plan: ${currentTier.title} (${currentTier.priceBdt})",
                style = MaterialTheme.typography.bodySmall,
                color = BholaColors.Cyan,
            )
            lastCheckoutUrl?.let { url ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Checkout stub ready: $url",
                    style = MaterialTheme.typography.labelSmall,
                    color = BholaColors.Amber,
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(paidTiers) { tier ->
                    val isCurrent = tier == currentTier
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BholaColors.Card),
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) BholaColors.Cyan else BholaColors.Border,
                        ),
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
                                        text = "${tier.title} — ${tier.priceBdt}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BholaColors.TextPrimary,
                                    )
                                    Text(
                                        text = tier.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BholaColors.TextMuted,
                                    )
                                }
                                if (isCurrent) {
                                    Text(
                                        text = "Active",
                                        color = BholaColors.Cyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val result = checkoutLauncher.startCheckout(tier)
                                            if (result is CheckoutResult.RedirectReady) {
                                                lastCheckoutUrl = result.url
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BholaColors.Cyan,
                                        contentColor = BholaColors.Background,
                                    ),
                                ) {
                                    Text("Buy Plan · bKash / Nagad")
                                }
                                OutlinedButton(
                                    onClick = { onUnlockMockTier(tier) },
                                    border = BorderStroke(1.dp, BholaColors.Border),
                                ) {
                                    Text("Dev: Mock Unlock", color = BholaColors.Amber)
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Close", color = BholaColors.TextMuted)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
