package com.buildfleet

import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.EquipmentFilterState
import com.buildfleet.data.model.SortOption
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.data.repository.SeedData
import com.buildfleet.domain.model.PricingCalculator
import com.buildfleet.domain.model.Validators
import com.buildfleet.domain.usecase.DemandForecastProvider
import com.buildfleet.domain.usecase.FilterEquipmentUseCase
import com.buildfleet.domain.usecase.LocalAiRecommendationEngine
import com.buildfleet.domain.usecase.SmartPricingCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildFleetUnitTests {

    @Test
    fun loginValidation_acceptsValidIndianPhoneAndEmail() {
        assertNull(Validators.validateLoginIdentifier("9840123456"))
        assertNull(Validators.validateLoginIdentifier("arjun.mehta@buildfleet.in"))
        assertNotNull(Validators.validateLoginIdentifier("12345"))
        assertNotNull(Validators.validatePassword("123"))
        assertNull(Validators.validatePassword("build123"))
    }

    @Test
    fun registrationValidation_checksNameEmailPhoneRegNo() {
        assertNull(Validators.validateFullName("Arjun Mehta"))
        assertNotNull(Validators.validateFullName("A"))
        assertNull(Validators.validateEmail("owner@balaji.in"))
        assertNotNull(Validators.validateEmail("invalid-email"))
        assertNull(Validators.validateIndianPhone("9841223344"))
        assertNotNull(Validators.validateIndianPhone("1234567890"))
        assertNull(Validators.validateRegistrationNumber("TN-21-BX-4520"))
        assertNotNull(Validators.validateRegistrationNumber("BAD-REG"))
    }

    @Test
    fun equipmentSearchAndFilter_filtersByCategoryLocationAndBudget() {
        val all = SeedData.equipmentList
        val jcbSriperumbudur = FilterEquipmentUseCase(
            all,
            EquipmentFilterState(
                selectedCategory = EquipmentCategory.JCB,
                selectedLocation = "Sriperumbudur",
                maxDailyBudget = 6000,
                availableOnly = true
            )
        )
        assertTrue(jcbSriperumbudur.isNotEmpty())
        assertTrue(jcbSriperumbudur.all {
            it.category == EquipmentCategory.JCB &&
                it.location == "Sriperumbudur" &&
                it.dailyRateInr <= 6000 &&
                it.availability == EquipmentAvailability.AVAILABLE
        })

        val sortedLowest = FilterEquipmentUseCase(
            all,
            EquipmentFilterState(sortOption = SortOption.LOWEST_PRICE)
        )
        assertTrue(sortedLowest.first().dailyRateInr <= sortedLowest.last().dailyRateInr)
    }

    @Test
    fun pricingCalculator_computesOperatorDeliveryAndGstAccurately() {
        val jcb = SeedData.equipmentList.first { it.id == "EQ-101" }
        val withOp = PricingCalculator.calculateBooking(jcb, days = 2, includeOperator = true)
        val withoutOp = PricingCalculator.calculateBooking(jcb, days = 2, includeOperator = false)

        assertEquals(jcb.dailyRateInr * 2, withOp.baseRentalInr)
        assertEquals(jcb.operatorChargePerDayInr * 2, withOp.operatorChargeInr)
        assertEquals(0, withoutOp.operatorChargeInr)
        assertTrue(withOp.totalInr > withoutOp.totalInr)
        assertTrue(withOp.taxInr > 0)
    }

    @Test
    fun aiRecommendationEngine_matchesJcbInSriperumbudur() {
        val rec = LocalAiRecommendationEngine.recommend(
            allEquipment = SeedData.equipmentList,
            projectDescription = "I need a JCB for foundation digging in Sriperumbudur for two days.",
            preferredLocation = "Sriperumbudur",
            budgetPerDay = 6000,
            durationDays = 2,
            operatorNeeded = true
        )
        assertEquals(EquipmentCategory.JCB, rec.recommendedCategory)
        assertEquals(2, rec.suggestedDays)
        assertTrue(rec.matchedEquipment.isNotEmpty())
        assertEquals("EQ-101", rec.matchedEquipment.first().id)
    }

    @Test
    fun smartPricingAndDemandForecast_returnValidRanges() {
        val recs = SmartPricingCalculator.buildRecommendations(SeedData.equipmentList, SeedData.DEMO_OWNER_ID)
        assertTrue(recs.isNotEmpty())
        assertTrue(recs.all { it.marketHighInr >= it.marketLowInr })

        val forecast = DemandForecastProvider.getForecast("Sriperumbudur")
        assertEquals(7, forecast.sevenDayPoints.size)
        assertEquals(4, forecast.thirtyDayPoints.size)
        assertTrue(forecast.popularCategories.isNotEmpty())
    }

    @Test
    fun authRepository_workspaceSwitchPreservesIdentity() {
        val repo = AuthRepository()
        repo.loginAsDemoCustomer()
        assertEquals(UserRole.CUSTOMER, repo.currentUser.value?.activeRole)

        repo.switchRole(UserRole.OWNER)
        assertEquals(UserRole.OWNER, repo.currentUser.value?.activeRole)
        assertEquals("Arjun Mehta", repo.currentUser.value?.fullName)

        repo.logout()
        assertNull(repo.currentUser.value)
    }
}
