package com.stateoftheapp.shelf.core.database

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.stateoftheapp.shelf.book.data.BookCopy
import com.stateoftheapp.shelf.book.data.CopyDao
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfDao

// The database of the app: its tables and its DAOs.
@Database(
    entities = [ShelfBook::class, BookCopy::class],
    version = 3,
    // Room changes the database of an old version by itself.
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
    ],
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelfDao(): ShelfDao

    abstract fun copyDao(): CopyDao
}
