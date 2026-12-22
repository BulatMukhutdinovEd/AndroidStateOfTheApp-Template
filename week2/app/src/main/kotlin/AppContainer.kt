package com.stateoftheapp.shelf

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.stateoftheapp.shelf.book.data.BookRepository
import com.stateoftheapp.shelf.core.database.ShelfDatabase
import com.stateoftheapp.shelf.core.network.GoogleBooks
import com.stateoftheapp.shelf.core.network.NetworkMonitor
import com.stateoftheapp.shelf.shelf.data.SettingsRepository
import com.stateoftheapp.shelf.shelf.data.ShelfRepository

// The DataStore of the app: its file has the name settings. It is made at its 1st use.
private val Context.dataStore by preferencesDataStore(name = "settings")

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
    val bookRepository = BookRepository(
        api = GoogleBooks.api,
        dao = database.copyDao(),
    )

    // Whether the phone has a network.
    val networkMonitor = NetworkMonitor(context = context)

    // The settings of the app.
    val settingsRepository = SettingsRepository(dataStore = context.dataStore)
}
