package com.buildfleet.data.repository

import com.buildfleet.data.local.BookingDao
import com.buildfleet.data.local.EarningsDao
import com.buildfleet.data.local.EquipmentDao
import com.buildfleet.data.local.NotificationDao
import com.buildfleet.data.local.RentalProgressDao
import com.buildfleet.data.local.RentalRequestDao
import com.buildfleet.data.local.toEntity
import com.buildfleet.data.local.toModel
import com.buildfleet.data.model.AppNotification
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.EarningsRecord
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.NotificationType
import com.buildfleet.data.model.OwnerInfo
import com.buildfleet.data.model.ProgressLogEntry
import com.buildfleet.data.model.RentalProgress
import com.buildfleet.data.model.RentalRequest
import com.buildfleet.data.model.RequestStatus
import com.buildfleet.data.model.UiReview
import com.buildfleet.data.model.UserProfile
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.model.WorkProgressStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val equipmentDao: EquipmentDao,
    private val bookingDao: BookingDao,
    private val rentalRequestDao: RentalRequestDao,
    private val rentalProgressDao: RentalProgressDao,
    private val earningsDao: EarningsDao,
    private val notificationDao: NotificationDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun seedIfEmpty() {
        scope.launch {
            if (equipmentDao.count() == 0) {
                equipmentDao.insertAll(SeedData.equipmentList.map { it.toEntity() })
            }
            if (bookingDao.count() == 0) {
                bookingDao.insertAll(SeedData.initialBookings.map { it.toEntity() })
            }
            if (rentalRequestDao.count() == 0) {
                rentalRequestDao.insertAll(SeedData.initialRequests.map { it.toEntity() })
            }
            if (rentalProgressDao.count() == 0) {
                rentalProgressDao.insertAll(SeedData.initialProgress.map { it.toEntity() })
            }
            if (earningsDao.count() == 0) {
                earningsDao.insertAll(SeedData.initialEarnings.map { it.toEntity() })
            }
            if (notificationDao.count() == 0) {
                notificationDao.insertAll(SeedData.initialNotifications.map { it.toEntity() })
            }
        }
    }
}

