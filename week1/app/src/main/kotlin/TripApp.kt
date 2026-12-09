package com.stateoftheapp.tripsplit

import android.util.Log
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

private const val TAG = "TripApp"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripApp(start: Trip) {
    // TODO(step 6): keep the trip in state, and on Save add the new expense to it.
    //  Hint: remember { … } keeps the trip; rememberSaveable cannot save a Trip, and the app stops.
    //  trip.copy(expenses = trip.expenses + expense) is the trip with one more expense.
    //  Done when: Save shows the new expense at the end of the last day, and the balances change.
    val trip = start

    // TODO(step 3): a click on Add expense opens a modal bottom sheet with AddExpenseForm;
    //  a tap outside the sheet closes it, and so does Save (it works from step 6 on).
    //  Hint: var adding by rememberSaveable { … }
    //  if (adding) {
    //      ModalBottomSheet(onDismissRequest = { … }) {
    //          AddExpenseForm(trip, onSave = { … })
    //      }
    //  }
    //  Done when: Add expense shows the form New expense.
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("TripSplit") })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { Log.d(TAG, "Add expense") },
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
}
