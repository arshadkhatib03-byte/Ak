package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.model.Song
import com.example.model.TasteProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.sonicDataStore: DataStore<Preferences> by preferencesDataStore(name = "sonicpulse_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LIKED_SONG_IDS = stringSetPreferencesKey("liked_song_ids")
        val RECENT_SONG_IDS = stringPreferencesKey("recent_song_ids")
        val GENRE_COUNTS = stringPreferencesKey("genre_counts")
        val SAVED_PLAYLIST_IDS = stringSetPreferencesKey("saved_playlist_ids")
        val CUSTOM_SONGS_JSON = stringPreferencesKey("custom_songs_json")
    }

    val tasteProfile: Flow<TasteProfile> = context.sonicDataStore.data.map { prefs ->
        val liked = prefs[Keys.LIKED_SONG_IDS] ?: setOf("s1", "s2", "s4")
        val recentRaw = prefs[Keys.RECENT_SONG_IDS].orEmpty()
        val recent = if (recentRaw.isBlank()) {
            listOf("s1", "s2", "s3", "s4")
        } else {
            recentRaw.split(",").filter { it.isNotBlank() }
        }
        val countsRaw = prefs[Keys.GENRE_COUNTS].orEmpty()
        val genreCounts = if (countsRaw.isBlank()) {
            mapOf("Synthwave" to 2, "Lo-Fi" to 2, "Ambient" to 1)
        } else {
            countsRaw.split(";").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
            }.toMap()
        }
        val savedPlaylists = prefs[Keys.SAVED_PLAYLIST_IDS] ?: setOf("mix_daily_1")
        TasteProfile(
            likedSongIds = liked,
            recentSongIds = recent,
            genrePlayCounts = genreCounts,
            savedPlaylistIds = savedPlaylists
        )
    }

    val customSongs: Flow<List<Song>> = context.sonicDataStore.data.map { prefs ->
        parseCustomSongs(prefs[Keys.CUSTOM_SONGS_JSON].orEmpty())
    }

    suspend fun addCustomSong(song: Song) {
        context.sonicDataStore.edit { prefs ->
            val current = parseCustomSongs(prefs[Keys.CUSTOM_SONGS_JSON].orEmpty())
            val updated = listOf(song) + current.filterNot { it.id == song.id }
            prefs[Keys.CUSTOM_SONGS_JSON] = serializeCustomSongs(updated)
        }
    }

    suspend fun removeCustomSong(songId: String) {
        context.sonicDataStore.edit { prefs ->
            val current = parseCustomSongs(prefs[Keys.CUSTOM_SONGS_JSON].orEmpty())
            val updated = current.filterNot { it.id == songId }
            prefs[Keys.CUSTOM_SONGS_JSON] = serializeCustomSongs(updated)
        }
    }

    suspend fun toggleLike(songId: String) {
        context.sonicDataStore.edit { prefs ->
            val current = prefs[Keys.LIKED_SONG_IDS] ?: setOf("s1", "s2", "s4")
            prefs[Keys.LIKED_SONG_IDS] = if (songId in current) {
                current - songId
            } else {
                current + songId
            }
        }
    }

    suspend fun recordPlay(songId: String, genre: String) {
        context.sonicDataStore.edit { prefs ->
            val recentRaw = prefs[Keys.RECENT_SONG_IDS].orEmpty()
            val currentRecent = if (recentRaw.isBlank()) {
                listOf("s1", "s2", "s3", "s4")
            } else {
                recentRaw.split(",").filter { it.isNotBlank() }
            }
            val updatedRecent = (listOf(songId) + currentRecent.filterNot { it == songId }).take(12)
            prefs[Keys.RECENT_SONG_IDS] = updatedRecent.joinToString(",")

            val countsRaw = prefs[Keys.GENRE_COUNTS].orEmpty()
            val currentCounts = if (countsRaw.isBlank()) {
                mutableMapOf("Synthwave" to 2, "Lo-Fi" to 2, "Ambient" to 1)
            } else {
                countsRaw.split(";").mapNotNull { entry ->
                    val parts = entry.split(":")
                    if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
                }.toMap().toMutableMap()
            }
            currentCounts[genre] = (currentCounts[genre] ?: 0) + 1
            prefs[Keys.GENRE_COUNTS] = currentCounts.entries.joinToString(";") { "${it.key}:${it.value}" }
        }
    }

    suspend fun toggleSavePlaylist(playlistId: String) {
        context.sonicDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_PLAYLIST_IDS] ?: setOf("mix_daily_1")
            prefs[Keys.SAVED_PLAYLIST_IDS] = if (playlistId in current) {
                current - playlistId
            } else {
                current + playlistId
            }
        }
    }

    private fun serializeCustomSongs(songs: List<Song>): String {
        val array = JSONArray()
        songs.forEach { song ->
            val obj = JSONObject().apply {
                put("id", song.id)
                put("title", song.title)
                put("artist", song.artist)
                put("album", song.album)
                put("genre", song.genre)
                put("mood", song.mood)
                put("bpm", song.bpm)
                put("releaseYear", song.releaseYear)
                put("durationLabel", song.durationLabel)
                put("presetKey", presetKeyForRes(song.audioResId))
                put("coverKey", coverKeyForGenre(song.genre))
                put("audioUri", song.audioUri.orEmpty())
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun parseCustomSongs(raw: String): List<Song> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { idx ->
                val obj = array.optJSONObject(idx) ?: return@mapNotNull null
                val genre = obj.optString("genre", "Synthwave")
                val coverInfo = coverStyleForGenre(genre)
                Song(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    artist = obj.optString("artist", "Independent Artist"),
                    album = obj.optString("album", "My Uploads"),
                    genre = genre,
                    mood = obj.optString("mood", "Chill"),
                    bpm = obj.optInt("bpm", 100),
                    releaseYear = obj.optInt("releaseYear", 2026),
                    durationLabel = obj.optString("durationLabel", "0:23"),
                    audioResId = resForPresetKey(obj.optString("presetKey", "midnight_pulse")),
                    coverResId = coverInfo.first,
                    accentColor = coverInfo.second,
                    secondaryColor = coverInfo.third,
                    tags = listOf(genre.lowercase(), "custom", "added"),
                    audioUri = obj.optString("audioUri").takeIf { it.isNotBlank() },
                    isCustomAdded = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        fun presetKeyForRes(resId: Int): String = when (resId) {
            R.raw.track_velvet_rain -> "velvet_rain"
            R.raw.track_solar_flare -> "solar_flare"
            R.raw.track_deep_orbit -> "deep_orbit"
            R.raw.track_neon_horizon -> "neon_horizon"
            R.raw.track_amber_coffee -> "amber_coffee"
            R.raw.track_coral_waves -> "coral_waves"
            R.raw.track_emerald_drift -> "emerald_drift"
            else -> "midnight_pulse"
        }

        fun resForPresetKey(key: String): Int = when (key) {
            "velvet_rain" -> R.raw.track_velvet_rain
            "solar_flare" -> R.raw.track_solar_flare
            "deep_orbit" -> R.raw.track_deep_orbit
            "neon_horizon" -> R.raw.track_neon_horizon
            "amber_coffee" -> R.raw.track_amber_coffee
            "coral_waves" -> R.raw.track_coral_waves
            "emerald_drift" -> R.raw.track_emerald_drift
            else -> R.raw.track_midnight_pulse
        }

        private fun coverKeyForGenre(genre: String): String = when (genre.lowercase()) {
            "lo-fi", "r&b" -> "velvet"
            "indie pop", "acoustic" -> "solar"
            "ambient", "deep focus" -> "focus"
            else -> "synth"
        }

        fun coverStyleForGenre(genre: String): Triple<Int, Color, Color> = when (genre.lowercase()) {
            "lo-fi", "r&b" -> Triple(
                R.drawable.img_cover_velvet_lofi,
                Color(0xFFF59E0B),
                Color(0xFF92400E)
            )
            "indie pop", "acoustic" -> Triple(
                R.drawable.img_cover_solar_indie,
                Color(0xFFFB7185),
                Color(0xFFF59E0B)
            )
            "ambient", "deep focus" -> Triple(
                R.drawable.img_cover_deep_focus,
                Color(0xFF1ED760),
                Color(0xFF2563EB)
            )
            else -> Triple(
                R.drawable.img_cover_midnight_synth,
                Color(0xFF38BDF8),
                Color(0xFFE879F9)
            )
        }
    }
}
