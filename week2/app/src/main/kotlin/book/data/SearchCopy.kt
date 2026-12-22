package com.stateoftheapp.shelf.book.data

import androidx.room3.ColumnTypeConverter
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.json.Json

// A copy of a search in Google Books: its text and the books that it found.
@Entity(tableName = "search_copy")
data class SearchCopy(
    @PrimaryKey val text: String,
    val books: List<Book>,
    // When this copy came from Google Books: the milliseconds since the start of 1970.
    val savedAt: Long,
)

// A column holds simple values, like a String or a number.
// Room calls these 2 functions to write a list of books into a column and to read it back.
class BookListConverter {

    @ColumnTypeConverter
    fun toJson(books: List<Book>): String {
        return Json.encodeToString(books)
    }

    @ColumnTypeConverter
    fun fromJson(json: String): List<Book> {
        return Json.decodeFromString(json)
    }
}
