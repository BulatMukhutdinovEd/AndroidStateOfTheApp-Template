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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// TODO(step 2): a LazyColumn in place of the Column, so that the list scrolls:
//  each for becomes items(…), each other part goes into item { … }.
//  Hint: trip.balances.toList() makes a list of pairs from the map.
//  Done when: the list scrolls down to the payments.

// TODO(step 7): a trip with no expenses yet: under Expenses,
//  only the line "No expenses yet. Tap Add expense." in place
//  of the days, the total, the balances and the payments.
//  Hint: if (…) { … } else { … } works inside the braces of LazyColumn, as for does;
//  isEmpty() is true for a list with no items.
//  Done when: EmptyTripPreview shows the line under Expenses and nothing below it.
@Composable
fun TripScreen(trip: Trip, modifier: Modifier = Modifier) {
    // TODO(step 5): leave room under the end of the list,
    //  so that the button does not cover the last line.
    //  Hint: LazyColumn(
    //      …,
    //      contentPadding = PaddingValues(bottom = …),
    //  ) adds space inside the list, after its last item.
    //  Done when: the last payment is above the button.
    Column(modifier.padding(16.dp)) {
        TripHeader(trip)

        SectionTitle("Expenses")
        // TODO(step 4): the expenses grouped by day:
        //  for each day a sticky DayHeader(day), then its expenses.
        //  Hint: groupBy { it.day } makes a map from each day to its expenses, and the form is
        //  for ((day, expenses) in byDay) {
        //      stickyHeader { … }
        //      items(expenses) { … }
        //  }
        //  Done when: the header of a day stays at the top while its expenses scroll under it.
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

// TODO(step 6): the picture of the trip above its name:
//  krabi.jpg from res/drawable-nodpi, as wide as the list,
//  160 dp high, cut to fill that space, 16 dp above the name.
//  It only decorates: the name says where the trip is.
//  Hint: Image(
//      painter = painterResource(R.drawable.krabi),
//      contentDescription = …,
//      contentScale = …,
//      modifier = …,
//  )
//  ContentScale.Crop fills the space and cuts off the rest.
//  Done when: the app shows the picture above the name of the trip.
@Composable
fun TripHeader(trip: Trip) {
    Column {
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

// TODO(step 3): the expense on a Card that fills the width:
//  the Avatar of the payer on the left, the title and under it the note or a dash,
//  the amount on the right, all of them centred in the height of the card.
//  Hint: Card(modifier) { … } shows its content on a card;
//  Row(verticalAlignment = Alignment.CenterVertically) centres its children in its height.
//  Done when: each expense is a card with the initials of its payer.

// TODO(step 7): a long title or note stays on 1 line,
//  cut with … at its end, so that each card keeps its height.
//  Hint: Text(
//      …,
//      maxLines = …,
//      overflow = TextOverflow.Ellipsis,
//  )
//  Done when: on the phone, the dinner of day 1 shows its title and its note on 1 line each.
@Composable
fun ExpenseRow(expense: Expense) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Row {
            Text(expense.title, Modifier.weight(1f))
            Text(expense.amount.toString())
        }
        Text(
            "${expense.payer.name} · ${expense.noteOrDash()}",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

// TODO(step 3): the initials of the person in the middle
//  of a circle of 40 dp, in the colour primaryContainer.
//  Hint: Box(modifier, contentAlignment = Alignment.Center) puts its content in the middle;
//  clip(CircleShape) cuts a circle.
//  Look at: DayHeader, a chain of modifiers.
//  Done when: AvatarPreview shows TS in a circle.
@Composable
fun Avatar(person: Person) {
    Text(person.initials)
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
        TripScreen(SampleData.trip)
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyTripPreview() {
    MaterialTheme {
        TripScreen(SampleData.empty)
    }
}
