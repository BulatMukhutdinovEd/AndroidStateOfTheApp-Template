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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// TODO(step 2): take each text that this file still writes in
//  the code from strings.xml, the day header with its number too.
//  Look at: BalanceRow.
//  Hint: the mark %1$d of R.string.day takes the Int day as it is, with no toString().
//  Done when: the app shows the same texts as before.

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
                items(expenses, key = { it.id }) { expense ->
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

// TODO(step 5): mark this title and the day header below as headings,
//  so that TalkBack can jump from one to the next.
//  Hint: Modifier.semantics { … }; heading() inside its braces marks a heading.
//  Done when: TalkBack says "Heading" after Expenses and after each day header.

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}

// TODO(step 4): show the number of expenses of the day in its header:
//  "Day 1 · 4 expenses", "Day 4 · 1 expense".
//  Give DayHeader a 2nd parameter count,
//  and give it the number of expenses of the day in TripScreen.
//  Hint: pluralStringResource(R.plurals.…, count, …)
//  Done when: after you delete 2 of the 3 expenses of day 4, its header says 1 expense.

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

// TODO(step 7): tell TalkBack what a tap on the card does
//  (show details or hide details) and whether the card is open or closed.
//  Hint: Modifier.semantics { onClick(label = …, action = null) } and stateDescription = …
//  The texts: R.string.action_show, R.string.action_hide,
//  R.string.state_open, R.string.state_closed.
//  stringResource does not work inside the braces of semantics: keep each text in a val above them.
//  Done when: TalkBack says "Closed" and "double tap to show details" on a card.

@Composable
fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val lines = if (expanded) Int.MAX_VALUE else 1
    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier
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
                    maxLines = lines,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    expense.noteOrDash(),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = lines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(expense.amount.toString())
        }
        if (expanded) {
            TextButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Delete")
            }
        }
    }
}

// TODO(step 6): TalkBack reads the initials, such as "T S".
//  Let it say "Paid by Timur Safin" for the avatar.
//  Hint: Modifier.clearAndSetSemantics { contentDescription = … }
//  and the text R.string.paid_by_person of strings.xml.
//  stringResource does not work inside these braces: keep its text in a val above them.
//  Done when: TalkBack starts a card with "Paid by".

// TODO(step 8): with the largest font size of the phone, the initials do not fit into the circle.
//  Let the circle grow with its text, and keep it round.
//  Hint: a size in sp grows with the font size of the phone.
//  with(LocalDensity.current) { ….sp.toDp() } gives it in dp.
//  Done when: at the largest font size, the initials of Marat Valiev, MV, are whole.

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
        val text = if (balance.satang >= 0) {
            stringResource(R.string.gets_back, balance.toString())
        } else {
            stringResource(R.string.owes, (-balance).toString())
        }
        Text(text)
    }
}

@Composable
fun Payments(trip: Trip) {
    Column {
        SectionTitle(stringResource(R.string.payments))
        for (payment in settle(trip.balances)) {
            val from = payment.from.name
            val to = payment.to.name
            Text(stringResource(R.string.pays, from, to, payment.amount.toString()))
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
