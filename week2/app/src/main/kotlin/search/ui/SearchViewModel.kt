package com.stateoftheapp.shelf.search.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.core.network.NetworkMonitor
import com.stateoftheapp.shelf.core.ui.CopyInfo
import com.stateoftheapp.shelf.core.ui.CopyReason
import com.stateoftheapp.shelf.shelf.data.ShelfRepository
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
// shelfRepository: the shelf of the app. bookRepository: the books of Google Books.
// networkMonitor: whether the phone has a network. All 3 come from AppContainer.
class SearchViewModel(
    savedState: SavedStateHandle,
    private val shelfRepository: ShelfRepository,
    private val bookRepository: BookRepository,
    networkMonitor: NetworkMonitor,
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
    // TODO(step 10): Search again when the network goes or comes back.
    //  After combine(retries), add one more combine, with the flow isOnline of networkMonitor.
    //  Its lambda returns the text, as in combine(retries).
    //  Done when: search for tolkien with airplane mode on: the banner is over the books.
    //  Turn airplane mode off: the banner goes away by itself.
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

    fun save(book: Book) {
        viewModelScope.launch {
            shelfRepository.add(book)
        }
        _savedBook.value = book
    }

    fun undo(book: Book) {
        viewModelScope.launch {
            shelfRepository.remove(book.id)
        }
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
            // the copy first: it is on the phone
            val copy = bookRepository.searchCopy(text)
            val shown = uiState.value
            if (copy != null) {
                emit(SearchUiState.Content(copy.books, updating = true))
            } else if (shown is SearchUiState.Content) {
                emit(shown.copy(updating = true))
            } else {
                emit(SearchUiState.Loading)
            }
            val state = try {
                val books = bookRepository.search(
                    query = text,
                    limit = 20,
                )
                if (books.isEmpty()) {
                    SearchUiState.Empty(text)
                } else {
                    SearchUiState.Content(books)
                }
            } catch (e: IOException) {
                if (copy == null) {
                    SearchUiState.NoConnection
                } else {
                    SearchUiState.Content(
                        books = copy.books,
                        copyInfo = CopyInfo(
                            savedAt = copy.savedAt,
                            reason = CopyReason.NO_CONNECTION,
                        ),
                    )
                }
            } catch (e: HttpException) {
                if (copy == null) {
                    SearchUiState.ServerError
                } else {
                    SearchUiState.Content(
                        books = copy.books,
                        copyInfo = CopyInfo(
                            savedAt = copy.savedAt,
                            reason = CopyReason.SERVER_ERROR,
                        ),
                    )
                }
            }
            emit(state)
        }
    }
}
