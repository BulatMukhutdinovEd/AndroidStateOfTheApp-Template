package com.stateoftheapp.soibite.order.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.cart.data.total
import com.stateoftheapp.soibite.core.network.Kitchen
import com.stateoftheapp.soibite.market.data.Market
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import kotlin.random.Random

// The orders of the user. An order goes to the server, and then into the database of the phone.
// dataStore: it keeps the ids of the orders that are ready, and of those the user waits for.
class OrderRepository(
    private val kitchen: Kitchen,
    private val dao: OrderDao,
    private val dataStore: DataStore<Preferences>,
    private val workManager: WorkManager,
    private val notifications: OrderNotifications,
) {
    private val readyKey = stringSetPreferencesKey("ready_orders")
    private val notifyKey = stringSetPreferencesKey("notify_orders")

    // The ids of the orders that the kitchen finished.
    val ready: Flow<Set<Long>> = dataStore.data
        .map { preferences -> ids(preferences[readyKey]) }

    // The ids of the orders with a tap on Notify me.
    val notify: Flow<Set<Long>> = dataStore.data
        .map { preferences -> ids(preferences[notifyKey]) }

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
        // nobody waits with the phone in his hand: this order is ready in 1 minute
        startCooking(orderId = id, seconds = 60)
        return order.copy(id = id)
    }

    // An order of last week, for the lecture: a dish of it, the coconut ice cream, is not on the menu now.
    // The app adds it 1 time, as if the user had placed it then.
    suspend fun addOldOrder() {
        if (orders.first().any { it.order.number == OLD_ORDER }) {
            return
        }
        val id = dao.add(
            CustomerOrder(
                number = OLD_ORDER,
                marketName = "Lantern Market",
                total = 140,
                note = "",
                placedAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(8),
            )
        )
        dao.add(
            listOf(
                OrderLine(
                    orderId = id,
                    dishId = "satay",
                    name = "Chicken satay, 5 sticks",
                    price = 75,
                    quantity = 1,
                ),
                OrderLine(
                    orderId = id,
                    dishId = "coconut",
                    name = "Coconut ice cream",
                    price = 65,
                    quantity = 1,
                ),
            )
        )
        dataStore.edit { preferences ->
            preferences[readyKey] = preferences[readyKey].orEmpty() + id.toString()
        }
    }

    // The user wants 1 notification when this order is ready.
    // The kitchen of our lecture hurries then: it needs 5 to 10 seconds.
    suspend fun notifyWhenReady(orderId: Long) {
        dataStore.edit { preferences ->
            preferences[notifyKey] = preferences[notifyKey].orEmpty() + orderId.toString()
        }
        startCooking(orderId = orderId, seconds = Random.nextLong(5, 11))
    }

    // The kitchen finished the order: the sign lights up, and the user who asked gets his notification.
    suspend fun finish(orderId: Long) {
        val order = dao.order(id = orderId).first() ?: return
        dataStore.edit { preferences ->
            preferences[readyKey] = preferences[readyKey].orEmpty() + orderId.toString()
        }
        if (orderId in notify.first()) {
            notifications.showReady(order.order)
        }
    }

    // WorkManager runs ReadyWorker after the delay.
    // A new call for the same order takes the place of the old one.
    private fun startCooking(orderId: Long, seconds: Long) {
        workManager.enqueueUniqueWork(
            "ready-$orderId",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<ReadyWorker>()
                .setInitialDelay(seconds, TimeUnit.SECONDS)
                .setInputData(workDataOf(ReadyWorker.ORDER_ID to orderId))
                .build(),
        )
    }

    private fun ids(saved: Set<String>?): Set<Long> {
        return saved.orEmpty()
            .map { it.toLong() }
            .toSet()
    }

    private companion object {
        // The number of the order of last week.
        const val OLD_ORDER = 8
    }
}
