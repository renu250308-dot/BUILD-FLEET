package com.buildfleet.presentation.fleet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfTextField
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.ErrorRed
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun AddVehicleScreen(
    state: VehicleFormState,
    onCategoryChange: (EquipmentCategory) -> Unit,
    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onRegChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onOperatorToggle: (Boolean) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddPhoto: () -> Unit,
    onRemovePhoto: (Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onPublish: () -> Unit,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(state.savedSuccess) {
        if (state.savedSuccess) onSaved()
    }

    Scaffold(
        containerColor = WarmOffWhite,
        topBar = {
            BfTopBar(
                title = if (state.editingId == null) "Add Vehicle" else "Edit Vehicle",
                onBack = if (state.step > 1) onPrev else onBack
            )
        },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.step > 1) {
                        BfSecondaryButton("Back", onPrev, modifier = Modifier.weight(1f))
                    }
                    BfPrimaryButton(
                        text = when (state.step) {
                            1 -> "Next: Specifications"
                            2 -> "Next: Review"
                            else -> if (state.editingId == null) "Publish Vehicle" else "Save Changes"
                        },
                        onClick = if (state.step < 3) onNext else onPublish,
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Progress bars
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Basic Info", "Specs & Photos", "Review").forEachIndexed { idx, lbl ->
                    val active = idx + 1 <= state.step
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (active) ConstructionYellow else SoftBorder)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) DeepCharcoal else TextSecondary)
                    }
                }
            }

            if (state.errorMessage != null) {
                Text(state.errorMessage, color = ErrorRed, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }

            when (state.step) {
                1 -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BfDropdownField(
                                label = "Vehicle Category",
                                selectedValue = state.category.displayName,
                                options = EquipmentCategory.entries.map { it.displayName },
                                onOptionSelected = { picked ->
                                    EquipmentCategory.entries.firstOrNull { it.displayName == picked }?.let(onCategoryChange)
                                }
                            )
                            BfTextField(state.brand, onBrandChange, "Brand", placeholder = "JCB, Caterpillar, Tata")
                            BfTextField(state.model, onModelChange, "Model", placeholder = "3DX EcoXcellence")
                            BfTextField(state.name, onNameChange, "Display Name", placeholder = "JCB 3DX Backhoe Loader")
                            BfTextField(state.year, onYearChange, "Manufacturing Year", placeholder = "2024", keyboardType = KeyboardType.Number)
                            BfTextField(state.registrationNumber, onRegChange, "Registration Number", placeholder = "TN-21-BX-4520")
                            BfDropdownField(
                                label = "Operating Location",
                                selectedValue = state.location,
                                options = BuildFleetLocations,
                                onOptionSelected = onLocationChange
                            )
                        }
                    }
                }
                2 -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            BfTextField(state.operatingWeight, onWeightChange, "Operating Weight", placeholder = "7.46 Tonnes")
                            BfTextField(state.bucketCapacity, onCapacityChange, "Bucket / Load Capacity", placeholder = "1.1 m³ Loader")
                            BfTextField(state.dailyRate, onRateChange, "Daily Rental Price (₹)", placeholder = "4800", keyboardType = KeyboardType.Number)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Operator Available", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Switch(checked = state.operatorAvailable, onCheckedChange = onOperatorToggle)
                            }
                            BfTextField(
                                value = state.description,
                                onValueChange = onDescriptionChange,
                                label = "Vehicle Description",
                                placeholder = "Condition, ideal project types, attachments...",
                                singleLine = false,
                                minLines = 3
                            )
                            Text("Vehicle Photos (${state.photoLabels.size}/5 — Demo Upload)", style = MaterialTheme.typography.titleSmall)
                            state.photoLabels.forEachIndexed { idx, lbl ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(lbl, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (state.photoLabels.size > 1) {
                                        IconButton(onClick = { onRemovePhoto(idx) }) {
                                            Icon(Icons.Default.Close, "Remove photo", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                            if (state.photoLabels.size < 5) {
                                BfSecondaryButton(
                                    text = "Add Photo Slot (${state.photoLabels.size}/5)",
                                    icon = Icons.Default.AddPhotoAlternate,
                                    onClick = onAddPhoto,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                else -> {
                    Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Listing Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Text(state.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${state.category.displayName} · ${state.brand} ${state.model} (${state.year})", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("Reg: ${state.registrationNumber} · ${state.location}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("Weight: ${state.operatingWeight} · Capacity: ${state.bucketCapacity}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("Rate: ${formatInr(state.dailyRate.toIntOrNull() ?: 0)}/day · Operator: ${if (state.operatorAvailable) "Yes" else "No"}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                            Text("Photos attached: ${state.photoLabels.size}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
