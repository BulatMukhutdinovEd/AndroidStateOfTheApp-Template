package com.stateoftheapp.shelf.book.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.book.data.toBook
import com.stateoftheapp.shelf.core.network.NetworkMonitor
import com.stateoftheapp.shelf.core.ui.CopyReason
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfRepository
import com.stateoftheapp.shelf.shelf.data.toBook
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

// The ViewModel of the Book screen. id: the id of the book that the screen shows.
// shelfRepository: the shelf of the app. bookRepository: the books of Google Books.
// networkMonitor: whether the phone has a network. All 3 come from AppContainer.
class BookViewModel(
    private val id: String,
    private val shelfRepository: ShelfRepository,
    private val bookRepository: BookRepository,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    // How the request of the book goes.
    private val request = MutableStateFlow(BookRequest.RUNNING)

    // Other books of the same author.
    private val moreByAuthor = MutableStateFlow(emptyList<Book>())

    // What the screen shows, made from 4 flows.
    val uiState: StateFlow<BookUiState> = combine(
        bookRepository.bookCopy(id),
        request,
        moreByAuthor,
        shelfRepository.book(id),
    ) { copy, request, moreByAuthor, shelfBook ->
        // the copy, or, when there is no copy, the row of the shelf
        val book = copy?.toBook() ?: shelfBook?.toBook()
        val reason = when (request) {
            BookRequest.NO_CONNECTION -> CopyReason.NO_CONNECTION
            BookRequest.SERVER_ERROR -> CopyReason.SERVER_ERROR
            BookRequest.RUNNING -> null
            BookRequest.DONE -> null
        }
        if (book != null) {
            BookUiState.Content(
                book = book,
                moreByAuthor = moreByAuthor,
                status = shelfBook?.status,
                savedAt = if (reason == null) null else copy?.savedAt,
                reason = reason,
            )
        } else {
            when (request) {
                BookRequest.RUNNING -> BookUiState.Loading
                BookRequest.DONE -> BookUiState.Loading
                BookRequest.NO_CONNECTION -> BookUiState.NoConnection
                BookRequest.SERVER_ERROR -> BookUiState.ServerError
            }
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
        viewModelScope.launch {
            // loads the book at the start, and again each time the network goes or comes back
            networkMonitor.isOnline.collectLatest {
                loadBook()
            }
        }
    }

    // Try again of an error screen.
    fun load() {
        viewModelScope.launch {
            loadBook()
        }
    }

    // Asks Google Books for the book, then for other books of its author.
    private suspend fun loadBook() {
        request.value = BookRequest.RUNNING
        // the copy of More by first: it is on the phone
        val copy = bookRepository.bookCopy(id).first()
        if (copy != null) {
            moreByAuthor.value = savedMoreBy(copy.toBook())
        }
        request.value = try {
            val book = bookRepository.book(id)
            moreByAuthor.value = moreBy(book)
            BookRequest.DONE
        } catch (e: IOException) {
            BookRequest.NO_CONNECTION
        } catch (e: HttpException) {
            BookRequest.SERVER_ERROR
        }
    }

    fun setStatus(status: ReadingStatus) {
        val state = uiState.value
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
    private suspend fun moreBy(book: Book): List<Book> {
        if (book.author.isEmpty()) {
            return emptyList()
        }
        val books = bookRepository.search(
            query = authorQuery(book),
            limit = 12,
        )
        return books.filter { it.id != book.id }
    }

    // The same books from their copy on the phone; an empty list: there is no copy.
    private suspend fun savedMoreBy(book: Book): List<Book> {
        val copy = bookRepository.searchCopy(authorQuery(book))
        val books = copy?.books ?: emptyList()
        return books.filter { it.id != book.id }
    }

    // The search inauthor:"…" finds books by the name of their author.
    private fun authorQuery(book: Book): String {
        return "inauthor:\"${book.author}\""
    }
}
