package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

// flatMapLatest and debounce are still experimental in Kotlin: @OptIn allows them.
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class SearchViewModel(savedState: SavedStateHandle) : ViewModel() {

    // The text of the search field; it survives the death of the process.
    private val _query = savedState.getMutableStateFlow(
        key = "query",
        initialValue = "",
    )
    val query: StateFlow<String> = _query.asStateFlow()

    // TODO(step 3): Make uiState from the text of the field, like shelf below:
    //  map each text of _query to the state that searchFor(…) returns, then stateIn(…).
    //  Its 1st value is SearchUiState.Start.
    //  Remove _uiState, searchJob, init and search():
    //  onQueryChange() and clear() only set the text,
    //  and tryAgain() stays with an empty body until step 7.
    //  Done when: type tolkien: the books come, and no grey rows show before them.

    // TODO(step 5): Search only when the reader stops typing: before flatMapLatest, wait for 300 ms
    //  with no new text, then skip a text that is the same as the text before it.
    //  Done when: type tolkien fast: Logcat shows 1 request.

    // What the screen shows.
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Start)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // The ids of the books on the shelf, for the marks of the list.
    val shelf: StateFlow<Set<String>> = Shelf.books
        .map { books -> books.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    // The book saved last, for the snackbar; null: nothing to show.
    private val _savedBook = MutableStateFlow<Book?>(null)
    val savedBook: StateFlow<Book?> = _savedBook.asStateFlow()

    // The search that runs now; null: no search yet.
    private var searchJob: Job? = null

    init {
        if (_query.value.isNotEmpty()) {
            search()
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
        // search as you type: each change of the text starts a search
        search()
    }

    fun search() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            _uiState.value = searchFor(_query.value)
        }
    }

    fun clear() {
        searchJob?.cancel()
        _query.value = ""
        _uiState.value = SearchUiState.Start
    }

    // TODO(step 7): Make Try again search once more.
    //  Above uiState, add a private MutableStateFlow of Int with the name retries. It starts at 0;
    //  tryAgain() adds 1 to its value.
    //  In uiState, after distinctUntilChanged(), combine the text with retries:
    //  the result is the text.
    //  Hint: a.combine(b) { x, y -> … } emits a value each time a or b emits one:
    //  its block makes this value from the last value of a and the last value of b.
    //  Done when: turn airplane mode on, search hobbit, turn airplane mode off, tap Try again:
    //  the books come.

    // Try again of an error screen: the same search once more.
    fun tryAgain() {
        search()
    }

    fun save(book: Book) {
        Shelf.add(book)
        _savedBook.value = book
    }

    fun undo(book: Book) {
        Shelf.remove(book.id)
    }

    fun savedBookShown() {
        _savedBook.value = null
    }

    // TODO(step 4): Make searchFor(text) return all the states of one search as a flow.
    //  Make it a function that returns Flow<SearchUiState>, with its body inside flow { … }.
    //  In this flow, for a blank text emit SearchUiState.Start.
    //  For any other text, emit SearchUiState.Loading, then the state of the request.
    //  In uiState, replace map with flatMapLatest.
    //  Done when: type tolkien: grey rows show, then the books.

    // TODO(step 6): Keep the books on the screen while the next search runs.
    //  In searchFor(text): when the state on the screen is Content,
    //  emit its copy with updating = true in place of Loading.
    //  Hint: uiState.value is the state on the screen now. Put it into a val first:
    //  after a check of this val with is, Kotlin knows its type.
    //  Done when: search tolkien, then add a space and hobbit: the books of tolkien stay,
    //  with a thin bar under the field, until the new books come.

    // One search in Google Books: the state with its books, or with what went wrong.
    private suspend fun searchFor(text: String): SearchUiState {
        if (text.isBlank()) {
            return SearchUiState.Start
        }
        return try {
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
        } catch (e: HttpException) {
            SearchUiState.ServerError
        }
    }
}
