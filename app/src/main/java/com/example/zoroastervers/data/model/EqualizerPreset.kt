package com.example.zoroastervers.data.model

data class EqualizerPreset(val name: String, val bandGains: List<Float>, val isCustom: Boolean = false)

object Presets {
    val defaultPresets = listOf(
        EqualizerPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
        EqualizerPreset("Narration Boost", listOf(0f, 2f, 4f, 2f, 0f)),
        EqualizerPreset("Ambient Reduction", listOf(-2f, -1f, 0f, -1f, -2f)),
        EqualizerPreset("Sleep Mode", listOf(-2f, 0f, 0f, -2f, -4f)),
        EqualizerPreset("Custom", listOf(0f, 0f, 0f, 0f, 0f), isCustom = true)
    )
}
