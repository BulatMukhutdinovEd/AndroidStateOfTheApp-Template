package com.stateoftheapp.soibite.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.menu.data.Stall

// The neon of the design. At night a sign is on and glows.
// By day it is off and only throws a small shadow on the wall.

// The light around a thing of this shape.
@Composable
fun Modifier.glow(
    color: Color,
    shape: Shape,
    radius: Dp = 16.dp,
): Modifier {
    return if (isNight()) {
        dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = radius,
                color = color,
                alpha = 0.6f,
            ),
        )
    } else {
        dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = 10.dp,
                color = Color(0xFF1B1533),
                offset = DpOffset(x = 0.dp, y = 4.dp),
                alpha = 0.22f,
            ),
        )
    }
}

// A text as a neon sign.
// heading: true tells TalkBack that this text is the title of the screen.
@Composable
fun NeonText(
    text: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    heading: Boolean = false,
) {
    val shadow = if (isNight()) {
        androidx.compose.ui.graphics.Shadow(
            color = color.copy(alpha = 0.8f),
            blurRadius = 36f,
        )
    } else {
        androidx.compose.ui.graphics.Shadow(
            color = Color(0x401B1533),
            offset = Offset(x = 0f, y = 6f),
            blurRadius = 10f,
        )
    }
    Text(
        text = text,
        color = color,
        style = style.copy(shadow = shadow),
        modifier = if (heading) {
            modifier.semantics { heading() }
        } else {
            modifier
        },
    )
}

// A ring of a neon tube with something inside.
@Composable
fun NeonRing(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    Box(
        modifier = modifier
            .size(size)
            .glow(color = color, shape = CircleShape)
            .clip(CircleShape)
            // the light is behind the whole circle: the background covers it inside the ring
            .background(MaterialTheme.colorScheme.background)
            .border(width = 2.5.dp, color = color, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

// The plate of a dish in the ring of its stall.
// The picture has no words for TalkBack: the name of the dish is next to it.
@Composable
fun DishPlate(
    dishId: String,
    stall: Stall,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    NeonRing(
        color = stallColors(stall).tube,
        size = size,
        modifier = modifier,
    ) {
        Image(
            painter = painterResource(dishPicture(dishId) ?: R.drawable.dish_padthai),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.045f)
                .clip(CircleShape),
        )
    }
}

// The plate of a dish with no ring: for the small lists.
// A dish that left the menu has no picture: an empty ring is in its place.
@Composable
fun SmallPlate(dishId: String, modifier: Modifier = Modifier) {
    val picture = dishPicture(dishId)
    if (picture == null) {
        Box(
            modifier
                .size(44.dp)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = CircleShape,
                )
        )
        return
    }
    Image(
        painter = painterResource(picture),
        contentDescription = null,
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape),
    )
}

// The picture of the dish with this id; null: the app has no picture of it. The pictures are inside the app, in res/drawable-nodpi.
fun dishPicture(dishId: String): Int? {
    return when (dishId) {
        "padthai" -> R.drawable.dish_padthai
        "krapao" -> R.drawable.dish_krapao
        "somtam" -> R.drawable.dish_somtam
        "satay" -> R.drawable.dish_satay
        "prawn" -> R.drawable.dish_prawn
        "mango" -> R.drawable.dish_mango
        "milktea" -> R.drawable.dish_milktea
        else -> null
    }
}

// The title of a screen: a cyan sign.
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    NeonText(
        text = text,
        color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.headlineLarge,
        heading = true,
        modifier = modifier,
    )
}
