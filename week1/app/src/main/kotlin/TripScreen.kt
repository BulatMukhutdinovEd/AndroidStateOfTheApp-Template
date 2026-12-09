package com.stateoftheapp.tripsplit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TripScreen(
    trip: Trip,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier.padding(16.dp),
        contentPadding = PaddingValues(bottom = 72.dp),
    ) {
        item { TripHeader(trip) }
        item { SectionTitle("Expenses") }
        if (trip.expenses.isEmpty()) {
            item {
                Text("No expenses yet. Tap Add expense.")
            }
        } else {
            val byDay = trip.expenses.groupBy { it.day }
            for ((day, expenses) in byDay) {
                stickyHeader { DayHeader(day) }
                // TODO(step 7): give each card a key, the id of its
                //  expense, so that the state of a card stays with
                //  its expense when the list changes.
                //  Hint: the parameter key of items is a lambda that
                //  gets an item and gives its key.
                //  Done when: you delete an open card, and the card
                //  under it stays closed.
                items(expenses) { expense ->
                    ExpenseRow(expense, onDelete = { onDelete(expense) })
                }
            }
            item { TotalRow(trip) }
            item { SectionTitle("Balances") }
            items(trip.balances.toList()) { (person, balance) ->
                BalanceRow(person, balance)
            }
            item { Payments(trip) }
        }
    }
}

@Composable
fun TripHeader(trip: Trip) {
    Column {
        Image(
            painter = painterResource(R.drawable.krabi),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .height(160.dp),
        )
        Text(trip.name, style = MaterialTheme.typography.headlineMedium)
        Text(trip.people.joinToString { it.name })
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}

@Composable
fun DayHeader(day: Int) {
    Text(
        "Day $day",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 8.dp),
    )
}

// TODO(step 1): a tap on the card opens it, and then its title
//  and its note show all their lines; a 2nd tap closes it.
//  Hint: var expanded by remember { mutableStateOf(false) }
//  Card(onClick = { … }, modifier = …) answers a tap;
//  maxLines = if (expanded) Int.MAX_VALUE else 1
//  Done when: a tap on the dinner of day 1 shows its whole
//  text, and a 2nd tap shows 1 line again.

// TODO(step 2): an open card stays open when the phone turns,
//  and when the card scrolls away and comes back.
//  Hint: rememberSaveable { … } works as remember does.
//  Done when: the open dinner is still open after a turn.

// TODO(step 7): an open card shows a button Delete under its
//  row, at the end; a click on it calls onDelete.
//  Hint: TextButton(onClick = …) { Text(…) } is a button
//  with text only; Modifier.align(Alignment.End) puts it
//  at the end of the card.
//  Done when: an open card shows Delete, a closed one does not.
@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(expense.payer)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    expense.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    expense.noteOrDash(),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(expense.amount.toString())
        }
    }
}

@Composable
fun Avatar(person: Person) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(person.initials)
    }
}

@Composable
fun TotalRow(trip: Trip) {
    val total = Money(trip.expenses.sumOf { it.amount.satang })
    Row(Modifier.padding(vertical = 8.dp)) {
        Text("Total", Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text(total.toString(), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BalanceRow(person: Person, balance: Money) {
    Row(Modifier.padding(vertical = 8.dp)) {
        Text(person.name, Modifier.weight(1f))
        val text = if (balance.satang >= 0) "gets back $balance" else "owes ${-balance}"
        Text(text)
    }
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
fun AvatarPreview() {
    MaterialTheme {
        Avatar(SampleData.timur)
    }
}

@Preview(showBackground = true)
@Composable
fun TripScreenPreview() {
    MaterialTheme {
        TripScreen(SampleData.trip, onDelete = {})
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyTripPreview() {
    MaterialTheme {
        TripScreen(SampleData.empty, onDelete = {})
    }
}
