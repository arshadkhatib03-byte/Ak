package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.Playlist
import com.example.model.PlaylistCategory
import com.example.model.Song
import com.example.model.TasteProfile

object RecommendationEngine {

    fun buildPersonalizedPlaylists(
        catalog: List<Song>,
        profile: TasteProfile
    ): List<Playlist> {
        val likedSongs = catalog.filter { it.id in profile.likedSongIds }
        val recentSongs = profile.recentSongIds.mapNotNull { id -> catalog.find { it.id == id } }

        // Score every song dynamically based on user taste affinity
        val likedGenres = likedSongs.groupingBy { it.genre }.eachCount()
        val likedMoods = likedSongs.groupingBy { it.mood }.eachCount()
        val likedArtists = likedSongs.groupingBy { it.artist }.eachCount()

        val scoredSongs = catalog.map { song ->
            var score = 40
            score += (profile.genrePlayCounts[song.genre] ?: 0) * 6
            score += (likedGenres[song.genre] ?: 0) * 14
            score += (likedMoods[song.mood] ?: 0) * 10
            score += (likedArtists[song.artist] ?: 0) * 12
            if (song.id in profile.likedSongIds) score += 15
            if (song.id in profile.recentSongIds.take(4)) score += 8
            song to score.coerceAtMost(99)
        }.sortedByDescending { it.second }

        val topGenre = profile.genrePlayCounts.maxByOrNull { it.value }?.key
            ?: likedSongs.firstOrNull()?.genre
            ?: "Synthwave"
        val secondGenre = profile.genrePlayCounts.entries
            .sortedByDescending { it.value }
            .drop(1)
            .firstOrNull()?.key
            ?: "Lo-Fi"
        val anchorArtist = likedSongs.firstOrNull()?.artist
            ?: recentSongs.firstOrNull()?.artist
            ?: "Kairo Vance"

        val dailyMix1Songs = scoredSongs.take(8).map { it.first }
        val dailyMix1Score = scoredSongs.take(8).map { it.second }.average().toInt().coerceIn(82, 99)

        val genreFocusSongs = catalog
            .filter { it.genre.equals(topGenre, ignoreCase = true) || it.genre.equals(secondGenre, ignoreCase = true) }
            .ifEmpty { catalog.take(6) }

        val artistInspiredSongs = catalog
            .filter { song ->
                song.artist == anchorArtist ||
                    catalog.find { it.artist == anchorArtist }?.mood == song.mood
            }
            .distinctBy { it.id }
            .take(7)

        val deepFocusSongs = catalog
            .filter { it.mood == "Focus" || it.genre in listOf("Ambient", "Deep Focus", "Lo-Fi") }
            .sortedBy { it.bpm }

        val nightDriveSongs = catalog
            .filter { it.mood in listOf("Night Drive", "Energy") || it.genre in listOf("Synthwave", "Electronic") }
            .sortedByDescending { it.bpm }

        val sunlitSongs = catalog
            .filter { it.mood == "Upbeat" || it.genre in listOf("Indie Pop", "Acoustic", "R&B") }

        return listOf(
            Playlist(
                id = "mix_daily_1",
                title = "Daily Mix 1",
                subtitle = "$topGenre, $secondGenre & your top replays",
                description = "Dynamically curated from your liked tracks and recent plays across $topGenre and $secondGenre.",
                matchReason = "Based on ${likedSongs.size} liked tracks & top plays",
                matchScore = dailyMix1Score,
                coverResId = dailyMix1Songs.firstOrNull()?.coverResId ?: R.drawable.img_cover_midnight_synth,
                accentColor = dailyMix1Songs.firstOrNull()?.accentColor ?: Color(0xFF1ED760),
                songs = dailyMix1Songs,
                category = PlaylistCategory.PERSONALIZED
            ),
            Playlist(
                id = "mix_artist_radio",
                title = "$anchorArtist Radio",
                subtitle = "Tracks matching $anchorArtist's sonic signature",
                description = "Built around $anchorArtist with matching tempo, mood, and harmonic texture.",
                matchReason = "Because you play $anchorArtist",
                matchScore = 94,
                coverResId = artistInspiredSongs.firstOrNull()?.coverResId ?: R.drawable.img_cover_midnight_synth,
                accentColor = Color(0xFF38BDF8),
                songs = artistInspiredSongs,
                category = PlaylistCategory.PERSONALIZED
            ),
            Playlist(
                id = "mix_top_genre",
                title = "$topGenre Essentials",
                subtitle = "Your #1 most-played sound right now",
                description = "High-rotation $topGenre and $secondGenre cuts tailored to your listening streaks.",
                matchReason = "Top genre in your listening history",
                matchScore = 92,
                coverResId = genreFocusSongs.firstOrNull()?.coverResId ?: R.drawable.img_cover_velvet_lofi,
                accentColor = Color(0xFFF59E0B),
                songs = genreFocusSongs,
                category = PlaylistCategory.PERSONALIZED
            ),
            Playlist(
                id = "mix_deep_focus",
                title = "Deep Focus Flow",
                subtitle = "Low-BPM ambient & velvet lo-fi",
                description = "Distraction-free instrumental textures under 85 BPM for deep work and late-night sessions.",
                matchReason = "Matched for calm concentration",
                matchScore = 89,
                coverResId = R.drawable.img_cover_deep_focus,
                accentColor = Color(0xFF10B981),
                songs = deepFocusSongs,
                category = PlaylistCategory.MOOD
            ),
            Playlist(
                id = "mix_night_drive",
                title = "Neon Night Drive",
                subtitle = "High-voltage synthwave & electronic",
                description = "Pulsing 104–118 BPM synth arpeggios and driving basslines built for open roads.",
                matchReason = "High-tempo synth energy match",
                matchScore = 88,
                coverResId = R.drawable.img_cover_midnight_synth,
                accentColor = Color(0xFFA855F7),
                songs = nightDriveSongs,
                category = PlaylistCategory.MOOD
            ),
            Playlist(
                id = "mix_golden_hour",
                title = "Golden Hour Indie",
                subtitle = "Warm indie pop, R&B & acoustic",
                description = "Sunlit melodies and uplifting grooves for afternoons and weekend resets.",
                matchReason = "Bright acoustic & indie crossover",
                matchScore = 86,
                coverResId = R.drawable.img_cover_solar_indie,
                accentColor = Color(0xFFFB7185),
                songs = sunlitSongs,
                category = PlaylistCategory.MOOD
            )
        )
    }
}
