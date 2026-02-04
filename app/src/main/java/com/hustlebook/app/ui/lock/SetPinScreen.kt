package com.hustlebook.app.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
fun SetPinScreen(
    onPinSet: () -> Unit,
    onCancel: () -> Unit,
    onSetPin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(0) } // 0 = enter, 1 = confirm
    var mismatch by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            if (step == 0) stringResource(R.string.enter_4_digit_pin) else stringResource(R.string.confirm_pin),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        val current = if (step == 0) pin else confirm
        Text(
            "••••".take(current.length).padEnd(4, '○'),
            style = MaterialTheme.typography.titleLarge
        )
        if (mismatch) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.pins_dont_match), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (n in 1..9) {
                OutlinedButton(
                    onClick = {
                        if (current.length < 4) {
                            if (step == 0) pin += n.toString() else confirm += n.toString()
                            mismatch = false
                            val cur = if (step == 0) pin else confirm
                            if (cur.length == 4) {
                                if (step == 0) step = 1
                                else {
                                    if (pin == confirm) {
                                        onSetPin(pin)
                                        onPinSet()
                                    } else { mismatch = true; confirm = "" }
                                }
                            }
                        }
                    },
                    modifier = Modifier.size(64.dp)
                ) { Text("$n") }
                if (n % 3 == 0) Spacer(modifier = Modifier.height(8.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            OutlinedButton(
                onClick = {
                    if (current.length < 4) {
                        if (step == 0) pin += "0" else confirm += "0"
                        mismatch = false
                        val cur = if (step == 0) pin else confirm
                        if (cur.length == 4) {
                            if (step == 0) step = 1
                            else {
                                if (pin == confirm) { onSetPin(pin); onPinSet() }
                                else { mismatch = true; confirm = "" }
                            }
                        }
                    }
                },
                modifier = Modifier.size(64.dp)
            ) { Text("0") }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = { pin = ""; confirm = ""; step = 0; mismatch = false }) { Text("Clear") }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onCancel) { Text("Cancel") }
    }
}
