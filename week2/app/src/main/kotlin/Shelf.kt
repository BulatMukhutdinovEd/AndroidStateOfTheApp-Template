package com.stateoftheapp.shelf

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The books on the shelf, in memory for now.
// One object for the whole app: the screens Search and Shelf read it.
object Shelf {

    private val _books = MutableStateFlow(emptyList<Book>())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    // Puts the book on the shelf; a book that is there stays once.
    fun add(book: Book) {
        if (_books.value.none { it.id == book.id }) {
            _books.value = _books.value + book
        }
    }

    // Takes the book with this id off the shelf.
    fun remove(id: String) {
        _books.value = _books.value.filter { it.id != id }
    }
}
