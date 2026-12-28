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
    // TODO(step 8), part 1: Open the scanner of Google and use the text that it returns.
    //  Make the options: the scanner looks only for QR codes, Barcode.FORMAT_QR_CODE.
    //  Get the scanner with these options and start it.
    //  When it read a code, find the market of its text with the function marketOfCode.
    //  When it returns null, there is no such market: call onProblem with WRONG_CODE.
    //  When it returns a market, call onMarket.
    //  When the scanner fails, call onProblem with NOT_OPEN.
    //  Hint: GmsBarcodeScannerOptions.Builder().setBarcodeFormats(…).build()
    //  Hint: GmsBarcodeScanning.getClient(context, …).startScan()
    //  Hint: .addOnSuccessListener { barcode -> … } and .addOnFailureListener { … }
    //  Hint: barcode.rawValue is the text of the code. Its type is String?, so use orEmpty().
    //  Then open the file ScanCode.kt and do TODO(step 8), part 2 there.
}
