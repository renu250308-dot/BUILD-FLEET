package com.buildfleet.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BadgeTone
import com.buildfleet.components.BfAvatar
import com.buildfleet.components.BfDemoBanner
import com.buildfleet.components.BfDropdownField
import com.buildfleet.components.BfPrimaryButton
import com.buildfleet.components.BfSecondaryButton
import com.buildfleet.components.BfStatusBadge
import com.buildfleet.components.BfTextField
import com.buildfleet.data.model.BuildFleetLocations
import com.buildfleet.data.model.UserProfile
import com.buildfleet.data.model.UserRole
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.ErrorRed
import com.buildfleet.theme.PureWhite
import com.buildfleet.theme.SoftBorder
import com.buildfleet.theme.TextPrimary
import com.buildfleet.theme.TextSecondary
import com.buildfleet.theme.WarmOffWhite

@Composable
fun ProfileScreen(
    user: UserProfile?,
    backendModeLabel: String,
    onSwitchWorkspace: (UserRole) -> Unit,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onAddSavedLocation: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onLogout: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showLocationsDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    val activeUser = user ?: return
    val targetRole = if (activeUser.activeRole == UserRole.CUSTOMER) UserRole.OWNER else UserRole.CUSTOMER

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = DeepCharcoal)
        }

        // Header card
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    BfAvatar(name = activeUser.fullName, sizeDp = 60)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeUser.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DeepCharcoal)
                        Text(activeUser.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("+91 ${activeUser.phone}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        BfStatusBadge("Workspace: ${activeUser.activeRole.label}", BadgeTone.GOLD)
                    }
                }
            }
        }

        item {
            BfDemoBanner("$backendModeLabel · Switching workspaces preserves bookings & fleet.")
        }

        // Workspace switcher
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = DeepCharcoal, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Switch Workspace", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PureWhite)
                        Text("Jump to ${targetRole.label} view", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.72f))
                    }
                    BfPrimaryButton(
                        text = targetRole.label,
                        icon = Icons.Default.SwapHoriz,
                        onClick = { onSwitchWorkspace(targetRole) }
                    )
                }
            }
        }

        // Actions
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = BorderStroke(1.dp, SoftBorder), modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileRow(Icons.Default.Edit, "Edit Profile", "Update name, email, phone & company") { showEditDialog = true }
                    HorizontalDivider(color = SoftBorder)
                    ProfileRow(Icons.Default.LocationOn, "Saved Locations", activeUser.savedLocations.joinToString(", ")) { showLocationsDialog = true }
                    HorizontalDivider(color = SoftBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenNotifications)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, null, tint = DeepCharcoal)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notification Alerts", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Booking, request & payout updates", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(checked = activeUser.notificationsEnabled, onCheckedChange = onToggleNotifications)
                    }
                    HorizontalDivider(color = SoftBorder)
                    ProfileRow(Icons.Default.PrivacyTip, "Privacy Policy", "Demo data stays on your device") {
                        showInfoDialog = "Privacy Policy" to "In Demo Mode, BuildFleet stores equipment, bookings, requests, and notifications locally inside Room Database on this device. No real payment credentials or personal data are transmitted to external servers."
                    }
                    HorizontalDivider(color = SoftBorder)
                    ProfileRow(Icons.AutoMirrored.Filled.HelpOutline, "Help & Support", "support@buildfleet.in") {
                        showInfoDialog = "Help & Support" to "Need assistance with a booking or fleet listing?\n\nEmail: support@buildfleet.in\nHours: Mon–Sat, 8:00 AM – 8:00 PM IST\nRegions: Sriperumbudur, Chennai, Bengaluru, Hoskote, Whitefield, Kanchipuram."
                    }
                }
            }
        }

        item {
            BfSecondaryButton(
                text = "Logout",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(activeUser.fullName) }
        var email by remember { mutableStateOf(activeUser.email) }
        var phone by remember { mutableStateOf(activeUser.phone) }
        var company by remember { mutableStateOf(activeUser.companyName) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = PureWhite,
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BfTextField(name, { name = it }, "Full Name")
                    BfTextField(email, { email = it }, "Email")
                    BfTextField(phone, { phone = it }, "Mobile Number")
                    BfTextField(company, { company = it }, "Company Name")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(name, email, phone, company)
                    showEditDialog = false
                }) {
                    Text("Save", fontWeight = FontWeight.Bold, color = DeepCharcoal)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showLocationsDialog) {
        var selected by remember { mutableStateOf(BuildFleetLocations.first()) }
        AlertDialog(
            onDismissRequest = { showLocationsDialog = false },
            containerColor = PureWhite,
            title = { Text("Saved Locations", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(activeUser.savedLocations.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    BfDropdownField("Add Location", selected, BuildFleetLocations, { selected = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddSavedLocation(selected)
                    showLocationsDialog = false
                }) {
                    Text("Add", fontWeight = FontWeight.Bold, color = DeepCharcoal)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationsDialog = false }) { Text("Close", color = TextSecondary) }
            }
        )
    }

    showInfoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { showInfoDialog = null },
            containerColor = PureWhite,
            title = { Text(title, fontWeight = FontWeight.Bold, color = DeepCharcoal) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = null }) {
                    Text("Close", color = DeepCharcoal, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (title == "Logout") ErrorRed else DeepCharcoal)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
