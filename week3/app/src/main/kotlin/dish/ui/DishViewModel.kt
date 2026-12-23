package com.stateoftheapp.soibite.dish.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.menu.data.Dish
import com.stateoftheapp.soibite.menu.data.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

// What the Dish screen shows.
data class DishUiState(
    // The dish of the screen; null: it is on its way, or it did not come.
    val dish: Dish? = null,
    // true: the dish did not come, because the phone has no connection.
    val failed: Boolean = false,
    // How many of the dish the user wants.
    val quantity: Int = 1,
    // true: the dishes are in the cart, and the screen can close.
    val added: Boolean = false,
)

// The ViewModel of the Dish screen.
// dishId: the id of the dish of the screen.
class DishViewModel(
    private val dishId: String,
    private val menuRepository: MenuRepository,
    private val cartRepository: CartRepository,
    private val analytics: Analytics,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DishUiState())
    val uiState: StateFlow<DishUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    // Takes the dish from the menu: at the start, and after a tap on Try again.
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(failed = false) }
            try {
                val dish = menuRepository.dish(id = dishId)
                _uiState.update { it.copy(dish = dish) }
                // the user sees the dish
                analytics.log(
                    AppEvent.ViewItem(
                        itemId = dish.id,
                        value = dish.price,
                    )
                )
            } catch (e: IOException) {
                _uiState.update { it.copy(failed = true) }
            }
        }
    }

    // A tap on plus.
    fun more() {
        _uiState.update { it.copy(quantity = it.quantity + 1) }
    }

    // A tap on minus: not lower than 1.
    fun fewer() {
        _uiState.update { state ->
            if (state.quantity > 1) {
                state.copy(quantity = state.quantity - 1)
            } else {
                state
            }
        }
    }

    // A tap on Add to cart: the chosen quantity of the dish goes into the cart.
    fun add() {
        val state = _uiState.value
        val dish = state.dish
        if (dish == null) {
            return
        }
        viewModelScope.launch {
            cartRepository.add(dish = dish, quantity = state.quantity)
            // the dishes are in the cart
            analytics.log(
                AppEvent.AddToCart(
                    itemId = dish.id,
                    quantity = state.quantity,
                    value = dish.price * state.quantity,
                )
            )
            _uiState.update { it.copy(added = true) }
        }
    }
}
