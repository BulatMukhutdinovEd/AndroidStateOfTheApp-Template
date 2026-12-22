package com.stateoftheapp.shelf.shelf.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.stateoftheapp.shelf.book.data.Book

// A book on the shelf of the reader: a row of the table book.
@Entity(tableName = "book")
data class ShelfBook(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val year: Int?,
    // The address of its cover on the internet; null: the book has no cover.
    val coverUrl: String?,
    // When the book came to the shelf: the milliseconds since the start of 1970.
    val addedAt: Long,
    // A book comes to the shelf as Want to read.
    // defaultValue: what the rows of version 1 get in this new column.
    @ColumnInfo(defaultValue = "WANT")
    val status: ReadingStatus = ReadingStatus.WANT,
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
