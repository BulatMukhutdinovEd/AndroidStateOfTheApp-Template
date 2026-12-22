package com.stateoftheapp.shelf.book.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

// What the app can do with the copies on the phone.
@Dao
interface CopyDao {

    // The copy of the book with this id; null: there is no copy.
    @Query("SELECT * FROM book_copy WHERE id = :id")
    fun book(id: String): Flow<BookCopy?>

    // Saves the copy of a book; it takes the place of the old copy.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBook(book: BookCopy)
}
