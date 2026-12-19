package com.stateoftheapp.shelf

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

// What the whole app shares: each object here is made 1 time.
// context: the app, as Android gives it to us.
class AppContainer(context: Context) {

    // The database of the app, in the file shelf.db on the phone.
    private val database: ShelfDatabase = Room.databaseBuilder<ShelfDatabase>(
        context = context,
        name = "shelf.db",
    )
        .setDriver(AndroidSQLiteDriver())
        .build()

    // The shelf of the reader.
    val shelfRepository = ShelfRepository(dao = database.shelfDao())

    // The books of Google Books.
    val bookRepository = BookRepository(api = GoogleBooks.api)
}
