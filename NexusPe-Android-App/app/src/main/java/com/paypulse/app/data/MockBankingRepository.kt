package com.paypulse.app.data

import com.paypulse.app.domain.AutoPayMandate
import com.paypulse.app.domain.BankAccount
import com.paypulse.app.domain.PaymentReceipt
import com.paypulse.app.domain.PaymentRequest
import com.paypulse.app.domain.Transaction
import com.paypulse.app.domain.TransactionStatus
import com.paypulse.app.domain.TransactionType
import com.paypulse.app.domain.UpiContact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Local in-memory sandbox repository for demonstration.
 * In production, replace with encrypted Room cache + TLS/certificate-pinned NPCI/PSP backend APIs.
 */
class MockBankingRepository {

    companion object {
        const val DEMO_APP_MPIN = "1234"
        const val DEMO_UPI_PIN = "1234"
        const val USER_NAME = "Aarav Sharma"
        const val USER_UPI_ID = "aarav.sharma@nexuspe"
    }

    private val _accounts = MutableStateFlow(
        listOf(
            BankAccount(
                id = "acc_hdfc",
                bankName = "HDFC Bank",
                accountType = "Savings",
                maskedNumber = "•••• 4821",
                ifsc = "HDFC0001042",
                balanceInr = 48_650.75,
                isPrimary = true
            ),
            BankAccount(
                id = "acc_sbi",
                bankName = "State Bank of India",
                accountType = "Savings",
                maskedNumber = "•••• 9104",
                ifsc = "SBIN0004312",
                balanceInr = 22_140.00,
                isPrimary = false
            ),
            BankAccount(
                id = "acc_icici",
                bankName = "ICICI Bank",
                accountType = "Salary",
                maskedNumber = "•••• 3319",
                ifsc = "ICIC0000215",
                balanceInr = 1_15_400.50,
                isPrimary = false
            )
        )
    )
    val accounts: StateFlow<List<BankAccount>> = _accounts.asStateFlow()

    private val _contacts = MutableStateFlow(
        listOf(
            UpiContact("c1", "Priya Nair", "priya.nair@okicici", "9876543210"),
            UpiContact("c2", "Rohan Verma", "rohan.v@ybl", "9811223344"),
            UpiContact("c3", "Chai Wala", "chaiwala@ybl", "9900112233"),
            UpiContact("c4", "Jaipur Metro", "jmrcl.upi@sbi", "9829011223")
        )
    )
    val contacts: StateFlow<List<UpiContact>> = _contacts.asStateFlow()

    private val _transactions = MutableStateFlow(
        listOf(
            Transaction(
                id = "tx_101",
                utr = "634819204511",
                counterpartyName = "Airtel Black",
                counterpartyUpiId = "airtel.bb@axisbank",
                amountInr = 742.22,
                type = TransactionType.BILL_PAYMENT,
                status = TransactionStatus.SUCCESS,
                timestampLabel = "07 Dec, 09:14 AM",
                accountLabel = "HDFC Bank ••4821",
                note = "WiFi + DTH Monthly Bill"
            ),
            Transaction(
                id = "tx_102",
                utr = "634710984122",
                counterpartyName = "Priya Nair",
                counterpartyUpiId = "priya.nair@okicici",
                amountInr = 1_250.00,
                type = TransactionType.RECEIVED,
                status = TransactionStatus.SUCCESS,
                timestampLabel = "05 Dec, 06:42 PM",
                accountLabel = "HDFC Bank ••4821",
                note = "Dinner split"
            ),
            Transaction(
                id = "tx_103",
                utr = "634592018433",
                counterpartyName = "JVVNL Electricity",
                counterpartyUpiId = "jvvnl.bill@sbi",
                amountInr = 2_480.00,
                type = TransactionType.BILL_PAYMENT,
                status = TransactionStatus.SUCCESS,
                timestampLabel = "02 Dec, 11:05 AM",
                accountLabel = "SBI ••9104",
                note = "Home electricity bill"
            ),
            Transaction(
                id = "tx_104",
                utr = "634401928344",
                counterpartyName = "Rohan Verma",
                counterpartyUpiId = "rohan.v@ybl",
                amountInr = 500.00,
                type = TransactionType.SENT,
                status = TransactionStatus.FAILED,
                timestampLabel = "30 Nov, 08:20 PM",
                accountLabel = "HDFC Bank ••4821",
                note = "Bank server timeout (demo)"
            )
        )
    )
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _mandates = MutableStateFlow(
        listOf(
            AutoPayMandate("m1", "Airtel Black", "Broadband & DTH", 742.22, "07 Jan 2027", "HDFC ••4821", true),
            AutoPayMandate("m2", "Netflix India", "Entertainment", 649.00, "18 Dec 2026", "ICICI ••3319", true),
            AutoPayMandate("m3", "LIC Term Plan", "Insurance", 1_850.00, "01 Jan 2027", "SBI ••9104", true)
        )
    )
    val mandates: StateFlow<List<AutoPayMandate>> = _mandates.asStateFlow()

