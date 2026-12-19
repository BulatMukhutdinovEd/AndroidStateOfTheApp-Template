package com.stateoftheapp.shelf

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// The app itself. Android makes 1 object of this class when the app starts, before any screen,
// and this object lives as long as the process of the app.
// The manifest names the class: android:name=".ShelfApplication".
class ShelfApplication : Application() {

    // What the whole app shares. It is made at its 1st use.
    val container: AppContainer by lazy {
        AppContainer(context = this)
    }
}

// The container of the app, for a screen that makes its ViewModel.
@Composable
fun appContainer(): AppContainer {
    val application = LocalContext.current.applicationContext as ShelfApplication
    return application.container
}
