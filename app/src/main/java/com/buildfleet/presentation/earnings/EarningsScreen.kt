package com.buildfleet.presentation.earnings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfBarChart
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfFilterChip
import com.buildfleet.components.BfMetricCard
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.data.model.EarningsTimeFilter
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite
import com.buildfleet.theme.WarningOrange

@Composable
fun EarningsScreen(
    state: EarningsUiState,
    onFilterChange: (EarningsTimeFilter) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Earnings & Payouts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                Text("Total Lifetime Revenue: ${formatInr(state.totalEarningsInr)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        item { BfDemoBanner("Demo payout ledger — connect payment gateway & Firestore for live settlements.") }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EarningsTimeFilter.entries.forEach { f ->
                    BfFilterChip(
                        label = f.label,
                        selected = state.filter == f,
                        onClick = { onFilterChange(f) }
                    )
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(18.dp), color = DeepCharcoal, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(state.filter.label, style = MaterialTheme.typography.labelMedium, color = PureWhite.copy(alpha = 0.72f))
                    Spacer(Modifier.height(6.dp))
                    Text(formatInr(state.monthlyEarningsInr), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = ConstructionYellow)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                BfMetricCard("Completed Payouts", formatInr(state.completedPayoutsInr), Icons.Default.CheckCircle, SuccessGreen, modifier = Modifier.weight(1f))
                BfMetricCard("Pending Dues", formatInr(state.pendingPaymentsInr), Icons.Default.Schedule, WarningOrange, modifier = Modifier.weight(1f))
            }
        }

        item {
            Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.Icon(Icons.Default.AccountBalanceWallet, null, tint = DeepCharcoal)
                        Text("Revenue Chart (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                    }
                    Spacer(Modifier.height(10.dp))
                    BfBarChart(labels = state.chartLabels, values = state.chartValues, highlightIndex = 3)
                }
            }
        }

        item {
            Text("Rental History (${state.records.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
        }

        items(state.records, key = { it.id }) { record ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${record.bookingRef} · ${record.customerName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("${record.equipmentName} · ${record.dateLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatInr(record.amountInr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(Modifier.height(4.dp))
                        BfStatusBadge(if (record.isPaid) "Paid" else "Pending", if (record.isPaid) BadgeTone.SUCCESS else BadgeTone.WARNING)
                    }
                }
            }
        }
    }
}
