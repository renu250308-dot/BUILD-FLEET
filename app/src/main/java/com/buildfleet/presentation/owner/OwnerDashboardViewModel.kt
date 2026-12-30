package com.buildfleet.presentation.owner

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.DemandForecastSummary
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.RequestStatus
import com.buildfleet.data.model.SmartPricingRecommendation
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.model.WorkProgressStatus
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.data.repository.NotificationRepository
import com.buildfleet.data.repository.OwnerOperationsRepository
import com.buildfleet.data.repository.SeedData
import com.buildfleet.domain.usecase.DemandForecastProvider
import com.buildfleet.domain.usecase.SmartPricingCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class OwnerDashboardUiState(
    val businessName: String = "Sree Balaji Earthworks",
    val totalVehicles: Int = 0,
    val availableVehicles: Int = 0,
    val onRentVehicles: Int = 0,
    val newRequests: Int = 0,
    val todaysRentals: Int = 0,
    val activeJobSummary: String = "No active shifts",
    val monthlyEarningsInr: Int = 0,
    val unreadNotifications: Int = 0,
    val earningsChartLabels: List<String> = listOf("Sep", "Oct", "Nov", "Dec"),
    val earningsChartValues: List<Float> = listOf(64000f, 78000f, 90000f, 86057f),
    val smartPricingList: List<SmartPricingRecommendation> = emptyList(),
    val forecastLocation: String = "Sriperumbudur",
    val demandForecast: DemandForecastSummary = DemandForecastProvider.getForecast("Sriperumbudur"),
    val isLoading: Boolean = true
)

@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val equipmentRepository: EquipmentRepository,
    ownerOpsRepository: OwnerOperationsRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {

    private val _forecastLocation = MutableStateFlow("Sriperumbudur")

    val uiState: StateFlow<OwnerDashboardUiState> = combine(
        equipmentRepository.observeEquipment(),
        ownerOpsRepository.observeRequests(),
        ownerOpsRepository.observeProgress(),
        ownerOpsRepository.observeEarnings(),
        combine(notificationRepository.observeNotifications(), _forecastLocation) { n, loc -> n to loc }
    ) { equipment, requests, progress, earnings, (notifications, loc) ->
        val myFleet = equipment.filter { it.ownerId == SeedData.DEMO_OWNER_ID }
        val available = myFleet.count { it.availability == EquipmentAvailability.AVAILABLE }
        val onRent = myFleet.count { it.availability == EquipmentAvailability.ON_RENT }
        val newReq = requests.count { it.status == RequestStatus.NEW }
        val activeJob = progress.firstOrNull { it.status == WorkProgressStatus.STARTED }
        val thisMonthEarnings = earnings.filter { it.monthTag == "THIS_MONTH" }.sumOf { it.amountInr }
        val unread = notifications.count { !it.isRead && (it.forRole == null || it.forRole == UserRole.OWNER) }

        OwnerDashboardUiState(
            totalVehicles = myFleet.size,
            availableVehicles = available,
            onRentVehicles = onRent,
            newRequests = newReq,
            todaysRentals = onRent + progress.count { it.status == WorkProgressStatus.SCHEDULED },
            activeJobSummary = activeJob?.let { "${it.jobTitle} (${it.totalWorkingHours}h logged)" } ?: "Ready for next dispatch",
            monthlyEarningsInr = thisMonthEarnings,
            unreadNotifications = unread,
            earningsChartValues = listOf(64000f, 78000f, 90000f, thisMonthEarnings.toFloat().coerceAtLeast(1000f)),
            smartPricingList = SmartPricingCalculator.buildRecommendations(equipment, SeedData.DEMO_OWNER_ID),
            forecastLocation = loc,
            demandForecast = DemandForecastProvider.getForecast(loc),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OwnerDashboardUiState()
    )

    fun setForecastLocation(location: String) {
        _forecastLocation.value = location
    }

    fun applySuggestedRate(equipmentId: String, newRateInr: Int) {
        viewModelScope.launch {
            equipmentRepository.updateDailyRate(equipmentId, newRateInr)
        }
    }
}
