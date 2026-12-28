package com.stateoftheapp.soibite.order.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.navigation.MainActivity

// The notifications of the orders: "Order 42 is ready".
class OrderNotifications(private val context: Context) {

    private val manager = NotificationManagerCompat.from(context)

    // Shows the notification. A tap on it opens the order.
    // Without the permission Android shows nothing, so we do not even try.
    @SuppressLint("MissingPermission") // allowed() checks it
    fun showReady(order: CustomerOrder) {
        if (!allowed()) {
            return
        }
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.your_orders_channel))
                .build()
        )
        val openOrder = Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.ORDER_ID, order.id)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_bowl)
            .setContentTitle(context.getString(R.string.order_is_ready, order.number))
            .setContentText(context.getString(R.string.order_is_ready_text, order.total))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    order.id.toInt(),
                    openOrder,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            )
            .build()
        manager.notify(order.id.toInt(), notification)
    }

    // true: the user allowed the notifications.
    private fun allowed(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private companion object {
        const val CHANNEL = "orders"
    }
}
