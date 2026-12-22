package com.stateoftheapp.shelf.home.ui

import com.stateoftheapp.shelf.book.data.Book

// What Home shows: each row has a state of its own, so one row can fail while the other shows its books.
data class HomeUiState(
    val fantasy: RowState = RowState.Loading,
    val scienceFiction: RowState = RowState.Loading,
)

// One row of Home: exactly one of these at a time.
sealed interface RowState {
    // The books of the row are on their way.
    object Loading : RowState

    // The books of the row.
    data class Books(val books: List<Book>) : RowState

    // The row did not load.
    object Failed : RowState
}
