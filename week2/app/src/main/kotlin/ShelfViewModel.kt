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

    // TODO(step 6): Make ShelfViewModel work with the new ShelfRepository.
    //  books of ShelfRepository is a Flow now: make a StateFlow of it.
    //  It starts with an empty list.
    //  remove of ShelfRepository is a suspend function now: call it in a coroutine.
    //  Look at: shelf of SearchViewModel, load of BookViewModel.
    val books: StateFlow<List<ShelfBook>> = shelfRepository.books

    fun remove(book: ShelfBook) {
        shelfRepository.remove(book.id)
    }
}
