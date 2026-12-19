package com.stateoftheapp.shelf

// What the Book screen shows: exactly one of these at a time.
sealed interface BookUiState {
    // The book is on its way.
    object Loading : BookUiState

    // The book, and other books of its author.
    data class Content(
        val book: Book,
        val moreByAuthor: List<Book>,
    ) : BookUiState

    // The request failed: the phone could not reach Google Books.
    object NoConnection : BookUiState

    // The request failed: Google Books responded with an error.
    object ServerError : BookUiState
}
