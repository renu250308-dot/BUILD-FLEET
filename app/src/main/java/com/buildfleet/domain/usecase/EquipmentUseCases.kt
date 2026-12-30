package com.buildfleet.domain.usecase

import com.buildfleet.data.model.AssistantRecommendation
import com.buildfleet.data.model.DemandForecastPoint
import com.buildfleet.data.model.DemandForecastSummary
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.EquipmentFilterState
import com.buildfleet.data.model.SmartPricingRecommendation
import com.buildfleet.data.model.SortOption
import com.buildfleet.data.model.formatInr
import kotlin.math.roundToInt

object FilterEquipmentUseCase {
    operator fun invoke(items: List<Equipment>, filter: EquipmentFilterState): List<Equipment> {
        val queryLower = filter.query.trim().lowercase()
        val filtered = items.filter { eq ->
            val matchesQuery = queryLower.isEmpty() ||
                eq.name.lowercase().contains(queryLower) ||
                eq.brand.lowercase().contains(queryLower) ||
                eq.model.lowercase().contains(queryLower) ||
                eq.category.displayName.lowercase().contains(queryLower) ||
                eq.location.lowercase().contains(queryLower) ||
                eq.ownerName.lowercase().contains(queryLower)

            val matchesCategory = filter.selectedCategory == null || eq.category == filter.selectedCategory
            val matchesLocation = filter.selectedLocation == "All Locations" ||
                eq.location.equals(filter.selectedLocation, ignoreCase = true)
            val matchesBudget = eq.dailyRateInr <= filter.maxDailyBudget
            val matchesDistance = eq.distanceKm <= filter.maxDistanceKm
            val matchesOperator = !filter.operatorOnly || eq.operatorAvailable
            val matchesAvailability = !filter.availableOnly || eq.availability == EquipmentAvailability.AVAILABLE

            matchesQuery && matchesCategory && matchesLocation &&
                matchesBudget && matchesDistance && matchesOperator && matchesAvailability
        }

        return when (filter.sortOption) {
            SortOption.RECOMMENDED -> filtered.sortedByDescending { it.recommendedScore }
            SortOption.LOWEST_PRICE -> filtered.sortedBy { it.dailyRateInr }
            SortOption.HIGHEST_PRICE -> filtered.sortedByDescending { it.dailyRateInr }
            SortOption.NEAREST -> filtered.sortedBy { it.distanceKm }
            SortOption.HIGHEST_RATED -> filtered.sortedByDescending { it.rating }
        }
    }
}

object LocalAiRecommendationEngine {

