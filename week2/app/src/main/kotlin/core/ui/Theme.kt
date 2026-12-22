package com.stateoftheapp.shelf.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.stateoftheapp.shelf.R

// The colours and the font of the design of Shelf (docs: the colour roles of the design).

private val lightScheme = lightColorScheme(
    primary = Color(0xFF5B2BD6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE7DEFF),
    onPrimaryContainer = Color(0xFF1D0062),
    inversePrimary = Color(0xFFCDBDFF),
    secondary = Color(0xFF006B58),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC4F2E2),
    onSecondaryContainer = Color(0xFF00382B),
    tertiary = Color(0xFFB23A12),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBCF),
    onTertiaryContainer = Color(0xFF3A0B00),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6F4FF),
    onBackground = Color(0xFF1A1B23),
    surface = Color(0xFFF6F4FF),
    onSurface = Color(0xFF1A1B23),
    surfaceVariant = Color(0xFFE2E0EE),
    onSurfaceVariant = Color(0xFF545565),
    outline = Color(0xFF7A7889),
    outlineVariant = Color(0xFFC9C6DA),
    inverseSurface = Color(0xFF2F3040),
    inverseOnSurface = Color(0xFFF2F0FA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1EFFB),
    surfaceContainer = Color(0xFFECEAF6),
    surfaceContainerHigh = Color(0xFFE2E0EE),
    surfaceContainerHighest = Color(0xFFDCDAE8),
)

private val darkScheme = darkColorScheme(
    primary = Color(0xFFCDBDFF),
    onPrimary = Color(0xFF2E0094),
    primaryContainer = Color(0xFF4310B9),
    onPrimaryContainer = Color(0xFFE7DEFF),
    inversePrimary = Color(0xFF5B2BD6),
    secondary = Color(0xFF8BD6C0),
    onSecondary = Color(0xFF00382B),
    secondaryContainer = Color(0xFF005142),
    onSecondaryContainer = Color(0xFFC4F2E2),
    tertiary = Color(0xFFFFB59D),
    onTertiary = Color(0xFF5C1900),
    tertiaryContainer = Color(0xFF8A2A08),
    onTertiaryContainer = Color(0xFFFFDBCF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE4E1EC),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE4E1EC),
    surfaceVariant = Color(0xFF2A2A31),
    onSurfaceVariant = Color(0xFFC8C5D6),
    outline = Color(0xFF928F9F),
    outlineVariant = Color(0xFF47464F),
    inverseSurface = Color(0xFFE4E1EC),
    inverseOnSurface = Color(0xFF2F3040),
    surfaceContainerLowest = Color(0xFF1A1B21),
    surfaceContainerLow = Color(0xFF1A1B21),
    surfaceContainer = Color(0xFF1F1F26),
    surfaceContainerHigh = Color(0xFF2A2A31),
    surfaceContainerHighest = Color(0xFF35353C),
)

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val sora = FontFamily(
    Font(
        googleFont = GoogleFont("Sora"),
        fontProvider = provider,
    )
)

private val baseline = Typography()

private val shelfTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = sora),
    displayMedium = baseline.displayMedium.copy(fontFamily = sora),
    displaySmall = baseline.displaySmall.copy(fontFamily = sora),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = sora),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = sora),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = sora),
    titleLarge = baseline.titleLarge.copy(fontFamily = sora),
    titleMedium = baseline.titleMedium.copy(fontFamily = sora),
    titleSmall = baseline.titleSmall.copy(fontFamily = sora),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = sora),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = sora),
    bodySmall = baseline.bodySmall.copy(fontFamily = sora),
    labelLarge = baseline.labelLarge.copy(fontFamily = sora),
    labelMedium = baseline.labelMedium.copy(fontFamily = sora),
    labelSmall = baseline.labelSmall.copy(fontFamily = sora),
)

@Composable
fun ShelfTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) {
        darkScheme
    } else {
        lightScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = shelfTypography,
        content = content,
    )
}
