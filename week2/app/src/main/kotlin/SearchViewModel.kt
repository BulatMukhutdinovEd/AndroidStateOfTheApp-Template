package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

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

    // TODO(step 9): Keep the Job of the search in a variable searchJob.
    //  Cancel it at the start of search() and in clear().
    //  Hint: launch { … } returns the Job of its coroutine; job.cancel() stops the coroutine.
    //  A variable that can hold no job yet: var …: Job? = null.
    //  Done when: tap tolkien, then the cross at once: the start screen stays.

    fun search() {
        val text = _query.value
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            // TODO(step 8): Set ServerError when the server responds with an error code:
            //  catch an HttpException too.
            //  Hint: a try can have several catch blocks, one for each type of exception.
            //  Done when: a search for the word error no longer closes the app.
            _uiState.value = try {
                val response = GoogleBooks.api.volumes(
                    query = text,
                    limit = 20,
                )
                val books = response.items
                    .map { it.toBook() }
                    .filter { it.title.isNotEmpty() }
                if (books.isEmpty()) {
                    SearchUiState.Empty(text)
                } else {
                    SearchUiState.Content(books)
                }
            } catch (e: IOException) {
                SearchUiState.NoConnection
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
