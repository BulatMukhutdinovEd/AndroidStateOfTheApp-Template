package com.stateoftheapp.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

// TODO(step 7): Show the cover from book.coverUrl with AsyncImage when the book has one,
//  and LetterCover when it has none or its cover fails to load.
//  While the cover loads, show R.drawable.cover_loading. The cover fades in, fills its box
//  and has the rounded corners of LetterCover.
//  contentDescription = null: the row already says the title for TalkBack.
//  Hint: AsyncImage(model = …, …) takes contentScale, like Image. It also takes
//  placeholder = painterResource(…), the picture while it loads, and onError = { … },
//  which runs when the picture fails to load. Its model can be
//  ImageRequest.Builder(LocalContext.current).data(…).crossfade(true).build().
//  Keep the failure in a state: remember(key) { … } makes a new state when its key changes.
//  Done when: the results of tolkien show their covers, and the letters where a cover is missing.

// The cover of a book. It only decorates: the row says the title.
@Composable
fun BookCover(book: Book, modifier: Modifier = Modifier) {
    LetterCover(book, modifier)
}

// A book with no cover: a card in the colour of its title and the 1st letters of the title.
@Composable
fun LetterCover(book: Book, modifier: Modifier = Modifier) {
    val (card, ink) = letterColors[book.title.hashCode().mod(letterColors.size)]
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(card))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.BottomStart,
    ) {
        Box(
            Modifier
                .width(5.dp)
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
        )
        BasicText(
            text = initials(book.title),
            style = TextStyle(color = Color(ink), fontWeight = FontWeight.Black),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 28.sp),
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, bottom = 4.dp),
        )
    }
}

// The 1st letter of each word of the title, at most 4: "The Lord of the Rings" gives "LOTR".
fun initials(title: String): String {
    val words = title.removePrefix("The ").removePrefix("A ").split(" ")
    val letters = words.mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() } }
    return letters.take(4).joinToString("").uppercase()
}

// The colours of a letter card and its letter.
private val letterColors = listOf(
    0xFF2F4A3A to 0xFFF3E6C4,
    0xFF5A2E1E to 0xFFF2D49B,
    0xFF1E2A44 to 0xFFD7DEF0,
    0xFF7A1F3D to 0xFFFBE3EA,
    0xFF23445E to 0xFFF6E7C8,
    0xFF4A2D5C to 0xFFEBDDF5,
    0xFFC8692B to 0xFFFFF1DC,
    0xFF123B5C to 0xFFBFE3FF,
    0xFF2E5E3A to 0xFFE6F2D8,
    0xFF5B0E14 to 0xFFF4D6D6,
)
