package com.hustlebook.app.ui.settings

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hustlebook.app.data.AppPreferences
import com.hustlebook.app.R
import com.hustlebook.app.data.entity.CategoryEntity

@Composable
fun SettingsScreen(
    currencySymbol: String,
    countryCode: String,
    theme: String,
    categories: List<CategoryEntity>,
    restoreSuccess: Boolean?,
    onBack: () -> Unit,
    onCurrencySelect: (String, String) -> Unit,
    onCountrySelect: (String) -> Unit,
    onThemeSelect: (String) -> Unit,
    onAddCategory: (String, String) -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onClearRestoreResult: () -> Unit,
    onInvite: () -> Unit = {},
    pinIsSet: Boolean = false,
    onNavigateSetPin: () -> Unit = {},
    onNavigateDisablePin: () -> Unit = {},
    languageCode: String = "en",
    onLanguageSelect: (String) -> Unit = {},
    lifeOpsLoggedIn: Boolean = false,
    lifeOpsEmail: String? = null,
    onNavigateAccount: () -> Unit = {},
    onSignOutLifeOps: () -> Unit = {},
    onSyncLifeOps: () -> Unit = {},
    lifeOpsSyncMessage: String? = null,
    onClearLifeOpsSyncMessage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryType by remember { mutableStateOf("expense") }

    Column(modifier = modifier.padding(16.dp)) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.language), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("en" to "English", "fr" to "Français", "sw" to "Kiswahili", "zu" to "isiZulu").forEach { (code, label) ->
                OutlinedButton(
                    onClick = { if (languageCode != code) onLanguageSelect(code) }
                ) {
                    Text(if (languageCode == code) "✓ $label" else label)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("light" to stringResource(R.string.light), "dark" to stringResource(R.string.dark), "system" to stringResource(R.string.system)).forEach { (value, label) ->
                OutlinedButton(
                    onClick = { onThemeSelect(value) }
                ) {
                    Text(if (theme == value) "✓ $label" else label)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.currency), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppPreferences.CURRENCIES.forEach { (symbol, code) ->
                OutlinedButton(
                    onClick = { onCurrencySelect(symbol, code) }
                ) {
                    Text(if (symbol == currencySymbol) "✓ $symbol" else symbol)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.country_tax), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ZA" to stringResource(R.string.country_za), "NG" to stringResource(R.string.country_ng), "KE" to stringResource(R.string.country_ke), "GH" to stringResource(R.string.country_gh)).forEach { (code, label) ->
                OutlinedButton(
                    onClick = { onCountrySelect(code) }
                ) {
                    Text(if (countryCode == code) "✓ $label" else label)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.categories), style = MaterialTheme.typography.titleSmall)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(categories) { cat ->
                Text(
                    "${cat.name} (${cat.type})${if (cat.isDefault) " • default" else ""}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newCategoryName,
                onValueChange = { newCategoryName = it },
                label = { Text(stringResource(R.string.new_category)) },
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { newCategoryType = if (newCategoryType == "expense") "income" else "expense" }) {
                Text(newCategoryType)
            }
            Button(
                onClick = {
                    if (newCategoryName.isNotBlank()) {
                        onAddCategory(newCategoryName.trim(), newCategoryType)
                        newCategoryName = ""
                    }
                }
            ) { Text(stringResource(R.string.add)) }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.backup_restore), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBackup) { Text(stringResource(R.string.backup_to_file)) }
            OutlinedButton(onClick = onRestore) { Text(stringResource(R.string.restore_from_file)) }
        }
        restoreSuccess?.let { ok ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (ok) stringResource(R.string.restore_success) else stringResource(R.string.restore_failed),
                style = MaterialTheme.typography.bodySmall,
                color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.app_lock), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (pinIsSet) {
            OutlinedButton(onClick = onNavigateDisablePin) { Text(stringResource(R.string.disable_pin)) }
        } else {
            OutlinedButton(onClick = onNavigateSetPin) { Text(stringResource(R.string.set_pin)) }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text("Account (LifeOps)", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (lifeOpsLoggedIn) {
            Text(lifeOpsEmail ?: "", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onSignOutLifeOps) { Text("Sign out") }
        } else {
            OutlinedButton(onClick = onNavigateAccount) { Text("Sign in with LifeOps") }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.share), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onInvite) {
            Text(stringResource(R.string.invite_hustler))
        }
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}
