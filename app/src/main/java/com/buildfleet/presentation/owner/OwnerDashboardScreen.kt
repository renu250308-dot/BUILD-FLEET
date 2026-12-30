package com.buildfleet.presentation.owner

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfBarChart
import com.buildfleet.components.BfLoadingState
import com.buildfleet.components.BfMetricCard
import com.buildfleet.components.BfSectionHeader
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.InfoBlue
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun OwnerDashboardScreen(
    state: OwnerDashboardUiState,
    onAddVehicle: () -> Unit,
    onManageFleet: () -> Unit,
    onViewRequests: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenSmartPricing: () -> Unit,
    onOpenDemandPrediction: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit
) {
    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(WarmOffWhite), contentAlignment = Alignment.Center) {
            BfLoadingState()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Owner Workspace", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(state.businessName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(PureWhite)
                    ) {
                        BadgedBox(
                            badge = {
                                if (state.unreadNotifications > 0) {
                                    Badge(containerColor = ConstructionYellow, contentColor = DeepCharcoal) {
                                        Text("${state.unreadNotifications}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, "Notifications", tint = DeepCharcoal)
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.size(42.dp).clip(CircleShape).background(DeepCharcoal)
                    ) {
                        Icon(Icons.Default.Person, "Profile", tint = ConstructionYellow)
                    }
                }
            }
        }

        // Earnings hero card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepCharcoal,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenEarnings)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("This Month's Earnings (Demo)", style = MaterialTheme.typography.labelMedium, color = PureWhite.copy(alpha = 0.72f))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        formatInr(state.monthlyEarningsInr),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = ConstructionYellow
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("${state.todaysRentals} today's rentals", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                        Text("· ${state.newRequests} new request(s)", style = MaterialTheme.typography.bodySmall, color = ConstructionYellow)
                    }
                }
            }
        }

        // KPI grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BfMetricCard("Total Vehicles", "${state.totalVehicles}", Icons.Default.LocalShipping, ConstructionYellow, onManageFleet, Modifier.weight(1f))
                    BfMetricCard("Available", "${state.availableVehicles}", Icons.Default.CheckCircle, SuccessGreen, onManageFleet, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BfMetricCard("On Rent", "${state.onRentVehicles}", Icons.Default.Schedule, InfoBlue, onOpenProgress, Modifier.weight(1f))
                    BfMetricCard("New Requests", "${state.newRequests}", Icons.Default.Assignment, ConstructionYellow, onViewRequests, Modifier.weight(1f))
                }
            }
        }

        // Current job progress
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ConstructionYellowSoft,
                border = BorderStroke(1.dp, ConstructionYellow.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProgress)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WorkHistory, null, tint = DeepCharcoal, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Current Job Progress", style = MaterialTheme.typography.labelMedium, color = DeepCharcoal, fontWeight = FontWeight.Bold)
                        Text(state.activeJobSummary, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                    Text("Update", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                }
            }
        }

        // Quick actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BfSectionHeader(title = "Quick Actions")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("Add Vehicle", Icons.Default.AddCircle, onAddVehicle, Modifier.weight(1f))
                    QuickActionTile("Manage Fleet", Icons.Default.LocalShipping, onManageFleet, Modifier.weight(1f))
                    QuickActionTile("Requests", Icons.Default.Assignment, onViewRequests, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile("Work Progress", Icons.Default.WorkHistory, onOpenProgress, Modifier.weight(1f))
                    QuickActionTile("Smart Pricing", Icons.Default.PriceChange, onOpenSmartPricing, Modifier.weight(1f))
                    QuickActionTile("Demand", Icons.AutoMirrored.Filled.TrendingUp, onOpenDemandPrediction, Modifier.weight(1f))
                }
            }
        }

        // Revenue chart
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BfSectionHeader(
                        title = "Monthly Revenue Trend",
                        actionLabel = "Details",
                        onActionClick = onOpenEarnings
                    )
                    Spacer(Modifier.height(10.dp))
                    BfBarChart(
                        labels = state.earningsChartLabels,
                        values = state.earningsChartValues,
                        highlightIndex = 3
                    )
                }
            }
        }

        // Earnings CTA row
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenEarnings)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalanceWallet, null, tint = DeepCharcoal)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("View Payouts & Revenue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Track completed settlements and pending dues", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(ConstructionYellowSoft)
            ) {
                Icon(icon, null, tint = DeepCharcoal, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = TextPrimary, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}
