package com.example.zoroastervers.ui.audio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun SleepTimerButton(
    currentTimerDuration: Long,
    onSetTimer: (Long) -> Unit,
    onShowManualPicker: () -> Unit
) {
    val timerOptions = remember {
        listOf(
            5 * 60 * 1000L,   // 5 minutes
            10 * 60 * 1000L,  // 10 minutes
            15 * 60 * 1000L,  // 15 minutes
            0L                // Off
        )
    }

    Text(
        text = if (currentTimerDuration > 0) "Sleep Timer: ${currentTimerDuration / (60 * 1000)} min" else "Sleep Timer: Off",
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        val currentIndex = timerOptions.indexOf(currentTimerDuration)
                        val nextIndex = (currentIndex + 1) % timerOptions.size
                        onSetTimer(timerOptions[nextIndex])
                    },
                    onLongPress = {
                        onShowManualPicker()
                    }
                )
            }
            .padding(8.dp)
    )
}
