package com.buildfleet.data.local

import com.buildfleet.data.model.AppNotification
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.EarningsRecord
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.NotificationType
import com.buildfleet.data.model.PaymentMethod
import com.buildfleet.data.model.ProgressLogEntry
import com.buildfleet.data.model.RentalProgress
import com.buildfleet.data.model.RentalRequest
import com.buildfleet.data.model.RequestStatus
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.model.WorkProgressStatus
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

private const val SEP = "||"

fun EquipmentEntity.toModel(): Equipment = Equipment(
    id = id,
    ownerId = ownerId,
    ownerName = ownerName,
    ownerVerified = ownerVerified,
    name = name,
    brand = brand,
    model = model,
    category = runCatching { EquipmentCategory.valueOf(category) }.getOrDefault(EquipmentCategory.JCB),
    manufacturingYear = manufacturingYear,
    registrationNumber = registrationNumber,
    location = location,
    distanceKm = distanceKm,
    dailyRateInr = dailyRateInr,
    operatingWeight = operatingWeight,
    bucketCapacity = bucketCapacity,
    operatorAvailable = operatorAvailable,
    operatorChargePerDayInr = operatorChargePerDayInr,
    availability = runCatching { EquipmentAvailability.valueOf(availability) }.getOrDefault(EquipmentAvailability.AVAILABLE),
    rating = rating,
    reviewCount = reviewCount,
    description = description,
    conditions = conditionsJoined.split(SEP).filter { it.isNotBlank() },
    imageKeys = imageKeysJoined.split(SEP).filter { it.isNotBlank() },
    recommendedScore = recommendedScore
)

fun Equipment.toEntity(): EquipmentEntity = EquipmentEntity(
    id = id,
    ownerId = ownerId,
    ownerName = ownerName,
    ownerVerified = ownerVerified,
    name = name,
    brand = brand,
    model = model,
    category = category.name,
    manufacturingYear = manufacturingYear,
    registrationNumber = registrationNumber,
    location = location,
    distanceKm = distanceKm,
    dailyRateInr = dailyRateInr,
    operatingWeight = operatingWeight,
    bucketCapacity = bucketCapacity,
    operatorAvailable = operatorAvailable,
    operatorChargePerDayInr = operatorChargePerDayInr,
    availability = availability.name,
    rating = rating,
    reviewCount = reviewCount,
    description = description,
    conditionsJoined = conditions.joinToString(SEP),
    imageKeysJoined = imageKeys.joinToString(SEP),
    recommendedScore = recommendedScore
)

fun BookingEntity.toModel(): Booking = Booking(
    id = id,
    equipmentId = equipmentId,
    equipmentName = equipmentName,
    equipmentCategory = runCatching { EquipmentCategory.valueOf(equipmentCategory) }.getOrDefault(EquipmentCategory.JCB),
    equipmentImageKey = equipmentImageKey,
    ownerId = ownerId,
    ownerName = ownerName,
    customerId = customerId,
    customerName = customerName,
    location = location,
    worksiteAddress = worksiteAddress,
    startDate = startDate,
    endDate = endDate,
    days = days,
    operatorIncluded = operatorIncluded,
    dailyRateInr = dailyRateInr,
    operatorCostInr = operatorCostInr,
    deliveryChargeInr = deliveryChargeInr,
    taxInr = taxInr,
    totalAmountInr = totalAmountInr,
    paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.UPI),
    instructions = instructions,
    status = runCatching { BookingStatus.valueOf(status) }.getOrDefault(BookingStatus.CONFIRMED),
    trackingStep = trackingStep,
    createdAtMillis = createdAtMillis
)

