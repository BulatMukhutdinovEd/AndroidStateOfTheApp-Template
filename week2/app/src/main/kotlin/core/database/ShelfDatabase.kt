package com.stateoftheapp.shelf.core.database

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.stateoftheapp.shelf.book.data.BookCopy
import com.stateoftheapp.shelf.book.data.BookListConverter
import com.stateoftheapp.shelf.book.data.CopyDao
import com.stateoftheapp.shelf.book.data.SearchCopy
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfDao

// The database of the app: its tables and its DAOs.
@Database(
    entities = [ShelfBook::class, BookCopy::class, SearchCopy::class],
    version = 4,
    // Room changes the database of an old version by itself.
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
    ],
)
// How Room writes a list of books into a column.
@ColumnTypeConverters(BookListConverter::class)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelfDao(): ShelfDao

    abstract fun copyDao(): CopyDao
}
