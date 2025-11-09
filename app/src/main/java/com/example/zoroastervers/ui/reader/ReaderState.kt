package com.example.zoroastervers.ui.reader

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zoroastervers.data.local.entity.Chapter

data class ReaderUiState(
    val currentChapter: Chapter? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentPosition: Int = 0,
    val isReading: Boolean = false,
    val showMessage: String? = null
)

data class AutoScrollState(
    val isActive: Boolean = false,
    val speed: Float = 1.0f
)


enum class ReadingTheme(
    val displayName: String,
    val backgroundColor: Color,
    val textColor: Color
) {
    DEFAULT("Default", Color.White, Color.Black),
    SEPIA("Sepia", Color(0xFFF5E0B3), Color(0xFF5C4B3C)),
    DARK("Dark", Color(0xFF333333), Color(0xFFCCCCCC)),
    BLACK("Black", Color.Black, Color.White),
    NIGHT_BLUE("Night Blue", Color(0xFF0A192F), Color(0xFFCCD6F6))
}

enum class ScreenOrientation {
    DEFAULT,
    PORTRAIT,
    LANDSCAPE
}
