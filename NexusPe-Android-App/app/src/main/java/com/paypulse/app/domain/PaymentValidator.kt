package com.paypulse.app.domain

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

object PaymentValidator {
    private val UPI_REGEX = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$")
    private val PHONE_REGEX = Regex("^[6-9][0-9]{9}$")
    const val MAX_UPI_LIMIT_INR = 100_000.0

    fun isValidUpiId(upiId: String): Boolean = UPI_REGEX.matches(upiId.trim())

    fun isValidIndianMobile(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        val normalized = if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
        return PHONE_REGEX.matches(normalized)
    }

    fun validateRecipient(input: String): ValidationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("Enter a UPI ID or 10-digit mobile number.")
        }
        return if (isValidUpiId(trimmed) || isValidIndianMobile(trimmed)) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid("Enter a valid UPI ID (e.g. name@okaxis) or 10-digit mobile number.")
        }
    }

    fun validateAmount(rawAmount: String, availableBalance: Double): ValidationResult {
        val amount = rawAmount.trim().toDoubleOrNull()
            ?: return ValidationResult.Invalid("Enter a valid amount in ₹.")
        if (amount < 1.0) {
            return ValidationResult.Invalid("Minimum transfer amount is ₹1.")
        }
        if (amount > MAX_UPI_LIMIT_INR) {
            return ValidationResult.Invalid("UPI per-transaction limit is ₹1,00,000.")
        }
        if (amount > availableBalance) {
            return ValidationResult.Invalid("Insufficient balance in selected bank account.")
        }
        return ValidationResult.Valid
    }

    fun validatePin(pin: String): ValidationResult {
        val trimmed = pin.trim()
        return if (trimmed.length in listOf(4, 6) && trimmed.all { it.isDigit() }) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid("Enter a valid 4 or 6 digit PIN.")
        }
    }
}
