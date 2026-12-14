package com.paypulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paypulse.app.ui.BankingUiState
import com.paypulse.app.ui.BankingViewModel
import com.paypulse.app.ui.components.PinVerificationDialog
import com.paypulse.app.ui.theme.PulsePurple

@Composable
fun BalanceScreen(
    uiState: BankingUiState,
    onRevealBalance: (accountId: String, pin: String) -> Boolean,
    onClearError: () -> Unit,
    onSetPrimary: (accountId: String) -> Unit
) {
    var pendingAccountId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Linked Bank Accounts", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Tap Check Balance and verify with UPI PIN to reveal live balance.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(uiState.accounts, key = { it.id }) { account ->
            val revealed = account.id in uiState.revealedBalanceAccountIds
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(account.bankName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${account.accountType} • ${account.maskedNumber} • IFSC ${account.ifsc}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (account.isPrimary) {
                            AssistChip(onClick = {}, label = { Text("Primary") })
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (revealed) {
                            Text(
                                text = BankingViewModel.formatInr(account.balanceInr),
                                style = MaterialTheme.typography.headlineSmall,
                                color = PulsePurple,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Button(onClick = {
                                onClearError()
                                pendingAccountId = account.id
                            }) {
                                Text("Check Balance")
                            }
                        }
                        if (!account.isPrimary) {
                            TextButton(onClick = { onSetPrimary(account.id) }) {
                                Text("Set Primary")
                            }
                        }
                    }
                }
            }
        }
    }

    val targetId = pendingAccountId
    if (targetId != null) {
        PinVerificationDialog(
            title = "Verify UPI PIN",
            subtitle = "Enter UPI PIN to fetch account balance.",
            errorMessage = uiState.balancePinError,
            onDismiss = {
                onClearError()
                pendingAccountId = null
            },
            onConfirmPin = { pin ->
                if (onRevealBalance(targetId, pin)) {
                    pendingAccountId = null
                }
            }
        )
    }
}
