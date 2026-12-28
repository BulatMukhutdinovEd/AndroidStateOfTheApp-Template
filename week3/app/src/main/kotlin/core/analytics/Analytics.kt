package com.stateoftheapp.soibite.core.analytics

import kotlinx.coroutines.flow.StateFlow

// An event that this phone logged, and when: a line of the Event inspector.
// time: the milliseconds since the start of 1970.
data class LoggedEvent(
    val event: AppEvent,
    val time: Long,
)

// The analytics of the app: what it can do. The ViewModels and the screens know only this interface
// and AppEvent. In the app its work is done by PostHogAnalytics, and in the tests by a fake.
interface Analytics {

    // The events that the app logged since it started, the newest first: for the Event inspector.
    val logged: StateFlow<List<LoggedEvent>>

    // true: the user lets the app share his events.
    val shared: StateFlow<Boolean>

    // The answer of the user: at the 1st start of the app, or later with the switch in Settings.
    fun setShared(shared: Boolean)

    // The market of the user: from now on, each event has it.
    fun setMarket(name: String)

    // Logs an event.
    fun log(event: AppEvent)
}
