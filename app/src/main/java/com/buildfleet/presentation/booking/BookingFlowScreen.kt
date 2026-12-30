package com.buildfleet.presentation.booking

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfLoadingState
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfTextField
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.PaymentMethod
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.SuccessGreenBg
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun BookingFlowScreen(
    state: BookingFlowUiState,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onDaysChange: (Int) -> Unit,
    onAddressChange: (String) -> Unit,
    onOperatorToggle: (Boolean) -> Unit,
    onInstructionsChange: (String) -> Unit,
    onPaymentMethodSelect: (PaymentMethod) -> Unit,
    onNextStep: () -> Unit,
    onPrevStep: () -> Unit,
    onConfirmPayment: () -> Unit,
    onViewBookings: () -> Unit,
    onBack: () -> Unit
) {
    val eq = state.equipment
    val stepTitle = when (state.step) {
        1 -> "Booking Details"
        2 -> "Review Estimate"
        3 -> "Payment (Demo)"
        else -> "Booking Confirmed"
    }

    Scaffold(
        containerColor = WarmOffWhite,
        topBar = {
            BfTopBar(
                title = stepTitle,
                onBack = if (state.step == 4) onViewBookings else if (state.step > 1) onPrevStep else onBack
            )
        },
        bottomBar = {
            if (eq != null && state.step in 1..3) {
                Surface(color = PureWhite, shadowElevation = 8.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Estimated Total", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                formatInr(state.breakdown.totalInr),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DeepCharcoal
                            )
                        }
                        if (state.step < 3) {
                            BfPrimaryButton(
                                text = if (state.step == 1) "Review Booking" else "Proceed to Payment",
                                onClick = onNextStep
                            )
                        } else {
                            BfPrimaryButton(
                                text = "Pay ${formatInr(state.breakdown.totalInr)}",
                                loading = state.isSubmitting,
                                onClick = onConfirmPayment
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (eq == null) {
            BfLoadingState(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Details", "Review", "Pay", "Done").forEachIndexed { idx, label ->
                    val stepNum = idx + 1
                    val active = stepNum <= state.step
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (active) ConstructionYellow else SoftBorder)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (stepNum == state.step) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) DeepCharcoal else TextSecondary
                        )
                    }
                }
            }

            when (state.step) {
                1 -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(eq.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Text("${eq.ownerName} · ${eq.location} · ${formatInr(eq.dailyRateInr)}/day", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            HorizontalDivider(color = SoftBorder)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BfDropdownField(
                                    label = "Start Date",
                                    selectedValue = state.startDate,
                                    options = listOf("30 Dec 2026", "02 Jan 2027", "05 Jan 2027", "10 Jan 2027"),
                                    onOptionSelected = onStartDateChange,
                                    modifier = Modifier.weight(1f)
                                )
                                BfDropdownField(
                                    label = "End Date",
                                    selectedValue = state.endDate,
                                    options = listOf("31 Dec 2026", "04 Jan 2027", "08 Jan 2027", "14 Jan 2027"),
                                    onOptionSelected = onEndDateChange,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text("Rental Duration: ${state.days} day(s)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Slider(
                                value = state.days.toFloat(),
                                onValueChange = { onDaysChange(it.toInt()) },
                                valueRange = 1f..15f,
                                colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                            )
                            BfTextField(
                                value = state.worksiteAddress,
                                onValueChange = onAddressChange,
                                label = "Worksite Address",
                                placeholder = "Plot / Gate / Landmark",
                                error = state.addressError
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Include Certified Operator", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        if (eq.operatorAvailable) "+${formatInr(eq.operatorChargePerDayInr)}/day" else "Operator unavailable for this listing",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Switch(
                                    checked = state.includeOperator,
                                    onCheckedChange = onOperatorToggle,
                                    enabled = eq.operatorAvailable
                                )
                            }
                            BfTextField(
                                value = state.instructions,
                                onValueChange = onInstructionsChange,
                                label = "Additional Instructions (Optional)",
                                placeholder = "Gate timing, supervisor phone, soil type...",
                                singleLine = false,
                                minLines = 2
                            )
                        }
                    }
                    PriceSummaryCard(state)
                }

                2 -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Booking Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            SummaryRow("Vehicle", eq.name)
                            SummaryRow("Owner", eq.ownerName)
                            SummaryRow("Dates", "${state.startDate} – ${state.endDate} (${state.days}d)")
                            SummaryRow("Worksite", state.worksiteAddress)
                            SummaryRow("Operator", if (state.includeOperator) "Included" else "Self-operated")
                        }
                    }
                    PriceSummaryCard(state)
                    Surface(shape = RoundedCornerShape(14.dp), color = ConstructionYellowSoft, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Cancellation Policy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Spacer(Modifier.height(4.dp))
                            Text("Free cancellation up to 12 hours before dispatch. Simulated demo booking incurs no real charge.", style = MaterialTheme.typography.bodySmall, color = DeepCharcoal)
                        }
                    }
                }

                3 -> {
                    BfDemoBanner("Simulated payment mode — no real bank, UPI, or card credentials are collected.")
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Select Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            PaymentMethod.entries.forEach { method ->
                                val icon = when (method) {
                                    PaymentMethod.UPI -> Icons.Default.QrCode2
                                    PaymentMethod.DEBIT_CARD, PaymentMethod.CREDIT_CARD -> Icons.Default.CreditCard
                                    PaymentMethod.NET_BANKING -> Icons.Default.AccountBalance
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (state.paymentMethod == method) ConstructionYellowSoft else WarmOffWhite,
                                    border = BorderStroke(1.dp, if (state.paymentMethod == method) ConstructionYellow else SoftBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPaymentMethodSelect(method) }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = state.paymentMethod == method, onClick = { onPaymentMethodSelect(method) })
                                        Icon(icon, null, tint = DeepCharcoal, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(method.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    PriceSummaryCard(state)
                }

                4 -> {
                    val booking = state.confirmedBooking
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(SuccessGreenBg)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Booking Confirmed!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Your reservation has been saved to the BuildFleet database and sent to the owner.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        if (booking != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, SoftBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SummaryRow("Booking ID", booking.id)
                                    SummaryRow("Vehicle", booking.equipmentName)
                                    SummaryRow("Dates", "${booking.startDate} – ${booking.endDate}")
                                    SummaryRow("Payment", "${booking.paymentMethod.label} (Demo)")
                                    SummaryRow("Status", booking.status.label)
                                    HorizontalDivider(color = SoftBorder)
                                    SummaryRow("Total Paid", formatInr(booking.totalAmountInr), bold = true)
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        BfPrimaryButton(
                            text = "Track Booking",
                            onClick = onViewBookings,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        BfSecondaryButton(
                            text = "Back to Home",
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceSummaryCard(state: BookingFlowUiState) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Price Breakdown", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
            SummaryRow("Equipment Rental (${state.days}d)", formatInr(state.breakdown.baseRentalInr))
            if (state.breakdown.operatorChargeInr > 0) {
                SummaryRow("Operator Charges", formatInr(state.breakdown.operatorChargeInr))
            }
            SummaryRow("Delivery & Mobilization", formatInr(state.breakdown.deliveryChargeInr))
            SummaryRow("Estimated GST (18%)", formatInr(state.breakdown.taxInr))
            HorizontalDivider(color = SoftBorder)
            SummaryRow("Total Amount", formatInr(state.breakdown.totalInr), bold = true)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(
            value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = DeepCharcoal
        )
    }
}
