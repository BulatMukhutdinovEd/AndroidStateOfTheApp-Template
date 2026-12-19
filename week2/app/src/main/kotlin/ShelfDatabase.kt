package com.stateoftheapp.shelf

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase

// The database of the app: its tables and its DAOs.
@Database(
    entities = [ShelfBook::class],
    version = 2,
    // From version 1 to version 2, Room adds the new column by itself.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelfDao(): ShelfDao
}
