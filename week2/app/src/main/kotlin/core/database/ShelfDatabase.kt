package com.stateoftheapp.shelf.core.database

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.stateoftheapp.shelf.book.data.BookCopy
import com.stateoftheapp.shelf.book.data.CopyDao
import com.stateoftheapp.shelf.shelf.data.ShelfBook
import com.stateoftheapp.shelf.shelf.data.ShelfDao

// The database of the app: its tables and its DAOs.
// TODO(step 2): Add the table of the copies to the database.
//  Add BookCopy to entities and make the version of the database 3.
//  Add one more automated migration, from version 2 to version 3.
//  Add an abstract function copyDao() that returns the CopyDao.
//  Done when: the app opens, and the books on your shelf are still there.
@Database(
    entities = [ShelfBook::class],
    version = 2,
    // From version 1 to version 2, Room adds the new column by itself.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelfDao(): ShelfDao
}
