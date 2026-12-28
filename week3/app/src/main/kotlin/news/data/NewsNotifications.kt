package com.stateoftheapp.soibite.news.data

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.navigation.MainActivity

// The notifications with the news of the market: "Happy hour". They need no order.
class NewsNotifications(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    // Shows the news. A tap on it opens the app.
    // Without the permission Android shows nothing, so we do not even try.
    @SuppressLint("MissingPermission") // areNotificationsEnabled() checks it
    fun show(title: String, text: String) {
        if (!manager.areNotificationsEnabled()) {
            return
        }
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.market_news_channel))
                .build()
        )
        val openApp = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_bowl)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    openApp,
                    PendingIntent.FLAG_IMMUTABLE,
                )
            )
            .build()
        manager.notify(CHANNEL, 0, notification)
    }

    private companion object {
        const val CHANNEL = "news"
    }
}
