package com.stateoftheapp.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// The ViewModel of the Shelf screen: the books on the shelf.
// shelfRepository: the shelf of the app, from AppContainer.
class ShelfViewModel(private val shelfRepository: ShelfRepository) : ViewModel() {

    val books: StateFlow<List<ShelfBook>> = shelfRepository.books
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    // The book that the reader just removed; null: no message to show.
    private val _removedBook = MutableStateFlow<ShelfBook?>(null)
    val removedBook: StateFlow<ShelfBook?> = _removedBook.asStateFlow()

    fun remove(book: ShelfBook) {
        viewModelScope.launch {
            shelfRepository.remove(book.id)
        }
        _removedBook.value = book
    }

    fun undoRemove(book: ShelfBook) {
        viewModelScope.launch {
            shelfRepository.restore(book)
        }
    }

    fun removedBookShown() {
        _removedBook.value = null
    }

    fun setStatus(book: ShelfBook, status: ReadingStatus) {
        viewModelScope.launch {
            shelfRepository.setStatus(book.toBook(), status)
        }
    }
}
