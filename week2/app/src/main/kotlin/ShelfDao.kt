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

    // The book with this id; null: the book is not on the shelf.
    @Query("SELECT * FROM book WHERE id = :id")
    fun book(id: String): Flow<ShelfBook?>

    // Takes the book with this id off the shelf.
    @Query("DELETE FROM book WHERE id = :id")
    suspend fun remove(id: String)

    // TODO(step 9): Change the status of a book.
    //  Add a function setStatus(id: String, status: ReadingStatus):
    //  it changes the column status of the row with this id.
    //  In ShelfRepository.kt, setStatus calls this new function after add(book).
    //  Hint: UPDATE … SET … = :… WHERE … = :…
    //  Done when: tap Reading on the screen of a book: the book has this status on the shelf,
    //  and it keeps it after you close the app in Overview and open it again.
}
