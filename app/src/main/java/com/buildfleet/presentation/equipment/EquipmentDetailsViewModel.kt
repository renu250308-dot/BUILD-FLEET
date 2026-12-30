package com.buildfleet.presentation.equipment

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.OwnerInfo
import com.buildfleet.data.model.UiReview
import com.buildfleet.data.repository.EquipmentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class EquipmentDetailsUiState(
    val equipment: Equipment? = null,
    val owner: OwnerInfo? = null,
    val reviews: List<UiReview> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class EquipmentDetailsViewModel @Inject constructor(
    private val equipmentRepository: EquipmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EquipmentDetailsUiState())
    val uiState: StateFlow<EquipmentDetailsUiState> = _uiState.asStateFlow()

    fun loadEquipment(equipmentId: String) {
        viewModelScope.launch {
            _uiState.value = EquipmentDetailsUiState(isLoading = true)
            equipmentRepository.observeEquipmentById(equipmentId).collect { eq ->
                if (eq == null) {
                    _uiState.value = EquipmentDetailsUiState(isLoading = false, error = "Equipment listing not found.")
                } else {
                    _uiState.value = EquipmentDetailsUiState(
                        equipment = eq,
                        owner = equipmentRepository.getOwnerInfo(eq.ownerId),
                        reviews = equipmentRepository.getReviews(eq.id),
                        isLoading = false
                    )
                }
            }
        }
    }
}
