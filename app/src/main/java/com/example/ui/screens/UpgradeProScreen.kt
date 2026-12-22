package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.auth.findActivity
import com.example.data.billing.BillingStatus
import com.example.data.billing.ProPlanOption
import com.example.ui.theme.FreeGreen
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueBg
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ProGold
import com.example.ui.theme.ProGoldBg

@Composable
fun UpgradeProScreen(
    isPro: Boolean,
    plans: List<ProPlanOption>,
    billingStatus: BillingStatus,
    onPurchase: (android.app.Activity, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedProductId by remember(plans) {
        mutableStateOf(plans.getOrNull(1)?.productId ?: plans.firstOrNull()?.productId.orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Pyrexia Pro", style = MaterialTheme.typography.titleMedium)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0B4549), Color(0xFF0E5A5E), Color(0xFF155E75))
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ProGoldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ProGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isPro) "Pyrexia Pro is Active" else "Unlock Full Exam Mastery",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Built for serious NORCET (AIIMS), RRB, ESIC, DSSSB & CHO Nursing Officer aspirants.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("What's included in PRO", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        BenefitRow("All AIIMS NORCET & RRB Rank-Booster Mock Tests")
                        BenefitRow("Every PRO clinical note (AMTSL/PPH, ECG, NMS/Lithium)")
                        BenefitRow("Complete video lecture library across all 7 subjects")
                        BenefitRow("All PRO high-yield flashcards & antidote decks")
                        BenefitRow("Cross-device cloud progress sync + Room weakness heatmap")
                    }
                }
            }

            items(plans, key = { it.productId }) { plan ->
                val selected = selectedProductId == plan.productId
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedProductId = plan.productId }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(plan.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (plan.badge != null) {
                                    Surface(shape = RoundedCornerShape(999.dp), color = ProGoldBg) {
                                        Text(
                                            text = plan.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ProGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "SKU: ${plan.productId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = plan.formattedPrice ?: plan.referencePrice,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = plan.billingCycle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Honest Google Play Billing connection status
            val statusMessage = when (billingStatus) {
                is BillingStatus.Unavailable -> billingStatus.reason
                is BillingStatus.Error -> billingStatus.message
                is BillingStatus.PurchaseActive -> "Active Google Play entitlement found: ${billingStatus.productId}. Verify server-side to sync PRO status."
                BillingStatus.Connecting -> "Connecting to Google Play Billing..."
                else -> null
            }
            if (statusMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InfoBlueBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = Color(0xFF0C4A6E))
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val activity = context.findActivity()
                        if (activity != null && selectedProductId.isNotBlank()) {
                            onPurchase(activity, selectedProductId)
                        }
                    },
                    enabled = !isPro && selectedProductId.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upgrade_subscribe_button")
                ) {
                    Text(if (isPro) "Already Subscribed" else "Continue with Google Play")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRestorePurchases,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Restore Purchases")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FreeGreen, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
