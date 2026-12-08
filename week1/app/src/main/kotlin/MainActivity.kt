package com.stateoftheapp.tripsplit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        // A test error for the class: the app goes on, and Logcat shows it in red.
        Log.e(TAG, "Test error", IllegalStateException("This is a test"))
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TripApp(SampleData.week)
            }
        }
    }
}
