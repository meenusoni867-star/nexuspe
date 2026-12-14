package com.paypulse.app.domain

enum class TransactionType {
    SENT,
    RECEIVED,
    BILL_PAYMENT,
    SELF_TRANSFER
}

enum class TransactionStatus {
    SUCCESS,
    FAILED,
    PENDING
}

data class BankAccount(
    val id: String,
    val bankName: String,
    val accountType: String,
    val maskedNumber: String,
    val ifsc: String,
    val balanceInr: Double,
    val isPrimary: Boolean = false
)

data class UpiContact(
    val id: String,
    val name: String,
    val upiId: String,
    val phone: String
)

data class Transaction(
    val id: String,
    val utr: String,
    val counterpartyName: String,
    val counterpartyUpiId: String,
    val amountInr: Double,
    val type: TransactionType,
    val status: TransactionStatus,
    val timestampLabel: String,
    val accountLabel: String,
    val note: String = ""
)

data class AutoPayMandate(
    val id: String,
    val merchant: String,
    val category: String,
    val amountInr: Double,
    val nextDraftDate: String,
    val accountLabel: String,
    val isActive: Boolean = true
)

data class PaymentRequest(
    val recipientName: String,
    val recipientUpiId: String,
    val amountInr: Double,
    val accountId: String,
    val note: String,
    val type: TransactionType = TransactionType.SENT
)

data class PaymentReceipt(
    val transaction: Transaction,
    val failureReason: String? = null
)
