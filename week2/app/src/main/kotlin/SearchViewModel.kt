package com.stateoftheapp.shelf

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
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
// shelfRepository: the shelf of the app, from AppContainer.
class SearchViewModel(
    savedState: SavedStateHandle,
    private val shelfRepository: ShelfRepository,
) : ViewModel() {

    // The text of the search field; it survives the death of the process.
    private val _query = savedState.getMutableStateFlow(
        key = "query",
        initialValue = "",
    )
    val query: StateFlow<String> = _query.asStateFlow()

    // How many times the reader tapped Try again.
    private val retries = MutableStateFlow(0)

    // What the screen shows: made from the text of the field.
    val uiState: StateFlow<SearchUiState> = _query
        .debounce(300)
        .distinctUntilChanged()
        .combine(retries) { text, _ -> text }
        .flatMapLatest { text -> searchFor(text) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState.Start,
        )

    // The ids of the books on the shelf, for the marks of the list.
    val shelf: StateFlow<Set<String>> = shelfRepository.books
        .map { books -> books.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    // The book saved last, for the snackbar; null: nothing to show.
    private val _savedBook = MutableStateFlow<Book?>(null)
    val savedBook: StateFlow<Book?> = _savedBook.asStateFlow()

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun clear() {
        _query.value = ""
    }

    // Try again of an error screen: the same search once more.
    fun tryAgain() {
        retries.value = retries.value + 1
    }

    // TODO(step 6): Make SearchViewModel work with the new ShelfRepository.
    //  add and remove of ShelfRepository are suspend functions now: call each one in a coroutine.
    //  Look at: load of BookViewModel.
    //  Done when: save 2 books, close the app in Overview and open it again:
    //  the 2 books are on the shelf.
    fun save(book: Book) {
        shelfRepository.add(book)
        _savedBook.value = book
    }

    fun undo(book: Book) {
        shelfRepository.remove(book.id)
    }

    fun savedBookShown() {
        _savedBook.value = null
    }

    // One search in Google Books, as a flow of its states:
    // what the screen shows while it runs, then the state with its books, or with what went wrong.
    private fun searchFor(text: String): Flow<SearchUiState> = flow {
        if (text.isBlank()) {
            emit(SearchUiState.Start)
        } else {
            val shown = uiState.value
            if (shown is SearchUiState.Content) {
                emit(shown.copy(updating = true))
            } else {
                emit(SearchUiState.Loading)
            }
            val state = try {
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
            emit(state)
        }
    }
}
