package com.stateoftheapp.shelf.book.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.book.data.toBook
import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfRepository
import com.stateoftheapp.shelf.shelf.data.toBook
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

    // The book from Google Books; null: it has not come yet.
    private val loadedBook = MutableStateFlow<Book?>(null)

    // How the request of the book goes.
    private val request = MutableStateFlow(BookRequest.RUNNING)

    // Other books of the same author.
    private val moreByAuthor = MutableStateFlow(emptyList<Book>())

    // What the screen shows, made from 4 flows.
    // TODO(step 4): Show the copy on the phone, not the book from the internet.
    //  In combine, replace loadedBook with the flow of the copy of this book from bookRepository.
    //  Make the book of the state from the copy.
    //  Remove the property loadedBook, and its line in load().
    //  Hint: toBook() makes a book from a copy.
    //  Done when: with airplane mode off, open a book. Turn airplane mode on, close the app in Overview,
    //  and open the same book again: the book is on the screen.

    // TODO(step 5): Show a book of the shelf that has no copy.
    //  When the copy is null, take the book from shelfBook, the row of the shelf.
    //  Hint: ?. calls a function only when the value is not null, and ?: gives another value for null.
    //  Done when: with airplane mode off, save a book with + in Search and do not open it.
    //  Turn airplane mode on, open the book in the tab Shelf: its cover, title and author are on the screen.
    val uiState: StateFlow<BookUiState> = combine(
        loadedBook,
        request,
        moreByAuthor,
        shelfRepository.book(id),
    ) { book, request, moreByAuthor, shelfBook ->
        if (book != null) {
            BookUiState.Content(
                book = book,
                moreByAuthor = moreByAuthor,
                status = shelfBook?.status,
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
        load()
    }

    // Asks Google Books for the book, then for other books of its author.
    fun load() {
        viewModelScope.launch {
            request.value = BookRequest.RUNNING
            request.value = try {
                val book = bookRepository.book(id)
                loadedBook.value = book
                moreByAuthor.value = moreBy(book)
                BookRequest.DONE
            } catch (e: IOException) {
                BookRequest.NO_CONNECTION
            } catch (e: HttpException) {
                BookRequest.SERVER_ERROR
            }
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
