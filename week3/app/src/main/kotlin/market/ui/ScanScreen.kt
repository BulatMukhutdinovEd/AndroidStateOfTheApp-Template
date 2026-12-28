package com.stateoftheapp.soibite.market.ui

import android.util.Size
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.core.ui.ErrorIcon
import com.stateoftheapp.soibite.core.ui.LineButton
import com.stateoftheapp.soibite.core.ui.Note
import com.stateoftheapp.soibite.core.ui.TopRow
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.market.data.marketOfCode
import kotlinx.coroutines.awaitCancellation

// The scanner: it shows the camera and looks for the code of a market.
// The camera works only when the user allowed it: the screen before this one asks him.
// onMarket: the scanner found the code of this market. onBack: the user goes back to the list.
@Composable
fun ScanScreen(
    onMarket: (Market) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // true: the last code that the camera saw is not a code of SoiBite
    var wrongCode by remember { mutableStateOf(false) }
    // true: the code is found; the next frames of the camera show the same code
    var found by remember { mutableStateOf(false) }
    Box(modifier.fillMaxSize()) {
        CameraView(
            onCode = { code ->
                val market = marketOfCode(code)
                if (market == null) {
                    wrongCode = true
                } else if (!found) {
                    found = true
                    onMarket(market)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier
                .align(Alignment.Center)
                .size(260.dp)
                .border(
                    width = 4.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(28.dp),
                )
        )
        TopRow(
            title = stringResource(R.string.scan_the_code),
            onBack = onBack,
            modifier = Modifier.background(Color.Black.copy(alpha = 0.55f)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (wrongCode) {
                Note(
                    icon = ErrorIcon,
                    title = stringResource(R.string.wrong_code),
                    text = stringResource(R.string.wrong_code_text),
                    color = MaterialTheme.colorScheme.error,
                )
            } else {
                Text(
                    text = stringResource(R.string.point_the_camera),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            LineButton(
                text = stringResource(R.string.choose_from_the_list),
                onClick = onBack,
                color = Color.White,
            )
        }
    }
}

// The picture of the camera. ML Kit looks at its frames and finds a QR code in them.
// onCode: the text of a code that the camera sees.
@Composable
fun CameraView(
    onCode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnCode by rememberUpdatedState(onCode)
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(lifecycleOwner) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val scanner = BarcodeScanning.getClient()
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider { request -> surfaceRequest = request }
        val analysis = ImageAnalysis.Builder()
            .setResolutionSelector(
                ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                        )
                    )
                    .build()
            )
            .build()
        analysis.setAnalyzer(
            mainExecutor,
            MlKitAnalyzer(
                listOf(scanner),
                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                mainExecutor,
            ) { result ->
                val code = result.getValue(scanner)?.firstOrNull()?.rawValue
                if (code != null) {
                    currentOnCode(code)
                }
            },
        )
        val provider = ProcessCameraProvider.awaitInstance(context)
        provider.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            analysis,
        )
        try {
            awaitCancellation()
        } finally {
            // the user left the screen: the camera turns off
            provider.unbind(preview, analysis)
            scanner.close()
        }
    }

    Box(modifier.background(Color.Black)) {
        surfaceRequest?.let { request ->
            CameraXViewfinder(
                surfaceRequest = request,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
