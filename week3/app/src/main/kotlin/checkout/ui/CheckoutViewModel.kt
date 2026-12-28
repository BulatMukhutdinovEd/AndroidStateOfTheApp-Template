package com.stateoftheapp.soibite.checkout.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.cart.data.total
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.core.crash.CrashReports
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.order.data.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// What the Checkout screen shows.
data class CheckoutUiState(
    val lines: List<CartLine> = emptyList(),
    // What the user wrote for the kitchen.
    val note: String = "",
    // true: the order is on its way to the kitchen.
    val placing: Boolean = false,
    // true: the order did not go through, because the phone has no connection.
    val failed: Boolean = false,
    // The id of the saved order; null: no order is placed yet.
    val placedId: Long? = null,
) {
    // The price of the order in baht.
    val total: Int
        get() = lines.total()
}

// What happens with the order after the tap on Place order.
private data class Progress(
    val placing: Boolean = false,
    val failed: Boolean = false,
    val placedId: Long? = null,
)

// The ViewModel of the Checkout screen.
// market: the market where the user eats.
class CheckoutViewModel(
    private val market: Market,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val analytics: Analytics,
    private val crashReports: CrashReports,
) : ViewModel() {

    private val note = MutableStateFlow("")
    private val progress = MutableStateFlow(Progress())

    val uiState: StateFlow<CheckoutUiState> = combine(
        cartRepository.lines,
        note,
        progress,
    ) { lines, note, progress ->
        CheckoutUiState(
            lines = lines,
            note = note,
            placing = progress.placing,
            failed = progress.failed,
            placedId = progress.placedId,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CheckoutUiState(),
        )

    // The user typed in the field of the note.
    fun setNote(text: String) {
        note.value = text
    }

    // A tap on Place order, or on Try again: the order goes to the kitchen and into the database,
    // and then the cart becomes empty.
    fun place() {
        val state = uiState.value
        if (state.placing || state.lines.isEmpty()) {
            return
        }
        viewModelScope.launch {
            progress.value = Progress(placing = true)
            try {
                val order = orderRepository.place(
                    market = market,
                    lines = state.lines,
                    note = state.note,
                )
                // the order is saved: only now it is a purchase
                analytics.log(
                    AppEvent.Purchase(
                        orderId = order.id,
                        value = order.total,
                    )
                )
                // first the screen learns the id of the order, then the cart becomes empty
                progress.update { it.copy(placedId = order.id) }
                cartRepository.clear()
            } catch (e: IOException) {
                analytics.log(
                    AppEvent.OrderFailed(reason = "no_connection")
                )
                // TODO(step 11): The app caught this error, so Crashlytics does not know about it.
                //  Set the key market to the name of the market, and record the error.
                //  Hint: the functions setKey and record of crashReports.
                //  Done when: you turn on airplane mode, tap Place order, turn airplane mode off
                //  and start the app again: Crashlytics has a non-fatal report with your key.
                progress.value = Progress(failed = true)
            }
        }
    }
}
