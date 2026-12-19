package com.stateoftheapp.shelf

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// A book on the shelf of the reader.
// TODO(step 1): Make ShelfBook a table of the database.
//  The name of the table is book, and id is its primary key.
//  Hint: @Entity(tableName = "…") stands above the class,
//  @PrimaryKey stands before the property of the primary key.
//  Done when: the project builds.
data class ShelfBook(
    val id: String,
    val title: String,
    val author: String,
    val year: Int?,
    // The address of its cover on the internet; null: the book has no cover.
    val coverUrl: String?,
    // When the book came to the shelf: the milliseconds since the start of 1970.
    val addedAt: Long,
)

// A book for the shelf, made from a book of the screens.
fun Book.toShelfBook(addedAt: Long): ShelfBook {
    return ShelfBook(
        id = id,
        title = title,
        author = author,
        year = year,
        coverUrl = coverUrl,
        addedAt = addedAt,
    )
}

// A book of the screens, made from a book of the shelf.
fun ShelfBook.toBook(): Book {
    return Book(
        id = id,
        title = title,
        author = author,
        year = year,
        coverUrl = coverUrl,
    )
}
