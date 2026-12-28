package com.stateoftheapp.soibite.market.ui

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.stateoftheapp.soibite.market.data.Market
import com.stateoftheapp.soibite.market.data.marketOfCode

// What can go wrong with the scanner of Google.
enum class GoogleProblem {
    // The code is not a code of SoiBite.
    WRONG_CODE,

    // The scanner did not open: for example, the phone did not download it yet.
    NOT_OPEN,
}

// Opens the scanner of Google: the variant B of our A/B test.
// It is a screen of Google Play services, so SoiBite does not need the permission of the camera.
// onMarket: the scanner read the code of this market.
// onProblem: the scanner did not help: the code is wrong, or the scanner did not open.
fun openGoogleScanner(
    context: Context,
    onMarket: (Market) -> Unit,
    onProblem: (GoogleProblem) -> Unit,
) {
    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()
    GmsBarcodeScanning.getClient(context, options)
        .startScan()
        .addOnSuccessListener { barcode ->
            val market = marketOfCode(barcode.rawValue.orEmpty())
            if (market == null) {
                onProblem(GoogleProblem.WRONG_CODE)
            } else {
                onMarket(market)
            }
        }
        .addOnFailureListener {
            onProblem(GoogleProblem.NOT_OPEN)
        }
}
