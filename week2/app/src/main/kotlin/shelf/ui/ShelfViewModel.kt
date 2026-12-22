package com.stateoftheapp.shelf.shelf.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.SettingsRepository
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfRepository
import com.stateoftheapp.shelf.shelf.data.SortOrder
import com.stateoftheapp.shelf.shelf.data.toBook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// The ViewModel of the Shelf screen: the books on the shelf, their order and their filter.
// shelfRepository: the shelf of the app. settingsRepository: the settings of the app.
// Both come from AppContainer.
class ShelfViewModel(
    private val shelfRepository: ShelfRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    // The status that the list shows; null: all the books.
    private val filter = MutableStateFlow<ReadingStatus?>(null)

    // What the screen shows: made from the books, the sort order and the filter.
    val uiState: StateFlow<ShelfUiState> = combine(
        shelfRepository.books,
        settingsRepository.sortOrder,
        filter,
    ) { books, sortOrder, filter ->
        val shown = books.filter {
            filter == null || it.status == filter
        }
        ShelfUiState(
            books = when (sortOrder) {
                SortOrder.DATE_ADDED -> shown.sortedByDescending { it.addedAt }
                SortOrder.TITLE -> shown.sortedBy { it.title }
                SortOrder.AUTHOR -> shown.sortedBy { it.author }
            },
            shelfIsEmpty = books.isEmpty(),
            sortOrder = sortOrder,
            filter = filter,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShelfUiState(),
        )

    // The book that the reader just removed; null: no message to show.
    private val _removedBook = MutableStateFlow<ShelfBook?>(null)
    val removedBook: StateFlow<ShelfBook?> = _removedBook.asStateFlow()

    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            settingsRepository.setSortOrder(sortOrder)
        }
    }

    fun setFilter(status: ReadingStatus?) {
        filter.value = status
    }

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
