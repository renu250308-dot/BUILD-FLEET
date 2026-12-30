package com.buildfleet.presentation.equipment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfErrorState
import com.buildfleet.components.BfLoadingState
import com.buildfleet.components.BfOwnerCard
import com.buildfleet.components.BfPriceDisplay
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfRatingPill
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.BfTopBar
import com.buildfleet.components.BfVerifiedBadge
import com.buildfleet.components.availabilityTone
import com.buildfleet.components.resolveEquipmentDrawable
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.SuccessGreen
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun EquipmentDetailsScreen(
    state: EquipmentDetailsUiState,
    onBack: () -> Unit,
    onBookClick: (String) -> Unit
) {
    Scaffold(
        containerColor = WarmOffWhite,
        topBar = { BfTopBar(title = "Equipment Details", onBack = onBack) },
        bottomBar = {
            state.equipment?.let { eq ->
                Surface(
                    color = PureWhite,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Rate", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            BfPriceDisplay(amountInr = eq.dailyRateInr, suffix = "/day", large = true)
                        }
                        BfPrimaryButton(
                            text = if (eq.availability == EquipmentAvailability.AVAILABLE) "Book Vehicle" else "Request Quote",
                            onClick = { onBookClick(eq.id) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        when {
            state.isLoading -> BfLoadingState(modifier = Modifier.padding(padding))
            state.error != null || state.equipment == null -> BfErrorState(
                message = state.error ?: "Unable to load vehicle details",
                modifier = Modifier.padding(padding)
            )
            else -> {
                val eq = state.equipment
                val galleryKeys = eq.imageKeys.ifEmpty { listOf(eq.category.shortName.lowercase()) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Photo carousel
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(galleryKeys) { key ->
                                Image(
                                    painter = painterResource(resolveEquipmentDrawable(key, eq.category)),
                                    contentDescription = eq.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(320.dp)
                                        .height(216.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                )
                            }
                        }
                    }

                    // Header info
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                BfStatusBadge(eq.availability.label, availabilityTone(eq.availability))
                                BfStatusBadge(eq.category.displayName, com.buildfleet.components.BadgeTone.GOLD)
                                if (eq.ownerVerified) BfVerifiedBadge()
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(eq.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Spacer(Modifier.height(4.dp))
                            Text("${eq.brand} · ${eq.model} · ${eq.manufacturingYear}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BfRatingPill(rating = eq.rating, reviewCount = eq.reviewCount)
                                Spacer(Modifier.width(16.dp))
                                Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${eq.location} (${String.format("%.1f", eq.distanceKm)} km away)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    // Specs grid
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text("Key Specifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                SpecTile(Icons.Default.Scale, "Operating Weight", eq.operatingWeight, Modifier.weight(1f))
                                SpecTile(Icons.Default.Settings, "Capacity / Reach", eq.bucketCapacity, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                SpecTile(
                                    Icons.Default.Engineering,
                                    "Operator",
                                    if (eq.operatorAvailable) "Available (+${formatInr(eq.operatorChargePerDayInr)}/d)" else "Self-operated",
                                    Modifier.weight(1f)
                                )
                                SpecTile(Icons.Default.CheckCircle, "Reg. No.", eq.registrationNumber, Modifier.weight(1f))
                            }
                        }
                    }

                    // Description
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("About This Vehicle", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                Spacer(Modifier.height(6.dp))
                                Text(eq.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }

                    // Owner card
                    state.owner?.let { owner ->
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("Verified Owner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                Spacer(Modifier.height(8.dp))
                                BfOwnerCard(owner = owner)
                            }
                        }
                    }

                    // Rental conditions
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Rental Conditions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                                Spacer(Modifier.height(8.dp))
                                eq.conditions.forEach { cond ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(cond, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // Reviews
                    if (state.reviews.isNotEmpty()) {
                        item {
                            Text(
                                "Customer Reviews",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepCharcoal,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        items(state.reviews, key = { it.id }) { rev ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, SoftBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(rev.author, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        BfRatingPill(rating = rev.rating.toDouble())
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(rev.dateLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = DeepCharcoal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 2)
        }
    }
}
