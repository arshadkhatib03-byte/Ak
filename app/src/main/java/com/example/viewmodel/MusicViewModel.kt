package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.MusicPlayerController
import com.example.data.AiPlaylistRepository
import com.example.data.MusicCatalog
import com.example.data.PlaceholderAiPlaylistRepository
import com.example.data.RecommendationEngine
import com.example.data.UserPreferencesRepository
import com.example.model.GenreTile
import com.example.model.PlaybackState
import com.example.model.Playlist
import com.example.model.Song
import com.example.model.TasteProfile
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LibraryTab {
    ALL_SONGS,
    LIKED,
    RECENT,
    MIXES
}

data class MusicUiState(
    val allSongs: List<Song> = MusicCatalog.allSongs,
    val genreTiles: List<GenreTile> = MusicCatalog.genreTiles,
    val playbackState: PlaybackState = PlaybackState(),
    val tasteProfile: TasteProfile = TasteProfile(
        likedSongIds = setOf("s1", "s2", "s4"),
        recentSongIds = listOf("s1", "s2", "s3", "s4"),
        genrePlayCounts = mapOf("Synthwave" to 2, "Lo-Fi" to 2, "Ambient" to 1),
        savedPlaylistIds = setOf("mix_daily_1")
    ),
    val personalizedPlaylists: List<Playlist> = emptyList(),
    val sampleAiPlaylist: Playlist? = null,
    val aiNoticeMessage: String? = null,
    val isGeneratingAiMix: Boolean = false,
    val searchQuery: String = "",
    val selectedGenreFilter: String? = null,
    val selectedLibraryTab: LibraryTab = LibraryTab.ALL_SONGS,
    val isPlayerExpanded: Boolean = false,
    val showQueueSheet: Boolean = false,
    val showAddSongDialog: Boolean = false
) {
    val filteredSongs: List<Song>
        get() {
            val q = searchQuery.trim().lowercase()
            return allSongs.filter { song ->
                val matchesGenre = selectedGenreFilter == null ||
                    song.genre.equals(selectedGenreFilter, ignoreCase = true) ||
                    song.mood.equals(selectedGenreFilter, ignoreCase = true)
                val matchesQuery = q.isEmpty() ||
                    song.title.lowercase().contains(q) ||
                    song.artist.lowercase().contains(q) ||
                    song.album.lowercase().contains(q) ||
                    song.genre.lowercase().contains(q) ||
                    song.mood.lowercase().contains(q) ||
                    song.tags.any { it.lowercase().contains(q) }
                matchesGenre && matchesQuery
            }
        }

    val likedSongs: List<Song>
        get() = allSongs.filter { it.id in tasteProfile.likedSongIds }

    val recentSongs: List<Song>
        get() = tasteProfile.recentSongIds.mapNotNull { id -> allSongs.find { it.id == id } }

    fun findPlaylistById(playlistId: String): Playlist? {
        if (sampleAiPlaylist?.id == playlistId) return sampleAiPlaylist
        return personalizedPlaylists.find { it.id == playlistId }
    }
}

