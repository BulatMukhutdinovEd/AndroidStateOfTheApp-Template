package com.stateoftheapp.shelf

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

// What the whole app shares: each object here is made 1 time.
// context: the app, as Android gives it to us.
class AppContainer(context: Context) {

    // TODO(step 4): Build the database of the app, 1 time for the whole app.
    //  Add a private property database: ShelfDatabase, made by the builder of Room.
    //  The builder gets context and the name of the file of the database, "shelf.db".
    //  Hint: the builder of Room, with AndroidSQLiteDriver() as its driver:
    //  Room.databaseBuilder<…>(context = …, name = …).setDriver(…).build()
    //  Done when: the project builds.

    // The shelf of the reader.
    val shelfRepository = ShelfRepository()
}
