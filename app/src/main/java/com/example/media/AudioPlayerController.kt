package com.example.media

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.MainActivity
import com.example.R
import com.example.data.AudioSource
import com.example.data.SongUpdateItem
import com.example.notifications.VikisNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioPlayerState(
    val currentTrack: SongUpdateItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 0.85f,
    val activeSource: AudioSource = AudioSource.PRIMARY,
    val fallbackReason: String? = null,
    val errorMessage: String? = null,
    val sleepTimerMinutes: Int = 0,
    val sleepTimerRemainingSec: Int = 0
)

class AudioPlayerController(
    context: Context,
    private val onFallbackToSpotify: (reason: String) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var playlist: List<SongUpdateItem> = emptyList()

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private val notificationManager =
        appContext.getSystemService(NotificationManager::class.java)

    private val mediaSession: MediaSession = MediaSession(appContext, "VikisMediaAudio").apply {
        setCallback(object : MediaSession.Callback() {
            override fun onPlay() {
                if (_state.value.currentTrack != null) {
                    if (!player.isPlaying) togglePlayPause()
                }
            }

            override fun onPause() {
                if (player.isPlaying) player.pause()
            }

            override fun onSkipToNext() {
                playNext()
            }

            override fun onSkipToPrevious() {
                playPrevious()
            }

            override fun onStop() {
                stop()
            }
        })
        isActive = false
    }

    private val mediaActionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_TOGGLE_PLAY -> togglePlayPause()
                ACTION_NEXT -> playNext()
                ACTION_PREV -> playPrevious()
                ACTION_STOP -> stop()
            }
        }
    }

    init {
        VikisNotificationHelper.createNotificationChannels(appContext)
        val filter = IntentFilter().apply {
            addAction(ACTION_TOGGLE_PLAY)
            addAction(ACTION_NEXT)
            addAction(ACTION_PREV)
            addAction(ACTION_STOP)
        }
        ContextCompat.registerReceiver(
            appContext,
            mediaActionReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private val player: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        volume = 0.85f
        setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build(),
            true
        )
        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                val dur = duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
                _state.update {
                    it.copy(
                        isBuffering = buffering,
                        durationMs = dur,
                        isPlaying = isPlaying
                    )
                }
                updateMediaSessionAndNotification()
                if (playbackState == Player.STATE_ENDED) {
                    playNext()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressLoop() else stopProgressLoop()
                updateMediaSessionAndNotification()
            }

            override fun onPlayerError(error: PlaybackException) {
                val reason = "Primary stream unavailable — switched to Spotify fallback."
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        activeSource = AudioSource.SPOTIFY_FALLBACK,
                        fallbackReason = reason,
                        errorMessage = "Could not play primary audio stream. Using Spotify fallback."
                    )
                }
                onFallbackToSpotify(reason)
            }
        })
    }

    fun playTrack(track: SongUpdateItem, queue: List<SongUpdateItem> = emptyList()) {
        val url = track.audioUrl
        if (url.isNullOrBlank()) {
            switchToSpotifyFallback("No primary audio stream loaded for this track — switched to Spotify.")
            return
        }
        if (queue.isNotEmpty()) {
            playlist = queue.filter { !it.audioUrl.isNullOrBlank() }
        }
        val current = _state.value.currentTrack
        if (current?.id == track.id &&
            _state.value.activeSource == AudioSource.PRIMARY &&
            _state.value.errorMessage == null
        ) {
            togglePlayPause()
            return
        }
        _state.update {
            it.copy(
                currentTrack = track,
                isPlaying = false,
                isBuffering = true,
                positionMs = 0L,
                durationMs = 0L,
                activeSource = AudioSource.PRIMARY,
                fallbackReason = null,
                errorMessage = null
            )
        }
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
    }

    fun switchToSpotifyFallback(reason: String) {
        stopProgressLoop()
        player.pause()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                activeSource = AudioSource.SPOTIFY_FALLBACK,
                fallbackReason = reason
            )
        }
        onFallbackToSpotify(reason)
    }

    fun returnToPrimarySource() {
        _state.update {
            it.copy(
                activeSource = AudioSource.PRIMARY,
                fallbackReason = null,
                errorMessage = null
            )
        }
    }

    fun togglePlayPause() {
        if (_state.value.currentTrack == null) {
            switchToSpotifyFallback("No primary track loaded — playing from Spotify fallback.")
            return
        }
        if (_state.value.errorMessage != null) {
            _state.update {
                it.copy(
                    errorMessage = null,
                    fallbackReason = null,
                    activeSource = AudioSource.PRIMARY,
                    isBuffering = true
                )
            }
            player.prepare()
            player.play()
            return
        }
        if (player.isPlaying) {
            player.pause()
        } else {
            _state.update { it.copy(activeSource = AudioSource.PRIMARY, fallbackReason = null) }
            player.play()
        }
    }

    fun playNext() {
        val cur = _state.value.currentTrack
        if (cur == null || playlist.isEmpty()) {
            switchToSpotifyFallback("Primary playlist is empty — switched to Spotify fallback.")
            return
        }
        val idx = playlist.indexOfFirst { it.id == cur.id }
        val next = playlist[(idx + 1).mod(playlist.size)]
        playTrack(next)
    }

    fun playPrevious() {
        val cur = _state.value.currentTrack
        if (cur == null || playlist.isEmpty()) {
            switchToSpotifyFallback("Primary playlist is empty — switched to Spotify fallback.")
            return
        }
        if (player.currentPosition > 4000L) {
            seekTo(0L)
            return
        }
        val idx = playlist.indexOfFirst { it.id == cur.id }
        val prev = playlist[(idx - 1).mod(playlist.size)]
        playTrack(prev)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        player.volume = clamped
        _state.update { it.copy(volume = clamped) }
    }

    fun seekTo(positionMs: Long) {
        val dur = _state.value.durationMs
        val clamped = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        player.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
            return
        }
        val totalSec = minutes * 60
        _state.update { it.copy(sleepTimerMinutes = minutes, sleepTimerRemainingSec = totalSec) }
        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (player.isPlaying) {
                player.pause()
            }
            _state.update {
                it.copy(
                    isPlaying = false,
                    sleepTimerMinutes = 0,
                    sleepTimerRemainingSec = 0
                )
            }
            sleepTimerJob = null
        }
    }

    fun stop() {
        stopProgressLoop()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        player.stop()
        player.clearMediaItems()
        _state.value = AudioPlayerState(volume = _state.value.volume)
        cancelMediaNotification()
    }

    fun release() {
        stopProgressLoop()
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        cancelMediaNotification()
        runCatching { appContext.unregisterReceiver(mediaActionReceiver) }
        runCatching {
            mediaSession.isActive = false
            mediaSession.release()
        }
        player.release()
        scope.cancel()
    }

    private fun updateMediaSessionAndNotification() {
        val current = _state.value
        val track = current.currentTrack
        if (track == null || current.activeSource == AudioSource.SPOTIFY_FALLBACK) {
            cancelMediaNotification()
            return
        }

        val pbState = when {
            current.isBuffering -> PlaybackState.STATE_BUFFERING
            current.isPlaying -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_STOP

        mediaSession.isActive = true
        mediaSession.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, "Viki’s Media House")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, current.durationMs)
                .build()
        )
        mediaSession.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(pbState, current.positionMs, if (current.isPlaying) 1f else 0f)
                .build()
        )

        if (!VikisNotificationHelper.hasNotificationPermission(appContext)) return
        val nm = notificationManager ?: return

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(VikisNotificationHelper.EXTRA_TARGET_ROUTE, "audio_music")
        }
        val contentPending = PendingIntent.getActivity(
            appContext,
            7000,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun actionPending(action: String, code: Int): PendingIntent =
            PendingIntent.getBroadcast(
                appContext,
                code,
                Intent(action).setPackage(appContext.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val playPauseIcon = if (current.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseLabel = if (current.isPlaying) "Pause" else "Play"

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(appContext, VikisNotificationHelper.CHANNEL_GENERAL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(appContext)
        }

        val notification = builder
            .setSmallIcon(R.drawable.ic_vikis_notification)
            .setContentTitle(track.title)
            .setContentText(track.artist)
            .setSubText(if (track.duration.equals("LIVE", true)) "LIVE RADIO" else "Music Lounge")
            .setContentIntent(contentPending)
            .setOngoing(current.isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_previous,
                    "Previous",
                    actionPending(ACTION_PREV, 7001)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    playPauseIcon,
                    playPauseLabel,
                    actionPending(ACTION_TOGGLE_PLAY, 7002)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_next,
                    "Next",
                    actionPending(ACTION_NEXT, 7003)
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Stop",
                    actionPending(ACTION_STOP, 7004)
                ).build()
            )
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2)
            )
            .build()

        runCatching { nm.notify(MEDIA_NOTIFICATION_ID, notification) }
    }

    private fun cancelMediaNotification() {
        runCatching { notificationManager?.cancel(MEDIA_NOTIFICATION_ID) }
        runCatching { mediaSession.isActive = false }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val pos = player.currentPosition.coerceAtLeast(0L)
                val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
                _state.update { it.copy(positionMs = pos, durationMs = dur) }
                delay(500L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    companion object {
        private const val MEDIA_NOTIFICATION_ID = 7701
        private const val ACTION_TOGGLE_PLAY = "com.example.vikismedia.action.TOGGLE_PLAY"
        private const val ACTION_NEXT = "com.example.vikismedia.action.NEXT"
        private const val ACTION_PREV = "com.example.vikismedia.action.PREV"
        private const val ACTION_STOP = "com.example.vikismedia.action.STOP"
    }
}
