package com.stateoftheapp.soibite.order.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Relation

// An order of the user: a row of the table customer_order.
// The table is not order, because ORDER is a word of SQL.
@Entity(tableName = "customer_order")
data class CustomerOrder(
    // Room gives each new row the next id: 1, 2, 3.
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // The number that the counter calls: it comes from the server.
    val number: Int,
    val marketName: String,
    // The price of the order in baht.
    val total: Int,
    // What the user wrote for the kitchen.
    val note: String,
    // When the order was placed: the milliseconds since the start of 1970.
    val placedAt: Long,
)

// A dish of an order: a row of the table order_line.
// The name and the price are saved as they were when the user ordered.
@Entity(tableName = "order_line")
data class OrderLine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // The id of its order: a row of the table customer_order.
    val orderId: Long,
    val dishId: String,
    val name: String,
    val price: Int,
    val quantity: Int,
)

// An order with its dishes: Room reads the 2 tables and puts the rows together.
data class Order(
    @Embedded val order: CustomerOrder,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["orderId"],
    )
    val lines: List<OrderLine>,
) {
    // How many dishes the order has.
    val dishes: Int
        get() = lines.sumOf { it.quantity }
}
