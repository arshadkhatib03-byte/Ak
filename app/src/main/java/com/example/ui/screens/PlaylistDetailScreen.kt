package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Playlist
import com.example.model.Song
import com.example.ui.components.SongRow
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.SonicEmerald
import com.example.viewmodel.MusicUiState

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    uiState: MusicUiState,
    bottomPadding: Dp,
    onBackClick: () -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayPlaylist: (Playlist, Boolean) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleSavePlaylist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSaved = playlist.id in uiState.tasteProfile.savedPlaylistIds

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("playlist_detail_screen"),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                playlist.accentColor.copy(alpha = 0.42f),
                                ObsidianBackground
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("playlist_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = InkPrimary
                            )
                        }

                        IconButton(
                            onClick = { onToggleSavePlaylist(playlist.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("playlist_save_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save playlist",
                                tint = if (isSaved) SonicEmerald else InkPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 16.dp,
                        modifier = Modifier.size(196.dp)
                    ) {
                        Image(
                            painter = painterResource(id = playlist.coverResId),
                            contentDescription = playlist.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = ElevatedSurface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${playlist.matchScore}% Personalized Match  •  ${playlist.songs.size} tracks",
                            style = MaterialTheme.typography.labelMedium,
                            color = SonicEmerald,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = playlist.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = playlist.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )

                    if (playlist.isAiSample) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = AmberGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.ai_firebase_notice),
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlayPlaylist(playlist, false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SonicEmerald,
                                contentColor = ObsidianBackground
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("playlist_play_all_button")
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
                            onClick = { onPlayPlaylist(playlist, true) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("playlist_shuffle_button")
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

        items(playlist.songs, key = { it.id }) { song ->
            SongRow(
                song = song,
                isCurrentSong = uiState.playbackState.currentSong?.id == song.id,
                isPlaying = uiState.playbackState.isPlaying,
                isLiked = song.id in uiState.tasteProfile.likedSongIds,
                onPlayClick = { onPlaySong(song, playlist.songs) },
                onLikeClick = { onToggleLike(song.id) },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
