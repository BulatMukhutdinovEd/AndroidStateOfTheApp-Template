package com.stateoftheapp.soibite.order.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.soibite.order.data.Order
import com.stateoftheapp.soibite.order.data.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
}

// The ViewModel of the screen of one order.
// orderId: the id of the order of the screen.
class OrderViewModel(
    private val orderId: Long,
    private val orderRepository: OrderRepository,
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
}
