package com.stateoftheapp.shelf.core.ui

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// The shapes that several screens use.

// The rows of a list as one group: round corners at its top and its bottom only.
fun groupShape(index: Int, count: Int): Shape {
    val big = 24.dp
    val small = 6.dp
    val top = if (index == 0) big else small
    val bottom = if (index == count - 1) big else small
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

// A circle with 9 soft waves on its edge, as in the design.
val CookieShape = GenericShape { size, _ ->
    val center = min(size.width, size.height) / 2f
    val steps = 180
    for (step in 0..steps) {
        val angle = 2 * PI * step / steps
        val radius = center * (1f - 0.08f * (1f - cos(9 * angle).toFloat()) / 2f)
        val x = size.width / 2f + radius * cos(angle).toFloat()
        val y = size.height / 2f + radius * sin(angle).toFloat()
        if (step == 0) {
            moveTo(x, y)
        } else {
            lineTo(x, y)
        }
    }
    close()
}
