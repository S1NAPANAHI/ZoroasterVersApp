package com.example.zoroastervers.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.ScreenLockLandscape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.zoroastervers.ui.reader.ReadingTheme
import com.example.zoroastervers.ui.reader.ScreenOrientation
import com.example.zoroastervers.ui.theme.ThemeMode
import java.util.Locale
import coil.compose.rememberAsyncImagePainter
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.zoroastervers.R
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zoroastervers.ui.reader.ReaderSettingsViewModel

@Composable
fun ThemeSettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 0.dp, vertical = 16.dp)
    )
}

@Composable
fun AppThemeSelector(
    selectedTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            ThemeMode.entries.forEach { theme ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedTheme == theme,
                            onClick = { onThemeSelected(theme) },
                            role = null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ),
                    headlineContent = { Text(theme.name) },
                    supportingContent = {
                        Text(
                            when (theme) {
                                ThemeMode.SYSTEM -> "System default theme"
                                ThemeMode.LIGHT -> "Always use light theme"
                                ThemeMode.DARK -> "Always use dark theme"
                            }
                        )
                    },
                    leadingContent = {
                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = { onThemeSelected(theme) }
                        )
                    },
                    trailingContent = {
                        Icon(
                            Icons.Default.Home, // Placeholder Icon
                            contentDescription = theme.name,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderThemeSelector(
    selectedTheme: ReadingTheme,
    onThemeSelected: (ReadingTheme) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReadingTheme.entries.forEach { theme ->
            Card(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clickable(
                        onClick = { onThemeSelected(theme) },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (theme) {
                        ReadingTheme.DEFAULT -> Color(0xFFFFFBF7)
                        ReadingTheme.SEPIA -> Color(0xFFF4ECD8)
                        ReadingTheme.DARK -> Color(0xFF1C1C1E)
                        ReadingTheme.BLACK -> Color(0xFF000000)
                        ReadingTheme.NIGHT_BLUE -> Color(0xFF0B1426)
                    }
                ),
                border = if (selectedTheme == theme) {
                    BorderStroke(
                        2.dp,
                        MaterialTheme.colorScheme.primary
                    )
                } else null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Aa",
                        color = when (theme) {
                            ReadingTheme.DEFAULT -> Color(0xFF2C1810)
                            ReadingTheme.SEPIA -> Color(0xFF5D4E37)
                            ReadingTheme.DARK -> Color(0xFFE5E5E7)
                            ReadingTheme.BLACK -> Color(0xFFFFFFFF)
                            ReadingTheme.NIGHT_BLUE -> Color(0xFFB8C5D6)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = theme.name,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = when (theme) {
                            ReadingTheme.DEFAULT -> Color(0xFF2C1810)
                            ReadingTheme.SEPIA -> Color(0xFF5D4E37)
                            ReadingTheme.DARK -> Color(0xFFE5E5E7)
                            ReadingTheme.BLACK -> Color(0xFFFFFFFF)
                            ReadingTheme.NIGHT_BLUE -> Color(0xFFB8C5D6)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FontSizeSlider(
    label: String,
    fontSize: TextUnit,
    onFontSizeChanged: (TextUnit) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${fontSize.value.toInt()}sp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = fontSize.value,
                onValueChange = { onFontSizeChanged(it.sp) },
                valueRange = 10f..28f,
                steps = 18,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Small", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Large", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun LineSpacingSlider(
    lineSpacing: Float,
    onLineSpacingChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Line Spacing",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${String.format(Locale.US, "%.1f", lineSpacing)}x",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = lineSpacing,
                onValueChange = onLineSpacingChanged,
                valueRange = 1.0f..2.0f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Compact", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Spacious", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun FontFamilySelector(
    currentFontFamily: FontFamily,
    onFontFamilySelected: (FontFamily) -> Unit
) {
    val fontFamilies = listOf(
        Triple("Default", FontFamily.Default, Icons.Default.FontDownload),
        Triple("Serif", FontFamily.Serif, Icons.Default.FormatSize),
        Triple("Monospace", FontFamily.Monospace, Icons.Default.Code),
        Triple("Cursive", FontFamily.Cursive, Icons.Default.Brush),
        Triple("Sans Serif", FontFamily.SansSerif, Icons.Default.TextFields)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            fontFamilies.forEach { (name, fontFamily, icon) ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = currentFontFamily == fontFamily,
                            onClick = { onFontFamilySelected(fontFamily) },
                            role = null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ),
                    headlineContent = { Text(name) },
                    leadingContent = {
                        RadioButton(
                            selected = currentFontFamily == fontFamily,
                            onClick = { onFontFamilySelected(fontFamily) }
                        )
                    },
                    trailingContent = {
                        Icon(icon, contentDescription = name, modifier = Modifier.size(24.dp))
                    }
                )
            }
        }
    }
}

@Composable
fun ContentPaddingSlider(
    currentPadding: Float,
    onPaddingChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Content Padding",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${currentPadding.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = currentPadding,
                onValueChange = onPaddingChanged,
                valueRange = 0f..32f,
                steps = 32,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("None", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Max", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun TextAlignmentSelector(
    currentAlignment: TextAlign,
    onAlignmentSelected: (TextAlign) -> Unit
) {
    val alignments = listOf(
        Triple("Start", TextAlign.Start, Icons.AutoMirrored.Filled.FormatAlignLeft),
        Triple("Center", TextAlign.Center, Icons.Default.FormatAlignCenter),
        Triple("End", TextAlign.End, Icons.AutoMirrored.Filled.FormatAlignRight),
        Triple("Justify", TextAlign.Justify, Icons.Default.FormatAlignJustify)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            alignments.forEach { (name, alignment, icon) ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = currentAlignment == alignment,
                            onClick = { onAlignmentSelected(alignment) },
                            role = null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ),
                    headlineContent = { Text(name) },
                    leadingContent = {
                        RadioButton(
                            selected = currentAlignment == alignment,
                            onClick = { onAlignmentSelected(alignment) }
                        )
                    },
                    trailingContent = {
                        Icon(icon, contentDescription = name, modifier = Modifier.size(24.dp))
                    }
                )
            }
        }
    }
}

@Composable
fun ScreenOrientationSelector(
    currentOrientation: ScreenOrientation,
    onOrientationSelected: (ScreenOrientation) -> Unit
) {
    val orientations = listOf(
        Triple("Default", ScreenOrientation.DEFAULT, Icons.Default.ScreenRotation),
        Triple("Portrait", ScreenOrientation.PORTRAIT, Icons.Default.ScreenLockPortrait),
        Triple("Landscape", ScreenOrientation.LANDSCAPE, Icons.Default.ScreenLockLandscape)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            orientations.forEach { (name, orientation, icon) ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = currentOrientation == orientation,
                            onClick = { onOrientationSelected(orientation) },
                            role = null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ),
                    headlineContent = { Text(name) },
                    leadingContent = {
                        RadioButton(
                            selected = currentOrientation == orientation,
                            onClick = { onOrientationSelected(orientation) }
                        )
                    },
                    trailingContent = {
                        Icon(icon, contentDescription = name, modifier = Modifier.size(24.dp))
                    }
                )
            }
        }
    }
}

@Composable
fun VerticalScrollingSwitch(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Vertical Scrolling",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Enable or disable continuous vertical scrolling",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onEnabledChanged
            )
        }
    }
}

