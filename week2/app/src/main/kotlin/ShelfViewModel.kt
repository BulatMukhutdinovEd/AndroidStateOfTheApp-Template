package com.stateoftheapp.shelf

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

// The ViewModel of the Shelf screen: the books on the shelf.
class ShelfViewModel : ViewModel() {

    val books: StateFlow<List<Book>> = Shelf.books

    fun remove(book: Book) {
        Shelf.remove(book.id)
    }
}
