package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// TODO(step 7): keep the query in a SavedStateHandle, so that it survives the end of the process;
//  a ViewModel made with a query searches again at once.
//  Hint: class …(savedState: SavedStateHandle) : ViewModel() gets it from viewModel();
//  savedState.getMutableStateFlow(key = …, initialValue = …) is a MutableStateFlow it keeps;
//  init { … } runs when the ViewModel is made; put it under the states that it uses.
//  Done when: with Don't keep activities on, Home,
//  then Shelf again: the query and its books are back.
class SearchViewModel : ViewModel() {

    // The text of the search field.
    private val _query = MutableStateFlow("")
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
