package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Playlist
import com.example.model.Song
import com.example.ui.components.PersonalizedPlaylistCard
import com.example.ui.components.QuickPickTile
import com.example.ui.components.SongRow
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SonicEmerald
import com.example.ui.theme.SurfaceHighlight
import com.example.viewmodel.MusicUiState
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: MusicUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onPlayPlaylist: (Playlist, Boolean) -> Unit,
    onGenerateVibeMix: (String) -> Unit,
    onSeeAllSongs: () -> Unit,
    onOpenAddSong: () -> Unit,
    onRemoveCustomSong: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var vibePrompt by remember { mutableStateOf("") }

    val moods = listOf("Chill", "Focus", "Night Drive", "Upbeat", "Energy")
    val displayedSongs = remember(uiState.allSongs, selectedMood) {
        if (selectedMood == null) {
            uiState.allSongs
        } else {
            uiState.allSongs.filter { it.mood.equals(selectedMood, ignoreCase = true) }
        }
    }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SonicEmerald.copy(alpha = 0.14f),
                        ObsidianBackground,
                        ObsidianBackground
                    )
                )
            ),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header + Mood Pills
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = SonicEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.app_name).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = SonicEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.displaySmall,
                            color = InkPrimary
                        )
                    }

                    Surface(
                        color = ElevatedSurface,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                val topMix = uiState.personalizedPlaylists.firstOrNull() ?: return@clickable
                                onPlayPlaylist(topMix, true)
                            }
                            .testTag("home_shuffle_mix_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = stringResource(R.string.action_shuffle),
                                tint = SonicEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_shuffle),
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedMood == null,
                            onClick = { selectedMood = null },
                            label = { Text("All Vibes") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SonicEmerald,
                                selectedLabelColor = ObsidianBackground,
                                containerColor = ElevatedSurface,
                                labelColor = InkPrimary
                            ),
                            border = null,
                            modifier = Modifier.testTag("mood_chip_all")
                        )
                    }
                    items(moods) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = {
                                selectedMood = if (selectedMood == mood) null else mood
                            },
                            label = { Text(mood) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SonicEmerald,
                                selectedLabelColor = ObsidianBackground,
                                containerColor = ElevatedSurface,
                                labelColor = InkPrimary
                            ),
                            border = null,
                            modifier = Modifier.testTag("mood_chip_${mood.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        // Quick Picks 2-column Grid
        item {
            val quickPicks = uiState.personalizedPlaylists.take(4)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPicks.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { playlist ->
                            QuickPickTile(
                                playlist = playlist,
                                onClick = { onOpenPlaylist(playlist.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Personalized Playlist Recommendations Carousel
        item {
            Column {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = stringResource(R.string.section_made_for_you),
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.section_made_for_you_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.personalizedPlaylists, key = { it.id }) { playlist ->
                        PersonalizedPlaylistCard(
                            playlist = playlist,
                            onClick = { onOpenPlaylist(playlist.id) },
                            onPlayClick = { onPlayPlaylist(playlist, false) }
                        )
                    }
                }
            }
        }

        // Vibe Mix Studio (Placeholder AI Playlist Curator with Firebase Notice)
        item {
            VibeMixStudioCard(
                promptValue = vibePrompt,
                onPromptChange = { vibePrompt = it },
                onBuildMix = { prompt ->
                    onGenerateVibeMix(prompt)
                },
                samplePlaylist = uiState.sampleAiPlaylist,
                noticeMessage = uiState.aiNoticeMessage,
                onOpenSamplePlaylist = { id -> onOpenPlaylist(id) },
                onPlaySamplePlaylist = { playlist -> onPlayPlaylist(playlist, false) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // All Songs Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedMood == null) {
                            stringResource(R.string.section_all_songs)
                        } else {
                            "$selectedMood Songs"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary
                    )
                    Text(
                        text = "${displayedSongs.size} tracks ready to stream",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = SonicEmerald,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenAddSong)
                            .testTag("home_add_song_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.action_add_song),
                                tint = ObsidianBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.action_add_song),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBackground
                            )
                        }
                    }

                    Surface(
                        color = SurfaceHighlight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onSeeAllSongs)
                            .testTag("home_see_all_songs_button")
                    ) {
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = SonicEmerald,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Songs List
        items(displayedSongs, key = { it.id }) { song ->
            SongRow(
                song = song,
                isCurrentSong = uiState.playbackState.currentSong?.id == song.id,
                isPlaying = uiState.playbackState.isPlaying,
                isLiked = song.id in uiState.tasteProfile.likedSongIds,
                onPlayClick = { onPlaySong(song, displayedSongs) },
                onLikeClick = { onToggleLike(song.id) },
                onRemoveClick = if (song.isCustomAdded) {
                    { onRemoveCustomSong(song.id) }
                } else null,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun VibeMixStudioCard(
    promptValue: String,
    onPromptChange: (String) -> Unit,
    onBuildMix: (String) -> Unit,
    samplePlaylist: Playlist?,
    noticeMessage: String?,
    onOpenSamplePlaylist: (String) -> Unit,
    onPlaySamplePlaylist: (Playlist) -> Unit,
    modifier: Modifier = Modifier
) {
    val presets = listOf("Midnight Coding", "Morning Coffee", "Neon Run", "Deep Focus")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, OutlineSubtle, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = CharcoalSurface
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.14f),
                            ElevatedSurface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.section_ai_curator),
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pick a vibe or type a moment to build a sample playlist mix.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { preset ->
                    Surface(
                        color = SurfaceHighlight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onPromptChange(preset)
                                onBuildMix(preset)
                            }
                            .testTag("vibe_preset_${preset.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promptValue,
                    onValueChange = onPromptChange,
                    placeholder = {
                        Text(
                            text = "e.g. Rainy midnight focus",
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonicEmerald,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vibe_prompt_input")
                )

                Button(
                    onClick = { onBuildMix(promptValue.ifBlank { "Midnight Coding" }) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SonicEmerald,
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("generate_vibe_mix_button")
                ) {
                    Text(
                        text = "Mix",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            AnimatedVisibility(visible = samplePlaylist != null) {
                if (samplePlaylist != null) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        Surface(
                            color = ObsidianBackground.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenSamplePlaylist(samplePlaylist.id) }
                                .testTag("sample_ai_playlist_result")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = samplePlaylist.coverResId),
                                    contentDescription = samplePlaylist.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = samplePlaylist.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = samplePlaylist.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SonicEmerald)
                                        .clickable { onPlaySamplePlaylist(samplePlaylist) }
                                        .testTag("play_sample_ai_mix_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play),
                                        tint = ObsidianBackground
                                    )
                                }
                            }
                        }

                        if (!noticeMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = noticeMessage,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                        }
                    }
                }
            }
        }
    }
}
