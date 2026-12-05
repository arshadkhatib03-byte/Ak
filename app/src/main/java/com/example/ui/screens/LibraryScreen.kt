package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Playlist
import com.example.model.Song
import com.example.ui.components.SongRow
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SonicEmerald
import com.example.ui.theme.SurfaceHighlight
import com.example.viewmodel.LibraryTab
import com.example.viewmodel.MusicUiState

@Composable
fun LibraryScreen(
    uiState: MusicUiState,
    bottomPadding: Dp,
    onSelectTab: (LibraryTab) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlaySongs: (List<Song>, Boolean) -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onOpenAddSong: () -> Unit,
    onRemoveCustomSong: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSongs: List<Song> = when (uiState.selectedLibraryTab) {
        LibraryTab.ALL_SONGS -> uiState.allSongs
        LibraryTab.LIKED -> uiState.likedSongs
        LibraryTab.RECENT -> uiState.recentSongs
        LibraryTab.MIXES -> emptyList()
    }

    val mixesList: List<Playlist> = buildList {
        uiState.sampleAiPlaylist?.let { add(it) }
        addAll(uiState.personalizedPlaylists)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding + 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.section_all_songs),
                            style = MaterialTheme.typography.displaySmall,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.allSongs.size} songs  •  ${uiState.likedSongs.size} liked  •  ${mixesList.size} mixes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }

                    Button(
                        onClick = onOpenAddSong,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceHighlight,
                            contentColor = SonicEmerald
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("library_add_song_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_add_song),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // All Songs Hero Banner Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedSurface
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        SonicEmerald.copy(alpha = 0.22f),
                                        ElevatedSurface
                                    )
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_cover_midnight_synth),
                                contentDescription = stringResource(R.string.section_all_songs),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Complete Track Catalog",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Stream all ${uiState.allSongs.size} songs or import your own audio",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        LibraryTabChip(
                            label = stringResource(R.string.library_tab_all) + " (${uiState.allSongs.size})",
                            selected = uiState.selectedLibraryTab == LibraryTab.ALL_SONGS,
                            onClick = { onSelectTab(LibraryTab.ALL_SONGS) },
                            tag = "library_tab_all"
                        )
                    }
                    item {
                        LibraryTabChip(
                            label = stringResource(R.string.library_tab_liked) + " (${uiState.likedSongs.size})",
                            selected = uiState.selectedLibraryTab == LibraryTab.LIKED,
                            onClick = { onSelectTab(LibraryTab.LIKED) },
                            tag = "library_tab_liked"
                        )
                    }
                    item {
                        LibraryTabChip(
                            label = stringResource(R.string.library_tab_recent),
                            selected = uiState.selectedLibraryTab == LibraryTab.RECENT,
                            onClick = { onSelectTab(LibraryTab.RECENT) },
                            tag = "library_tab_recent"
                        )
                    }
                    item {
                        LibraryTabChip(
                            label = stringResource(R.string.library_tab_mixes),
                            selected = uiState.selectedLibraryTab == LibraryTab.MIXES,
                            onClick = { onSelectTab(LibraryTab.MIXES) },
                            tag = "library_tab_mixes"
                        )
                    }
                }

                if (uiState.selectedLibraryTab != LibraryTab.MIXES && activeSongs.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlaySongs(activeSongs, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SonicEmerald,
                                contentColor = ObsidianBackground
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("library_play_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_play_all),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = { onPlaySongs(activeSongs, true) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("library_shuffle_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = null,
                                tint = SonicEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_shuffle),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        if (uiState.selectedLibraryTab == LibraryTab.MIXES) {
            items(mixesList, key = { it.id }) { playlist ->
                val isSaved = playlist.id in uiState.tasteProfile.savedPlaylistIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenPlaylist(playlist.id) }
                        .testTag("library_mix_${playlist.id}"),
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = playlist.coverResId),
                            contentDescription = playlist.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playlist.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = playlist.matchReason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${playlist.songs.size} tracks" + if (isSaved) "  •  Saved" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSaved) SonicEmerald else InkMuted
                            )
                        }
                    }
                }
            }
        } else if (activeSongs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(52.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No liked songs yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the heart icon on any track to save it here and sharpen your recommendations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }
        } else {
            items(activeSongs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    isCurrentSong = uiState.playbackState.currentSong?.id == song.id,
                    isPlaying = uiState.playbackState.isPlaying,
                    isLiked = song.id in uiState.tasteProfile.likedSongIds,
                    onPlayClick = { onPlaySong(song, activeSongs) },
                    onLikeClick = { onToggleLike(song.id) },
                    onRemoveClick = if (song.isCustomAdded) {
                        { onRemoveCustomSong(song.id) }
                    } else null,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun LibraryTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SonicEmerald,
            selectedLabelColor = ObsidianBackground,
            containerColor = ElevatedSurface,
            labelColor = InkPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = OutlineSubtle,
            selectedBorderColor = SonicEmerald
        ),
        modifier = Modifier.testTag(tag)
    )
}
