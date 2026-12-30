package com.buildfleet.domain.model

object Validators {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val indianPhoneRegex = Regex("^[6-9]\\d{9}$")
    private val regNumberRegex = Regex("^[A-Z]{2}[- ]?\\d{2}[- ]?[A-Z]{1,2}[- ]?\\d{4}$")

    fun validateFullName(name: String): String? = when {
        name.trim().isEmpty() -> "Full name is required"
        name.trim().length < 3 -> "Enter at least 3 characters"
        else -> null
    }

    fun validateEmail(email: String): String? = when {
        email.trim().isEmpty() -> "Email address is required"
        !emailRegex.matches(email.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun validateIndianPhone(phone: String): String? {
        val digits = phone.filter { it.isDigit() }.removePrefix("91")
        return when {
            digits.isEmpty() -> "Mobile number is required"
            !indianPhoneRegex.matches(digits) -> "Enter a valid 10-digit Indian mobile number"
            else -> null
        }
    }

    fun validateLoginIdentifier(identifier: String): String? {
        val trimmed = identifier.trim()
        if (trimmed.isEmpty()) return "Enter your mobile number or email"
        val digits = trimmed.filter { it.isDigit() }
        return if (trimmed.contains("@")) {
            validateEmail(trimmed)
        } else if (digits.length >= 10) {
            validateIndianPhone(trimmed)
        } else {
            "Enter a valid email or 10-digit mobile number"
        }
    }

    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    fun validateDailyRate(rateText: String): String? {
        val rate = rateText.trim().toIntOrNull()
        return when {
            rate == null -> "Enter a valid numeric daily rate"
            rate < 500 -> "Daily rate must be at least ₹500"
            rate > 250000 -> "Daily rate seems too high"
            else -> null
        }
    }

    fun validateRegistrationNumber(reg: String): String? {
        val clean = reg.trim().uppercase()
        return when {
            clean.isEmpty() -> "Registration number is required"
            !regNumberRegex.matches(clean) -> "Use format like TN-21-BX-4520"
            else -> null
        }
    }

    fun validateLocation(location: String): String? =
        if (location.trim().isEmpty()) "Location is required" else null

    fun validateRentalDays(days: Int): String? = when {
        days < 1 -> "Select at least 1 rental day"
        days > 90 -> "Maximum demo booking duration is 90 days"
        else -> null
    }

    fun validateVehicleSpec(value: String, label: String): String? =
        if (value.trim().isEmpty()) "$label is required" else null
}
