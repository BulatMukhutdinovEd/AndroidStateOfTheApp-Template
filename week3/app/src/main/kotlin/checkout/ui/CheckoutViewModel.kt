package com.stateoftheapp.soibite.checkout.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.cart.data.total
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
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
                // TODO(step 10): The order is saved.
                //  Log AppEvent.Purchase with the id and the total of the order.

                // first the screen learns the id of the order, then the cart becomes empty
                progress.update { it.copy(placedId = order.id) }
                cartRepository.clear()
            } catch (e: IOException) {
                // TODO(step 10): The order did not go through.
                //  Log AppEvent.OrderFailed with the reason "no_connection".
                //  Done when: an order gives 1 line purchase in the Event inspector,
                //  and Place order in airplane mode gives 1 line order_failed and no purchase.
                progress.value = Progress(failed = true)
            }
        }
    }
}
