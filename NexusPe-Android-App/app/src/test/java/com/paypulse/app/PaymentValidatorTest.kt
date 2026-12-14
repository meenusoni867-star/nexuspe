package com.paypulse.app

import com.paypulse.app.domain.PaymentValidator
import com.paypulse.app.domain.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentValidatorTest {

    @Test
    fun validUpiId_passes() {
        assertTrue(PaymentValidator.validateRecipient("priya.nair@okicici") is ValidationResult.Valid)
    }

    @Test
    fun validIndianMobile_passes() {
        assertTrue(PaymentValidator.validateRecipient("9876543210") is ValidationResult.Valid)
    }

    @Test
    fun invalidRecipient_fails() {
        assertTrue(PaymentValidator.validateRecipient("not_a_upi") is ValidationResult.Invalid)
    }

    @Test
    fun amountExceedingBalance_fails() {
        val result = PaymentValidator.validateAmount("5000", availableBalance = 1200.0)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun amountExceedingUpiLimit_fails() {
        val result = PaymentValidator.validateAmount("150000", availableBalance = 200_000.0)
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun validAmount_passes() {
        val result = PaymentValidator.validateAmount("742.22", availableBalance = 5000.0)
        assertTrue(result is ValidationResult.Valid)
    }
}