fun Booking.toEntity(): BookingEntity = BookingEntity(
    id = id,
    equipmentId = equipmentId,
    equipmentName = equipmentName,
    equipmentCategory = equipmentCategory.name,
    equipmentImageKey = equipmentImageKey,
    ownerId = ownerId,
    ownerName = ownerName,
    customerId = customerId,
    customerName = customerName,
    location = location,
    worksiteAddress = worksiteAddress,
    startDate = startDate,
    endDate = endDate,
    days = days,
    operatorIncluded = operatorIncluded,
    dailyRateInr = dailyRateInr,
    operatorCostInr = operatorCostInr,
    deliveryChargeInr = deliveryChargeInr,
    taxInr = taxInr,
    totalAmountInr = totalAmountInr,
    paymentMethod = paymentMethod.name,
    instructions = instructions,
    status = status.name,
    trackingStep = trackingStep,
    createdAtMillis = createdAtMillis
)

fun RentalRequestEntity.toModel(): RentalRequest = RentalRequest(
    id = id,
    equipmentId = equipmentId,
    equipmentName = equipmentName,
    customerName = customerName,
    worksite = worksite,
    startDate = startDate,
    endDate = endDate,
    days = days,
    estimatedEarningsInr = estimatedEarningsInr,
    operatorRequired = operatorRequired,
    status = runCatching { RequestStatus.valueOf(status) }.getOrDefault(RequestStatus.NEW),
    notes = notes
)

fun RentalRequest.toEntity(): RentalRequestEntity = RentalRequestEntity(
    id = id,
    equipmentId = equipmentId,
    equipmentName = equipmentName,
    customerName = customerName,
    worksite = worksite,
    startDate = startDate,
    endDate = endDate,
    days = days,
    estimatedEarningsInr = estimatedEarningsInr,
    operatorRequired = operatorRequired,
    status = status.name,
    notes = notes
)

fun RentalProgressEntity.toModel(): RentalProgress {
    val entries = runCatching {
        json.decodeFromString<List<ProgressLogEntry>>(historyJson)
    }.getOrDefault(emptyList())
    return RentalProgress(
        id = id,
        jobTitle = jobTitle,
        equipmentId = equipmentId,
        equipmentName = equipmentName,
        worksiteAddress = worksiteAddress,
        startTime = startTime,
        endTime = endTime,
        totalWorkingHours = totalWorkingHours,
        status = runCatching { WorkProgressStatus.valueOf(status) }.getOrDefault(WorkProgressStatus.SCHEDULED),
        operatorNotes = operatorNotes,
        history = entries
    )
}

fun RentalProgress.toEntity(): RentalProgressEntity = RentalProgressEntity(
    id = id,
    jobTitle = jobTitle,
    equipmentId = equipmentId,
    equipmentName = equipmentName,
    worksiteAddress = worksiteAddress,
    startTime = startTime,
    endTime = endTime,
    totalWorkingHours = totalWorkingHours,
    status = status.name,
    operatorNotes = operatorNotes,
    historyJson = json.encodeToString(history)
)

fun EarningsEntity.toModel(): EarningsRecord = EarningsRecord(
    id = id,
    bookingRef = bookingRef,
    equipmentName = equipmentName,
    customerName = customerName,
    dateLabel = dateLabel,
    amountInr = amountInr,
    isPaid = isPaid,
    monthTag = monthTag
)

fun EarningsRecord.toEntity(): EarningsEntity = EarningsEntity(
    id = id,
    bookingRef = bookingRef,
    equipmentName = equipmentName,
    customerName = customerName,
    dateLabel = dateLabel,
    amountInr = amountInr,
    isPaid = isPaid,
    monthTag = monthTag
)

fun NotificationEntity.toModel(): AppNotification = AppNotification(
    id = id,
    title = title,
    message = message,
    timestampLabel = timestampLabel,
    type = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.BOOKING_CONFIRMED),
    isRead = isRead,
    targetRoute = targetRoute,
    forRole = forRole?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
)

fun AppNotification.toEntity(): NotificationEntity = NotificationEntity(
    id = id,
    title = title,
    message = message,
    timestampLabel = timestampLabel,
    type = type.name,
    isRead = isRead,
    targetRoute = targetRoute,
    forRole = forRole?.name
)