@Composable
fun TTSSpeedSlider(
    ttsSpeed: Float,
    onTtsSpeedChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TTS Speed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${String.format(Locale.US, "%.1f", ttsSpeed)}x",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = ttsSpeed,
                onValueChange = onTtsSpeedChanged,
                valueRange = 0.5f..2.0f,
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Slow", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Fast", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun AppIconSelector(
    currentIcon: String,
    onIconSelected: (String) -> Unit,
    readerSettingsViewModel: ReaderSettingsViewModel = hiltViewModel()
) {
    val appIcons = listOf("Default", "MainActivityAlias1", "MainActivityAlias2")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            appIcons.forEach { iconName ->
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = currentIcon == iconName,
                            onClick = { 
                                onIconSelected(iconName)
                                readerSettingsViewModel.updateAppIcon(iconName)
                            },
                            role = null,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ),
                    headlineContent = { Text(iconName) },
                    leadingContent = {
                        RadioButton(
                            selected = currentIcon == iconName,
                            onClick = { 
                                onIconSelected(iconName)
                                readerSettingsViewModel.updateAppIcon(iconName)
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ReadingPreview(
    readerTheme: ReadingTheme,
    fontSize: TextUnit,
    lineSpacing: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (readerTheme) {
                ReadingTheme.DEFAULT -> Color(0xFFFFFBF7)
                ReadingTheme.SEPIA -> Color(0xFFF4ECD8)
                ReadingTheme.DARK -> Color(0xFF1C1C1E)
                ReadingTheme.BLACK -> Color(0xFF000000)
                ReadingTheme.NIGHT_BLUE -> Color(0xFF0B1426)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Preview",
                style = MaterialTheme.typography.labelMedium,
                color = when (readerTheme) {
                    ReadingTheme.DEFAULT -> Color(0xFF2C1810)
                    ReadingTheme.SEPIA -> Color(0xFF5D4E37)
                    ReadingTheme.DARK -> Color(0xFFE5E5E7)
                    ReadingTheme.BLACK -> Color(0xFFFFFFFF)
                    ReadingTheme.NIGHT_BLUE -> Color(0xFFB8C5D6)
                },
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = """This is how your text will appear with the current settings. The wisdom of Ahura Mazda flows through these sacred verses, bringing light to those who seek truth and understanding in their spiritual journey.

Good thoughts, good words, and good deeds are the pillars of Zoroastrian faith, guiding believers toward righteousness and divine wisdom.""",
                color = when (readerTheme) {
                    ReadingTheme.DEFAULT -> Color(0xFF2C1810)
                    ReadingTheme.SEPIA -> Color(0xFF5D4E37)
                    ReadingTheme.DARK -> Color.White
                    ReadingTheme.BLACK -> Color.White
                    ReadingTheme.NIGHT_BLUE -> Color(0xFFB8C5D6)
                },
                fontSize = fontSize,
                lineHeight = (fontSize.value * lineSpacing).sp,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = fontSize,
                    lineHeight = (fontSize.value * lineSpacing).sp
                )
            )
        }
    }
}

@Composable
fun ParagraphSpacingSlider(
    paragraphSpacing: Float,
    onParagraphSpacingChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paragraph Spacing",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${paragraphSpacing.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = paragraphSpacing,
                onValueChange = onParagraphSpacingChanged,
                valueRange = 0f..32f,
                steps = 32,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Compact", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Spacious", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun TextMarginSlider(
    textMargin: Float,
    onTextMarginChanged: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Text Margins",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${textMargin.toInt()}dp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = textMargin,
                onValueChange = onTextMarginChanged,
                valueRange = 0f..32f,
                steps = 32,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Narrow", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text("Wide", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun SettingSwitchItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            icon,
            contentDescription = title,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccentColorSelector(
    currentAccentColor: Color,
    onAccentColorSelected: (Color) -> Unit
) {
    val accentColors = listOf(
        Color(0xFF6200EE), // Default Purple
        Color(0xFF03DAC5), // Teal
        Color(0xFFBB86FC), // Light Purple
        Color(0xFF00C853), // Green
        Color(0xFFD50000)  // Red
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Accent Color",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                accentColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(color)
                            .clickable(
                                onClick = { onAccentColorSelected(color) },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() })
                            .border(
                                width = 2.dp,
                                color = if (currentAccentColor == color) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun WallpaperSelector(
    currentPreset: String?,
    currentUri: Uri?,
    onWallpaperSelected: (Uri?) -> Unit,
    onPresetSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            onWallpaperSelected(it)
            // Persist URI permissions
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(it, flag)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Login Wallpaper",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val wallpapers = listOf(
                    "Default" to R.drawable.wall_default,
                    "Hero" to R.drawable.wall_hero,
                    "Mystic" to R.drawable.wall_mystic,
                    "Rebel" to R.drawable.wall_rebel
                )
                wallpapers.forEach { (name, resId) ->
                    Image(
                        painter = rememberAsyncImagePainter(resId),
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                onClick = { onPresetSelected(name) },
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() })
                            .border(
                                width = 2.dp,
                                color = if (currentPreset == name) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
                currentUri?.let {
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = "Custom Wallpaper",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Choose from Storage")
            }
        }
    }
}
