package com.hustlebook.app.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hustlebook.app.data.MonthlySummary

@Composable
fun SummaryScreen(
    summary: MonthlySummary,
    monthLabel: String,
    estimatedTax: Double,
    currencySymbol: String,
    onShare: () -> Unit,
    onThisMonth: () -> Unit,
    onLastMonth: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text("$monthLabel Summary", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onThisMonth) { Text("This month") }
            OutlinedButton(onClick = onLastMonth) { Text("Last month") }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SummaryRow("Income", summary.income, currencySymbol)
                SummaryRow("Expenses", summary.expense, currencySymbol)
                SummaryRow("Profit", summary.profit, currencySymbol, bold = true)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Estimated tax (not official): $currencySymbol ${"%.2f".format(estimatedTax)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
            Text("Share summary")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(modifier = Modifier.weight(1f), onClick = onExportCsv) { Text("Export CSV") }
            OutlinedButton(modifier = Modifier.weight(1f), onClick = onExportPdf) { Text("Export PDF") }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: Double,
    currencySymbol: String,
    bold: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            "$currencySymbol ${"%.2f".format(value)}",
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
