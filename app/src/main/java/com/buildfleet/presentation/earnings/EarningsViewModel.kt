package com.buildfleet.presentation.earnings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.EarningsRecord
import com.buildfleet.data.model.EarningsTimeFilter
import com.buildfleet.data.repository.OwnerOperationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class EarningsUiState(
    val filter: EarningsTimeFilter = EarningsTimeFilter.THIS_MONTH,
    val totalEarningsInr: Int = 0,
    val monthlyEarningsInr: Int = 0,
    val completedPayoutsInr: Int = 0,
    val pendingPaymentsInr: Int = 0,
    val records: List<EarningsRecord> = emptyList(),
    val chartLabels: List<String> = listOf("Sep", "Oct", "Nov", "Dec"),
    val chartValues: List<Float> = listOf(64000f, 78000f, 90000f, 86057f)
)

@HiltViewModel
class EarningsViewModel @Inject constructor(
    ownerOpsRepository: OwnerOperationsRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(EarningsTimeFilter.THIS_MONTH)

    val uiState: StateFlow<EarningsUiState> = combine(
        ownerOpsRepository.observeEarnings(),
        _filter
    ) { all, filter ->
        val filtered = when (filter) {
            EarningsTimeFilter.THIS_MONTH -> all.filter { it.monthTag == "THIS_MONTH" }
            EarningsTimeFilter.LAST_MONTH -> all.filter { it.monthTag == "LAST_MONTH" }
            EarningsTimeFilter.CUSTOM -> all
        }
        val completed = filtered.filter { it.isPaid }.sumOf { it.amountInr }
        val pending = filtered.filter { !it.isPaid }.sumOf { it.amountInr }
        EarningsUiState(
            filter = filter,
            totalEarningsInr = all.sumOf { it.amountInr },
            monthlyEarningsInr = filtered.sumOf { it.amountInr },
            completedPayoutsInr = completed,
            pendingPaymentsInr = pending,
            records = filtered,
            chartValues = listOf(
                64000f,
                78000f,
                all.filter { it.monthTag == "LAST_MONTH" }.sumOf { it.amountInr }.toFloat().coerceAtLeast(1000f),
                all.filter { it.monthTag == "THIS_MONTH" }.sumOf { it.amountInr }.toFloat().coerceAtLeast(1000f)
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EarningsUiState()
    )

    fun setFilter(filter: EarningsTimeFilter) {
        _filter.value = filter
    }
}
