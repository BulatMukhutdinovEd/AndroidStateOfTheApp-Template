package com.stateoftheapp.shelf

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
}
