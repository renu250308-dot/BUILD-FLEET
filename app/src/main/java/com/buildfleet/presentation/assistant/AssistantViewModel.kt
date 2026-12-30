package com.buildfleet.presentation.assistant

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.AssistantRecommendation
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.domain.usecase.LocalAiRecommendationEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class AssistantUiState(
    val prompt: String = "",
    val location: String = "Sriperumbudur",
    val budgetPerDay: Int = 8000,
    val durationDays: Int = 2,
    val operatorNeeded: Boolean = true,
    val isThinking: Boolean = false,
    val recommendation: AssistantRecommendation? = null,
    val suggestedPrompts: List<String> = listOf(
        "I need a JCB for foundation digging in Sriperumbudur for two days.",
        "Excavator for deep basement digging in Chennai under ₹13,000/day.",
        "Tipper truck for gravel hauling in Chennai for 3 days.",
        "Mobile crane for steel beam lifting in Chennai."
    ),
    val allEquipment: List<Equipment> = emptyList()
)

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val equipmentRepository: EquipmentRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AssistantUiState(location = authRepository.selectedLocation.value)
    )
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val items = equipmentRepository.observeEquipment().first()
            _uiState.update { it.copy(allEquipment = items) }
        }
    }

    fun updatePrompt(value: String) = _uiState.update { it.copy(prompt = value) }
    fun updateLocation(value: String) = _uiState.update { it.copy(location = value) }
    fun updateBudget(value: Int) = _uiState.update { it.copy(budgetPerDay = value) }
    fun updateDuration(value: Int) = _uiState.update { it.copy(durationDays = value.coerceIn(1, 30)) }
    fun toggleOperator(needed: Boolean) = _uiState.update { it.copy(operatorNeeded = needed) }

    fun applySuggestedPrompt(prompt: String) {
        _uiState.update { it.copy(prompt = prompt) }
        generateRecommendation()
    }

    fun generateRecommendation() {
        viewModelScope.launch {
            val s = _uiState.value
            val items = equipmentRepository.observeEquipment().first()
            _uiState.update { it.copy(isThinking = true, allEquipment = items) }
            val result = LocalAiRecommendationEngine.recommend(
                allEquipment = items,
                projectDescription = s.prompt.ifBlank { "JCB for site digging" },
                preferredLocation = s.location,
                budgetPerDay = s.budgetPerDay,
                durationDays = s.durationDays,
                operatorNeeded = s.operatorNeeded
            )
            _uiState.update { it.copy(isThinking = false, recommendation = result) }
        }
    }
}
