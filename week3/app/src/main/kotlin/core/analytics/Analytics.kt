package com.stateoftheapp.soibite.core.analytics

import com.posthog.PostHog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// An event that this phone logged, and when: a line of the Event inspector.
// time: the milliseconds since the start of 1970.
data class LoggedEvent(
    val event: AppEvent,
    val time: Long,
)

// The analytics of the app. The ViewModels and the screens know only this class and AppEvent:
// only this class knows that the events go to PostHog.
class Analytics {

    // The events that the app logged since it started, the newest first: for the Event inspector.
    private val _logged = MutableStateFlow<List<LoggedEvent>>(emptyList())
    val logged: StateFlow<List<LoggedEvent>> = _logged.asStateFlow()

    // true: the user lets the app share his events with PostHog.
    private val _shared = MutableStateFlow(!PostHog.isOptOut())
    val shared: StateFlow<Boolean> = _shared.asStateFlow()

    // The answer of the user: at the 1st start of the app, or later with the switch in Settings.
    fun setShared(shared: Boolean) {
        if (shared) {
            PostHog.optIn()
        } else {
            PostHog.optOut()
        }
        _shared.value = shared
    }

    // The market of the user.
    // After this call PostHog adds it to each event, as the property market.
    fun setMarket(name: String) {
        PostHog.register(
            key = "market",
            value = name,
        )
    }

    // Logs an event: it goes to the Event inspector and to PostHog.
    fun log(event: AppEvent) {
        val line = LoggedEvent(
            event = event,
            time = System.currentTimeMillis(),
        )
        _logged.update { lines -> listOf(line) + lines }
        PostHog.capture(
            event = event.name,
            properties = event.properties,
        )
    }
}
