package com.stateoftheapp.soibite.market.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.appContainer
import com.stateoftheapp.soibite.core.analytics.Analytics
import com.stateoftheapp.soibite.core.analytics.AppEvent
import com.stateoftheapp.soibite.core.flags.Flags
import com.stateoftheapp.soibite.core.flags.ScannerType
import com.stateoftheapp.soibite.core.ui.CameraIcon
import com.stateoftheapp.soibite.core.ui.ErrorIcon
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.MainButton
import com.stateoftheapp.soibite.core.ui.Note
import com.stateoftheapp.soibite.core.ui.openAppSettings
import com.stateoftheapp.soibite.market.data.Market

// What the 1st screen shows about the camera.
enum class CameraState {
    // The button Scan the code.
    READY,

    // The user said no 1 time: the card says why the app needs the camera.
    REFUSED,

    // Android does not ask any more: only Settings can turn the camera on.
    OFF,
}

// The way to the scanner: a tap asks for the camera, and after a yes the scanner opens.
// openScanner: opens our own scanner. The app may use the camera now.
// onMarket: the scanner of Google found the code of this market.
// flags, analytics: the feature flags and the analytics of the app, from its container.
@Composable
fun ScanCode(
    openScanner: () -> Unit,
    onMarket: (Market) -> Unit,
    modifier: Modifier = Modifier,
    flags: Flags = appContainer().flags,
    analytics: Analytics = appContainer().analytics,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var cameraState by rememberSaveable { mutableStateOf(CameraState.READY) }
    // what went wrong with the scanner of Google; null: nothing
    var googleProblem by rememberSaveable { mutableStateOf<GoogleProblem?>(null) }

    // TODO(step 1), part 1: Make the launcher that asks the user for the camera.
    //  When the user allows it, open the scanner: call openScanner.
    //  Hint: val cameraLauncher = rememberLauncherForActivityResult(
    //      contract = ActivityResultContracts.RequestPermission(),
    //  ) { allowed -> … }

    // TODO(step 2): The user can say no. Then the screen must say why the app needs the camera.
    //  In your launcher, add the case when the camera is not allowed:
    //  set cameraState to REFUSED.
    //  Hint: the values of cameraState are in the enum CameraState, at the top of this file.
    //  If the camera is already allowed, delete SoiBite from the phone and run the app again.
    //  Done when: you tap Scan the code and then Don't allow,
    //  and the card The camera reads the code takes the place of the button.

    // TODO(step 3), part 1: After 2 refusals Android does not ask any more.
    //  In your launcher, when the camera is not allowed, look if Android can ask again.
    //  When it can, set cameraState to REFUSED, as now. When it cannot, set it to OFF.
    //  Hint: the function canAskAgain is below, in this file.

    // TODO(step 3), part 2: The user can turn the camera on in Settings and come back.
    //  Each time the user comes back to this screen, look if the camera is allowed.
    //  When it is, set cameraState to READY.
    //  Hint: LifecycleResumeEffect(Unit) { …; onPauseOrDispose { } }
    //  Done when: you say no 2 times (the 2nd time after a tap on Continue)
    //  and see the card The camera is off for SoiBite.
    //  Then in Settings, tap Permissions, Camera, Allow only while using the app, and come back:
    //  the button Scan the code is there again.

    // TODO(step 7), part 2: Log the answer of the user.
    //  In your launcher, before the if, log the event CameraAnswered. Give it the answer: allowed.
    //  Hint: analytics.log(…)
    //  Look at: MainActivity.kt, where the app logs ScreenView.
    //  Done when: you tap Scan the code and answer the question of Android,
    //  and the Event inspector (in Settings of SoiBite) shows camera_answered with your answer.
    //  If the camera is already allowed, the app does not ask.
    //  Then hold the icon of SoiBite, tap App info, Permissions, Camera, Ask every time.

    // Opens the scanner of Google. If it has a problem, the card under the button shows it.
    fun openGoogle() {
        // a new tap removes the old card
        googleProblem = null
        openGoogleScanner(
            context = context,
            onMarket = onMarket,
            onProblem = { problem -> googleProblem = problem },
        )
    }

    ScanCodeContent(
        cameraState = cameraState,
        onTap = {
            // TODO(step 1), part 2: The user tapped Scan the code.
            //  When the camera is already allowed, open the scanner: call openScanner.
            //  When it is not, start the launcher: it asks for the camera permission.
            //  Hint: the function cameraAllowed is below, in this file.
            //  Hint: call cameraLauncher.launch(…) with the permission that cameraAllowed checks:
            //  Manifest.permission.CAMERA.
            //  Done when: you tap Scan the code, Android asks for the camera,
            //  and after a tap on While using the app the scanner opens.

            // TODO(step 8), part 2: Open our own scanner or the scanner of Google.
            //  flags.scannerType() says which one. For now it always returns GOOGLE.
            //  OUR: open our own scanner. Your code in onTap does it now: move it into this branch.
            //  GOOGLE: call openGoogle. This function is ready, in this file.
            //  Hint: when (flags.scannerType()) { … }
            //  Done when: you tap Scan the code, and the scanner of Google opens
            //  with no question about the camera.
            //  Point the camera at the sign on the wall: the menu of Lantern Market opens.
            //  If you see the card The scanner did not open, wait 1 minute and tap again:
            //  the phone still downloads the scanner.
        },
        onSettings = { openAppSettings(context) },
        modifier = modifier,
    )
    googleProblem?.let { problem ->
        GoogleProblemNote(
            problem = problem,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

// true: the user allowed the camera.
fun cameraAllowed(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED
}

// true: the user said no 1 time, and Android still shows its question.
fun canAskAgain(activity: Activity?): Boolean {
    return activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
        activity,
        Manifest.permission.CAMERA,
    )
}

// The button or the card, as it looks. onTap: a tap on Scan the code or on Continue.
@Composable
fun ScanCodeContent(
    cameraState: CameraState,
    onTap: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (cameraState) {
        CameraState.READY -> MainButton(
            text = stringResource(R.string.scan_the_code),
            onClick = onTap,
            icon = CameraIcon,
            modifier = modifier.fillMaxWidth(),
        )

        CameraState.REFUSED -> Note(
            icon = CameraIcon,
            title = stringResource(R.string.why_camera),
            text = stringResource(R.string.why_camera_text),
            modifier = modifier,
        ) {
            MainButton(
                text = stringResource(R.string.continue_button),
                onClick = onTap,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        CameraState.OFF -> Note(
            icon = CameraIcon,
            title = stringResource(R.string.camera_off),
            text = stringResource(R.string.camera_off_text),
            modifier = modifier,
        ) {
            LineButton(
                text = stringResource(R.string.open_settings),
                onClick = onSettings,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// The scanner of Google did not help: the card says why and what to do.
@Composable
fun GoogleProblemNote(
    problem: GoogleProblem,
    modifier: Modifier = Modifier,
) {
    when (problem) {
        GoogleProblem.WRONG_CODE -> Note(
            icon = ErrorIcon,
            title = stringResource(R.string.wrong_code),
            text = stringResource(R.string.wrong_code_text),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier,
        )

        GoogleProblem.NOT_OPEN -> Note(
            icon = ErrorIcon,
            title = stringResource(R.string.scanner_not_open),
            text = stringResource(R.string.scanner_not_open_text),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier,
        )
    }
}
