package com.hustlebook.app.ui.home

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hustlebook.app.R
import com.hustlebook.app.data.MonthlySummary
import com.hustlebook.app.data.entity.TransactionEntity

@Composable
fun HomeScreen(
    greeting: String,
    summary: MonthlySummary,
    recent: List<TransactionEntity>,
    monthLabel: String,
    currencySymbol: String,
    onVoiceAdd: () -> Unit,
    onScanReceipt: () -> Unit,
    onManualAdd: () -> Unit,
    onViewHistory: () -> Unit,
    onShareSummary: () -> Unit,
    onSettings: () -> Unit,
    onInvite: () -> Unit = {},
    onRecurring: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onInvite) { Text(stringResource(R.string.invite)) }
                TextButton(onClick = onSettings) { Text(stringResource(R.string.settings)) }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "This month ($monthLabel)",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                SummaryRow("Income", summary.income, currencySymbol)
                SummaryRow("Expenses", summary.expense, currencySymbol)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                SummaryRow("Profit", summary.profit, currencySymbol, bold = true)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionButton(
                text = "🎙 " + stringResource(R.string.add_by_voice),
                modifier = Modifier.weight(1f),
                onClick = onVoiceAdd
            )
            ActionButton(
                text = "📸 " + stringResource(R.string.scan_receipt),
                modifier = Modifier.weight(1f),
                onClick = onScanReceipt
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onManualAdd,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("✏️ " + stringResource(R.string.add_manually))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Recent",
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRecurring) { Text("Recurring") }
                TextButton(onClick = onViewHistory) {
                    Text("View all")
                }
            }
        }
        if (recent.isEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No entries yet 👋",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Add your first one — try voice, scan, or manual entry above.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(recent) { tx ->
                    val line = buildString {
                        append("• ")
                        append(tx.description ?: tx.category)
                        tx.customerName?.let { append(" ($it)") }
                        append(" — $currencySymbol ${"%.2f".format(tx.amount)}")
                    }
                    Text(
                        line,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: Double,
    currencySymbol: String = "R",
    bold: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            "$currencySymbol ${"%.2f".format(value)}",
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(text)
    }
}
