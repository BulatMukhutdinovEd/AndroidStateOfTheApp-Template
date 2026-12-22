package com.stateoftheapp.shelf.search.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.data.BookRepository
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
// Both come from AppContainer.
class SearchViewModel(
    savedState: SavedStateHandle,
    private val shelfRepository: ShelfRepository,
    private val bookRepository: BookRepository,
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

    // TODO(step 7): Show the copy of a search.
    //  Before the request, read the copy of this text from bookRepository.
    //  When there is a copy, emit its books as Content with updating = true;
    //  when there is no copy, keep the 2 states that are there now.
    //  In each catch: when there is a copy, return its books as Content, not the error.
    //  Done when: with airplane mode off, search for tolkien. Turn airplane mode on, close the app in Overview,
    //  then open it and search for tolkien again: the books are on the screen.

    // TODO(step 8): Say why the screen shows a copy, and how old it is.
    //  In each catch, the Content of the copy also gets copyInfo: the time of the copy and the reason,
    //  NO_CONNECTION in the catch of IOException and SERVER_ERROR in the catch of HttpException.
    //  Look at: CopyInfo in CopyParts.kt.
    //  The banner itself is the other TODO(step 8), in SearchScreen.kt.
    //  Done when: the project builds.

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
                SearchUiState.NoConnection
            } catch (e: HttpException) {
                SearchUiState.ServerError
            }
            emit(state)
        }
    }
}
