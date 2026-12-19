package com.stateoftheapp.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

    fun remove(book: ShelfBook) {
        viewModelScope.launch {
            shelfRepository.remove(book.id)
        }
    }
}
