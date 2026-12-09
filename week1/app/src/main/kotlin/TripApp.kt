package com.stateoftheapp.tripsplit

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private const val TAG = "TripApp"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripApp(trip: Trip) {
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
        TripScreen(trip, Modifier.padding(innerPadding))
    }
}
