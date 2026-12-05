package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.model.PlaybackState
import com.example.model.RepeatMode
import com.example.model.Song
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MusicPlayerController(
    private val context: Context,
    private val onSongStarted: (Song) -> Unit = {}
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    fun loadInitialQueue(songs: List<Song>) {
        if (_playbackState.value.currentSong == null && songs.isNotEmpty()) {
            _playbackState.update {
                it.copy(
                    currentSong = songs.first(),
                    queue = songs,
                    currentIndex = 0,
                    isPlaying = false,
                    positionMs = 0L,
                    durationMs = 23_000L
                )
            }
        }
    }

    fun playSong(song: Song, queue: List<Song> = _playbackState.value.queue.ifEmpty { listOf(song) }) {
        val normalizedQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
        val targetIndex = normalizedQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        startInternal(song = song, queue = normalizedQueue, index = targetIndex)
    }

    fun playPlaylist(songs: List<Song>, shuffle: Boolean = false) {
        if (songs.isEmpty()) return
        val ordered = if (shuffle) songs.shuffled() else songs
        _playbackState.update { it.copy(isShuffleEnabled = shuffle) }
        startInternal(song = ordered.first(), queue = ordered, index = 0)
    }

    fun togglePlayPause() {
        val state = _playbackState.value
        val currentSong = state.currentSong ?: return

        val player = mediaPlayer
        if (player == null) {
            startInternal(
                song = currentSong,
                queue = state.queue.ifEmpty { listOf(currentSong) },
                index = state.currentIndex.coerceAtLeast(0)
            )
            return
        }

        try {
            if (player.isPlaying) {
                player.pause()
                stopProgressTicker()
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        positionMs = player.currentPosition.toLong()
                    )
                }
            } else {
                player.start()
                startProgressTicker()
                _playbackState.update { it.copy(isPlaying = true) }
            }
        } catch (e: IllegalStateException) {
            Log.e(TAG, "MediaPlayer state error on togglePlayPause", e)
            startInternal(
                song = currentSong,
                queue = state.queue.ifEmpty { listOf(currentSong) },
                index = state.currentIndex.coerceAtLeast(0)
            )
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _playbackState.value.durationMs.coerceAtLeast(1L))
        try {
            mediaPlayer?.seekTo(clamped.toInt())
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Unable to seek MediaPlayer", e)
        }
        _playbackState.update { it.copy(positionMs = clamped) }
    }

    fun skipNext() {
        val state = _playbackState.value
        val queue = state.queue
        if (queue.isEmpty()) return

        val nextIndex = if (state.isShuffleEnabled && queue.size > 1) {
            val candidates = queue.indices.filter { it != state.currentIndex }
            candidates.random()
        } else {
            if (state.currentIndex + 1 < queue.size) {
                state.currentIndex + 1
            } else {
                0
            }
        }

        startInternal(song = queue[nextIndex], queue = queue, index = nextIndex)
    }

    fun skipPrevious() {
        val state = _playbackState.value
        val queue = state.queue
        if (queue.isEmpty()) return

        if (state.positionMs > 3_000L) {
            seekTo(0L)
            return
        }

        val prevIndex = if (state.currentIndex - 1 >= 0) {
            state.currentIndex - 1
        } else {
            queue.lastIndex
        }
        startInternal(song = queue[prevIndex], queue = queue, index = prevIndex)
    }

    fun toggleShuffle() {
        _playbackState.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    fun cycleRepeatMode() {
        _playbackState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            state.copy(repeatMode = next)
        }
    }

    private fun startInternal(song: Song, queue: List<Song>, index: Int) {
        releasePlayer()

        val player = try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val customUri = song.audioUri
            if (!customUri.isNullOrBlank()) {
                mp.setDataSource(context, android.net.Uri.parse(customUri))
            } else {
                val afd = context.resources.openRawResourceFd(song.audioResId)
                afd.use {
                    mp.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
            }
            mp.prepare()
            mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer for ${song.title}", e)
            null
        }

        val durationMs = try {
            player?.duration?.toLong()?.takeIf { it > 0L } ?: 23_000L
        } catch (_: Exception) {
            23_000L
        }

        mediaPlayer = player
        _playbackState.update {
            it.copy(
                currentSong = song,
                queue = queue,
                currentIndex = index,
                isPlaying = player != null,
                positionMs = 0L,
                durationMs = durationMs
            )
        }

        onSongStarted(song)

        player?.setOnCompletionListener {
            handleTrackCompleted()
        }
        player?.start()
        if (player != null) {
            startProgressTicker()
        }
    }

    private fun handleTrackCompleted() {
        val state = _playbackState.value
        when (state.repeatMode) {
            RepeatMode.ONE -> {
                val song = state.currentSong ?: return
                startInternal(song = song, queue = state.queue, index = state.currentIndex)
            }
            RepeatMode.ALL -> skipNext()
            RepeatMode.OFF -> {
                if (state.currentIndex + 1 < state.queue.size || state.isShuffleEnabled) {
                    skipNext()
                } else {
                    stopProgressTicker()
                    _playbackState.update {
                        it.copy(isPlaying = false, positionMs = 0L)
                    }
                    try {
                        mediaPlayer?.seekTo(0)
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    private fun startProgressTicker() {
        stopProgressTicker()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null) {
                    try {
                        if (player.isPlaying) {
                            _playbackState.update {
                                it.copy(
                                    positionMs = player.currentPosition.toLong(),
                                    durationMs = player.duration.toLong().coerceAtLeast(1L)
                                )
                            }
                        }
                    } catch (_: IllegalStateException) {
                    }
                }
                delay(150L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        stopProgressTicker()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayer()
        scope.cancel()
    }

    companion object {
        private const val TAG = "MusicPlayerController"
    }
}
