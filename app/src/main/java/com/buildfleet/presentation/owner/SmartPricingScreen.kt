package com.buildfleet.presentation.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.SmartPricingRecommendation
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun SmartPricingScreen(
    recommendations: List<SmartPricingRecommendation>,
    onApplyRate: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = WarmOffWhite,
        topBar = { BfTopBar(title = "Smart Pricing", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BfDemoBanner("Demo estimates — rates are calculated from deterministic local market benchmarks.")
            }
            items(recommendations, key = { it.equipmentId }) { rec ->
                val hasUpside = rec.suggestedRateInr > rec.currentRateInr
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rec.vehicleName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal, modifier = Modifier.weight(1f))
                            BfStatusBadge("+${rec.demandDeltaPercent}% Demand", BadgeTone.GOLD)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(shape = RoundedCornerShape(12.dp), color = WarmOffWhite, modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Current Rate", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text("${formatInr(rec.currentRateInr)}/day", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                }
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = ConstructionYellowSoft, modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Suggested Rate", style = MaterialTheme.typography.labelSmall, color = DeepCharcoal)
                                    Text("${formatInr(rec.suggestedRateInr)}/day", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                }
                            }
                        }
                        Text(
                            "Nearby market range: ${formatInr(rec.marketLowInr)} – ${formatInr(rec.marketHighInr)}/day (${rec.comparableCount} comparable listings)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(rec.explanation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        BfPrimaryButton(
                            text = if (hasUpside) "Apply ${formatInr(rec.suggestedRateInr)}/day" else "Rate Already Competitive",
                            enabled = hasUpside,
                            onClick = { onApplyRate(rec.equipmentId, rec.suggestedRateInr) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
