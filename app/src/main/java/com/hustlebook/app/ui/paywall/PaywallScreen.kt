package com.hustlebook.app.ui.paywall

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PaywallScreen(
    onMonthly: () -> Unit,
    onAnnual: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Go Pro 🚀",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Unlock tools that save you time:",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            FeatureItem("🎙 Add by voice")
            FeatureItem("📸 Scan WhatsApp receipts")
            FeatureItem("📊 Unlimited history")
            FeatureItem("🧾 Tax estimate")
            FeatureItem("📤 Share summaries")
        }

        Column {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onMonthly
            ) {
                Text("Start Monthly – R49")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAnnual
            ) {
                Text("Save with Annual – R499")
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onClose) {
                Text("Maybe later")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Cancel anytime",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FeatureItem(text: String) {
    Text("✓ $text", fontSize = 16.sp, modifier = Modifier.padding(vertical = 2.dp))
}
