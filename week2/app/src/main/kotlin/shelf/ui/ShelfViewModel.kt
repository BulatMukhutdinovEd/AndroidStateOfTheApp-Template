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

    // TODO(step 14): Make uiState from 3 flows: the books, the sort order and filter.
    //  The books of the state are only the books with the status of filter;
    //  when filter is null, all the books.
    //  Sort them by the sort order: by addedAt with the newest first, by title or by author.
    //  The state also gets filter. Its shelfIsEmpty looks at all the books, before the filter.
    //  Hint: combine(flow1, flow2, flow3) { value1, value2, value3 -> … } makes 1 flow from 3.
    //  list.sortedBy { … } returns the list sorted by what the lambda returns: 1, 2, 3 or A, B, C.
    //  list.sortedByDescending { … } returns it in the opposite order: 3, 2, 1.
    //  Done when: the menu Sort by changes the order of the list,
    //  and a tap on Reading selects this chip and leaves only the books with this status.
    val uiState: StateFlow<ShelfUiState> = shelfRepository.books
        .combine(settingsRepository.sortOrder) { books, sortOrder ->
            ShelfUiState(
                books = books,
                shelfIsEmpty = books.isEmpty(),
                sortOrder = sortOrder,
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
