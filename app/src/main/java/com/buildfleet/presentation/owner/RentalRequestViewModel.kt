package com.buildfleet.presentation.owner

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.RentalRequest
import com.buildfleet.data.repository.OwnerOperationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class RentalRequestsUiState(
    val requests: List<RentalRequest> = emptyList(),
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class RentalRequestViewModel @Inject constructor(
    private val ownerOpsRepository: OwnerOperationsRepository
) : ViewModel() {

    private val _feedback = MutableStateFlow<Pair<String, Boolean>?>(null)

    val uiState: StateFlow<RentalRequestsUiState> = combine(
        ownerOpsRepository.observeRequests(),
        _feedback
    ) { list, fb ->
        RentalRequestsUiState(
            requests = list,
            feedbackMessage = fb?.first,
            isError = fb?.second == true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RentalRequestsUiState()
    )

    fun accept(request: RentalRequest) {
        viewModelScope.launch {
            val result = ownerOpsRepository.acceptRequest(request)
            _feedback.value = if (result.isSuccess) {
                "Accepted ${request.id}. Vehicle marked On Rent." to false
            } else {
                (result.exceptionOrNull()?.message ?: "Conflict detected") to true
            }
        }
    }

    fun decline(request: RentalRequest) {
        viewModelScope.launch {
            ownerOpsRepository.declineRequest(request)
            _feedback.value = "Declined request ${request.id}." to false
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }
}
