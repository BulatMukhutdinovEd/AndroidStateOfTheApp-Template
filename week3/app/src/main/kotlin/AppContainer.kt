package com.stateoftheapp.soibite

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.stateoftheapp.soibite.cart.data.CartRepository
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.database.SoiBiteDatabase
import com.stateoftheapp.soibite.core.network.Kitchen
import com.stateoftheapp.soibite.menu.data.MenuRepository
import com.stateoftheapp.soibite.order.data.OrderRepository
import com.stateoftheapp.soibite.settings.data.SettingsRepository

// The DataStore of the app: its file has the name settings. It is made at its 1st use.
private val Context.dataStore by preferencesDataStore(name = "settings")

// What the whole app shares: each object here is made 1 time.
// context: the app, as Android gives it to us.
class AppContainer(context: Context) {

    // The database of the app, in the file soibite.db on the phone.
    private val database: SoiBiteDatabase = Room.databaseBuilder<SoiBiteDatabase>(
        context = context,
        name = "soibite.db",
    )
        .setDriver(AndroidSQLiteDriver())
        .build()

    // The analytics of the app: what the users do, for PostHog.
    val analytics = Analytics()

    // The server of the markets.
    private val kitchen = Kitchen(context = context)

    // The settings of the app: the theme and the market of the user.
    val settingsRepository = SettingsRepository(dataStore = context.dataStore)

    // The menu of a market.
    val menuRepository = MenuRepository(kitchen = kitchen)

    // The cart of the user.
    val cartRepository = CartRepository(dao = database.cartDao())

    // The orders of the user.
    val orderRepository = OrderRepository(
        kitchen = kitchen,
        dao = database.orderDao(),
    )
}
