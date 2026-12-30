package com.buildfleet.presentation.fleet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfConfirmationDialog
import com.buildfleet.components.BfEmptyState
import com.buildfleet.components.BfPriceDisplay
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.availabilityTone
import com.buildfleet.components.resolveEquipmentDrawable
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.ErrorRed
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun FleetManagementScreen(
    fleet: List<Equipment>,
    onAddVehicle: () -> Unit,
    onEditVehicle: (String) -> Unit,
    onViewVehicle: (String) -> Unit,
    onUpdateAvailability: (String, EquipmentAvailability) -> Unit,
    onDeleteVehicle: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var deleteCandidate by remember { mutableStateOf<Equipment?>(null) }

    val filtered = remember(fleet, selectedTab) {
        when (selectedTab) {
            1 -> fleet.filter { it.availability == EquipmentAvailability.AVAILABLE }
            2 -> fleet.filter { it.availability == EquipmentAvailability.ON_RENT }
            3 -> fleet.filter { it.availability == EquipmentAvailability.MAINTENANCE }
            else -> fleet
        }
    }

    Scaffold(
        containerColor = WarmOffWhite,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddVehicle,
                containerColor = ConstructionYellow,
                contentColor = DeepCharcoal
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Vehicle")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmOffWhite)
                .statusBarsPadding()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("Fleet Management", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                Text("${fleet.size} registered vehicles", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = WarmOffWhite,
                contentColor = DeepCharcoal,
                edgePadding = 16.dp
            ) {
                listOf("All", "Available", "On Rent", "Maintenance").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                BfEmptyState(
                    title = "No vehicles in this tab",
                    subtitle = "Add a new construction vehicle or adjust status.",
                    actionLabel = "Add Vehicle",
                    onAction = onAddVehicle
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { eq ->
                        FleetVehicleCard(
                            equipment = eq,
                            onView = { onViewVehicle(eq.id) },
                            onEdit = { onEditVehicle(eq.id) },
                            onUpdateAvailability = { av -> onUpdateAvailability(eq.id, av) },
                            onDelete = { deleteCandidate = eq }
                        )
                    }
                }
            }
        }
    }

    deleteCandidate?.let { target ->
        BfConfirmationDialog(
            title = "Delete Listing?",
            message = "Remove ${target.name} (${target.id}) from your BuildFleet catalog?",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                onDeleteVehicle(target.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null }
        )
    }
}

@Composable
private fun FleetVehicleCard(
    equipment: Equipment,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onUpdateAvailability: (EquipmentAvailability) -> Unit,
    onDelete: () -> Unit
) {
    var showStatusMenu by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(resolveEquipmentDrawable(equipment.imageKeys.firstOrNull(), equipment.category)),
                    contentDescription = equipment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(equipment.id, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                        BfStatusBadge(equipment.availability.label, availabilityTone(equipment.availability))
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(equipment.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
                    Text("${equipment.location} · ${if (equipment.operatorAvailable) "Operator included" else "No operator"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    BfPriceDisplay(amountInr = equipment.dailyRateInr, suffix = "/day")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { showStatusMenu = true }) {
                        Text("Change Status", color = DeepCharcoal, fontWeight = FontWeight.SemiBold)
                    }
                    DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                        EquipmentAvailability.entries.forEach { av ->
                            DropdownMenuItem(
                                text = { Text(av.label) },
                                onClick = {
                                    onUpdateAvailability(av)
                                    showStatusMenu = false
                                }
                            )
                        }
                    }
                }
                Row {
                    IconButton(onClick = onView) { Icon(Icons.Default.Visibility, "View", tint = DeepCharcoal) }
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit", tint = DeepCharcoal) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, "Delete", tint = ErrorRed) }
                }
            }
        }
    }
}
