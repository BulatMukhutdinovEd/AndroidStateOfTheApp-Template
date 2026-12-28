package com.stateoftheapp.soibite.order.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.ui.BellIcon
import com.stateoftheapp.soibite.core.ui.CheckIcon
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.MainButton
import com.stateoftheapp.soibite.core.ui.Note
import com.stateoftheapp.soibite.core.ui.openAppSettings

// The card under the number of an order: 1 notification when the food is ready.
// waiting: the user already asked for it. notifyWhenReady: prepares the notification.
@Composable
fun NotifyMe(
    number: Int,
    waiting: Boolean,
    notifyWhenReady: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    // true: Android does not ask any more, only Settings can turn the notifications on
    var off by rememberSaveable { mutableStateOf(false) }

    // TODO(step 4), part 1: Make the launcher that asks the user for the notifications.
    //  When the user allows them, call notifyWhenReady: it prepares the notification.
    //  When he does not, set off to true, but only if Android cannot ask again.
    //  Hint: the function canAskForNotifications is below, in this file.
    //  Look at: cameraLauncher in the file ScanCode.kt.

    // The user can turn the notifications on in Settings and come back.
    LifecycleResumeEffect(Unit) {
        if (notificationsAllowed(context)) {
            off = false
        }
        onPauseOrDispose { }
    }

    NotifyMeContent(
        number = number,
        waiting = waiting,
        off = off,
        onTap = {
            // TODO(step 4), part 2: The user tapped Notify me.
            //  When the notifications are already allowed, call notifyWhenReady.
            //  When they are not, start your launcher: it asks for the permission.
            //  Hint: the function notificationsAllowed is below, in this file.
            //  Hint: call launch(…) of your launcher with the same permission
            //  that notificationsAllowed checks: Manifest.permission.POST_NOTIFICATIONS.
            //  Done when: you place an order, tap Notify me and allow the notifications,
            //  and 5 to 10 seconds after your tap the notification Order … is ready opens.
            //  Tap Notify me in the 1st minute after the order: later the card is gone.
        },
        onSettings = { openAppSettings(context) },
        modifier = modifier,
    )
}

// true: the user allowed the notifications.
fun notificationsAllowed(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED
}

// true: the user said no 1 time, and Android still shows its question.
fun canAskForNotifications(activity: Activity?): Boolean {
    return activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
        activity,
        Manifest.permission.POST_NOTIFICATIONS,
    )
}

// The card as it looks.
@Composable
fun NotifyMeContent(
    number: Int,
    waiting: Boolean,
    off: Boolean,
    onTap: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (waiting) {
        Note(
            icon = CheckIcon,
            title = stringResource(R.string.we_will_notify_you),
            text = stringResource(R.string.we_will_notify_you_text, number),
            modifier = modifier,
        )
    } else if (off) {
        Note(
            icon = BellIcon,
            title = stringResource(R.string.notifications_off),
            text = stringResource(R.string.notifications_off_text),
            modifier = modifier,
        ) {
            LineButton(
                text = stringResource(R.string.turn_on_in_settings),
                onClick = onSettings,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Note(
            icon = BellIcon,
            title = stringResource(R.string.know_when_ready),
            text = stringResource(R.string.know_when_ready_text),
            modifier = modifier,
        ) {
            MainButton(
                text = stringResource(R.string.notify_me),
                onClick = onTap,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
