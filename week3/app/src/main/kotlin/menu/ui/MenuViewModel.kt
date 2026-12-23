package com.stateoftheapp.soibite.menu.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.posthog.PostHog
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.menu.data.Category
import com.stateoftheapp.soibite.menu.data.Dish
import com.stateoftheapp.soibite.menu.data.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

// What the Menu screen shows.
sealed interface MenuUiState {

    // The menu is on its way.
    data object Loading : MenuUiState

    // The menu did not come: the phone has no connection.
    data object Failed : MenuUiState

    // dishes: the whole menu of the market. filter: the chosen kind; null: all the kinds.
    data class Menu(
        val dishes: List<Dish>,
        val filter: Category? = null,
    ) : MenuUiState {

        // The dishes of the chosen kind.
        val shown: List<Dish>
            get() = if (filter == null) {
                dishes
            } else {
                dishes.filter { it.category == filter }
            }

        // The kinds that the menu has: a chip for each.
        val categories: List<Category>
            get() = Category.entries.filter { category ->
                dishes.any { it.category == category }
            }
    }
}

// The ViewModel of the Menu screen of one market.
// marketId: the id of the market.
class MenuViewModel(
    private val marketId: String,
    private val menuRepository: MenuRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MenuUiState>(MenuUiState.Loading)
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    // The dish that just went into the cart: the screen shows a message about it. null: no message.
    private val _added = MutableStateFlow<Dish?>(null)
    val added: StateFlow<Dish?> = _added.asStateFlow()

    init {
        load()
    }

    // Asks the server for the menu: at the start, and after a tap on Try again.
    fun load() {
        viewModelScope.launch {
            _uiState.value = MenuUiState.Loading
            _uiState.value = try {
                MenuUiState.Menu(dishes = menuRepository.menu(marketId = marketId))
            } catch (e: IOException) {
                MenuUiState.Failed
            }
        }
    }

    // A tap on a chip of the filter. category: the kind of the chip; null: the chip All.
    fun setFilter(category: Category?) {
        val state = _uiState.value
        if (state is MenuUiState.Menu) {
            _uiState.value = state.copy(filter = category)
        }
    }

    // A tap on Add: 1 of the dish goes into the cart.
    fun add(dish: Dish) {
        viewModelScope.launch {
            cartRepository.add(dish = dish, quantity = 1)
            // TODO(step 2): The dish is in the cart. Send the event add_to_cart to PostHog.
            //  Hint: PostHog.capture(event = "…")
            //  Done when: you tap Add 1 time,
            //  and Logcat with the filter PostHog has 1 new line that ends with 200.

            // TODO(step 3): Add 3 properties to your event of step 2, in the same call of capture:
            //  item_id is the id of the dish, value is its price, currency is "THB".
            //  Hint: PostHog.capture(event = "…", properties = mapOf("…" to …, "…" to …))
            //  Done when: you tap Add 1 time,
            //  and the new event add_to_cart in Activity of your project shows the 3 properties.
            _added.value = dish
        }
    }

    // A tap on Undo in the message: the dish leaves the cart.
    fun undoAdd(dish: Dish) {
        viewModelScope.launch {
            cartRepository.takeOne(dishId = dish.id)
        }
    }

    // The screen showed the message.
    fun addedShown() {
        _added.value = null
    }
}
