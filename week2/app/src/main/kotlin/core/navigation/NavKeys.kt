package com.stateoftheapp.shelf.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// The keys of the screens of Shelf: the back stack holds keys, and each key has its screen.

// The 3 tabs.
@Serializable
data object HomeKey : NavKey

@Serializable
data object SearchKey : NavKey

@Serializable
data object ShelfKey : NavKey

// The screen of one book: the key holds only the id of the book.
@Serializable
data class BookKey(val id: String) : NavKey
