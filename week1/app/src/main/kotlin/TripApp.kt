package com.stateoftheapp.tripsplit

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripApp(start: Trip) {
    // TODO(step 6): keep the trip in state, and on Save add the new expense to it.
    //  Hint: remember { … } keeps the trip; rememberSaveable cannot save a Trip, and the app stops.
    //  trip.copy(expenses = trip.expenses + expense) is the trip with one more expense.
    //  Done when: Save shows the new expense at the end of the last day, and the balances change.
    val trip = start
    var adding by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("TripSplit") })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = {
                    Icon(Icons.Filled.Add, contentDescription = null)
                },
                text = { Text("Add expense") },
            )
        },
    ) { innerPadding ->
        TripScreen(
            trip,
            // TODO(step 7): remove the expense from the trip.
            //  Hint: trip.expenses - expense is the list without it.
            onDelete = {},
            modifier = Modifier.padding(innerPadding),
        )
    }
    if (adding) {
        ModalBottomSheet(onDismissRequest = { adding = false }) {
            AddExpenseForm(trip, onSave = { adding = false })
        }
    }
}
