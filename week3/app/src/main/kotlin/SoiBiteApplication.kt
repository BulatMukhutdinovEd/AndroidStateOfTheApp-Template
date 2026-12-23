package com.stateoftheapp.soibite

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig

// The app itself. Android makes 1 object of this class when the app starts, before any screen,
// and this object lives as long as the process of the app.
// The manifest names the class: android:name=".SoiBiteApplication".
class SoiBiteApplication : Application() {

    // What the whole app shares. It is made at its 1st use.
    val container: AppContainer by lazy {
        AppContainer(context = this)
    }

    // Android calls this 1 time, when the app starts.
    override fun onCreate() {
        super.onCreate()
        // TODO(step 1): Set up PostHog, so the app can send events to your project.
        //  Make the config of PostHog: the token is BuildConfig.POSTHOG_KEY,
        //  the host is BuildConfig.POSTHOG_HOST. In the config, set debug to true and flushAt to 1.
        //  Then call the setup of PostHog with this app and the config.
        //  Hint: val config = PostHogAndroidConfig(projectToken = …, host = …)
        //  Hint: config.debug = …
        //  Hint: PostHogAndroid.setup(context = …, config = …)
        //  Done when: you run the app,
        //  and Logcat with the filter PostHog has a line that ends with 200.
    }
}

// The container of the app, for a screen that makes its ViewModel.
@Composable
fun appContainer(): AppContainer {
    val application = LocalContext.current.applicationContext as SoiBiteApplication
    return application.container
}
