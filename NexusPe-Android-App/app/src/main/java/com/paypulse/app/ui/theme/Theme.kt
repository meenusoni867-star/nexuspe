package com.paypulse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PulsePurple,
    onPrimary = CardLight,
    primaryContainer = PulsePurpleLight,
    onPrimaryContainer = PulsePurpleDark,
    secondary = PulseAccent,
    background = SurfaceLight,
    onBackground = TextPrimaryLight,
    surface = CardLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outlineVariant = DividerLight,
    error = ErrorRed
)

private val DarkColorScheme = darkColorScheme(
    primary = PulseAccent,
    onPrimary = CardLight,
    primaryContainer = PulsePurpleDark,
    onPrimaryContainer = PulsePurpleLight,
    secondary = PulsePurple,
    background = SurfaceDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outlineVariant = DividerDark,
    error = ErrorRed
)

@Composable
fun PayPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PayPulseTypography,
        content = content
    )
}
