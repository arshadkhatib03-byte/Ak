package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.Playlist
import com.example.model.PlaylistCategory
import com.example.model.Song
import com.example.model.TasteProfile

data class AiPlaylistResult(
    val playlist: Playlist,
    val requiresFirebaseNotice: String
)

interface AiPlaylistRepository {
    suspend fun generateSampleAiPlaylist(
        moodPrompt: String,
        catalog: List<Song>,
        profile: TasteProfile
    ): AiPlaylistResult
}

/**
 * Placeholder implementation used when Firebase setup is declined.
 * Routes all AI playlist requests through a single repository boundary and returns
 * clearly labeled sample responses alongside an explicit notice that live Gemini curation
 * requires Firebase AI Logic.
 */
class PlaceholderAiPlaylistRepository : AiPlaylistRepository {

    override suspend fun generateSampleAiPlaylist(
        moodPrompt: String,
        catalog: List<Song>,
        profile: TasteProfile
    ): AiPlaylistResult {
        val normalized = moodPrompt.trim().lowercase()

        val matchedSongs = when {
            normalized.containsAny("focus", "code", "coding", "study", "work", "calm", "sleep") -> {
                catalog.filter { it.mood == "Focus" || it.genre in listOf("Ambient", "Deep Focus", "Lo-Fi") }
            }
            normalized.containsAny("run", "gym", "workout", "fast", "energy", "drive", "night", "neon") -> {
                catalog.filter { it.mood in listOf("Energy", "Night Drive") || it.bpm >= 100 }
            }
            normalized.containsAny("happy", "sun", "summer", "morning", "coffee", "indie", "upbeat") -> {
                catalog.filter { it.mood == "Upbeat" || it.genre in listOf("Indie Pop", "Acoustic", "R&B") }
            }
            else -> {
                catalog.filter { it.id in profile.likedSongIds } +
                    catalog.filterNot { it.id in profile.likedSongIds }.take(4)
            }
        }.distinctBy { it.id }.take(6).ifEmpty { catalog.take(6) }

        val label = moodPrompt.trim().ifBlank { "Late Night Flow" }
        val leadSong = matchedSongs.firstOrNull()

        val samplePlaylist = Playlist(
            id = "ai_sample_${label.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
            title = "Sample Mix: $label",
            subtitle = "Placeholder AI Mix • ${matchedSongs.size} curated tracks",
            description = "Sample playlist generated locally for \"$label\" using your mood prompt and ${profile.likedSongIds.size} liked tracks.",
            matchReason = "Sample AI Mix (Firebase disabled)",
            matchScore = 91,
            coverResId = leadSong?.coverResId ?: R.drawable.img_cover_deep_focus,
            accentColor = leadSong?.accentColor ?: Color(0xFF1ED760),
            songs = matchedSongs,
            category = PlaylistCategory.AI_SAMPLE,
            isAiSample = true
        )

        return AiPlaylistResult(
            playlist = samplePlaylist,
            requiresFirebaseNotice = "Sample AI response — connect Firebase AI Logic to unlock live Gemini playlist curation."
        )
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }
}
