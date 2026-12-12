package com.stateoftheapp.tripsplit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun AddExpenseForm(
    trip: Trip,
    onSave: (Expense) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var payerId by rememberSaveable { mutableStateOf(trip.people.first().id) }
    val payer = trip.people.first { it.id == payerId }
    val money = Money.parse(amount)?.takeIf { it.satang > 0 }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.new_expense), style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.title)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        AmountField(
            value = amount,
            onValueChange = { amount = it },
            isError = amount.isNotEmpty() && money == null,
        )
        Text(stringResource(R.string.paid_by), style = MaterialTheme.typography.labelLarge)
        PayerChips(trip.people, payer, onSelect = { payerId = it.id })
        Button(
            onClick = {
                if (money != null) {
                    onSave(trip.newExpense(title.trim(), payer, money))
                }
            },
            enabled = title.isNotBlank() && money != null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

@Composable
fun AmountField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.amount)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
        ),
        isError = isError,
        supportingText = {
            if (isError) {
                Text(stringResource(R.string.amount_error))
            } else {
                Text(stringResource(R.string.in_baht))
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun PayerChips(
    people: List<Person>,
    selected: Person,
    onSelect: (Person) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (person in people) {
            FilterChip(
                selected = person == selected,
                onClick = { onSelect(person) },
                label = { Text(person.name.substringBefore(" ")) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddExpenseFormPreview() {
    MaterialTheme {
        AddExpenseForm(SampleData.week, onSave = {})
    }
}

@Preview(showBackground = true)
@Composable
fun AmountFieldPreview() {
    MaterialTheme {
        AmountField(value = "12.345", onValueChange = {}, isError = true)
    }
}
