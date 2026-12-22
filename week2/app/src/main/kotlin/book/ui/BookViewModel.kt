package com.stateoftheapp.shelf.book.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

// The ViewModel of the Book screen. id: the id of the book that the screen shows.
// shelfRepository: the shelf of the app. bookRepository: the books of Google Books.
// Both come from AppContainer.
class BookViewModel(
    private val id: String,
    private val shelfRepository: ShelfRepository,
    private val bookRepository: BookRepository,
) : ViewModel() {

    // The book as it came from Google Books.
    private val loaded = MutableStateFlow<BookUiState>(BookUiState.Loading)

    // What the screen shows: the loaded book with its status on the shelf.
    val uiState: StateFlow<BookUiState> = loaded
        .combine(shelfRepository.book(id)) { state, shelfBook ->
            if (state is BookUiState.Content) {
                state.copy(status = shelfBook?.status)
            } else {
                state
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BookUiState.Loading,
        )

    // The book that the reader just removed; null: no message to show.
    private val _removedBook = MutableStateFlow<ShelfBook?>(null)
    val removedBook: StateFlow<ShelfBook?> = _removedBook.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            loaded.value = BookUiState.Loading
            loaded.value = try {
                val book = bookRepository.book(id)
                BookUiState.Content(
                    book = book,
                    moreByAuthor = moreBy(book),
                )
            } catch (e: IOException) {
                BookUiState.NoConnection
            } catch (e: HttpException) {
                BookUiState.ServerError
            }
        }
    }

    fun setStatus(status: ReadingStatus) {
        val state = loaded.value
        if (state is BookUiState.Content) {
            viewModelScope.launch {
                shelfRepository.setStatus(state.book, status)
            }
        }
    }

    fun remove() {
        viewModelScope.launch {
            // first(): the 1st value of the flow, the row of this book as it is now
            val shelfBook = shelfRepository.book(id).first()
            if (shelfBook != null) {
                shelfRepository.remove(id)
                _removedBook.value = shelfBook
            }
        }
    }

    fun undoRemove(book: ShelfBook) {
        viewModelScope.launch {
            shelfRepository.restore(book)
        }
    }

    fun removedBookShown() {
        _removedBook.value = null
    }

    // Other books of the same author.
    // The search inauthor:"…" finds books by the name of their author.
    private suspend fun moreBy(book: Book): List<Book> {
        if (book.author.isEmpty()) {
            return emptyList()
        }
        val books = bookRepository.search(
            query = "inauthor:\"${book.author}\"",
            limit = 12,
        )
        return books.filter { it.id != book.id }
    }
}