@Singleton
class AuthRepository @Inject constructor() {
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _selectedLocation = MutableStateFlow("Sriperumbudur")
    val selectedLocation: StateFlow<String> = _selectedLocation.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("JCB 3DX", "Excavator Sriperumbudur", "Tipper Truck"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    fun loginAsDemoCustomer() {
        _currentUser.value = SeedData.demoCustomer
    }

    fun loginAsDemoOwner() {
        _currentUser.value = SeedData.demoOwner
    }

    fun loginWithCredentials(identifier: String, role: UserRole) {
        val base = if (role == UserRole.CUSTOMER) SeedData.demoCustomer else SeedData.demoOwner
        val resolvedEmail = if (identifier.contains("@")) identifier.trim() else base.email
        val resolvedPhone = if (!identifier.contains("@")) identifier.filter { it.isDigit() }.takeLast(10).ifEmpty { base.phone } else base.phone
        _currentUser.value = base.copy(email = resolvedEmail, phone = resolvedPhone)
    }

    fun registerUser(fullName: String, email: String, phone: String, role: UserRole) {
        _currentUser.value = UserProfile(
            id = if (role == UserRole.CUSTOMER) SeedData.DEMO_CUSTOMER_ID else SeedData.DEMO_OWNER_ID,
            fullName = fullName.trim(),
            email = email.trim(),
            phone = phone.filter { it.isDigit() }.takeLast(10),
            activeRole = role,
            companyName = if (role == UserRole.OWNER) "${fullName.trim()} Earthworks" else "",
            savedLocations = listOf("Sriperumbudur", "Chennai"),
            notificationsEnabled = true,
            isDemoAccount = true
        )
    }

    fun switchRole(role: UserRole) {
        val current = _currentUser.value
        if (current == null) {
            _currentUser.value = if (role == UserRole.CUSTOMER) SeedData.demoCustomer else SeedData.demoOwner
        } else if (current.activeRole != role) {
            _currentUser.value = current.copy(
                activeRole = role,
                companyName = if (role == UserRole.OWNER && current.companyName.isBlank()) "Sree Balaji Earthworks" else current.companyName
            )
        }
    }

    fun updateProfile(fullName: String, email: String, phone: String, companyName: String) {
        _currentUser.update { current ->
            current?.copy(
                fullName = fullName.trim().ifEmpty { current.fullName },
                email = email.trim().ifEmpty { current.email },
                phone = phone.trim().ifEmpty { current.phone },
                companyName = companyName.trim()
            )
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        _currentUser.update { it?.copy(notificationsEnabled = enabled) }
    }

    fun addSavedLocation(location: String) {
        _currentUser.update { current ->
            current?.let {
                if (location in it.savedLocations) it else it.copy(savedLocations = it.savedLocations + location)
            }
        }
    }

    fun setSelectedLocation(location: String) {
        _selectedLocation.value = location
    }

    fun recordSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        _recentSearches.update { current ->
            (listOf(trimmed) + current.filterNot { it.equals(trimmed, ignoreCase = true) }).take(6)
        }
    }

    fun logout() {
        _currentUser.value = null
    }
}

@Singleton
class EquipmentRepository @Inject constructor(
    private val equipmentDao: EquipmentDao,
    seeder: DatabaseSeeder
) {
    init {
        seeder.seedIfEmpty()
    }

    fun observeEquipment(): Flow<List<Equipment>> =
        equipmentDao.observeAll().map { list -> list.map { it.toModel() } }

    fun observeEquipmentById(id: String): Flow<Equipment?> =
        equipmentDao.observeById(id).map { it?.toModel() }

    suspend fun getById(id: String): Equipment? = equipmentDao.getById(id)?.toModel()

    fun getOwnerInfo(ownerId: String): OwnerInfo =
        SeedData.owners.firstOrNull { it.id == ownerId } ?: SeedData.owners.first()

    fun getReviews(equipmentId: String): List<UiReview> =
        SeedData.reviews.filter { it.equipmentId == equipmentId }.ifEmpty {
            SeedData.reviews.take(2)
        }

    suspend fun addOrUpdateEquipment(equipment: Equipment) {
        equipmentDao.upsert(equipment.toEntity())
    }

    suspend fun updateAvailability(id: String, availability: EquipmentAvailability) {
        equipmentDao.updateAvailability(id, availability.name)
    }

    suspend fun updateDailyRate(id: String, newRateInr: Int) {
        equipmentDao.updateDailyRate(id, newRateInr)
    }

    suspend fun deleteEquipment(id: String) {
        equipmentDao.deleteById(id)
    }
}

@Singleton
class BookingRepository @Inject constructor(
    private val bookingDao: BookingDao,
    private val notificationDao: NotificationDao
) {
    fun observeBookings(): Flow<List<Booking>> =
        bookingDao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun createBooking(booking: Booking) {
        bookingDao.upsert(booking.toEntity())
        notificationDao.upsert(
            AppNotification(
                id = "N-${System.currentTimeMillis()}",
                title = "Booking confirmed (${booking.id})",
                message = "${booking.equipmentName} booked for ${booking.days} day(s) in ${booking.location}.",
                timestampLabel = "Just now",
                type = NotificationType.BOOKING_CONFIRMED,
                isRead = false,
                targetRoute = "customer_bookings",
                forRole = UserRole.CUSTOMER
            ).toEntity()
        )
    }

    suspend fun cancelBooking(id: String) {
        bookingDao.updateStatus(id, BookingStatus.CANCELLED.name, 1)
    }

    suspend fun advanceTrackingStep(booking: Booking) {
        val nextStep = (booking.trackingStep + 1).coerceAtMost(6)
        val nextStatus = when (nextStep) {
            1 -> BookingStatus.CONFIRMED
            2 -> BookingStatus.DISPATCHED
            3 -> BookingStatus.ON_THE_WAY
            4 -> BookingStatus.ARRIVED
            5 -> BookingStatus.IN_PROGRESS
            else -> BookingStatus.COMPLETED
        }
        bookingDao.updateStatus(booking.id, nextStatus.name, nextStep)
    }
}

@Singleton
class OwnerOperationsRepository @Inject constructor(
    private val rentalRequestDao: RentalRequestDao,
    private val rentalProgressDao: RentalProgressDao,
    private val earningsDao: EarningsDao,
    private val equipmentDao: EquipmentDao,
    private val notificationDao: NotificationDao
) {
    fun observeRequests(): Flow<List<RentalRequest>> =
        rentalRequestDao.observeAll().map { list -> list.map { it.toModel() } }

    fun observeProgress(): Flow<List<RentalProgress>> =
        rentalProgressDao.observeAll().map { list -> list.map { it.toModel() } }

    fun observeEarnings(): Flow<List<EarningsRecord>> =
        earningsDao.observeAll().map { list -> list.map { it.toModel() } }

    suspend fun acceptRequest(request: RentalRequest): Result<Unit> {
        val eq = equipmentDao.getById(request.equipmentId)
        if (eq != null && eq.availability == EquipmentAvailability.ON_RENT.name) {
            return Result.failure(IllegalStateException("${request.equipmentName} is already on rent and cannot be double-booked."))
        }
        rentalRequestDao.updateStatus(request.id, RequestStatus.ACCEPTED.name)
        equipmentDao.updateAvailability(request.equipmentId, EquipmentAvailability.ON_RENT.name)
        notificationDao.upsert(
            AppNotification(
                id = "N-REQ-${System.currentTimeMillis()}",
                title = "Request accepted (${request.id})",
                message = "Assigned ${request.equipmentName} to ${request.customerName}.",
                timestampLabel = "Just now",
                type = NotificationType.BOOKING_CONFIRMED,
                isRead = false,
                targetRoute = "rental_progress",
                forRole = UserRole.OWNER
            ).toEntity()
        )
        return Result.success(Unit)
    }

    suspend fun declineRequest(request: RentalRequest) {
        rentalRequestDao.updateStatus(request.id, RequestStatus.DECLINED.name)
    }

    suspend fun updateProgress(
        id: String,
        newStatus: WorkProgressStatus,
        addHours: Double,
        note: String,
        timestampLabel: String
    ) {
        val current = rentalProgressDao.getById(id)?.toModel() ?: return
        val updatedEntry = if (note.isNotBlank() || addHours > 0.0) {
            listOf(
                ProgressLogEntry(
                    timestamp = timestampLabel,
                    note = note.ifBlank { "Status changed to ${newStatus.label}" },
                    hoursLogged = addHours
                )
            )
        } else emptyList()

        val updated = current.copy(
            status = newStatus,
            totalWorkingHours = current.totalWorkingHours + addHours,
            operatorNotes = note.ifBlank { current.operatorNotes },
            history = current.history + updatedEntry
        )
        rentalProgressDao.upsert(updated.toEntity())
        if (newStatus == WorkProgressStatus.COMPLETED) {
            equipmentDao.updateAvailability(current.equipmentId, EquipmentAvailability.AVAILABLE.name)
        }
    }
}

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    fun observeNotifications(): Flow<List<AppNotification>> =
        notificationDao.observeAll().map { list -> list.map { it.toModel() }.reversed() }

    suspend fun markRead(id: String) {
        notificationDao.markRead(id)
    }

    suspend fun markAllRead() {
        notificationDao.markAllRead()
    }
}
