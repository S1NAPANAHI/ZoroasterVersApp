package com.example.zoroastervers.ui.login

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import coil.compose.rememberAsyncImagePainter
import com.example.zoroastervers.R

@Composable
fun StaticBackground(wallpaperUri: Uri?, presetName: String?) {
    val painter = when {
        wallpaperUri != null -> rememberAsyncImagePainter(wallpaperUri)
        presetName != null -> painterResource(id = getPresetWallpaper(presetName))
        else -> null
    }

    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = "Background Wallpaper",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(id = R.color.default_background))
        )
    }
}

fun getPresetWallpaper(presetName: String): Int {

    return when (presetName) {

        "Gathas" -> R.drawable.wall_hero

        "Yasna" -> R.drawable.wall_mystic

        "Vendidad" -> R.drawable.wall_rebel

        else -> R.drawable.wall_default

    }

}