    fun verifyAppMpin(pin: String): Boolean = pin == DEMO_APP_MPIN

    fun setPrimaryAccount(accountId: String) {
        _accounts.update { list ->
            list.map { it.copy(isPrimary = it.id == accountId) }
        }
    }

    fun toggleMandate(mandateId: String) {
        _mandates.update { list ->
            list.map { if (it.id == mandateId) it.copy(isActive = !it.isActive) else it }
        }
    }

    fun executePayment(request: PaymentRequest, upiPin: String): PaymentReceipt {
        val account = _accounts.value.firstOrNull { it.id == request.accountId }
            ?: return failedReceipt(request, "Selected bank account not found.", "Unknown Account")

        val nowLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())
        val utr = "6349" + Random.nextInt(10000000, 99999999).toString()

        if (upiPin != DEMO_UPI_PIN) {
            val failedTx = Transaction(
                id = "tx_${System.currentTimeMillis()}",
                utr = utr,
                counterpartyName = request.recipientName,
                counterpartyUpiId = request.recipientUpiId,
                amountInr = request.amountInr,
                type = request.type,
                status = TransactionStatus.FAILED,
                timestampLabel = nowLabel,
                accountLabel = "${account.bankName} ${account.maskedNumber.takeLast(6)}",
                note = "Incorrect UPI PIN"
            )
            _transactions.update { listOf(failedTx) + it }
            return PaymentReceipt(failedTx, "Incorrect UPI PIN. Demo PIN is $DEMO_UPI_PIN.")
        }

        if (request.amountInr > account.balanceInr) {
            val failedTx = Transaction(
                id = "tx_${System.currentTimeMillis()}",
                utr = utr,
                counterpartyName = request.recipientName,
                counterpartyUpiId = request.recipientUpiId,
                amountInr = request.amountInr,
                type = request.type,
                status = TransactionStatus.FAILED,
                timestampLabel = nowLabel,
                accountLabel = "${account.bankName} ${account.maskedNumber.takeLast(6)}",
                note = "Insufficient balance"
            )
            _transactions.update { listOf(failedTx) + it }
            return PaymentReceipt(failedTx, "Insufficient balance in ${account.bankName}.")
        }

        _accounts.update { list ->
            list.map {
                if (it.id == account.id) it.copy(balanceInr = it.balanceInr - request.amountInr)
                else it
            }
        }

        val successTx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            utr = utr,
            counterpartyName = request.recipientName,
            counterpartyUpiId = request.recipientUpiId,
            amountInr = request.amountInr,
            type = request.type,
            status = TransactionStatus.SUCCESS,
            timestampLabel = nowLabel,
            accountLabel = "${account.bankName} ${account.maskedNumber.takeLast(6)}",
            note = request.note.ifBlank { "UPI Payment" }
        )
        _transactions.update { listOf(successTx) + it }
        return PaymentReceipt(successTx, null)
    }

    private fun failedReceipt(request: PaymentRequest, reason: String, accountLabel: String): PaymentReceipt {
        val nowLabel = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).format(Date())
        val tx = Transaction(
            id = "tx_${System.currentTimeMillis()}",
            utr = "000000000000",
            counterpartyName = request.recipientName,
            counterpartyUpiId = request.recipientUpiId,
            amountInr = request.amountInr,
            type = request.type,
            status = TransactionStatus.FAILED,
            timestampLabel = nowLabel,
            accountLabel = accountLabel,
            note = reason
        )
        return PaymentReceipt(tx, reason)
    }
}
