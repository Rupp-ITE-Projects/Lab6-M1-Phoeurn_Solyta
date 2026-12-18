package com.example.hooligan.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MintAccent,
    onPrimary = NavyInk,
    primaryContainer = NavyElevated,
    onPrimaryContainer = MintAccent,
    secondary = MintAccent,
    onSecondary = NavyInk,
    secondaryContainer = SurfaceMutedDark,
    onSecondaryContainer = TextPrimaryDark,
    background = CanvasDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceMutedDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = CardDark,
    outline = TextSecondaryDark,
    outlineVariant = CardBorderDark,
    error = ErrorRedDark,
    onError = NavyInk
)

private val LightColorScheme = lightColorScheme(
    primary = NavyInk,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = MintDeep,
    secondary = MintDeep,
    onSecondary = Color.White,
    secondaryContainer = SurfaceMutedLight,
    onSecondaryContainer = TextPrimaryLight,
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = CardWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceMutedLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = CardWhite,
    outline = TextSecondaryLight,
    outlineVariant = CardBorderLight,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun HooliganTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
