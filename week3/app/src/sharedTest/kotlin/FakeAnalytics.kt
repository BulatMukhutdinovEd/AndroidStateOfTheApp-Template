package com.stateoftheapp.soibite

import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.core.analytics.LoggedEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// The analytics for our tests: it sends nothing and remembers the events, so a test can look at them.
class FakeAnalytics : Analytics {

    // The events that the code of a test logged, the oldest first.
    var events: List<AppEvent> = emptyList()
        private set

    override val logged: StateFlow<List<LoggedEvent>> = MutableStateFlow(emptyList())
    override val shared: StateFlow<Boolean> = MutableStateFlow(true)

    override fun setShared(shared: Boolean) {
        // our tests do not need it
    }

    override fun setMarket(name: String) {
        // our tests do not need it
    }

    override fun log(event: AppEvent) {
        // TODO(step 5), part 1: Remember the event: put it at the end of the list events.
        //  Hint: a List does not change. Make a new list with + and write it into events.
        //  Then open the file CartViewModelTest.kt and do TODO(step 5), part 2 there.
    }
}
