package com.stateoftheapp.shelf.home.ui

import com.stateoftheapp.shelf.book.data.Book
import com.stateoftheapp.shelf.core.ui.CopyInfo

// What Home shows: each row has a state of its own, so one row can fail while the other shows its books.
data class HomeUiState(
    val fantasy: RowState = RowState.Loading,
    val scienceFiction: RowState = RowState.Loading,
) {
    // The oldest copy on the screen, for the banner; null: no row is a copy.
    val copyInfo: CopyInfo?
        get() = listOf(fantasy, scienceFiction)
            .filterIsInstance<RowState.Books>()
            .mapNotNull { it.copyInfo }
            .minByOrNull { it.savedAt }
}

// One row of Home: exactly one of these at a time.
sealed interface RowState {
    // The books of the row are on their way.
    object Loading : RowState

    // The books of the row.
    // copyInfo: the request failed, and the books are a copy; null: the books are new.
    data class Books(
        val books: List<Book>,
        val copyInfo: CopyInfo? = null,
    ) : RowState

    // The row did not load.
    object Failed : RowState
}
