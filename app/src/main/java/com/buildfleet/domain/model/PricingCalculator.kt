package com.buildfleet.domain.model

import com.buildfleet.data.model.BookingPriceBreakdown
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentCategory
import kotlin.math.roundToInt

object PricingCalculator {

    private const val GST_RATE = 0.18

    fun deliveryChargeFor(category: EquipmentCategory, distanceKm: Double): Int {
        val base = when (category) {
            EquipmentCategory.TRACTOR -> 600
            EquipmentCategory.JCB, EquipmentCategory.TIPPER_TRUCK -> 900
            EquipmentCategory.LORRY, EquipmentCategory.ROAD_ROLLER -> 1100
            EquipmentCategory.EXCAVATOR, EquipmentCategory.BULLDOZER -> 1600
            EquipmentCategory.CRANE -> 1800
        }
        val distanceAddon = (distanceKm * 18.0).roundToInt()
        return base + distanceAddon
    }

    fun calculateBooking(
        dailyRateInr: Int,
        days: Int,
        includeOperator: Boolean,
        operatorChargePerDayInr: Int,
        category: EquipmentCategory,
        distanceKm: Double
    ): BookingPriceBreakdown {
        val safeDays = days.coerceAtLeast(1)
        val baseRental = dailyRateInr * safeDays
        val operatorCharge = if (includeOperator) operatorChargePerDayInr * safeDays else 0
        val deliveryCharge = deliveryChargeFor(category, distanceKm)
        val subtotal = baseRental + operatorCharge + deliveryCharge
        val tax = (subtotal * GST_RATE).roundToInt()
        val total = subtotal + tax
        return BookingPriceBreakdown(
            baseRentalInr = baseRental,
            operatorChargeInr = operatorCharge,
            deliveryChargeInr = deliveryCharge,
            taxInr = tax,
            totalInr = total
        )
    }

    fun calculateBooking(
        equipment: Equipment,
        days: Int,
        includeOperator: Boolean
    ): BookingPriceBreakdown = calculateBooking(
        dailyRateInr = equipment.dailyRateInr,
        days = days,
        includeOperator = includeOperator && equipment.operatorAvailable,
        operatorChargePerDayInr = equipment.operatorChargePerDayInr,
        category = equipment.category,
        distanceKm = equipment.distanceKm
    )
}
