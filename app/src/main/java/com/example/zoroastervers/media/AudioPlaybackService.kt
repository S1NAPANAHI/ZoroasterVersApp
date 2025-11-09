package com.example.zoroastervers.media

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.app.Notification
import android.os.Build
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.zoroastervers.MainActivity
import com.example.zoroastervers.R
import com.example.zoroastervers.data.model.AudioEpisode
import com.example.zoroastervers.data.repo.AudioRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.os.CountDownTimer

private const val PLAYBACK_NOTIFICATION_ID = 1
private const val PLAYBACK_NOTIFICATION_CHANNEL_ID = "playback_channel"

// Custom commands for sleep timer
const val CUSTOM_COMMAND_SET_SLEEP_TIMER = "set_sleep_timer"
const val CUSTOM_COMMAND_GET_SLEEP_TIMER_STATE = "get_sleep_timer_state"

@AndroidEntryPoint
class AudioPlaybackService : MediaSessionService() {

    @Inject
    lateinit var audioRepository: AudioRepository

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    // Current episode being played
    private var currentEpisode: AudioEpisode? = null

    // Sleep timer variables
    private var sleepTimer: CountDownTimer? = null
    private var sleepTimerDurationMs: Long = 0L // 0L means off
    private var sleepTimerRemainingMs: Long = 0L

    @OptIn(androidx.media3.common.util.UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(audioAttributes, true)
            setHandleAudioBecomingNoisy(true)
            addListener(PlayerEventListener())
        }

        mediaSession = MediaSession.Builder(this, exoPlayer!!)
            .setCallback(MediaSessionCallback())
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val episodeId = intent?.getStringExtra(COMMAND_EXTRA_EPISODE_ID)
        val startPosition = intent?.getLongExtra(COMMAND_EXTRA_START_POSITION, 0L) ?: 0L

        if (episodeId != null) {
            serviceScope.launch {
                val episode = audioRepository.getEpisodeById(episodeId)
                if (episode != null) {
                    playEpisode(episode, startPosition)
                }
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        mediaSession?.run { 
            player.release()
            release()
            mediaSession = null
        }
        exoPlayer = null
        serviceScope.cancel()
        super.onDestroy()
    }

    @OptIn(androidx.media3.common.util.UnstableApi::class)
    private fun playEpisode(episode: AudioEpisode, startPosition: Long) {
        currentEpisode = episode
        val mediaItem = MediaItem.fromUri(episode.audioUrl)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        if (startPosition > 0) {
            exoPlayer?.seekTo(startPosition)
        }
        exoPlayer?.play()
        startForeground(PLAYBACK_NOTIFICATION_ID, buildNotification(episode))
    }

    @OptIn(androidx.media3.common.util.UnstableApi::class)
    private fun buildNotification(episode: AudioEpisode): Notification {
        val contentIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            contentIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, PLAYBACK_NOTIFICATION_CHANNEL_ID)
            .setContentTitle(episode.title)
            .setContentText(currentEpisode?.description)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // TODO: Replace with a proper icon
            .setContentIntent(pendingIntent)
            .setStyle(androidx.media3.session.MediaStyleNotificationHelper.MediaStyle(mediaSession!!))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Audio Playback"
            val descriptionText = "Notifications for audio playback"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(PLAYBACK_NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startSleepTimer(durationMs: Long) {
        cancelSleepTimer() // Cancel any existing timer
        if (durationMs > 0) {
            sleepTimerDurationMs = durationMs
            sleepTimer = object : CountDownTimer(durationMs, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    sleepTimerRemainingMs = millisUntilFinished
                    // Optionally, update UI or notification with remaining time
                }

                override fun onFinish() {
                    exoPlayer?.pause()
                    sleepTimerDurationMs = 0L
                    sleepTimerRemainingMs = 0L
                    // Optionally, update UI or notification to reflect timer off
                }
            }.start()
        } else {
            sleepTimerDurationMs = 0L
            sleepTimerRemainingMs = 0L
        }
    }

    private fun cancelSleepTimer() {
        sleepTimer?.cancel()
        sleepTimer = null
        sleepTimerDurationMs = 0L
        sleepTimerRemainingMs = 0L
    }

    private inner class PlayerEventListener : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_ENDED -> {
                    // Handle episode ending, e.g., play next in queue
                }
                // Other states like buffering, ready, etc.
            }
        }
    }

    private inner class MediaSessionCallback : MediaSession.Callback {
        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: androidx.media3.session.SessionCommand,
            args: android.os.Bundle
        ): com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.SessionResult> {
            when (customCommand.customAction) {
                CUSTOM_COMMAND_SET_SLEEP_TIMER -> {
                    val duration = args.getLong("duration", 0L)
                    if (duration > 0) {
                        startSleepTimer(duration)
                    } else {
                        cancelSleepTimer()
                    }
                    return com.google.common.util.concurrent.Futures.immediateFuture(androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_SUCCESS))
                }
                CUSTOM_COMMAND_GET_SLEEP_TIMER_STATE -> {
                    val resultBundle = android.os.Bundle().apply {
                        putLong("duration", sleepTimerDurationMs)
                        putLong("remaining", sleepTimerRemainingMs)
                    }
                    return com.google.common.util.concurrent.Futures.immediateFuture(androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_SUCCESS, resultBundle))
                }
            }
            return super.onCustomCommand(session, controller, customCommand, args)
        }
    }

    companion object {
        const val COMMAND_EXTRA_EPISODE_ID = "command_extra_episode_id"
        const val COMMAND_EXTRA_START_POSITION = "command_extra_start_position"
    }
}
