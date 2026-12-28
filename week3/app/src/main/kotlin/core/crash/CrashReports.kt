package com.stateoftheapp.soibite.core.crash

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics

// What the app adds to the reports about its crashes.
// A crash itself needs no call: Crashlytics sees each crash of the app.
// Never put here what the user typed, his name or his phone number.
interface CrashReports {

    // Writes a value with a name: each next report has it. A new value takes the place of the old one.
    fun setKey(name: String, value: String)

    // Writes a line about what the app does now: a report has the last lines.
    fun log(text: String)

    // Sends a report about an error that the app caught, so it did not crash.
    fun record(error: Exception)
}

// Only this class knows that the reports go to Crashlytics.
class FirebaseCrashReports : CrashReports {

    override fun setKey(name: String, value: String) {
        Firebase.crashlytics.setCustomKey(name, value)
    }

    override fun log(text: String) {
        Firebase.crashlytics.log(text)
    }

    override fun record(error: Exception) {
        Firebase.crashlytics.recordException(error)
    }
}
