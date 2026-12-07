package com.stateoftheapp.tripsplit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        // A test error for the class: the app goes on, and Logcat shows it in red.
        Log.e(TAG, "Test error", IllegalStateException("This is a test"))
        setContent {
            MaterialTheme {
                TripScreen(SampleData.trip, Modifier.safeDrawingPadding())
            }
        }
    }
}
