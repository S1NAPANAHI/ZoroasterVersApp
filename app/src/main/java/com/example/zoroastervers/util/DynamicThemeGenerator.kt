package com.example.zoroastervers.util

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.palette.graphics.Palette
import androidx.compose.material3.ColorScheme

object DynamicThemeGenerator {

    fun generateColorSchemes(palette: Palette): Pair<ColorScheme, ColorScheme> {
        val dominantColor = PaletteGenerator.getDominantColor(palette)
        val vibrantColor = PaletteGenerator.getVibrantColor(palette)
        val mutedColor = PaletteGenerator.getMutedColor(palette)
        val darkVibrantColor = PaletteGenerator.getDarkVibrantColor(palette)
        val lightVibrantColor = PaletteGenerator.getLightVibrantColor(palette)
        val darkMutedColor = PaletteGenerator.getDarkMutedColor(palette)
        val lightMutedColor = PaletteGenerator.getLightMutedColor(palette)

        // Light Color Scheme
        val lightColorScheme = lightColorScheme(
            primary = vibrantColor,
            onPrimary = if (vibrantColor.luminance() > 0.5) Color.Black else Color.White,
            primaryContainer = lightVibrantColor,
            onPrimaryContainer = if (lightVibrantColor.luminance() > 0.5) Color.Black else Color.White,
            secondary = mutedColor,
            onSecondary = if (mutedColor.luminance() > 0.5) Color.Black else Color.White,
            secondaryContainer = lightMutedColor,
            onSecondaryContainer = if (lightMutedColor.luminance() > 0.5) Color.Black else Color.White,
            tertiary = dominantColor,
            onTertiary = if (dominantColor.luminance() > 0.5) Color.Black else Color.White,
            background = Color.White,
            onBackground = Color.Black,
            surface = Color.White,
            onSurface = Color.Black,
            error = Color(0xFFB00020),
            onError = Color.White
        )

        // Dark Color Scheme
        val darkColorScheme = darkColorScheme(
            primary = darkVibrantColor,
            onPrimary = if (darkVibrantColor.luminance() > 0.5) Color.Black else Color.White,
            primaryContainer = vibrantColor,
            onPrimaryContainer = if (vibrantColor.luminance() > 0.5) Color.Black else Color.White,
            secondary = darkMutedColor,
            onSecondary = if (darkMutedColor.luminance() > 0.5) Color.Black else Color.White,
            secondaryContainer = mutedColor,
            onSecondaryContainer = if (mutedColor.luminance() > 0.5) Color.Black else Color.White,
            tertiary = dominantColor,
            onTertiary = if (dominantColor.luminance() > 0.5) Color.Black else Color.White,
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
            error = Color(0xFFCF6679),
            onError = Color.Black
        )

        return Pair(lightColorScheme, darkColorScheme)
    }
}