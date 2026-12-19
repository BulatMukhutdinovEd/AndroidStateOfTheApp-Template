package com.stateoftheapp.shelf

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The books on the shelf, in memory for now.
// AppContainer makes 1 object of this class for the whole app: several screens read it.
// TODO(step 5): Keep the books in the database.
//  ShelfRepository gets a private property dao: ShelfDao in its constructor.
//  books is a Flow<List<ShelfBook>>, and it comes from dao.books().
//  add and remove become suspend functions that call the DAO.
//  Remove _books.
//  In AppContainer, pass the DAO of the database to ShelfRepository.
//  Done when: ShelfRepository.kt and AppContainer.kt have no errors.
//  The project does not build yet: step 6 fixes the 2 ViewModels.
class ShelfRepository {

    private val _books = MutableStateFlow(emptyList<ShelfBook>())
    val books: StateFlow<List<ShelfBook>> = _books.asStateFlow()

    // Puts the book on the shelf; a book that is there stays once.
    fun add(book: Book) {
        if (_books.value.none { it.id == book.id }) {
            val shelfBook = book.toShelfBook(addedAt = System.currentTimeMillis())
            _books.value = _books.value + shelfBook
        }
    }

    // Takes the book with this id off the shelf.
    fun remove(id: String) {
        _books.value = _books.value.filter { it.id != id }
    }
}
