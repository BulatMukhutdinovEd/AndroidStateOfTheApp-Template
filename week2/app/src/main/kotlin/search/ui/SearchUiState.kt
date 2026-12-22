package com.stateoftheapp.shelf.search.ui

import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.core.ui.CopyInfo

// What the Search screen shows: exactly one of these at a time.
sealed interface SearchUiState {
    // Nothing searched yet: the screen offers some searches.
    object Start : SearchUiState

    // The search runs.
    object Loading : SearchUiState

    // The books that the search found.
    // updating: a request runs, and these books stay on the screen.
    // copyInfo: the request failed, and the books are a copy; null: the books are new.
    data class Content(
        val books: List<Book>,
        val updating: Boolean = false,
        val copyInfo: CopyInfo? = null,
    ) : SearchUiState

    // The search found no book for the query.
    data class Empty(val query: String) : SearchUiState

    // The search failed: the phone could not reach the server.
    object NoConnection : SearchUiState

    // The search failed: the server responded with an error.
    object ServerError : SearchUiState
}
