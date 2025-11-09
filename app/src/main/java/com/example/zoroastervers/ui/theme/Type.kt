package com.example.zoroastervers.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Reading-optimized typography for Zoroastrian texts
val ZoroasterTypography = Typography(
    // Display styles - for headers and titles
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    
    // Headlines - for chapter titles and section headers
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    
    // Titles - for verse titles and important sections
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    
    // Body text - optimized for reading religious texts
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif, // Serif for better readability in long texts
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp, // Larger for comfortable reading
        lineHeight = 28.sp, // Increased line height for better readability
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp
    ),
    
    // Labels - for UI elements
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

// Reading-specific typography variants
object ReadingTypography {
    // Large text for better accessibility
    val comfortable = ZoroasterTypography.copy(
        bodyLarge = ZoroasterTypography.bodyLarge.copy(
            fontSize = 20.sp,
            lineHeight = 32.sp
        ),
        bodyMedium = ZoroasterTypography.bodyMedium.copy(
            fontSize = 18.sp,
            lineHeight = 28.sp
        )
    )
    
    // Compact for smaller screens
    val compact = ZoroasterTypography.copy(
        bodyLarge = ZoroasterTypography.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = ZoroasterTypography.bodyMedium.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    )
    
    // Dyslexic-friendly with sans-serif
    val dyslexicFriendly = ZoroasterTypography.copy(
        bodyLarge = ZoroasterTypography.bodyLarge.copy(
            fontFamily = FontFamily.SansSerif,
            fontSize = 18.sp,
            lineHeight = 30.sp,
            letterSpacing = 1.sp
        ),
        bodyMedium = ZoroasterTypography.bodyMedium.copy(
            fontFamily = FontFamily.SansSerif,
            fontSize = 16.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.8.sp
        )
    )
}