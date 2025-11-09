package com.example.zoroastervers.util

import android.graphics.Bitmap
import androidx.palette.graphics.Palette
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

object PaletteGenerator {

    fun generatePalette(bitmap: Bitmap): Palette {
        return Palette.from(bitmap).generate()
    }

    fun getDominantColor(palette: Palette): Color {
        return palette.getDominantColor(Color.Black.toArgb()).let { Color(it) }
    }

    fun getVibrantColor(palette: Palette): Color {
        return palette.getVibrantColor(Color.Magenta.toArgb()).let { Color(it) }
    }

    fun getMutedColor(palette: Palette): Color {
        return palette.getMutedColor(Color.Gray.toArgb()).let { Color(it) }
    }

    fun getDarkVibrantColor(palette: Palette): Color {
        return palette.getDarkVibrantColor(Color.DarkGray.toArgb()).let { Color(it) }
    }

    fun getLightVibrantColor(palette: Palette): Color {
        return palette.getLightVibrantColor(Color.LightGray.toArgb()).let { Color(it) }
    }

    fun getDarkMutedColor(palette: Palette): Color {
        return palette.getDarkMutedColor(Color.DarkGray.toArgb()).let { Color(it) }
    }

    fun getLightMutedColor(palette: Palette): Color {
        return palette.getLightMutedColor(Color.LightGray.toArgb()).let { Color(it) }
    }
}