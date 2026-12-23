package com.stateoftheapp.soibite.order.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

// What the app can do with the tables customer_order and order_line.
@Dao
interface OrderDao {

    // All the orders with their dishes, the newest first.
    // @Transaction: Room reads the 2 tables as one step.
    @Transaction
    @Query("SELECT * FROM customer_order ORDER BY placedAt DESC")
    fun orders(): Flow<List<Order>>

    // The order with this id; null: there is no such order.
    @Transaction
    @Query("SELECT * FROM customer_order WHERE id = :id")
    fun order(id: Long): Flow<Order?>

    // Writes a new order and returns the id that Room gave it.
    @Insert
    suspend fun add(order: CustomerOrder): Long

    // Writes the dishes of an order.
    @Insert
    suspend fun add(lines: List<OrderLine>)
}
