package com.buildfleet.presentation.equipment

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.EquipmentFilterState
import com.buildfleet.data.model.SortOption
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.domain.usecase.FilterEquipmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@Immutable
data class ExploreEquipmentUiState(
    val filter: EquipmentFilterState = EquipmentFilterState(),
    val results: List<Equipment> = emptyList(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class EquipmentViewModel @Inject constructor(
    equipmentRepository: EquipmentRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(EquipmentFilterState())

    val uiState: StateFlow<ExploreEquipmentUiState> = combine(
        equipmentRepository.observeEquipment(),
        _filter
    ) { all, filter ->
        ExploreEquipmentUiState(
            filter = filter,
            results = FilterEquipmentUseCase(all, filter),
            totalCount = all.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExploreEquipmentUiState()
    )

    fun updateQuery(query: String) {
        _filter.update { it.copy(query = query) }
        if (query.trim().length >= 3) {
            authRepository.recordSearch(query)
        }
    }

    fun selectCategory(category: EquipmentCategory?) {
        _filter.update { it.copy(selectedCategory = if (it.selectedCategory == category) null else category) }
    }

    fun applyCategoryPreset(category: EquipmentCategory) {
        _filter.update { it.copy(selectedCategory = category, query = "") }
    }

    fun applySearchPreset(query: String) {
        _filter.update { it.copy(query = query, selectedCategory = null) }
    }

    fun updateLocation(location: String) {
        _filter.update { it.copy(selectedLocation = location) }
    }

    fun updateMaxBudget(budget: Int) {
        _filter.update { it.copy(maxDailyBudget = budget) }
    }

    fun updateMaxDistance(distanceKm: Double) {
        _filter.update { it.copy(maxDistanceKm = distanceKm) }
    }

    fun updateRentalDays(days: Int) {
        _filter.update { it.copy(rentalDays = days.coerceIn(1, 30)) }
    }

    fun toggleOperatorOnly() {
        _filter.update { it.copy(operatorOnly = !it.operatorOnly) }
    }

    fun toggleAvailableOnly() {
        _filter.update { it.copy(availableOnly = !it.availableOnly) }
    }

    fun selectSort(sortOption: SortOption) {
        _filter.update { it.copy(sortOption = sortOption) }
    }

    fun resetFilters() {
        _filter.value = EquipmentFilterState()
    }
}
