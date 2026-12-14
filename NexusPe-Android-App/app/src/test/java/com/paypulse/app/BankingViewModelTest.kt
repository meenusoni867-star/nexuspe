package com.paypulse.app

import com.paypulse.app.data.MockBankingRepository
import com.paypulse.app.domain.TransactionStatus
import com.paypulse.app.ui.BankingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BankingViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun unlockWithCorrectPin_unlocksApp() {
        val vm = BankingViewModel(MockBankingRepository())
        vm.unlockWithPin(MockBankingRepository.DEMO_APP_MPIN)
        assertTrue(vm.uiState.value.isUnlocked)
    }

    @Test
    fun unlockWithWrongPin_staysLocked() {
        val vm = BankingViewModel(MockBankingRepository())
        vm.unlockWithPin("0000")
        assertFalse(vm.uiState.value.isUnlocked)
    }

    @Test
    fun successfulPayment_debitsBalanceAndAddsTransaction() {
        val repo = MockBankingRepository()
        val initialBalance = repo.accounts.value.first().balanceInr
        val vm = BankingViewModel(repo)
        vm.preparePayment("Chai Point", "chaipoint.pos@paytm", "100", "Chai")
        vm.submitPaymentWithPin("acc_hdfc", MockBankingRepository.DEMO_UPI_PIN)

        val receipt = vm.uiState.value.activeReceipt
        assertEquals(TransactionStatus.SUCCESS, receipt?.transaction?.status)
        assertEquals(initialBalance - 100.0, repo.accounts.value.first().balanceInr, 0.01)
    }
}
