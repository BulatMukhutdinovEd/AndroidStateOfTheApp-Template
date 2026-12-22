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

    // The copy of the search with this text; null: there is no copy.
    @Query("SELECT * FROM search_copy WHERE text = :text")
    suspend fun search(text: String): SearchCopy?

    // Saves the copy of a search; it takes the place of the old copy.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearch(search: SearchCopy)

    // Keeps the 50 newest searches and deletes the others, so the copies do not grow without end.
    @Query(
        "DELETE FROM search_copy WHERE text NOT IN " +
            "(SELECT text FROM search_copy ORDER BY savedAt DESC LIMIT 50)"
    )
    suspend fun deleteOldSearches()
}
