package com.buildfleet.presentation.booking

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfBookingCard
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfEmptyState
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

private val trackingSteps = listOf(
    "Booking confirmed",
    "Vehicle dispatched",
    "Vehicle on the way",
    "Vehicle arrived",
    "Rental started",
    "Rental completed"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerBookingsScreen(
    bookings: List<Booking>,
    onCancelBooking: (String) -> Unit,
    onAdvanceTracking: (Booking) -> Unit,
    onExploreClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeBooking by remember { mutableStateOf<Booking?>(null) }

    val filtered = remember(bookings, selectedTab) {
        when (selectedTab) {
            0 -> bookings.filter { it.status != BookingStatus.COMPLETED && it.status != BookingStatus.CANCELLED }
            1 -> bookings.filter { it.status == BookingStatus.COMPLETED }
            else -> bookings.filter { it.status == BookingStatus.CANCELLED }
        }
    }

    // Keep sheet in sync with latest Room emission
    val sheetBooking = activeBooking?.let { selected -> bookings.firstOrNull { it.id == selected.id } ?: selected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("My Bookings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
            Text("Track active rentals and review history", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = WarmOffWhite,
            contentColor = DeepCharcoal
        ) {
            listOf("Active", "Completed", "Cancelled").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        if (filtered.isEmpty()) {
            BfEmptyState(
                title = "No bookings here",
                subtitle = "Book verified heavy equipment in minutes to track it here.",
                actionLabel = "Explore Equipment",
                onAction = onExploreClick
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { booking ->
                    BfBookingCard(booking = booking, onClick = { activeBooking = booking })
                }
            }
        }
    }

    sheetBooking?.let { booking ->
        ModalBottomSheet(
            onDismissRequest = { activeBooking = null },
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${booking.id} · ${booking.equipmentName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                Text("${booking.worksiteAddress} · ${formatInr(booking.totalAmountInr)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                BfDemoBanner("Simulated tracking status — live GPS activates with fleet telemetry.")
                HorizontalDivider(color = SoftBorder)
                trackingSteps.forEachIndexed { idx, label ->
                    val stepNum = idx + 1
                    val completed = booking.status != BookingStatus.CANCELLED && stepNum <= booking.trackingStep
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        completed -> SuccessGreen
                                        stepNum == booking.trackingStep + 1 && booking.status != BookingStatus.CANCELLED -> ConstructionYellow
                                        else -> SoftBorder
                                    }
                                )
                        ) {
                            if (completed) {
                                Icon(Icons.Default.Check, null, tint = PureWhite, modifier = Modifier.size(15.dp))
                            } else {
                                Text("$stepNum", style = MaterialTheme.typography.labelSmall, color = DeepCharcoal, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (completed) TextPrimary else TextSecondary
                        )
                    }
                }
                if (booking.status != BookingStatus.COMPLETED && booking.status != BookingStatus.CANCELLED) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        BfSecondaryButton(
                            text = "Cancel",
                            onClick = {
                                onCancelBooking(booking.id)
                                activeBooking = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        BfPrimaryButton(
                            text = "Next Step (Demo)",
                            onClick = { onAdvanceTracking(booking) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
    }
}
