package com.stateoftheapp.soibite.order.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.core.crash.CrashReports
import com.stateoftheapp.soibite.market.data.markets
import com.stateoftheapp.soibite.menu.data.MenuRepository
import com.stateoftheapp.soibite.order.data.Order
import com.stateoftheapp.soibite.order.data.OrderRepository
import com.stateoftheapp.soibite.order.data.orderAgain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

// What the Orders screen shows.
data class OrdersUiState(
    // true: the orders are not read yet.
    val loading: Boolean = true,
    // The orders of the user, the newest first.
    val orders: List<Order> = emptyList(),
)

// The ViewModel of the Orders screen.
class OrdersViewModel(
    orderRepository: OrderRepository,
) : ViewModel() {

    val uiState: StateFlow<OrdersUiState> = orderRepository.orders
        .map { orders ->
            OrdersUiState(
                loading = false,
                orders = orders,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = OrdersUiState(),
        )

    init {
        viewModelScope.launch {
            orderRepository.addOldOrder()
        }
    }
}

// What the screen of an order says after a tap on Order again.
sealed interface AgainMessage {

    // gone: the names of the dishes that are not on the menu, so they did not go into the cart.
    data class Added(val gone: List<String>) : AgainMessage

    // The menu did not come: the phone has no connection.
    data object NoConnection : AgainMessage
}

// The ViewModel of the screen of one order.
// orderId: the id of the order of the screen.
class OrderViewModel(
    private val orderId: Long,
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository,
    private val cartRepository: CartRepository,
    private val crashReports: CrashReports,
) : ViewModel() {

    // true: the kitchen finished the order.
    val ready: StateFlow<Boolean> = orderRepository.ready
        .map { ids -> orderId in ids }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    // true: the user wants a notification when the order is ready.
    val waiting: StateFlow<Boolean> = orderRepository.notify
        .map { ids -> orderId in ids }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    // A tap on Notify me, when the app may show notifications.
    fun notifyWhenReady() {
        viewModelScope.launch {
            orderRepository.notifyWhenReady(orderId = orderId)
        }
    }

    // The order of the screen; null: it is not read yet.
    val order: StateFlow<Order?> = orderRepository.order(id = orderId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    // What the screen says after a tap on Order again; null: no message.
    private val _again = MutableStateFlow<AgainMessage?>(null)
    val again: StateFlow<AgainMessage?> = _again.asStateFlow()

    // A tap on Order again: the dishes of this order go into the cart.
    fun orderAgain() {
        val old = order.value ?: return
        // TODO(step 8): Tell the reports about crashes which order this is and what the app does.
        //  Set the key order_id to the id of this order, old.order.id, as a text.
        //  Set the key dishes to the ids of its dishes, as 1 text: "satay, coconut".
        //  Log the line "Order again".
        //  Hint: the functions setKey and log of crashReports. toString() makes a text of a number.
        //  Hint: old.lines.joinToString { … } makes 1 text of a list. The id of a dish is it.dishId.
        //  Done when: the app crashes again, and its new report in Crashlytics has your 2 keys.
        viewModelScope.launch {
            try {
                val market = markets.first { it.name == old.order.marketName }
                val menu = menuRepository.menu(marketId = market.id)
                val dishes = orderAgain(lines = old.lines, menu = menu)
                for (item in dishes) {
                    cartRepository.add(dish = item.dish, quantity = item.quantity)
                }
                val added = dishes.map { it.dish.id }
                _again.value = AgainMessage.Added(
                    gone = old.lines
                        .filter { it.dishId !in added }
                        .map { it.name },
                )
            } catch (e: IOException) {
                _again.value = AgainMessage.NoConnection
            }
        }
    }

    // The user read the message and closed it.
    fun againClosed() {
        _again.value = null
    }
}
