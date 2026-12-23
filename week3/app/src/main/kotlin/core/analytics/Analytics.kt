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
