package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WakeUpDarkColorScheme = darkColorScheme(
    primary = AmberLantern,
    onPrimary = MidnightObsidian,
    primaryContainer = AmberGlowSoft,
    onPrimaryContainer = MoonlightSilver,
    secondary = ColdTeal,
    onSecondary = MidnightObsidian,
    secondaryContainer = ColdTealDark,
    onSecondaryContainer = MoonlightSilver,
    tertiary = CallAnswerGreen,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = MoonlightSilver,
    surface = NoirSlate,
    onSurface = MoonlightSilver,
    surfaceVariant = NoirSurfaceVariant,
    onSurfaceVariant = MistGray,
    outline = SubtleBorder,
    error = CallDeclineCrimson,
    onError = MoonlightSilver,
    errorContainer = DeepCrimson,
    onErrorContainer = MoonlightSilver
)

private val WakeUpShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun WakeUpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WakeUpDarkColorScheme,
        typography = WakeUpTypography,
        shapes = WakeUpShapes,
        content = content
    )
}
