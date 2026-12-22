package com.stateoftheapp.shelf.shelf.ui

import com.stateoftheapp.shelf.shelf.data.ReadingStatus
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.SortOrder

// What the Shelf screen shows.
data class ShelfUiState(
    // The books of the chosen filter, in the chosen order.
    val books: List<ShelfBook> = emptyList(),
    // true: the shelf has no books at all.
    val shelfIsEmpty: Boolean = false,
    val sortOrder: SortOrder = SortOrder.DATE_ADDED,
    // The status that the list shows; null: all the books.
    val filter: ReadingStatus? = null,
)
