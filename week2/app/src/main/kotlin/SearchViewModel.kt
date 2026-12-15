package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(savedState: SavedStateHandle) : ViewModel() {

    // The text of the search field; it survives the death of the process.
    private val _query = savedState.getMutableStateFlow(
        key = "query",
        initialValue = "",
    )
    val query: StateFlow<String> = _query.asStateFlow()

    // What the screen shows.
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Start)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // The ids of the books on the shelf, in memory for now.
    private val _shelf = MutableStateFlow(emptySet<String>())
    val shelf: StateFlow<Set<String>> = _shelf.asStateFlow()

    // The book saved last, for the snackbar; null: nothing to show.
    private val _savedBook = MutableStateFlow<Book?>(null)
    val savedBook: StateFlow<Book?> = _savedBook.asStateFlow()

    init {
        if (_query.value.isNotEmpty()) {
            search()
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun search() {
        val text = _query.value
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            _uiState.value = try {
                val books = FakeBookSource.search(text)
                if (books.isEmpty()) {
                    SearchUiState.Empty(text)
                } else {
                    SearchUiState.Content(books)
                }
            } catch (e: IOException) {
                SearchUiState.Error
            }
        }
    }

    fun clear() {
        _query.value = ""
        _uiState.value = SearchUiState.Start
    }

    fun save(book: Book) {
        _shelf.value = _shelf.value + book.id
        _savedBook.value = book
    }

    fun undo(book: Book) {
        _shelf.value = _shelf.value - book.id
    }

    fun savedBookShown() {
        _savedBook.value = null
    }
}
