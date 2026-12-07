package com.stateoftheapp.tripsplit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TripScreen(trip: Trip, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp)) {
        TripHeader(trip)

        SectionTitle("Expenses")
        for (expense in trip.expenses) {
            ExpenseRow(expense)
        }
        TotalRow(trip)

        SectionTitle("Balances")
        for ((person, balance) in trip.balances) {
            BalanceRow(person, balance)
        }

        Payments(trip)
    }
}

// TODO(step 1): the name of the trip, large, and under it
//  the names of the people, smaller.
//  Look at: SectionTitle() and Payments().
//  Hint: the large style is headlineMedium;
//  list.joinToString { it.name } puts the names in one line.
//  Done when: the preview shows "Krabi weekend"
//  and "Timur Safin, Ruslan Garaev, Marat Valiev".
@Composable
fun TripHeader(trip: Trip) {
    Text("TripSplit")
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}

// TODO(step 2): a row: the title on the left, the amount on
//  the right; under it, smaller, the payer and the note
//  or a dash: "Timur Safin · Som tam and grilled fish".
//  Look at: TotalRow().
//  Hint: the smaller style is bodySmall;
//  expense.noteOrDash() gives the note or a dash.
//  Done when: the preview shows the 4 expenses.
@Composable
fun ExpenseRow(expense: Expense) {
}

@Composable
fun TotalRow(trip: Trip) {
    val total = Money(trip.expenses.sumOf { it.amount.satang })
    Row(Modifier.padding(vertical = 8.dp)) {
        Text("Total", Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text(total.toString(), fontWeight = FontWeight.Bold)
    }
}

// TODO(step 4): a row for a person: the name on the left;
//  on the right "gets back ฿649.83" for a balance of 0
//  or more, else "owes ฿1599.67".
//  Look at: ExpenseRow().
//  Hint: if (condition) a else b gives one of 2 values;
//  -balance is the balance with the opposite sign.
//  Done when: the phone shows a row for each person.
@Composable
fun BalanceRow(person: Person, balance: Money) {
}

@Composable
fun Payments(trip: Trip) {
    Column {
        SectionTitle("Payments")
        for (payment in settle(trip.balances)) {
            Text("${payment.from.name} pays ${payment.to.name} ${payment.amount}")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripScreenPreview() {
    MaterialTheme {
        TripScreen(SampleData.trip)
    }
}
