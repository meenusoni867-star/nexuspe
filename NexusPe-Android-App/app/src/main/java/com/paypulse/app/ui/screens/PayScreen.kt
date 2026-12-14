package com.paypulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.paypulse.app.domain.PaymentReceipt
import com.paypulse.app.domain.TransactionStatus
import com.paypulse.app.ui.BankingUiState
import com.paypulse.app.ui.BankingViewModel
import com.paypulse.app.ui.components.PinVerificationDialog
import com.paypulse.app.ui.theme.ErrorRed
import com.paypulse.app.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayScreen(
    uiState: BankingUiState,
    onBack: () -> Unit,
    onDraftChange: (upiId: String, name: String, amount: String, note: String) -> Unit,
    onValidateForPin: (accountId: String) -> Boolean,
    onSubmitWithPin: (accountId: String, pin: String) -> Unit,
    onDoneReceipt: () -> Unit
) {
    val defaultAccountId = uiState.accounts.firstOrNull { it.isPrimary }?.id
        ?: uiState.accounts.firstOrNull()?.id.orEmpty()
    var selectedAccountId by remember(defaultAccountId) { mutableStateOf(defaultAccountId) }
    var showPinDialog by remember { mutableStateOf(false) }

    val receipt = uiState.activeReceipt
    if (receipt != null) {
        ReceiptView(receipt = receipt, onDone = onDoneReceipt)
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Money / Pay") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = uiState.paymentDraftUpiId,
                onValueChange = {
                    onDraftChange(
                        it,
                        uiState.paymentDraftRecipientName,
                        uiState.paymentDraftAmount,
                        uiState.paymentDraftNote
                    )
                },
                label = { Text("Recipient UPI ID or 10-digit Mobile") },
                placeholder = { Text("e.g. priya.nair@okicici") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.paymentDraftAmount,
                onValueChange = {
                    onDraftChange(
                        uiState.paymentDraftUpiId,
                        uiState.paymentDraftRecipientName,
                        it,
                        uiState.paymentDraftNote
                    )
                },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("100", "500", "1000", "2000").forEach { preset ->
                    AssistChip(
                        onClick = {
                            onDraftChange(
                                uiState.paymentDraftUpiId,
                                uiState.paymentDraftRecipientName,
                                preset,
                                uiState.paymentDraftNote
                            )
                        },
                        label = { Text("₹$preset") }
                    )
                }
            }

            OutlinedTextField(
                value = uiState.paymentDraftNote,
                onValueChange = {
                    onDraftChange(
                        uiState.paymentDraftUpiId,
                        uiState.paymentDraftRecipientName,
                        uiState.paymentDraftAmount,
                        it
                    )
                },
                label = { Text("Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Debit From", style = MaterialTheme.typography.titleMedium)

            uiState.accounts.forEach { account ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedAccountId = account.id },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAccountId == account.id,
                            onClick = { selectedAccountId = account.id }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${account.bankName} ${account.maskedNumber}", fontWeight = FontWeight.Medium)
                            Text(
                                "Available: ${BankingViewModel.formatInr(account.balanceInr)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!uiState.paymentFormError.isNullOrBlank()) {
                Text(
                    text = uiState.paymentFormError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    if (onValidateForPin(selectedAccountId)) {
                        showPinDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Proceed to Pay", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showPinDialog) {
        PinVerificationDialog(
            title = "Enter UPI PIN",
            subtitle = "Authorizing ${BankingViewModel.formatInr(uiState.paymentDraftAmount.toDoubleOrNull() ?: 0.0)} to ${uiState.paymentDraftUpiId}",
            onDismiss = { showPinDialog = false },
            onConfirmPin = { pin ->
                showPinDialog = false
                onSubmitWithPin(selectedAccountId, pin)
            }
        )
    }
}

@Composable
private fun ReceiptView(receipt: PaymentReceipt, onDone: () -> Unit) {
    val isSuccess = receipt.transaction.status == TransactionStatus.SUCCESS
    val accent = if (isSuccess) SuccessGreen else ErrorRed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(52.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSuccess) "Payment Successful" else "Payment Failed",
            style = MaterialTheme.typography.headlineSmall,
            color = accent
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = BankingViewModel.formatInr(receipt.transaction.amountInr),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "To ${receipt.transaction.counterpartyName} (${receipt.transaction.counterpartyUpiId})",
            style = MaterialTheme.typography.bodyLarge
        )
        if (!receipt.failureReason.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = receipt.failureReason,
                color = ErrorRed,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("UTR / Reference: ${receipt.transaction.utr}", style = MaterialTheme.typography.bodyMedium)
                Text("Account: ${receipt.transaction.accountLabel}", style = MaterialTheme.typography.bodyMedium)
                Text("Time: ${receipt.transaction.timestampLabel}", style = MaterialTheme.typography.bodyMedium)
                Text("Note: ${receipt.transaction.note}", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Done")
        }
    }
}
