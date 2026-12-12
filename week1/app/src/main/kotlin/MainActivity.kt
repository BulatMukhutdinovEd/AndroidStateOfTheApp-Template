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
        enableEdgeToEdge()
        setContent {
            // TODO(step 1): put the theme that you made in Material Theme Builder into the app,
            //  and call its AppTheme here in place of MaterialTheme, with dynamic color off.
            //  Hint: the steps are in docs/theme-builder.md.
            //  Done when: the app shows your colors and fonts,
            //  and dark colors when the phone is in dark theme.
            MaterialTheme {
                TripApp(SampleData.week)
            }
        }
    }
}
