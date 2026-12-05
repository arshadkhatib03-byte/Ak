package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class PlaylistCategory {
    PERSONALIZED,
    MOOD,
    AI_SAMPLE,
    GENRE
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val mood: String,
    val bpm: Int,
    val releaseYear: Int,
    val durationLabel: String,
    @RawRes val audioResId: Int,
    @DrawableRes val coverResId: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val tags: List<String> = emptyList(),
    val audioUri: String? = null,
    val isCustomAdded: Boolean = false
)

data class Playlist(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val matchReason: String,
    val matchScore: Int,
    @DrawableRes val coverResId: Int,
    val accentColor: Color,
    val songs: List<Song>,
    val category: PlaylistCategory,
    val isAiSample: Boolean = false
)

data class GenreTile(
    val name: String,
    val subtitle: String,
    val startColor: Color,
    val endColor: Color,
    @DrawableRes val coverResId: Int
)

data class TasteProfile(
    val likedSongIds: Set<String>,
    val recentSongIds: List<String>,
    val genrePlayCounts: Map<String, Int>,
    val savedPlaylistIds: Set<String>
)

data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF
)
