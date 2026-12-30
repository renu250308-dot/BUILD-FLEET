package com.buildfleet.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val ownerName: String,
    val ownerVerified: Boolean,
    val name: String,
    val brand: String,
    val model: String,
    val category: String,
    val manufacturingYear: Int,
    val registrationNumber: String,
    val location: String,
    val distanceKm: Double,
    val dailyRateInr: Int,
    val operatingWeight: String,
    val bucketCapacity: String,
    val operatorAvailable: Boolean,
    val operatorChargePerDayInr: Int,
    val availability: String,
    val rating: Double,
    val reviewCount: Int,
    val description: String,
    val conditionsJoined: String,
    val imageKeysJoined: String,
    val recommendedScore: Int
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val equipmentId: String,
    val equipmentName: String,
    val equipmentCategory: String,
    val equipmentImageKey: String,
    val ownerId: String,
    val ownerName: String,
    val customerId: String,
    val customerName: String,
    val location: String,
    val worksiteAddress: String,
    val startDate: String,
    val endDate: String,
    val days: Int,
    val operatorIncluded: Boolean,
    val dailyRateInr: Int,
    val operatorCostInr: Int,
    val deliveryChargeInr: Int,
    val taxInr: Int,
    val totalAmountInr: Int,
    val paymentMethod: String,
    val instructions: String,
    val status: String,
    val trackingStep: Int,
    val createdAtMillis: Long
)

@Entity(tableName = "rental_requests")
data class RentalRequestEntity(
    @PrimaryKey val id: String,
    val equipmentId: String,
    val equipmentName: String,
    val customerName: String,
    val worksite: String,
    val startDate: String,
    val endDate: String,
    val days: Int,
    val estimatedEarningsInr: Int,
    val operatorRequired: Boolean,
    val status: String,
    val notes: String
)

@Entity(tableName = "rental_progress")
data class RentalProgressEntity(
    @PrimaryKey val id: String,
    val jobTitle: String,
    val equipmentId: String,
    val equipmentName: String,
    val worksiteAddress: String,
    val startTime: String,
    val endTime: String,
    val totalWorkingHours: Double,
    val status: String,
    val operatorNotes: String,
    val historyJson: String
)

@Entity(tableName = "earnings")
data class EarningsEntity(
    @PrimaryKey val id: String,
    val bookingRef: String,
    val equipmentName: String,
    val customerName: String,
    val dateLabel: String,
    val amountInr: Int,
    val isPaid: Boolean,
    val monthTag: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestampLabel: String,
    val type: String,
    val isRead: Boolean,
    val targetRoute: String,
    val forRole: String?
)