    /**
     * Deterministic local recommendation engine (Demo mode).
     * Structured so a Retrofit / Gemini / cloud LLM endpoint can drop in later.
     */
    fun recommend(
        allEquipment: List<Equipment>,
        projectDescription: String,
        preferredLocation: String,
        budgetPerDay: Int,
        durationDays: Int,
        operatorNeeded: Boolean
    ): AssistantRecommendation {
        val prompt = projectDescription.lowercase()
        val inferredCategory = when {
            prompt.contains("jcb") || prompt.contains("backhoe") || prompt.contains("foundation") || prompt.contains("trench") -> EquipmentCategory.JCB
            prompt.contains("excavat") || prompt.contains("deep dig") || prompt.contains("basement") -> EquipmentCategory.EXCAVATOR
            prompt.contains("tipper") || prompt.contains("sand") || prompt.contains("gravel") || prompt.contains("debris") || prompt.contains("dump") -> EquipmentCategory.TIPPER_TRUCK
            prompt.contains("lorry") || prompt.contains("steel") || prompt.contains("transport") || prompt.contains("material") -> EquipmentCategory.LORRY
            prompt.contains("crane") || prompt.contains("lift") || prompt.contains("beam") || prompt.contains("hoist") -> EquipmentCategory.CRANE
            prompt.contains("bulldoz") || prompt.contains("level") || prompt.contains("grade") || prompt.contains("clear land") -> EquipmentCategory.BULLDOZER
            prompt.contains("road") || prompt.contains("asphalt") || prompt.contains("compact") || prompt.contains("roller") -> EquipmentCategory.ROAD_ROLLER
            prompt.contains("tractor") || prompt.contains("trailer") || prompt.contains("farm") || prompt.contains("haul") -> EquipmentCategory.TRACTOR
            else -> null
        }

        val inferredDays = Regex("(\\d+)\\s*(day|days)").find(prompt)?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: when {
                prompt.contains("two") -> 2
                prompt.contains("three") -> 3
                prompt.contains("four") -> 4
                prompt.contains("week") -> 7
                else -> durationDays.coerceAtLeast(1)
            }

        val locationMatch = preferredLocation.takeIf { it != "All Locations" && it.isNotBlank() }
            ?: listOf("sriperumbudur", "chennai", "bengaluru", "whitefield", "hoskote", "kanchipuram")
                .firstOrNull { prompt.contains(it) }
                ?.replaceFirstChar { it.uppercase() }

        val scored = allEquipment.map { eq ->
            var score = eq.recommendedScore
            if (eq.availability == EquipmentAvailability.AVAILABLE) score += 25
            if (inferredCategory != null && eq.category == inferredCategory) score += 50
            if (locationMatch != null && eq.location.equals(locationMatch, ignoreCase = true)) score += 35
            if (eq.dailyRateInr <= budgetPerDay) score += 20 else score -= 15
            if (operatorNeeded && eq.operatorAvailable) score += 15
            eq to score
        }.sortedByDescending { it.second }.map { it.first }

        val matches = scored.take(4)
        val categoryLabel = inferredCategory?.displayName?.lowercase() ?: "heavy equipment"
        val locLabel = locationMatch ?: "your area"

        val summary = if (inferredCategory == EquipmentCategory.JCB) {
            "Based on your project requirements, a backhoe loader (JCB) is ideal. Here are verified options near $locLabel within ${formatInr(budgetPerDay)}/day for $inferredDays day(s)."
        } else if (inferredCategory != null) {
            "For your site scope, a $categoryLabel offers the best efficiency. Showing top matches near $locLabel within ${formatInr(budgetPerDay)}/day for $inferredDays day(s)."
        } else {
            "Here are the highest-rated available vehicles near $locLabel matching your ${formatInr(budgetPerDay)}/day budget for $inferredDays day(s)."
        }

        val comparisonTip = if (matches.size >= 2) {
            val cheapest = matches.minByOrNull { it.dailyRateInr }!!
            val highestRated = matches.maxByOrNull { it.rating }!!
            if (cheapest.id == highestRated.id) {
                "${cheapest.name} gives both the lowest rate (${formatInr(cheapest.dailyRateInr)}/day) and top rating (${cheapest.rating}★)."
            } else {
                "Value pick: ${cheapest.name} (${formatInr(cheapest.dailyRateInr)}/day) vs. Top-rated: ${highestRated.name} (${highestRated.rating}★)."
            }
        } else {
            "Demo estimate: Compare operating weight and operator inclusion before booking."
        }

        return AssistantRecommendation(
            summary = summary,
            recommendedCategory = inferredCategory,
            suggestedDays = inferredDays,
            matchedEquipment = matches,
            comparisonTip = comparisonTip
        )
    }
}