private data class LocalUiControlState(
    val searchQuery: String = "",
    val selectedGenreFilter: String? = null,
    val selectedLibraryTab: LibraryTab = LibraryTab.ALL_SONGS,
    val isPlayerExpanded: Boolean = false,
    val showQueueSheet: Boolean = false,
    val showAddSongDialog: Boolean = false,
    val sampleAiPlaylist: Playlist? = null,
    val aiNoticeMessage: String? = null,
    val isGeneratingAiMix: Boolean = false
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)
    private val aiPlaylistRepository: AiPlaylistRepository = PlaceholderAiPlaylistRepository()

    private val playerController = MusicPlayerController(
        context = application.applicationContext,
        onSongStarted = { song ->
            viewModelScope.launch {
                preferencesRepository.recordPlay(song.id, song.genre)
            }
        }
    )

    private val controlState = MutableStateFlow(LocalUiControlState())

    init {
        playerController.loadInitialQueue(MusicCatalog.allSongs)
    }

    val uiState: StateFlow<MusicUiState> = combine(
        playerController.playbackState,
        preferencesRepository.tasteProfile,
        preferencesRepository.customSongs,
        controlState
    ) { playback, profile, customSongs, controls ->
        val combinedSongs = customSongs + MusicCatalog.allSongs
        val playlists = RecommendationEngine.buildPersonalizedPlaylists(
            catalog = combinedSongs,
            profile = profile
        )
        MusicUiState(
            allSongs = combinedSongs,
            genreTiles = MusicCatalog.genreTiles,
            playbackState = playback,
            tasteProfile = profile,
            personalizedPlaylists = playlists,
            sampleAiPlaylist = controls.sampleAiPlaylist,
            aiNoticeMessage = controls.aiNoticeMessage,
            isGeneratingAiMix = controls.isGeneratingAiMix,
            searchQuery = controls.searchQuery,
            selectedGenreFilter = controls.selectedGenreFilter,
            selectedLibraryTab = controls.selectedLibraryTab,
            isPlayerExpanded = controls.isPlayerExpanded,
            showQueueSheet = controls.showQueueSheet,
            showAddSongDialog = controls.showAddSongDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MusicUiState(
            personalizedPlaylists = RecommendationEngine.buildPersonalizedPlaylists(
                catalog = MusicCatalog.allSongs,
                profile = TasteProfile(
                    likedSongIds = setOf("s1", "s2", "s4"),
                    recentSongIds = listOf("s1", "s2", "s3", "s4"),
                    genrePlayCounts = mapOf("Synthwave" to 2, "Lo-Fi" to 2, "Ambient" to 1),
                    savedPlaylistIds = setOf("mix_daily_1")
                )
            )
        )
    )

    fun playSong(song: Song, queue: List<Song> = uiState.value.allSongs) {
        playerController.playSong(song = song, queue = queue)
    }

    fun playPlaylist(playlist: Playlist, shuffle: Boolean = false) {
        playerController.playPlaylist(songs = playlist.songs, shuffle = shuffle)
    }

    fun playSongs(songs: List<Song>, shuffle: Boolean = false) {
        playerController.playPlaylist(songs = songs, shuffle = shuffle)
    }

    fun togglePlayPause() {
        playerController.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        playerController.seekTo(positionMs)
    }

    fun skipNext() {
        playerController.skipNext()
    }

    fun skipPrevious() {
        playerController.skipPrevious()
    }

    fun toggleShuffle() {
        playerController.toggleShuffle()
    }

    fun cycleRepeatMode() {
        playerController.cycleRepeatMode()
    }

    fun toggleLike(songId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleLike(songId)
        }
    }

    fun toggleSavePlaylist(playlistId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleSavePlaylist(playlistId)
        }
    }

    fun updateSearchQuery(query: String) {
        controlState.update { it.copy(searchQuery = query) }
    }

    fun selectGenreFilter(genre: String?) {
        controlState.update { state ->
            val updated = if (state.selectedGenreFilter == genre) null else genre
            state.copy(selectedGenreFilter = updated)
        }
    }

    fun selectLibraryTab(tab: LibraryTab) {
        controlState.update { it.copy(selectedLibraryTab = tab) }
    }

    fun setPlayerExpanded(expanded: Boolean) {
        controlState.update { it.copy(isPlayerExpanded = expanded, showQueueSheet = false) }
    }

    fun setShowQueueSheet(show: Boolean) {
        controlState.update { it.copy(showQueueSheet = show) }
    }

    fun setShowAddSongDialog(show: Boolean) {
        controlState.update { it.copy(showAddSongDialog = show) }
    }

    fun addCustomSong(
        title: String,
        artist: String,
        album: String,
        genre: String,
        mood: String,
        durationLabel: String,
        audioResId: Int = R.raw.track_midnight_pulse,
        audioUri: String? = null
    ) {
        val trimmedTitle = title.trim().ifBlank { return }
        val trimmedArtist = artist.trim().ifBlank { "Independent Artist" }
        val trimmedAlbum = album.trim().ifBlank { "My Added Tracks" }
        val coverInfo = UserPreferencesRepository.coverStyleForGenre(genre)
        val newSong = Song(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            title = trimmedTitle,
            artist = trimmedArtist,
            album = trimmedAlbum,
            genre = genre,
            mood = mood,
            bpm = 104,
            releaseYear = 2026,
            durationLabel = durationLabel.ifBlank { "0:23" },
            audioResId = audioResId,
            coverResId = coverInfo.first,
            accentColor = coverInfo.second,
            secondaryColor = coverInfo.third,
            tags = listOf(genre.lowercase(), mood.lowercase(), "custom", "added"),
            audioUri = audioUri,
            isCustomAdded = true
        )
        viewModelScope.launch {
            preferencesRepository.addCustomSong(newSong)
            controlState.update { it.copy(showAddSongDialog = false) }
            playerController.playSong(song = newSong, queue = listOf(newSong) + uiState.value.allSongs)
        }
    }

    fun removeCustomSong(songId: String) {
        viewModelScope.launch {
            preferencesRepository.removeCustomSong(songId)
        }
    }

    fun generateVibeMix(moodPrompt: String) {
        viewModelScope.launch {
            controlState.update { it.copy(isGeneratingAiMix = true) }
            val result = aiPlaylistRepository.generateSampleAiPlaylist(
                moodPrompt = moodPrompt,
                catalog = uiState.value.allSongs,
                profile = uiState.value.tasteProfile
            )
            controlState.update {
                it.copy(
                    isGeneratingAiMix = false,
                    sampleAiPlaylist = result.playlist,
                    aiNoticeMessage = result.requiresFirebaseNotice
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
