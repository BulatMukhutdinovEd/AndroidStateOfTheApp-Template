package com.stateoftheapp.shelf.book.data

import kotlinx.serialization.Serializable

// A book of Shelf, as the screens show it.
// @Serializable: a list of books goes into a column of the database as JSON.
@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val year: Int?,
    // The address of its cover on the internet; null: the book has no cover.
    val coverUrl: String?,
    // What the book is about, for the Book screen; empty: we do not know.
    val description: String = "",
)
