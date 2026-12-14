package com.paypulse.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paypulse.app.data.MockBankingRepository
import com.paypulse.app.domain.AutoPayMandate
import com.paypulse.app.domain.BankAccount
import com.paypulse.app.domain.PaymentReceipt
import com.paypulse.app.domain.PaymentRequest
import com.paypulse.app.domain.PaymentValidator
import com.paypulse.app.domain.Transaction
import com.paypulse.app.domain.TransactionStatus
import com.paypulse.app.domain.TransactionType
import com.paypulse.app.domain.UpiContact
import com.paypulse.app.domain.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale

enum class HistoryFilter(val label: String) {
    ALL("All"),
    SENT("Sent"),
    RECEIVED("Received"),
    BILLS("Bills"),
    FAILED("Failed")
}

data class BankingUiState(
    val isUnlocked: Boolean = false,
    val lockError: String? = null,
    val accounts: List<BankAccount> = emptyList(),
    val contacts: List<UpiContact> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val mandates: List<AutoPayMandate> = emptyList(),
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val historySearch: String = "",
    val revealedBalanceAccountIds: Set<String> = emptySet(),
    val balancePinError: String? = null,
    val paymentDraftRecipientName: String = "",
    val paymentDraftUpiId: String = "",
    val paymentDraftAmount: String = "",
    val paymentDraftNote: String = "",
    val paymentDraftType: TransactionType = TransactionType.SENT,
    val paymentFormError: String? = null,
    val activeReceipt: PaymentReceipt? = null
) {
    val filteredTransactions: List<Transaction>
        get() = transactions.filter { tx ->
            val matchesFilter = when (historyFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.SENT -> tx.type == TransactionType.SENT || tx.type == TransactionType.SELF_TRANSFER
                HistoryFilter.RECEIVED -> tx.type == TransactionType.RECEIVED
                HistoryFilter.BILLS -> tx.type == TransactionType.BILL_PAYMENT
                HistoryFilter.FAILED -> tx.status == TransactionStatus.FAILED
            }
            val q = historySearch.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                tx.counterpartyName.lowercase().contains(q) ||
                tx.counterpartyUpiId.lowercase().contains(q) ||
                tx.utr.contains(q)
            matchesFilter && matchesSearch
        }
}

class BankingViewModel(
    private val repository: MockBankingRepository = MockBankingRepository()
) : ViewModel() {

    private val localState = MutableStateFlow(BankingUiState())

    val uiState: StateFlow<BankingUiState> = combine(
        localState,
        repository.accounts,
        repository.contacts,
        repository.transactions,
        repository.mandates
    ) { local, accounts, contacts, transactions, mandates ->
        local.copy(
            accounts = accounts,
            contacts = contacts,
            transactions = transactions,
            mandates = mandates
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BankingUiState()
    )

    fun unlockWithPin(pin: String) {
        if (repository.verifyAppMpin(pin)) {
            localState.update { it.copy(isUnlocked = true, lockError = null) }
        } else {
            localState.update { it.copy(lockError = "Incorrect MPIN. Try ${MockBankingRepository.DEMO_APP_MPIN}.") }
        }
    }

    fun unlockWithBiometric() {
        localState.update { it.copy(isUnlocked = true, lockError = null) }
    }

    fun lockApp() {
        localState.update {
            it.copy(
                isUnlocked = false,
                revealedBalanceAccountIds = emptySet(),
                lockError = null
            )
        }
    }

    fun preparePayment(
        name: String = "",
        upiId: String = "",
        amount: String = "",
        note: String = "",
        type: TransactionType = TransactionType.SENT
    ) {
        localState.update {
            it.copy(
                paymentDraftRecipientName = name,
                paymentDraftUpiId = upiId,
                paymentDraftAmount = amount,
                paymentDraftNote = note,
                paymentDraftType = type,
                paymentFormError = null,
                activeReceipt = null
            )
        }
    }

    fun updateDraft(upiId: String, name: String, amount: String, note: String) {
        localState.update {
            it.copy(
                paymentDraftUpiId = upiId,
                paymentDraftRecipientName = name,
                paymentDraftAmount = amount,
                paymentDraftNote = note,
                paymentFormError = null
            )
        }
    }

    fun validateDraftForPin(selectedAccountId: String): Boolean {
        val state = uiState.value
        val account = state.accounts.firstOrNull { it.id == selectedAccountId }
        if (account == null) {
            localState.update { it.copy(paymentFormError = "Select a bank account.") }
            return false
        }
        val recipientCheck = PaymentValidator.validateRecipient(state.paymentDraftUpiId)
        if (recipientCheck is ValidationResult.Invalid) {
            localState.update { it.copy(paymentFormError = recipientCheck.message) }
            return false
        }
        val amountCheck = PaymentValidator.validateAmount(state.paymentDraftAmount, account.balanceInr)
        if (amountCheck is ValidationResult.Invalid) {
            localState.update { it.copy(paymentFormError = amountCheck.message) }
            return false
        }
        localState.update { it.copy(paymentFormError = null) }
        return true
    }

    fun submitPaymentWithPin(selectedAccountId: String, upiPin: String) {
        val state = uiState.value
        val amount = state.paymentDraftAmount.trim().toDoubleOrNull() ?: 0.0
        val recipientDisplay = state.paymentDraftRecipientName.ifBlank {
            state.paymentDraftUpiId.substringBefore("@").ifBlank { state.paymentDraftUpiId }
        }
        val receipt = repository.executePayment(
            request = PaymentRequest(
                recipientName = recipientDisplay,
                recipientUpiId = state.paymentDraftUpiId.trim(),
                amountInr = amount,
                accountId = selectedAccountId,
                note = state.paymentDraftNote.trim(),
                type = state.paymentDraftType
            ),
            upiPin = upiPin
        )
        localState.update { it.copy(activeReceipt = receipt) }
    }

    fun clearReceipt() {
        localState.update {
            it.copy(
                activeReceipt = null,
                paymentDraftAmount = "",
                paymentDraftNote = "",
                paymentFormError = null
            )
        }
    }

    fun revealBalance(accountId: String, upiPin: String): Boolean {
        return if (upiPin == MockBankingRepository.DEMO_UPI_PIN) {
            localState.update {
                it.copy(
                    revealedBalanceAccountIds = it.revealedBalanceAccountIds + accountId,
                    balancePinError = null
                )
            }
            true
        } else {
            localState.update {
                it.copy(balancePinError = "Incorrect UPI PIN. Demo PIN is ${MockBankingRepository.DEMO_UPI_PIN}.")
            }
            false
        }
    }

    fun clearBalanceError() {
        localState.update { it.copy(balancePinError = null) }
    }

    fun setPrimaryAccount(accountId: String) {
        repository.setPrimaryAccount(accountId)
    }

    fun toggleMandate(mandateId: String) {
        repository.toggleMandate(mandateId)
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        localState.update { it.copy(historyFilter = filter) }
    }

    fun setHistorySearch(query: String) {
        localState.update { it.copy(historySearch = query) }
    }

    companion object {
        private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        fun formatInr(amount: Double): String = inrFormat.format(amount)
    }
}
