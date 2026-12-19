package com.stateoftheapp.shelf

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase

// The database of the app: its tables and its DAOs.
// TODO(step 8): Migrate the database, so the books of version 1 stay.
//  Add an automated migration from version 1 to version 2 to @Database.
//  In ShelfBook.kt, give the column status a default value in the table: "WANT".
//  Hint: autoMigrations = [AutoMigration(from = …, to = …)] is a parameter of @Database.
//  @ColumnInfo(defaultValue = "…") stands before a property of an entity.
//  Done when: Shelf opens, and the books that you saved at step 6 are there,
//  each one with Want to read.
@Database(
    entities = [ShelfBook::class],
    version = 2,
)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun shelfDao(): ShelfDao
}
