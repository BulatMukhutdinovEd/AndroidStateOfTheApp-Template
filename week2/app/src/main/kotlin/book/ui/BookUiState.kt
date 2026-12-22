package com.stateoftheapp.shelf.book.ui

import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.core.ui.CopyReason
import com.stateoftheapp.shelf.shelf.data.ReadingStatus

// What the Book screen shows: exactly one of these at a time.
sealed interface BookUiState {
    // The book is on its way.
    object Loading : BookUiState

    // The book, other books of its author, and its status on the shelf.
    data class Content(
        val book: Book,
        val moreByAuthor: List<Book>,
        // null: the book is not on the shelf.
        val status: ReadingStatus? = null,
        // The request failed, and the book is a copy from this time; null: the book is new.
        val savedAt: Long? = null,
        // Why the request failed, for the banner; null: it did not fail.
        val reason: CopyReason? = null,
    ) : BookUiState

    // The request failed: the phone could not reach Google Books.
    object NoConnection : BookUiState

    // The request failed: Google Books responded with an error.
    object ServerError : BookUiState
}

// How the request of the book to Google Books goes.
enum class BookRequest {
    RUNNING,
    DONE,
    NO_CONNECTION,
    SERVER_ERROR,
}
