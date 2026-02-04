package com.hustlebook.app.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hustlebook.app.R
import com.hustlebook.app.data.entity.CategoryEntity
import com.hustlebook.app.data.entity.TransactionEntity

@Composable
fun AddEntryScreen(
    prefilled: TransactionEntity?,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    onSave: (TransactionEntity, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amount by rememberSaveable { mutableStateOf(prefilled?.amount?.toString() ?: "") }
    var description by rememberSaveable { mutableStateOf(prefilled?.description ?: "") }
    var customerName by rememberSaveable { mutableStateOf(prefilled?.customerName ?: "") }
    var category by rememberSaveable { mutableStateOf(prefilled?.category ?: "General") }
    var type by rememberSaveable { mutableStateOf(prefilled?.type ?: "expense") }
    var repeatMonthly by rememberSaveable { mutableStateOf(false) }
    val isEdit = prefilled?.id != null && prefilled.id > 0

    val typeFilteredCategories = categories.filter { it.type == type || it.isDefault }.map { it.name }
    if (category !in typeFilteredCategories && typeFilteredCategories.isNotEmpty()) {
        category = typeFilteredCategories.first()
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text(
            if (isEdit) "Edit entry" else if (prefilled != null) "Confirm & save" else "Add entry",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text("Type", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (type == "income") {
                Button(onClick = { type = "income" }) { Text("Income") }
                OutlinedButton(onClick = { type = "expense" }) { Text("Expense") }
            } else {
                OutlinedButton(onClick = { type = "income" }) { Text("Income") }
                Button(onClick = { type = "expense" }) { Text("Expense") }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("${stringResource(R.string.amount)} ($currencySymbol)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer / contact (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text(stringResource(R.string.category)) },
            modifier = Modifier.fillMaxWidth()
        )
        if (typeFilteredCategories.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                typeFilteredCategories.take(5).forEach { name ->
                    if (category == name) {
                        Button(onClick = { category = name }) { Text(name, style = MaterialTheme.typography.labelSmall) }
                    } else {
                        OutlinedButton(onClick = { category = name }) { Text(name, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
        if (!isEdit) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(checked = repeatMonthly, onCheckedChange = { repeatMonthly = it })
                Text(stringResource(R.string.repeat_monthly), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val amt = amount.replace(",", "").toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    val base = prefilled ?: TransactionEntity(
                        type = type,
                        amount = 0.0,
                        category = category,
                        description = description,
                        customerName = customerName.ifBlank { null },
                        timestamp = System.currentTimeMillis()
                    )
                    onSave(
                        base.copy(
                            id = if (isEdit) prefilled!!.id else 0,
                            type = type,
                            amount = amt,
                            description = description.ifBlank { null },
                            customerName = customerName.ifBlank { null },
                            category = category
                        ),
                        repeatMonthly
                    )
                    onBack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.save))
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cancel))
        }
    }
}
