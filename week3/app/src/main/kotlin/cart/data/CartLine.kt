package com.stateoftheapp.soibite.cart.data

import androidx.room3.Embedded
import androidx.room3.Entity
import com.stateoftheapp.soibite.menu.data.Dish

// A line of the cart: a dish and how many of it. A row of the table cart_line.
// The id of the dish is the key of the row: the cart has 1 line for a dish.
@Entity(
    tableName = "cart_line",
    primaryKeys = ["id"],
)
data class CartLine(
    // @Embedded: the table has a column for each property of the dish.
    @Embedded val dish: Dish,
    val quantity: Int,
    // When the dish came to the cart: the milliseconds since the start of 1970.
    val addedAt: Long,
) {
    // The price of the line in baht.
    val total: Int
        get() = dish.price * quantity
}
