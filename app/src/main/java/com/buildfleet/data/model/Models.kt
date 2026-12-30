package com.buildfleet.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

object FirestoreCollections {
    const val USERS = "users"
    const val EQUIPMENT = "equipment"
    const val OWNERS = "owners"
    const val BOOKINGS = "bookings"
    const val RENTAL_REQUESTS = "rental_requests"
    const val RENTAL_PROGRESS = "rental_progress"
    const val EARNINGS = "earnings"
    const val NOTIFICATIONS = "notifications"
    const val LOCATIONS = "locations"
    const val REVIEWS = "reviews"
}

@Serializable
enum class UserRole(val label: String) {
    CUSTOMER("Customer"),
    OWNER("Vehicle Owner")
}

@Serializable
enum class EquipmentCategory(val displayName: String, val shortName: String) {
    JCB("JCB", "JCB"),
    EXCAVATOR("Excavator", "Excavator"),
    LORRY("Lorry", "Lorry"),
    TIPPER_TRUCK("Tipper Truck", "Tipper"),
    CRANE("Crane", "Crane"),
    BULLDOZER("Bulldozer", "Bulldozer"),
    TRACTOR("Tractor", "Tractor"),
    ROAD_ROLLER("Road Roller", "Roller")
}

@Serializable
enum class EquipmentAvailability(val label: String) {
    AVAILABLE("Available"),
    ON_RENT("On Rent"),
    MAINTENANCE("Maintenance")
}

@Serializable
enum class BookingStatus(val label: String) {
    CONFIRMED("Confirmed"),
    DISPATCHED("Dispatched"),
    ON_THE_WAY("On the Way"),
    ARRIVED("Arrived"),
    IN_PROGRESS("Rental Started"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

@Serializable
enum class RequestStatus(val label: String) {
    NEW("New"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}

@Serializable
enum class WorkProgressStatus(val label: String) {
    SCHEDULED("Scheduled"),
    STARTED("In Progress"),
    PAUSED("Paused"),
    COMPLETED("Completed")
}

@Serializable
enum class NotificationType(val label: String) {
    BOOKING_CONFIRMED("Booking Confirmed"),
    PAYMENT_RECEIVED("Payment Received"),
    NEW_RENTAL_REQUEST("New Rental Request"),
    VEHICLE_DISPATCHED("Vehicle Dispatched"),
    VEHICLE_ARRIVED("Vehicle Arrived"),
    RENTAL_COMPLETED("Rental Completed"),
    PAYMENT_UPDATE("Payment Update"),
    AI_RECOMMENDATION("AI Recommendation")
}

@Serializable
enum class PaymentMethod(val label: String, val subtitle: String) {
    UPI("UPI", "PhonePe, GPay, Paytm (Demo)"),
    DEBIT_CARD("Debit Card", "Visa, RuPay, Mastercard (Demo)"),
    CREDIT_CARD("Credit Card", "Corporate & Personal Cards (Demo)"),
    NET_BANKING("Net Banking", "HDFC, ICICI, SBI & more (Demo)")
}

@Serializable
enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    LOWEST_PRICE("Lowest Price"),
    HIGHEST_PRICE("Highest Price"),
    NEAREST("Nearest"),
    HIGHEST_RATED("Highest Rated")
}

@Serializable
enum class EarningsTimeFilter(val label: String) {
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    CUSTOM("Custom Date")
}

@Immutable
@Serializable
data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val activeRole: UserRole,
    val companyName: String = "",
    val savedLocations: List<String> = listOf("Sriperumbudur", "Chennai"),
    val notificationsEnabled: Boolean = true,
    val isDemoAccount: Boolean = true
)

@Immutable
@Serializable
data class OwnerInfo(
    val id: String,
    val businessName: String,
    val ownerName: String,
    val location: String,
    val rating: Double,
    val completedJobs: Int,
    val verified: Boolean,
    val phone: String,
    val responseTime: String
)

@Immutable
@Serializable
data class Equipment(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val ownerVerified: Boolean,
    val name: String,
    val brand: String,
    val model: String,
    val category: EquipmentCategory,
    val manufacturingYear: Int,
    val registrationNumber: String,
    val location: String,
    val distanceKm: Double,
    val dailyRateInr: Int,
    val operatingWeight: String,
    val bucketCapacity: String,
    val operatorAvailable: Boolean,
    val operatorChargePerDayInr: Int,
    val availability: EquipmentAvailability,
    val rating: Double,
    val reviewCount: Int,
    val description: String,
    val conditions: List<String>,
    val imageKeys: List<String>,
    val recommendedScore: Int = 80
)

@Immutable
@Serializable
data class Booking(
    val id: String,
    val equipmentId: String,
    val equipmentName: String,
    val equipmentCategory: EquipmentCategory,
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
    val paymentMethod: PaymentMethod,
    val instructions: String,
    val status: BookingStatus,
    val trackingStep: Int,
    val createdAtMillis: Long
)

@Immutable
@Serializable
data class RentalRequest(
    val id: String,
    val equipmentId: String,
    val equipmentName: String,
    val customerName: String,
    val worksite: String,
    val startDate: String,
    val endDate: String,
    val days: Int,
    val estimatedEarningsInr: Int,
    val operatorRequired: Boolean,
    val status: RequestStatus,
    val notes: String = ""
)

@Immutable
@Serializable
data class ProgressLogEntry(
    val timestamp: String,
    val note: String,
    val hoursLogged: Double
)

@Immutable
@Serializable
data class RentalProgress(
    val id: String,
    val jobTitle: String,
    val equipmentId: String,
    val equipmentName: String,
    val worksiteAddress: String,
    val startTime: String,
    val endTime: String,
    val totalWorkingHours: Double,
    val status: WorkProgressStatus,
    val operatorNotes: String,
    val history: List<ProgressLogEntry>
)

@Immutable
@Serializable
data class EarningsRecord(
    val id: String,
    val bookingRef: String,
    val equipmentName: String,
    val customerName: String,
    val dateLabel: String,
    val amountInr: Int,
    val isPaid: Boolean,
    val monthTag: String
)

@Immutable
@Serializable
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestampLabel: String,
    val type: NotificationType,
    val isRead: Boolean,
    val targetRoute: String,
    val forRole: UserRole? = null
)

