package com.example.zoroastervers.media

import android.graphics.Bitmap
import android.graphics.Color
import androidx.palette.graphics.Palette

class DynamicColorManager {
    
    fun extractColorsFromBitmap(
        bitmap: Bitmap,
        onColorsExtracted: (DynamicColors) -> Unit
    ) {
        Palette.from(bitmap).generate { palette ->
            palette?.let {
                val dynamicColors = DynamicColors(
                    vibrant = it.getVibrantColor(Color.parseColor("#1976D2")),
                    vibrantDark = it.getDarkVibrantColor(Color.parseColor("#1565C0")),
                    vibrantLight = it.getLightVibrantColor(Color.parseColor("#42A5F5")),
                    muted = it.getMutedColor(Color.parseColor("#616161")),
                    mutedDark = it.getDarkMutedColor(Color.parseColor("#424242")),
                    mutedLight = it.getLightMutedColor(Color.parseColor("#9E9E9E"))
                )
                onColorsExtracted(dynamicColors)
            }
        }
    }
}

data class DynamicColors(
    val vibrant: Int,
    val vibrantDark: Int,
    val vibrantLight: Int,
    val muted: Int,
    val mutedDark: Int,
    val mutedLight: Int
)
