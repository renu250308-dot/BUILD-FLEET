package com.buildfleet.presentation.equipment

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfEmptyState
import com.buildfleet.components.BfEquipmentCard
import com.buildfleet.components.BfFilterChip
import com.buildfleet.components.BfLoadingState
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSearchBar
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.SortOption
import com.buildfleet.data.model.formatInr
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreEquipmentScreen(
    state: ExploreEquipmentUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (EquipmentCategory?) -> Unit,
    onLocationChange: (String) -> Unit,
    onMaxBudgetChange: (Int) -> Unit,
    onMaxDistanceChange: (Double) -> Unit,
    onRentalDaysChange: (Int) -> Unit,
    onToggleOperatorOnly: () -> Unit,
    onToggleAvailableOnly: () -> Unit,
    onSortSelected: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onEquipmentClick: (String) -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Explore Equipment",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal
                )
                Text(
                    "${state.results.size} of ${state.totalCount} machines match",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onOpenAiAssistant) {
                Icon(Icons.Default.SmartToy, contentDescription = "AI Assistant", tint = DeepCharcoal)
            }
        }

        BfSearchBar(
            query = state.filter.query,
            onQueryChange = onQueryChange,
            trailingContent = {
                if (state.filter.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))

        // Filter & Sort action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BfFilterChip(
                label = "Filters",
                selected = state.filter.operatorOnly || state.filter.availableOnly || state.filter.selectedLocation != "All Locations" || state.filter.maxDailyBudget < 25000,
                onClick = { showFilterSheet = true }
            )
            Surface(onClick = { showFilterSheet = true }, color = WarmOffWhite) {
                Icon(Icons.Default.FilterList, "Open filters", tint = DeepCharcoal)
            }
            Spacer(Modifier.weight(1f))
            androidx.compose.foundation.layout.Box {
                TextButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.SwapVert, contentDescription = null, tint = DeepCharcoal)
                    Spacer(Modifier.width(4.dp))
                    Text(state.filter.sortOption.label, color = DeepCharcoal, fontWeight = FontWeight.SemiBold)
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                onSortSelected(option)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Category filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                BfFilterChip(
                    label = "All",
                    selected = state.filter.selectedCategory == null,
                    onClick = { onCategorySelected(null) }
                )
            }
            items(EquipmentCategory.entries, key = { it.name }) { category ->
                BfFilterChip(
                    label = category.shortName,
                    selected = state.filter.selectedCategory == category,
                    onClick = { onCategorySelected(category) }
                )
            }
        }

        if (state.isLoading) {
            BfLoadingState()
        } else if (state.results.isEmpty()) {
            BfEmptyState(
                title = "No matching equipment",
                subtitle = "Try expanding your budget, distance, or category filters.",
                actionLabel = "Reset Filters",
                onAction = onResetFilters
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.results, key = { it.id }) { equipment ->
                    BfEquipmentCard(
                        equipment = equipment,
                        onClick = { onEquipmentClick(equipment.id) }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text("Filter Equipment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                Spacer(Modifier.height(14.dp))

                BfDropdownField(
                    label = "Location",
                    selectedValue = state.filter.selectedLocation,
                    options = listOf("All Locations") + BuildFleetLocations,
                    onOptionSelected = onLocationChange
                )
                Spacer(Modifier.height(16.dp))

                Text(
                    "Max Daily Budget: ${formatInr(state.filter.maxDailyBudget)}/day",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Slider(
                    value = state.filter.maxDailyBudget.toFloat(),
                    onValueChange = { onMaxBudgetChange(it.toInt()) },
                    valueRange = 2000f..25000f,
                    colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                )
                Spacer(Modifier.height(8.dp))

                Text(
                    "Max Distance: ${state.filter.maxDistanceKm.toInt()} km",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Slider(
                    value = state.filter.maxDistanceKm.toFloat(),
                    onValueChange = { onMaxDistanceChange(it.toDouble()) },
                    valueRange = 5f..60f,
                    colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                )
                Spacer(Modifier.height(8.dp))

                Text(
                    "Planned Rental Duration: ${state.filter.rentalDays} day(s)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Slider(
                    value = state.filter.rentalDays.toFloat(),
                    onValueChange = { onRentalDaysChange(it.toInt()) },
                    valueRange = 1f..15f,
                    colors = SliderDefaults.colors(thumbColor = DeepCharcoal, activeTrackColor = ConstructionYellow)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.filter.operatorOnly, onCheckedChange = { onToggleOperatorOnly() })
                    Text("Operator included only", style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.filter.availableOnly, onCheckedChange = { onToggleAvailableOnly() })
                    Text("Available now only", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    BfSecondaryButton(
                        text = "Reset",
                        onClick = { onResetFilters() },
                        modifier = Modifier.weight(1f)
                    )
                    BfPrimaryButton(
                        text = "Apply (${state.results.size})",
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
