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
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripApp(start: Trip) {
    var trip by remember { mutableStateOf(start) }
    var adding by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = {
                    Icon(Icons.Filled.Add, contentDescription = null)
                },
                text = { Text(stringResource(R.string.add_expense)) },
            )
        },
    ) { innerPadding ->
        TripScreen(
            trip,
            onDelete = { expense ->
                trip = trip.copy(expenses = trip.expenses - expense)
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
    if (adding) {
        ModalBottomSheet(onDismissRequest = { adding = false }) {
            AddExpenseForm(
                trip,
                onSave = { expense ->
                    trip = trip.copy(expenses = trip.expenses + expense)
                    adding = false
                },
            )
        }
    }
}
