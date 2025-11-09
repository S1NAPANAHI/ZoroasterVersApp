package com.example.zoroastervers.ui.login

import com.example.zoroastervers.R

data class Preset(val name: String, val drawableRes: Int)

// Temporarily disabling drawable references to diagnose startup crash.
val presets = listOf(
    Preset("Hero", 0),
    Preset("Mystic", 0),
    Preset("Rebel", 0)
)
