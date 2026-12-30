package com.buildfleet.presentation.customer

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfCategoryCard
import com.buildfleet.components.BfEquipmentCard
import com.buildfleet.components.BfLoadingState
import com.buildfleet.components.BfLocationSelector
import com.buildfleet.components.BfSearchBar
import com.buildfleet.components.BfSectionHeader
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun CustomerHomeScreen(
    state: CustomerHomeUiState,
    categories: List<EquipmentCategory>,
    onLocationSelected: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (EquipmentCategory) -> Unit,
    onEquipmentClick: (String) -> Unit,
    onOpenExplore: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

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
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: Greeting + Location + Notifications
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, ${state.userName}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoal
                    )
                    Spacer(Modifier.height(6.dp))
                    BfLocationSelector(
                        selectedLocation = state.selectedLocation,
                        locations = BuildFleetLocations,
                        onLocationSelected = onLocationSelected
                    )
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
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
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = DeepCharcoal)
                    }
                }
            }
        }

        // Search bar
        item {
            BfSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                trailingContent = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchSubmit(searchQuery) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Go", tint = DeepCharcoal)
                        }
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenExplore() }
            )
        }

        // Promotional AI Assistant banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepCharcoal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenAiAssistant)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = ConstructionYellow) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = DeepCharcoal, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "AI EQUIPMENT ASSISTANT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepCharcoal
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Not sure which machine fits your site?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Describe your job, budget & location for instant matches.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ConstructionYellow)
                    ) {
                        Icon(Icons.Default.SmartToy, "AI Assistant", tint = DeepCharcoal, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        // Promotional offer strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ConstructionYellowSoft,
                border = BorderStroke(1.dp, ConstructionYellow.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenExplore)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Zero Deposit on Verified Sites",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoal
                        )
                        Text(
                            "Save up to 12% on multi-day JCB & Excavator bookings in ${state.selectedLocation}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = DeepCharcoal)
                }
            }
        }

        // Vehicle categories
        item {
            Column {
                BfSectionHeader(
                    title = "Vehicle Categories",
                    actionLabel = "View All",
                    onActionClick = onOpenExplore,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories, key = { it.name }) { category ->
                        BfCategoryCard(
                            category = category,
                            onClick = { onCategoryClick(category) }
                        )
                    }
                }
            }
        }

        // Nearby equipment
        item {
            Column {
                BfSectionHeader(
                    title = "Nearby in ${state.selectedLocation}",
                    actionLabel = "Explore",
                    onActionClick = onOpenExplore,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.nearbyEquipment, key = { it.id }) { equipment ->
                        BfEquipmentCard(
                            equipment = equipment,
                            compact = true,
                            onClick = { onEquipmentClick(equipment.id) },
                            modifier = Modifier.width(268.dp)
                        )
                    }
                }
            }
        }

        // Recent searches
        if (state.recentSearches.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    BfSectionHeader(title = "Recent Searches")
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.recentSearches) { recent ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, SoftBorder),
                                modifier = Modifier.clickable { onSearchSubmit(recent) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.History, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(recent, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recommended vehicles
        item {
            BfSectionHeader(
                title = "Recommended for Your Site",
                actionLabel = "See All",
                onActionClick = onOpenExplore,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(state.recommendedEquipment, key = { "rec_${it.id}" }) { equipment ->
            BfEquipmentCard(
                equipment = equipment,
                onClick = { onEquipmentClick(equipment.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
