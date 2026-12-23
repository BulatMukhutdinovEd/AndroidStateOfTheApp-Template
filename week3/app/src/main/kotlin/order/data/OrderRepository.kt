package com.stateoftheapp.soibite.order.data

import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.total
import com.stateoftheapp.soibite.core.network.Kitchen
import com.stateoftheapp.soibite.market.data.Market
import kotlinx.coroutines.flow.Flow

// The orders of the user. An order goes to the server, and then into the database of the phone.
class OrderRepository(
    private val kitchen: Kitchen,
    private val dao: OrderDao,
) {

    // All the orders, the newest first; the flow emits a new list after each change.
    val orders: Flow<List<Order>> = dao.orders()

    // The order with this id; null: there is no such order.
    fun order(id: Long): Flow<Order?> {
        return dao.order(id = id)
    }

    // Sends the order to the kitchen of the market and saves it on the phone.
    // Returns the saved order.
    // Fails with an IOException when the phone has no connection: then nothing is saved.
    suspend fun place(
        market: Market,
        lines: List<CartLine>,
        note: String,
    ): CustomerOrder {
        val number = kitchen.placeOrder(
            marketId = market.id,
            lines = lines,
            note = note,
        )
        val order = CustomerOrder(
            number = number,
            marketName = market.name,
            total = lines.total(),
            note = note,
            placedAt = System.currentTimeMillis(),
        )
        val id = dao.add(order)
        dao.add(
            lines.map { line ->
                OrderLine(
                    orderId = id,
                    dishId = line.dish.id,
                    name = line.dish.name,
                    price = line.dish.price,
                    quantity = line.quantity,
                )
            }
        )
        return order.copy(id = id)
    }
}
