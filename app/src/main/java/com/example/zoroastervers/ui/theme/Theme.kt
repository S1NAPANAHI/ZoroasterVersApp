package com.example.zoroastervers.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Zoroastrian-inspired color palette
private val ZoroasterLightColors = lightColorScheme(
    primary = Color(0xFF8B4513), // Saddle brown - representing earth and fire
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDEB887), // Burlywood - lighter earth tone
    onPrimaryContainer = Color(0xFF2D1B07),
    
    secondary = Color(0xFFDAA520), // Goldenrod - representing sacred fire
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFFFF8DC), // Cornsilk - warm light
    onSecondaryContainer = Color(0xFF3D2E00),
    
    tertiary = Color(0xFF4682B4), // Steel blue - representing water and sky
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6F3FF),
    onTertiaryContainer = Color(0xFF001E2F),
    
    error = Color(0xFFB00020),
    errorContainer = Color(0xFFFDA1A1),
    onError = Color.White,
    onErrorContainer = Color(0xFF410E0B),
    
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF313033),
    inverseOnSurface = Color(0xFFF4EFF4),
    inversePrimary = Color(0xFFD0BCFF),
    surfaceDim = Color(0xFFDDD8DD),
    surfaceBright = Color(0xFFFFFBFE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2F7),
    surfaceContainer = Color(0xFFF1ECF1),
    surfaceContainerHigh = Color(0xFFECE6EB),
    surfaceContainerHighest = Color(0xFFE6E0E5)
)

private val ZoroasterDarkColors = darkColorScheme(
    primary = Color(0xFFD2691E), // Chocolate - warmer earth tone for dark theme
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5D2A0A),
    onPrimaryContainer = Color(0xFFDEB887),
    
    secondary = Color(0xFFFFD700), // Gold - sacred fire in darkness
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF7A5F00),
    onSecondaryContainer = Color(0xFFFFF8DC),
    
    tertiary = Color(0xFF87CEEB), // Sky blue - representing celestial light
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF004B73),
    onTertiaryContainer = Color(0xFFB3E5FF),
    
    error = Color(0xFFCF6679),
    errorContainer = Color(0xFF8C1D18),
    onError = Color.Black,
    onErrorContainer = Color(0xFFF2B8B5),
    
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF313033),
    inversePrimary = Color(0xFF8B4513),
    surfaceDim = Color(0xFF1C1B1F),
    surfaceBright = Color(0xFF413F42),
    surfaceContainerLowest = Color(0xFF0F0E11),
    surfaceContainerLow = Color(0xFF1C1B1F),
    surfaceContainer = Color(0xFF201F23),
    surfaceContainerHigh = Color(0xFF2B292D),
    surfaceContainerHighest = Color(0xFF363438)
)

// Reading-specific color schemes
private val SepiaColors = lightColorScheme(
    primary = Color(0xFF8B4513),
    background = Color(0xFFF5F5DC), // Beige
    surface = Color(0xFFFAF0E6), // Linen
    onBackground = Color(0xFF2F1B14),
    onSurface = Color(0xFF2F1B14)
)

private val NightBlueColors = darkColorScheme(
    primary = Color(0xFF4169E1),
    background = Color(0xFF0F1419), // Very dark blue
    surface = Color(0xFF1A1F2E),
    onBackground = Color(0xFFE8F4FD),
    onSurface = Color(0xFFE8F4FD)
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Composable
fun ZoroasterVersTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    dynamicColorScheme: ColorScheme? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = dynamicColorScheme ?: when (themeMode) {
        ThemeMode.LIGHT -> {
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicLightColorScheme(LocalContext.current)
            } else {
                ZoroasterLightColors
            }
        }
        ThemeMode.DARK -> {
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(LocalContext.current)
            } else {
                ZoroasterDarkColors
            }
        }
        ThemeMode.SYSTEM -> {
            val darkTheme = isSystemInDarkTheme()
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) ZoroasterDarkColors else ZoroasterLightColors
            }
        }
    }

        val view = LocalView.current

        val darkTheme = isSystemInDarkTheme()

        if (!view.isInEditMode) {

            SideEffect {

                val window = (view.context as Activity).window

                window.statusBarColor = colorScheme.primary.toArgb()

                val areSystemBarsLight = when (themeMode) {

                    ThemeMode.LIGHT -> true

                    ThemeMode.DARK -> false

                    ThemeMode.SYSTEM -> !darkTheme

                }

                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = areSystemBarsLight

            }

        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(), // Applying custom typography
        shapes = ZoroasterShapes,
        content = content
    )
}
