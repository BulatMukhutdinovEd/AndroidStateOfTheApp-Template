package com.stateoftheapp.soibite.core.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.core.view.WindowCompat
import com.stateoftheapp.soibite.R
import com.stateoftheapp.soibite.menu.data.Stall
import com.stateoftheapp.soibite.settings.data.Theme

// The colors and the fonts of the design of SoiBite: a night market with neon signs.

// Night: the signs are on.
private val darkScheme = darkColorScheme(
    primary = Color(0xFFFF5CA8),
    onPrimary = Color(0xFF22000F),
    secondary = Color(0xFF46E8E2),
    onSecondary = Color(0xFF00201F),
    error = Color(0xFFFF8F85),
    onError = Color(0xFF43161D),
    errorContainer = Color(0xFF43161D),
    onErrorContainer = Color(0xFFF6F2FF),
    background = Color(0xFF0C0A1D),
    onBackground = Color(0xFFF6F2FF),
    surface = Color(0xFF0C0A1D),
    onSurface = Color(0xFFF6F2FF),
    surfaceVariant = Color(0xFF292350),
    onSurfaceVariant = Color(0xFFBDB5E0),
    outline = Color(0xFF7D73B5),
    outlineVariant = Color(0xFF292350),
    inverseSurface = Color(0xFFF6F2FF),
    inverseOnSurface = Color(0xFF191534),
    inversePrimary = Color(0xFFA8005A),
    surfaceContainerLowest = Color(0xFF0C0A1D),
    surfaceContainerLow = Color(0xFF191534),
    surfaceContainer = Color(0xFF191534),
    surfaceContainerHigh = Color(0xFF292350),
    surfaceContainerHighest = Color(0xFF292350),
)

// Day: the signs are off.
private val lightScheme = lightColorScheme(
    primary = Color(0xFFC00E66),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF00625F),
    onSecondary = Color(0xFFFFFFFF),
    error = Color(0xFFA81C14),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDDD8),
    onErrorContainer = Color(0xFF1B1533),
    background = Color(0xFFF8F5FF),
    onBackground = Color(0xFF1B1533),
    surface = Color(0xFFF8F5FF),
    onSurface = Color(0xFF1B1533),
    surfaceVariant = Color(0xFFDBD1F7),
    onSurfaceVariant = Color(0xFF554C75),
    outline = Color(0xFF8277A8),
    outlineVariant = Color(0xFFDBD1F7),
    inverseSurface = Color(0xFF2B2446),
    inverseOnSurface = Color(0xFFF6F2FF),
    inversePrimary = Color(0xFFFF9CCB),
    surfaceContainerLowest = Color(0xFFF8F5FF),
    surfaceContainerLow = Color(0xFFEBE4FC),
    surfaceContainer = Color(0xFFEBE4FC),
    surfaceContainerHigh = Color(0xFFDBD1F7),
    surfaceContainerHighest = Color(0xFFDBD1F7),
)

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

// The font of the signs.
private val tiltNeon = FontFamily(
    Font(
        googleFont = GoogleFont("Tilt Neon"),
        fontProvider = provider,
    )
)

// The font of all the other texts, in 4 weights.
private val figtree = FontFamily(
    Font(
        googleFont = GoogleFont("Figtree"),
        fontProvider = provider,
        weight = FontWeight.Medium,
    ),
    Font(
        googleFont = GoogleFont("Figtree"),
        fontProvider = provider,
        weight = FontWeight.SemiBold,
    ),
    Font(
        googleFont = GoogleFont("Figtree"),
        fontProvider = provider,
        weight = FontWeight.Bold,
    ),
    Font(
        googleFont = GoogleFont("Figtree"),
        fontProvider = provider,
        weight = FontWeight.ExtraBold,
    ),
)

private val baseline = Typography()

private val soiBiteTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = tiltNeon),
    displayMedium = baseline.displayMedium.copy(fontFamily = tiltNeon),
    displaySmall = baseline.displaySmall.copy(fontFamily = tiltNeon),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = tiltNeon),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = tiltNeon),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = tiltNeon),
    titleLarge = baseline.titleLarge.copy(fontFamily = figtree, fontWeight = FontWeight.Bold),
    titleMedium = baseline.titleMedium.copy(fontFamily = figtree, fontWeight = FontWeight.Bold),
    titleSmall = baseline.titleSmall.copy(fontFamily = figtree, fontWeight = FontWeight.Bold),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = figtree, fontWeight = FontWeight.Medium),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = figtree, fontWeight = FontWeight.Medium),
    bodySmall = baseline.bodySmall.copy(fontFamily = figtree, fontWeight = FontWeight.Medium),
    labelLarge = baseline.labelLarge.copy(fontFamily = figtree, fontWeight = FontWeight.ExtraBold),
    labelMedium = baseline.labelMedium.copy(fontFamily = figtree, fontWeight = FontWeight.Bold),
    labelSmall = baseline.labelSmall.copy(fontFamily = figtree, fontWeight = FontWeight.Bold),
)

// theme: the choice of the user in Settings.
@Composable
fun SoiBiteTheme(
    theme: Theme = Theme.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (theme) {
        Theme.SYSTEM -> isSystemInDarkTheme()
        Theme.LIGHT -> false
        Theme.DARK -> true
    }
    val colorScheme = if (dark) {
        darkScheme
    } else {
        lightScheme
    }
    // The icons of the status bar follow the theme of the app, not the theme of the phone:
    // dark icons on our light background, light icons on our dark one.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val bars = WindowCompat.getInsetsController(window, view)
            bars.isAppearanceLightStatusBars = !dark
            bars.isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = soiBiteTypography,
        content = content,
    )
}

// true: the dark theme is on, so the signs glow.
@Composable
fun isNight(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.5f
}

// The 2 colors of a stall.
// tube: the ring around its plates. text: its texts on the background.
data class StallColors(
    val tube: Color,
    val text: Color,
)

@Composable
fun stallColors(stall: Stall): StallColors {
    return if (isNight()) {
        when (stall) {
            Stall.NOI -> StallColors(tube = Color(0xFFFFD94A), text = Color(0xFFFFD94A))
            Stall.TAM -> StallColors(tube = Color(0xFFB4F04E), text = Color(0xFFB4F04E))
            Stall.LEK -> StallColors(tube = Color(0xFFFF9D57), text = Color(0xFFFF9D57))
            Stall.SWEET -> StallColors(tube = Color(0xFFBCA2FF), text = Color(0xFFBCA2FF))
        }
    } else {
        when (stall) {
            Stall.NOI -> StallColors(tube = Color(0xFFFFBE0B), text = Color(0xFF735000))
            Stall.TAM -> StallColors(tube = Color(0xFF86C51C), text = Color(0xFF3A5F00))
            Stall.LEK -> StallColors(tube = Color(0xFFFF7A2E), text = Color(0xFF983A00))
            Stall.SWEET -> StallColors(tube = Color(0xFF9468F7), text = Color(0xFF5B2FC0))
        }
    }
}
