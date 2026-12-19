package com.stateoftheapp.shelf

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase

// The database of the app: its tables and its DAOs.
// TODO(step 3): Write the class ShelfDatabase.
//  Its only table is ShelfBook, its version is 1, and its function shelfDao() returns the ShelfDao.
//  Hint: the general form of a database class:
//      @Database(
//          entities = [… ::class],
//          version = …,
//      )
//      abstract class … : RoomDatabase() {
//          abstract fun …(): …
//      }
//  Done when: the project builds.
