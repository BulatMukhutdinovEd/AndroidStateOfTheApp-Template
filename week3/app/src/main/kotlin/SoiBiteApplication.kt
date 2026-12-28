package com.stateoftheapp.soibite

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig

// Our server sends 1 message to this topic, and each phone with SoiBite gets it.
private const val SOIBITE_TOPIC = "soibite"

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
        val config = PostHogAndroidConfig(
            projectToken = BuildConfig.POSTHOG_KEY,
            host = BuildConfig.POSTHOG_HOST,
        )
        // PostHog writes what it does into Logcat
        config.debug = true
        // each event goes at once; without this line PostHog waits for 20 events
        config.flushAt = 1
        // our app logs its screens itself: screen_view
        config.captureScreenViews = false
        // no event goes to PostHog until the user says yes
        config.optOut = true
        PostHogAndroid.setup(context = this, config = config)

        // from now on, the push messages of our server come to this phone
        Firebase.messaging.subscribeToTopic(SOIBITE_TOPIC)
    }
}

// The container of the app, for a screen that makes its ViewModel.
@Composable
fun appContainer(): AppContainer {
    val application = LocalContext.current.applicationContext as SoiBiteApplication
    return application.container
}
