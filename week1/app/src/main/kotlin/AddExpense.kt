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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun AddExpenseForm(
    trip: Trip,
    onSave: (Expense) -> Unit,
) {
    // TODO(step 4): keep the title in state, and show it in an
    //  OutlinedTextField under New expense, with the label Title,
    //  on 1 line, with the button Next on the keyboard.
    //  Hint: OutlinedTextField(
    //      value = …,
    //      onValueChange = { … },
    //      label = { Text(…) },
    //      singleLine = true,
    //      keyboardOptions = KeyboardOptions(imeAction = …),
    //  )
    //  Done when: you type Coffee in the field, and it shows.
    val title = ""

    // TODO(step 5): keep the amount in state, and show it in the
    //  field AmountField under the title. The amount is an
    //  error when it is not empty and money is null.
    //  Done when: 12.345 shows the error under the field.
    val amount = ""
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
        Text("New expense", style = MaterialTheme.typography.titleLarge)
        Text("Paid by", style = MaterialTheme.typography.labelLarge)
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
            Text("Save")
        }
    }
}

// TODO(step 5): a stateless field for the amount: it shows
//  value, and a change calls onValueChange. Label Amount; the
//  keyboard of digits with Done; the supporting text In baht,
//  and when isError, a red field with Type an amount such as
//  450.50 in place of In baht.
//  Hint: keyboardOptions = KeyboardOptions(
//      keyboardType = KeyboardType.Decimal,
//      imeAction = ImeAction.Done,
//  ),
//  isError = isError,
//  supportingText = { Text(…) },
//  Done when: AmountFieldPreview shows the red field.
@Composable
fun AmountField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
) {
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
