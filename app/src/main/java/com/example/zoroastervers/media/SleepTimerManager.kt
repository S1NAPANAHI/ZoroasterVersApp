package com.example.zoroastervers.media

import android.content.Context
import android.os.CountDownTimer
import android.util.Log

class SleepTimerManager(private val context: Context) {
    private var sleepTimer: CountDownTimer? = null
    private var onTimerFinish: (() -> Unit)? = null

    fun startSleepTimer(durationMinutes: Int, onFinish: () -> Unit) {
        cancelSleepTimer()
        onTimerFinish = onFinish
        
        sleepTimer = object : CountDownTimer(
            durationMinutes * 60 * 1000L, 
            1000L
        ) {
            override fun onTick(millisUntilFinished: Long) {
                // Update UI with remaining time
                // For now, we'll just log it. The UI update will be handled by the ViewModel observing this.
                Log.d("SleepTimerManager", "Remaining: ${millisUntilFinished / 1000} seconds")
            }

            override fun onFinish() {
                onTimerFinish?.invoke()
                // showSleepTimerNotification() // This would be part of a more complete notification system
                Log.d("SleepTimerManager", "Sleep timer finished!")
            }
        }.start()
    }

    fun cancelSleepTimer() {
        sleepTimer?.cancel()
        sleepTimer = null
        Log.d("SleepTimerManager", "Sleep timer cancelled.")
    }

    // Placeholder for notification update, will be handled by ViewModel
    private fun updateNotification(remainingMs: Long) {
        val minutes = (remainingMs / 1000) / 60
        val seconds = (remainingMs / 1000) % 60
        // Update notification with remaining time
    }
}
