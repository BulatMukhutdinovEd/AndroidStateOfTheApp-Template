package com.stateoftheapp.shelf.book.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// A copy of a book from Google Books, for a time with no internet.
// TODO(step 1): Make BookCopy a table with the name "book_copy". Its primary key is id.
//  Look at: ShelfBook in ShelfBook.kt.
//  Done when: the project builds.
data class BookCopy(
    val id: String,
    val title: String,
    val author: String,
    val year: Int?,
    val coverUrl: String?,
    val description: String,
    // When this copy came from Google Books: the milliseconds since the start of 1970.
    val savedAt: Long,
)

// A copy for the phone, made from a book of the screens.
fun Book.toBookCopy(savedAt: Long): BookCopy {
    return BookCopy(
        id = id,
        title = title,
        author = author,
        year = year,
        coverUrl = coverUrl,
        description = description,
        savedAt = savedAt,
    )
}

// A book of the screens, made from its copy.
fun BookCopy.toBook(): Book {
    return Book(
        id = id,
        title = title,
        author = author,
        year = year,
        coverUrl = coverUrl,
        description = description,
    )
}
