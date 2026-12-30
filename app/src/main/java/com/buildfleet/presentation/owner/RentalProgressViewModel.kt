package com.buildfleet.presentation.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.RentalProgress
import com.buildfleet.data.model.WorkProgressStatus
import com.buildfleet.data.repository.OwnerOperationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RentalProgressViewModel @Inject constructor(
    private val ownerOpsRepository: OwnerOperationsRepository
) : ViewModel() {

    val jobs: StateFlow<List<RentalProgress>> = ownerOpsRepository.observeProgress().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private fun nowLabel(): String =
        SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())

    fun startWork(job: RentalProgress) {
        viewModelScope.launch {
            ownerOpsRepository.updateProgress(
                id = job.id,
                newStatus = WorkProgressStatus.STARTED,
                addHours = 0.0,
                note = "Shift started at worksite.",
                timestampLabel = nowLabel()
            )
        }
    }

    fun logHoursAndNote(job: RentalProgress, hours: Double, note: String) {
        viewModelScope.launch {
            ownerOpsRepository.updateProgress(
                id = job.id,
                newStatus = WorkProgressStatus.STARTED,
                addHours = hours.coerceAtLeast(0.0),
                note = note.trim().ifBlank { "Logged ${hours}h progress update." },
                timestampLabel = nowLabel()
            )
        }
    }

    fun completeShift(job: RentalProgress, note: String) {
        viewModelScope.launch {
            ownerOpsRepository.updateProgress(
                id = job.id,
                newStatus = WorkProgressStatus.COMPLETED,
                addHours = 0.0,
                note = note.trim().ifBlank { "Shift completed and vehicle released." },
                timestampLabel = nowLabel()
            )
        }
    }
}
