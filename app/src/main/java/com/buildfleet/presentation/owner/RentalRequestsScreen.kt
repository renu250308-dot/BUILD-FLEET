package com.buildfleet.presentation.owner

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfEmptyState
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.data.model.RentalRequest
import com.buildfleet.data.model.RequestStatus
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.ErrorRed
import com.buildfleet.theme.ErrorRedBg
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.SuccessGreenBg
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalRequestsScreen(
    state: RentalRequestsUiState,
    onAccept: (RentalRequest) -> Unit,
    onDecline: (RentalRequest) -> Unit,
    onDismissFeedback: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var detailRequest by remember { mutableStateOf<RentalRequest?>(null) }

    val filtered = remember(state.requests, selectedTab) {
        val status = when (selectedTab) {
            0 -> RequestStatus.NEW
            1 -> RequestStatus.ACCEPTED
            else -> RequestStatus.DECLINED
        }
        state.requests.filter { it.status == status }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Rental Requests", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
            Text("Accept or decline incoming job requests", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        if (state.feedbackMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (state.isError) ErrorRedBg else SuccessGreenBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.feedbackMessage,
                        color = if (state.isError) ErrorRed else SuccessGreen,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissFeedback) {
                        Text("OK", color = DeepCharcoal)
                    }
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab, containerColor = WarmOffWhite, contentColor = DeepCharcoal) {
            listOf("New", "Accepted", "Declined").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        if (filtered.isEmpty()) {
            BfEmptyState(
                title = "No requests here",
                subtitle = "Incoming rental requests from nearby contractors will appear here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { req ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${req.id} · ${req.customerName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                val tone = when (req.status) {
                                    RequestStatus.NEW -> BadgeTone.GOLD
                                    RequestStatus.ACCEPTED -> BadgeTone.SUCCESS
                                    RequestStatus.DECLINED -> BadgeTone.ERROR
                                }
                                BfStatusBadge(req.status.label, tone)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(req.equipmentName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DeepCharcoal)
                            Text("Worksite: ${req.worksite}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("${req.startDate} – ${req.endDate} (${req.days}d) · Operator: ${if (req.operatorRequired) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Est. ${formatInr(req.estimatedEarningsInr)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                TextButton(onClick = { detailRequest = req }) {
                                    Text("View Details", color = DeepCharcoal)
                                }
                            }
                            if (req.status == RequestStatus.NEW) {
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    BfSecondaryButton("Decline", { onDecline(req) }, modifier = Modifier.weight(1f))
                                    BfPrimaryButton("Accept", { onAccept(req) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detailRequest?.let { req ->
        ModalBottomSheet(onDismissRequest = { detailRequest = null }, containerColor = PureWhite) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${req.id} Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                Text("Customer: ${req.customerName}", style = MaterialTheme.typography.bodyMedium)
                Text("Vehicle: ${req.equipmentName}", style = MaterialTheme.typography.bodyMedium)
                Text("Worksite: ${req.worksite}", style = MaterialTheme.typography.bodyMedium)
                Text("Dates: ${req.startDate} – ${req.endDate} (${req.days} days)", style = MaterialTheme.typography.bodyMedium)
                Text("Estimated Earnings: ${formatInr(req.estimatedEarningsInr)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Operator Required: ${if (req.operatorRequired) "Yes" else "No"}", style = MaterialTheme.typography.bodyMedium)
                if (req.notes.isNotBlank()) {
                    Text("Notes: ${req.notes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.height(14.dp))
                BfPrimaryButton("Close", { detailRequest = null }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