object SmartPricingCalculator {
    fun buildRecommendations(allEquipment: List<Equipment>, ownerId: String): List<SmartPricingRecommendation> {
        val ownerVehicles = allEquipment.filter { it.ownerId == ownerId }
        return ownerVehicles.map { eq ->
            val peers = allEquipment.filter { it.category == eq.category }
            val avgRate = if (peers.isNotEmpty()) peers.map { it.dailyRateInr }.average() else eq.dailyRateInr.toDouble()
            val marketLow = ((peers.minOfOrNull { it.dailyRateInr } ?: eq.dailyRateInr) * 0.94).roundToInt() / 100 * 100
            val marketHigh = ((peers.maxOfOrNull { it.dailyRateInr } ?: eq.dailyRateInr) * 1.12).roundToInt() / 100 * 100

            val demandDelta = when (eq.location) {
                "Sriperumbudur" -> 14
                "Whitefield" -> 18
                "Hoskote" -> 11
                "Chennai" -> 9
                "Bengaluru" -> 16
                else -> 7
            }
            val rawSuggested = (avgRate * (1.0 + demandDelta / 100.0)).roundToInt()
            val roundedSuggested = ((rawSuggested + 50) / 100) * 100
            val finalSuggested = roundedSuggested.coerceIn(marketLow.coerceAtLeast(eq.dailyRateInr), marketHigh.coerceAtLeast(eq.dailyRateInr + 400))

            val explanation = if (finalSuggested > eq.dailyRateInr) {
                "Demo estimate: Demand in ${eq.location} is up +$demandDelta% this week. Similar ${eq.category.displayName} listings average ${formatInr(avgRate.roundToInt())}/day."
            } else {
                "Demo estimate: Your rate is already well positioned against nearby ${eq.category.displayName} listings in ${eq.location}."
            }

            SmartPricingRecommendation(
                equipmentId = eq.id,
                vehicleName = eq.name,
                currentRateInr = eq.dailyRateInr,
                suggestedRateInr = finalSuggested,
                marketLowInr = marketLow.coerceAtLeast(1000),
                marketHighInr = marketHigh.coerceAtLeast(marketLow + 900),
                comparableCount = peers.size + 4,
                demandDeltaPercent = demandDelta,
                explanation = explanation
            )
        }
    }
}

object DemandForecastProvider {
    fun getForecast(location: String): DemandForecastSummary {
        val base = when (location) {
            "Sriperumbudur" -> listOf(72, 78, 86, 94, 91, 88, 76)
            "Chennai" -> listOf(68, 74, 80, 84, 89, 82, 70)
            "Bengaluru" -> listOf(80, 85, 92, 95, 90, 84, 78)
            "Whitefield" -> listOf(76, 82, 90, 96, 94, 87, 79)
            "Hoskote" -> listOf(62, 68, 75, 81, 85, 79, 71)
            else -> listOf(58, 64, 70, 74, 77, 72, 66)
        }
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val sevenDay = dayLabels.zip(base).map { (d, v) -> DemandForecastPoint(d, v) }
        val thirtyDay = listOf(
            DemandForecastPoint("W1", (base.average()).roundToInt()),
            DemandForecastPoint("W2", (base.average() + 5).roundToInt().coerceAtMost(98)),
            DemandForecastPoint("W3", (base.average() + 9).roundToInt().coerceAtMost(99)),
            DemandForecastPoint("W4", (base.average() + 4).roundToInt().coerceAtMost(95))
        )
        val change = when (location) {
            "Whitefield" -> 18
            "Bengaluru" -> 16
            "Sriperumbudur" -> 14
            "Hoskote" -> 11
            "Chennai" -> 9
            else -> 7
        }
        val popular = when (location) {
            "Sriperumbudur", "Hoskote" -> listOf(
                EquipmentCategory.JCB to 92,
                EquipmentCategory.EXCAVATOR to 84,
                EquipmentCategory.TIPPER_TRUCK to 76,
                EquipmentCategory.ROAD_ROLLER to 61
            )
            "Whitefield", "Bengaluru" -> listOf(
                EquipmentCategory.CRANE to 91,
                EquipmentCategory.EXCAVATOR to 86,
                EquipmentCategory.JCB to 79,
                EquipmentCategory.LORRY to 68
            )
            else -> listOf(
                EquipmentCategory.JCB to 88,
                EquipmentCategory.TIPPER_TRUCK to 80,
                EquipmentCategory.LORRY to 72,
                EquipmentCategory.BULLDOZER to 58
            )
        }
        return DemandForecastSummary(
            location = location,
            sevenDayPoints = sevenDay,
            thirtyDayPoints = thirtyDay,
            demandChangePercent = change,
            popularCategories = popular,
            peakDays = listOf("Wednesday", "Thursday", "Friday")
        )
    }
}
