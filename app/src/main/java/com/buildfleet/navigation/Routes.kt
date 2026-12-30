package com.buildfleet.navigation

object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val ROLE_SELECTION = "role_selection"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val CUSTOMER_HOME = "customer_home"
    const val EXPLORE_EQUIPMENT = "explore_equipment"
    const val EQUIPMENT_DETAILS = "equipment_details/{equipmentId}"
    const val BOOKING_FLOW = "booking_flow/{equipmentId}"
    const val AI_ASSISTANT = "ai_assistant"
    const val CUSTOMER_BOOKINGS = "customer_bookings"

    const val OWNER_DASHBOARD = "owner_dashboard"
    const val FLEET_MANAGEMENT = "fleet_management"
    const val ADD_VEHICLE = "add_vehicle"
    const val EDIT_VEHICLE = "edit_vehicle/{equipmentId}"
    const val RENTAL_REQUESTS = "rental_requests"
    const val RENTAL_PROGRESS = "rental_progress"
    const val OWNER_EARNINGS = "owner_earnings"
    const val SMART_PRICING = "smart_pricing"
    const val DEMAND_PREDICTION = "demand_prediction"

    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"

    fun equipmentDetails(equipmentId: String) = "equipment_details/$equipmentId"
    fun bookingFlow(equipmentId: String) = "booking_flow/$equipmentId"
    fun editVehicle(equipmentId: String) = "edit_vehicle/$equipmentId"
}
