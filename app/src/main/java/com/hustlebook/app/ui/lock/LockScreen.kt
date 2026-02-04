package com.hustlebook.app.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hustlebook.app.R

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    onVerify: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.enter_pin),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "••••".take(pin.length).padEnd(4, '○'),
            style = MaterialTheme.typography.titleLarge
        )
        if (error) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(R.string.wrong_pin),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in 1..9) {
                OutlinedButton(
                    onClick = {
                        if (pin.length < 4) {
                            pin += n.toString()
                            error = false
                            if (pin.length == 4) {
                                if (onVerify(pin)) onUnlocked()
                                else { error = true; pin = "" }
                            }
                        }
                    },
                    modifier = Modifier.size(64.dp)
                ) { Text("$n") }
                if (n % 3 == 0) Spacer(modifier = Modifier.height(8.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = { if (pin.length < 4) { pin += "0"; error = false; if (pin.length == 4) { if (onVerify(pin)) onUnlocked() else { error = true; pin = "" } } } },
                modifier = Modifier.size(64.dp)
            ) { Text("0") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = { pin = ""; error = false }) {
            Text(stringResource(R.string.clear))
        }
    }
}
