package com.buildfleet.presentation.booking

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingPriceBreakdown
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.PaymentMethod
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.data.repository.BookingRepository
import com.buildfleet.data.repository.EquipmentRepository
import com.buildfleet.data.repository.SeedData
import com.buildfleet.domain.model.PricingCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class BookingFlowUiState(
    val step: Int = 1,
    val equipment: Equipment? = null,
    val startDate: String = "02 Jan 2027",
    val endDate: String = "04 Jan 2027",
    val days: Int = 2,
    val worksiteAddress: String = "Plot 18, SIPCOT Industrial Park, Sriperumbudur",
    val includeOperator: Boolean = true,
    val instructions: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val addressError: String? = null,
    val breakdown: BookingPriceBreakdown = BookingPriceBreakdown(0, 0, 0, 0, 0),
    val confirmedBooking: Booking? = null,
    val isSubmitting: Boolean = false
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val equipmentRepository: EquipmentRepository,
    private val bookingRepository: BookingRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _flowState = MutableStateFlow(BookingFlowUiState())
    val flowState: StateFlow<BookingFlowUiState> = _flowState.asStateFlow()

    val bookings: StateFlow<List<Booking>> = bookingRepository.observeBookings().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun startBookingFor(equipmentId: String) {
        viewModelScope.launch {
            val eq = equipmentRepository.getById(equipmentId) ?: return@launch
            val days = 2
            val includeOp = eq.operatorAvailable
            _flowState.value = BookingFlowUiState(
                step = 1,
                equipment = eq,
                days = days,
                worksiteAddress = "Industrial Estate, ${eq.location}",
                includeOperator = includeOp,
                breakdown = PricingCalculator.calculateBooking(eq, days, includeOp)
            )
        }
    }

    fun updateStartDate(value: String) = _flowState.update { it.copy(startDate = value) }
    fun updateEndDate(value: String) = _flowState.update { it.copy(endDate = value) }
    fun updateAddress(value: String) = _flowState.update { it.copy(worksiteAddress = value, addressError = null) }
    fun updateInstructions(value: String) = _flowState.update { it.copy(instructions = value) }
    fun selectPaymentMethod(method: PaymentMethod) = _flowState.update { it.copy(paymentMethod = method) }

    fun updateDays(days: Int) {
        _flowState.update { s ->
            val safe = days.coerceIn(1, 30)
            val eq = s.equipment
            s.copy(
                days = safe,
                breakdown = if (eq != null) PricingCalculator.calculateBooking(eq, safe, s.includeOperator) else s.breakdown
            )
        }
    }

    fun toggleOperator(include: Boolean) {
        _flowState.update { s ->
            val eq = s.equipment
            val actual = include && (eq?.operatorAvailable == true)
            s.copy(
                includeOperator = actual,
                breakdown = if (eq != null) PricingCalculator.calculateBooking(eq, s.days, actual) else s.breakdown
            )
        }
    }

    fun nextStep() {
        val s = _flowState.value
        if (s.step == 1 && s.worksiteAddress.trim().length < 5) {
            _flowState.update { it.copy(addressError = "Enter a complete worksite address") }
            return
        }
        _flowState.update { it.copy(step = (it.step + 1).coerceAtMost(3)) }
    }

    fun previousStep() {
        _flowState.update { it.copy(step = (it.step - 1).coerceAtLeast(1)) }
    }

    fun confirmDemoPayment() {
        val s = _flowState.value
        val eq = s.equipment ?: return
        val user = authRepository.currentUser.value ?: SeedData.demoCustomer
        _flowState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val bookingId = "BF-${(9100..9999).random()}"
            val booking = Booking(
                id = bookingId,
                equipmentId = eq.id,
                equipmentName = eq.name,
                equipmentCategory = eq.category,
                equipmentImageKey = eq.imageKeys.firstOrNull() ?: eq.category.shortName.lowercase(),
                ownerId = eq.ownerId,
                ownerName = eq.ownerName,
                customerId = user.id,
                customerName = user.fullName,
                location = eq.location,
                worksiteAddress = s.worksiteAddress.trim(),
                startDate = s.startDate,
                endDate = s.endDate,
                days = s.days,
                operatorIncluded = s.includeOperator,
                dailyRateInr = eq.dailyRateInr,
                operatorCostInr = s.breakdown.operatorChargeInr,
                deliveryChargeInr = s.breakdown.deliveryChargeInr,
                taxInr = s.breakdown.taxInr,
                totalAmountInr = s.breakdown.totalInr,
                paymentMethod = s.paymentMethod,
                instructions = s.instructions.trim(),
                status = BookingStatus.CONFIRMED,
                trackingStep = 1,
                createdAtMillis = System.currentTimeMillis()
            )
            bookingRepository.createBooking(booking)
            _flowState.update {
                it.copy(
                    step = 4,
                    isSubmitting = false,
                    confirmedBooking = booking
                )
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(bookingId)
        }
    }

    fun advanceTracking(booking: Booking) {
        viewModelScope.launch {
            bookingRepository.advanceTrackingStep(booking)
        }
    }
}
