package com.paypulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paypulse.app.domain.Transaction
import com.paypulse.app.domain.TransactionStatus
import com.paypulse.app.domain.TransactionType
import com.paypulse.app.ui.BankingUiState
import com.paypulse.app.ui.BankingViewModel
import com.paypulse.app.ui.HistoryFilter
import com.paypulse.app.ui.theme.ErrorRed
import com.paypulse.app.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: BankingUiState,
    onSelectFilter: (HistoryFilter) -> Unit,
    onSearchChange: (String) -> Unit
) {
    var selectedTx by remember { mutableStateOf<Transaction?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("Transaction History", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = uiState.historySearch,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search by name, UPI ID, or UTR") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HistoryFilter.entries) { filter ->
                FilterChip(
                    selected = uiState.historyFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label) }
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.filteredTransactions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No matching transactions", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Try clearing your search or filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.filteredTransactions, key = { it.id }) { tx ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTx = tx },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.counterpartyName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${tx.timestampLabel} • ${tx.accountLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (tx.status == TransactionStatus.FAILED) {
                                    Text("Failed", color = ErrorRed, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            val prefix = if (tx.type == TransactionType.RECEIVED) "+" else "-"
                            val amountColor = when {
                                tx.status == TransactionStatus.FAILED -> ErrorRed
                                tx.type == TransactionType.RECEIVED -> SuccessGreen
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            Text(
                                text = "$prefix${BankingViewModel.formatInr(tx.amountInr)}",
                                color = amountColor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    val tx = selectedTx
    if (tx != null) {
        ModalBottomSheet(onDismissRequest = { selectedTx = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tx.counterpartyName, style = MaterialTheme.typography.headlineSmall)
                Text(BankingViewModel.formatInr(tx.amountInr), style = MaterialTheme.typography.headlineLarge)
                Text("Status: ${tx.status.name}")
                Text("UPI ID: ${tx.counterpartyUpiId}")
                Text("UTR Number: ${tx.utr}")
                Text("Account: ${tx.accountLabel}")
                Text("Timestamp: ${tx.timestampLabel}")
                Text("Note: ${tx.note}")
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
