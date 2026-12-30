package com.buildfleet.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.buildfleet.navigation.Routes
import com.buildfleet.theme.ConstructionYellow
import com.buildfleet.theme.ConstructionYellowSoft
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.TextSecondary

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun CustomerBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val tabs = listOf(
        BottomNavTab(Routes.CUSTOMER_HOME, "Home", Icons.Default.Home),
        BottomNavTab(Routes.EXPLORE_EQUIPMENT, "Explore", Icons.Default.Explore),
        BottomNavTab(Routes.CUSTOMER_BOOKINGS, "Bookings", Icons.Default.ReceiptLong),
        BottomNavTab(Routes.PROFILE, "Profile", Icons.Default.Person)
    )
    BfBottomBarImpl(tabs, currentRoute, onNavigate)
}

@Composable
fun OwnerBottomBar(
    currentRoute: String?,
    newRequestCount: Int,
    onNavigate: (String) -> Unit
) {
    val tabs = listOf(
        BottomNavTab(Routes.OWNER_DASHBOARD, "Overview", Icons.Default.Dashboard),
        BottomNavTab(Routes.FLEET_MANAGEMENT, "Fleet", Icons.Default.LocalShipping),
        BottomNavTab(Routes.RENTAL_REQUESTS, "Rentals", Icons.Default.Assignment, newRequestCount),
        BottomNavTab(Routes.OWNER_EARNINGS, "Earnings", Icons.Default.AccountBalanceWallet)
    )
    BfBottomBarImpl(tabs, currentRoute, onNavigate)
}

@Composable
private fun BfBottomBarImpl(
    tabs: List<BottomNavTab>,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = PureWhite,
        tonalElevation = 4.dp
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                    if (tab.badgeCount > 0) {
                        BadgedBox(badge = { Badge(containerColor = ConstructionYellow, contentColor = DeepCharcoal) { Text("${tab.badgeCount}") } }) {
                            Icon(tab.icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(tab.icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DeepCharcoal,
                    selectedTextColor = DeepCharcoal,
                    indicatorColor = ConstructionYellowSoft,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}
