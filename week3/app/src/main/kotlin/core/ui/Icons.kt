package com.stateoftheapp.soibite.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

// The icons of the design of SoiBite: thin lines, like neon tubes.

// Makes an icon of 24 dp from the lines of its picture.
private fun lineIcon(name: String, vararg lines: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    for (line in lines) {
        builder.addPath(
            pathData = PathParser().parsePathString(line).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

val BackIcon = lineIcon("Back", "M19 12H5", "M11 6l-6 6 6 6")
val PlusIcon = lineIcon("Plus", "M12 5v14M5 12h14")
val MinusIcon = lineIcon("Minus", "M5 12h14")
val CheckIcon = lineIcon("Check", "M5 12.5l4.5 4.5L19 7.5")
val NextIcon = lineIcon("Next", "M9 5l7 7-7 7")

// A bowl with steam: the tab Menu.
val BowlIcon = lineIcon(
    "Bowl",
    "M4 11h16a8 8 0 0 1-5 7.4V20H9v-1.6A8 8 0 0 1 4 11z",
    "M9 7.5c0-1.5 1.5-1.5 1.5-3M14 7.5c0-1.5 1.5-1.5 1.5-3",
)

// A bag: the tab Cart.
val BagIcon = lineIcon("Bag", "M5 9h14l-1.2 11H6.2z", "M8.5 9a3.5 3.5 0 0 1 7 0")

// A receipt: the tab Orders.
val ReceiptIcon = lineIcon("Receipt", "M6 3h12v18l-3-2-3 2-3-2-3 2z", "M9.5 8h5M9.5 12h5")

// 2 sliders: Settings.
val SlidersIcon = lineIcon(
    "Sliders",
    "M4 7h9M17 7h3M4 17h3M11 17h9",
    "M13 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
    "M7 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
)

// A pin of a map: a market.
val PinIcon = lineIcon(
    "Pin",
    "M12 21s-6.5-6-6.5-11a6.5 6.5 0 0 1 13 0c0 5-6.5 11-6.5 11z",
    "M9.7 10a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0 -4.6 0",
)

val InfoIcon = lineIcon(
    "Info",
    "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0 -17 0",
    "M12 11v5M12 8h.01",
)
val ErrorIcon = lineIcon("Error", "M12 3.5L21.5 20h-19z", "M12 10v4.5M12 17.2h.01")

// Wi-Fi with a line over it: no connection.
val OfflineIcon = lineIcon(
    "Offline",
    "M4 4l16 16",
    "M5 11a10 10 0 0 1 4-2.4M13 8.2A10 10 0 0 1 19 11M8.5 14.6a5 5 0 0 1 5-1M12 18h.01",
)

val CameraIcon = lineIcon(
    "Camera",
    "M4 7.5h3.5L9 5h6l1.5 2.5H20v11.5H4z",
    "M8.6 13a3.4 3.4 0 1 0 6.8 0a3.4 3.4 0 1 0 -6.8 0",
)

val BellIcon = lineIcon(
    "Bell",
    "M6 16.5V11a6 6 0 0 1 12 0v5.5l1.5 1.5h-15z",
    "M10 20.5a2 2 0 0 0 4 0",
)

val PauseIcon = lineIcon(
    "Pause",
    "M3.5 12a8.5 8.5 0 1 0 17 0a8.5 8.5 0 1 0 -17 0",
    "M10 9v6M14 9v6",
)