@Immutable
@Serializable
data class EquipmentFilterState(
    val query: String = "",
    val selectedCategory: EquipmentCategory? = null,
    val selectedLocation: String = "All Locations",
    val maxDailyBudget: Int = 25000,
    val maxDistanceKm: Double = 60.0,
    val operatorOnly: Boolean = false,
    val availableOnly: Boolean = false,
    val rentalDays: Int = 1,
    val sortOption: SortOption = SortOption.RECOMMENDED
)

@Immutable
data class BookingPriceBreakdown(
    val baseRentalInr: Int,
    val operatorChargeInr: Int,
    val deliveryChargeInr: Int,
    val taxInr: Int,
    val totalInr: Int
)

@Immutable
data class SmartPricingRecommendation(
    val equipmentId: String,
    val vehicleName: String,
    val currentRateInr: Int,
    val suggestedRateInr: Int,
    val marketLowInr: Int,
    val marketHighInr: Int,
    val comparableCount: Int,
    val demandDeltaPercent: Int,
    val explanation: String
)

@Immutable
data class DemandForecastPoint(
    val label: String,
    val demandIndex: Int
)

@Immutable
data class DemandForecastSummary(
    val location: String,
    val sevenDayPoints: List<DemandForecastPoint>,
    val thirtyDayPoints: List<DemandForecastPoint>,
    val demandChangePercent: Int,
    val popularCategories: List<Pair<EquipmentCategory, Int>>,
    val peakDays: List<String>
)

@Immutable
data class AssistantRecommendation(
    val summary: String,
    val recommendedCategory: EquipmentCategory?,
    val suggestedDays: Int,
    val matchedEquipment: List<Equipment>,
    val comparisonTip: String
)

@Immutable
data class UiReview(
    val id: String,
    val equipmentId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)

val BuildFleetLocations = listOf(
    "Sriperumbudur",
    "Chennai",
    "Bengaluru",
    "Whitefield",
    "Hoskote",
    "Kanchipuram"
)

fun formatInr(amount: Int): String {
    val s = amount.toString()
    if (s.length <= 3) return "₹$s"
    val lastThree = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "₹$grouped,$lastThree"
}
