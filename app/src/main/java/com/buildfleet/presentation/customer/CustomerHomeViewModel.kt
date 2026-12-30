package com.buildfleet.presentation.customer

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class CustomerHomeUiState(
    val userName: String = "Arjun Mehta",
    val selectedLocation: String = "Sriperumbudur",
    val nearbyEquipment: List<Equipment> = emptyList(),
    val recommendedEquipment: List<Equipment> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val unreadNotifications: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class CustomerHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    equipmentRepository: EquipmentRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {

    val uiState: StateFlow<CustomerHomeUiState> = combine(
        authRepository.currentUser,
        authRepository.selectedLocation,
        authRepository.recentSearches,
        equipmentRepository.observeEquipment(),
        notificationRepository.observeNotifications()
    ) { user, location, searches, equipment, notifications ->
        val nearby = equipment.filter { it.location.equals(location, ignoreCase = true) }
            .ifEmpty { equipment.sortedBy { it.distanceKm } }
            .take(5)
        val recommended = equipment.sortedByDescending { it.recommendedScore }.take(6)
        val unread = notifications.count { !it.isRead && (it.forRole == null || it.forRole == UserRole.CUSTOMER) }
        CustomerHomeUiState(
            userName = user?.fullName?.split(" ")?.firstOrNull() ?: "Builder",
            selectedLocation = location,
            nearbyEquipment = nearby,
            recommendedEquipment = recommended,
            recentSearches = searches,
            unreadNotifications = unread,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CustomerHomeUiState()
    )

    fun setLocation(location: String) {
        authRepository.setSelectedLocation(location)
    }

    fun recordSearch(query: String) {
        authRepository.recordSearch(query)
    }

    val categories: List<EquipmentCategory> = EquipmentCategory.entries
}
