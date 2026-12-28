package com.stateoftheapp.soibite.news.data

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.stateoftheapp.soibite.SoiBiteApplication

// The push messages of our server.
// Android starts this service when a message comes. If the app is closed, Android first starts
// its process, without an activity: there is no screen and no ViewModel here.
class PushService : FirebaseMessagingService() {

    // A message through our service: it brings a title and a text, and our code shows them.
    override fun onMessageReceived(message: RemoteMessage) {
        // TODO(step 5), part 2: Write a line into Logcat each time when Android calls this function:
        //  call Log.d with the tag "PushService" and the text "onMessageReceived".
        //  Done when: a message through our service adds 1 line with this tag to Logcat,
        //  and a message directly from the page of Firebase adds no line.
        val container = (applicationContext as SoiBiteApplication).container
        val title = message.data["title"] ?: return
        val text = message.data["text"] ?: return
        container.newsNotifications.show(title = title, text = text)
    }
}
