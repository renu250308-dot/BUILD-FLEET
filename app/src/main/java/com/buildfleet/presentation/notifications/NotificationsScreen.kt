package com.buildfleet.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.buildfleet.components.BfEmptyState
import com.buildfleet.components.BfNotificationCard
import com.buildfleet.components.BfTopBar
import com.buildfleet.data.model.AppNotification
import com.buildfleet.theme.DeepCharcoal
import com.buildfleet.theme.WarmOffWhite

@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onNotificationClick: (AppNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = WarmOffWhite,
        topBar = {
            BfTopBar(
                title = "Notifications (${state.unreadCount})",
                onBack = onBack,
                actions = {
                    if (state.unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) {
                            Text("Mark all read", color = DeepCharcoal, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.notifications.isEmpty()) {
            BfEmptyState(
                title = "All caught up",
                subtitle = "Booking updates, requests, and AI alerts will show here.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notifications, key = { it.id }) { notification ->
                    BfNotificationCard(
                        notification = notification,
                        onClick = { onNotificationClick(notification) }
                    )
                }
            }
        }
    }
}
