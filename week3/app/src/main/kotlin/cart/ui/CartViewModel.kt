package com.stateoftheapp.soibite.cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.cart.data.total
import com.stateoftheapp.soibite.cart.data.vatInside
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// What the Cart screen shows.
data class CartUiState(
    // true: the cart is not read yet.
    val loading: Boolean = true,
    val lines: List<CartLine> = emptyList(),
) {
    // The price of the cart in baht.
    val total: Int
        get() = lines.total()

    // The VAT inside this price, in satang.
    val vat: Long
        get() = vatInside(totalBaht = total)
}

// The ViewModel of the Cart screen.
class CartViewModel(
    private val cartRepository: CartRepository,
    private val analytics: Analytics,
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = cartRepository.lines
        .map { lines ->
            CartUiState(
                loading = false,
                lines = lines,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUiState(),
        )

    // The line that just left the cart: the screen shows a message about it. null: no message.
    private val _removed = MutableStateFlow<CartLine?>(null)
    val removed: StateFlow<CartLine?> = _removed.asStateFlow()

    // A tap on plus: 1 more of the dish of the line.
    fun more(line: CartLine) {
        viewModelScope.launch {
            cartRepository.add(dish = line.dish, quantity = 1)
            // 1 more of the dish is in the cart
            analytics.log(
                AppEvent.AddToCart(
                    itemId = line.dish.id,
                    quantity = 1,
                    value = line.dish.price,
                )
            )
        }
    }

    // A tap on minus: 1 fewer. The last one takes the line out of the cart, with a message.
    fun fewer(line: CartLine) {
        viewModelScope.launch {
            cartRepository.takeOne(dishId = line.dish.id)
            if (line.quantity == 1) {
                _removed.value = line
            }
        }
    }

    // A tap on Checkout.
    fun checkout() {
        analytics.log(
            AppEvent.BeginCheckout(value = uiState.value.total)
        )
    }

    // A tap on Undo in the message: the line comes back.
    fun undoRemove(line: CartLine) {
        viewModelScope.launch {
            cartRepository.restore(line)
        }
    }

    // The screen showed the message.
    fun removedShown() {
        _removed.value = null
    }
}
