package com.example.media

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.AudioSource
import com.example.data.SongUpdateItem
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
    val errorMessage: String? = null
)

class AudioPlayerController(
    context: Context,
    private val onFallbackToSpotify: (reason: String) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var playlist: List<SongUpdateItem> = emptyList()

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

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
                if (playbackState == Player.STATE_ENDED) {
                    playNext()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressLoop() else stopProgressLoop()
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

    fun stop() {
        stopProgressLoop()
        player.stop()
        player.clearMediaItems()
        _state.value = AudioPlayerState(volume = _state.value.volume)
    }

    fun release() {
        stopProgressLoop()
        player.release()
        scope.cancel()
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
}
