package com.stateoftheapp.shelf.shelf.data

import com.stateoftheapp.shelf.book.data.Book
import kotlinx.coroutines.flow.Flow

// The books on the shelf, in the database of the app.
// AppContainer makes 1 object of this class for the whole app: several screens read it.
// dao: what the app can do with the table book.
class ShelfRepository(private val dao: ShelfDao) {

    // The books of the shelf; the flow emits a new list after each change.
    val books: Flow<List<ShelfBook>> = dao.books()

    // Puts the book on the shelf; a book that is there stays once.
    suspend fun add(book: Book) {
        val shelfBook = book.toShelfBook(addedAt = System.currentTimeMillis())
        dao.add(shelfBook)
    }

    // Takes the book with this id off the shelf.
    suspend fun remove(id: String) {
        dao.remove(id)
    }

    // The book with this id; null: the book is not on the shelf.
    fun book(id: String): Flow<ShelfBook?> {
        return dao.book(id)
    }

    // Puts a removed book back as it was, with its status and its place.
    suspend fun restore(book: ShelfBook) {
        dao.add(book)
    }

    // Gives the book a status.
    // A book that is not on the shelf comes to it first.
    suspend fun setStatus(book: Book, status: ReadingStatus) {
        add(book)
        dao.setStatus(
            id = book.id,
            status = status,
        )
    }
}
