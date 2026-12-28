package com.stateoftheapp.soibite.core.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

// Opens the page of SoiBite in the Settings of the phone: there the user turns a permission on or off.
fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )
    context.startActivity(intent)
}
