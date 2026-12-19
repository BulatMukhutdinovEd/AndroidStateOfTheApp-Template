package com.stateoftheapp.shelf

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

// What the app can do with the table book.
@Dao
interface ShelfDao {

    // All the books of the shelf, the newest first.
    // The flow emits a new list after each change of the table.
    @Query("SELECT * FROM book ORDER BY addedAt DESC")
    fun books(): Flow<List<ShelfBook>>

    // Puts the book on the shelf; a book that is there stays as it is.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(book: ShelfBook)

    // Takes the book with this id off the shelf.
    @Query("DELETE FROM book WHERE id = :id")
    suspend fun remove(id: String)
}
