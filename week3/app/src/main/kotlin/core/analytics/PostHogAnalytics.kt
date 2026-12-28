package com.stateoftheapp.soibite.core.analytics

import com.posthog.PostHog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// The analytics of the app. Only this class knows that the events go to PostHog.
class PostHogAnalytics : Analytics {

    private val _logged = MutableStateFlow<List<LoggedEvent>>(emptyList())
    override val logged: StateFlow<List<LoggedEvent>> = _logged.asStateFlow()

    private val _shared = MutableStateFlow(!PostHog.isOptOut())
    override val shared: StateFlow<Boolean> = _shared.asStateFlow()

    override fun setShared(shared: Boolean) {
        if (shared) {
            PostHog.optIn()
        } else {
            PostHog.optOut()
        }
        _shared.value = shared
    }

    // After this call PostHog adds it to each event, as the property market.
    override fun setMarket(name: String) {
        PostHog.register(
            key = "market",
            value = name,
        )
    }

    // Logs an event: it goes to the Event inspector and to PostHog.
    override fun log(event: AppEvent) {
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
