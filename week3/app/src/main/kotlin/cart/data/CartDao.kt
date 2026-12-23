package com.stateoftheapp.soibite.cart.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

// What the app can do with the table cart_line.
@Dao
interface CartDao {

    // All the lines of the cart, in the order in which the dishes came.
    // The flow emits a new list after each change of the table.
    @Query("SELECT * FROM cart_line ORDER BY addedAt")
    fun lines(): Flow<List<CartLine>>

    // The line of the dish with this id; null: the dish is not in the cart.
    @Query("SELECT * FROM cart_line WHERE id = :dishId")
    suspend fun line(dishId: String): CartLine?

    // Writes the line: a new row, or the row of this dish with the new values.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(line: CartLine)

    // Takes the line of the dish with this id out of the cart.
    @Query("DELETE FROM cart_line WHERE id = :dishId")
    suspend fun remove(dishId: String)

    // Makes the cart empty.
    @Query("DELETE FROM cart_line")
    suspend fun clear()
}
