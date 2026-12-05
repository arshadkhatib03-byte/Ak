package com.example.ui.components

import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SonicEmerald

private data class AudioPresetOption(
    val label: String,
    val rawResId: Int,
    val durationLabel: String
)

private val STUDIO_PRESETS = listOf(
    AudioPresetOption("Midnight Pulse", R.raw.track_midnight_pulse, "0:23"),
    AudioPresetOption("Velvet Rain", R.raw.track_velvet_rain, "0:23"),
    AudioPresetOption("Solar Flare", R.raw.track_solar_flare, "0:21"),
    AudioPresetOption("Deep Orbit", R.raw.track_deep_orbit, "0:25"),
    AudioPresetOption("Neon Horizon", R.raw.track_neon_horizon, "0:20"),
    AudioPresetOption("Amber Coffee", R.raw.track_amber_coffee, "0:24"),
    AudioPresetOption("Coral Waves", R.raw.track_coral_waves, "0:24"),
    AudioPresetOption("Emerald Drift", R.raw.track_emerald_drift, "0:27")
)

@Composable
fun AddSongDialog(
    onDismiss: () -> Unit,
    onConfirmAdd: (
        title: String,
        artist: String,
        album: String,
        genre: String,
        mood: String,
        durationLabel: String,
        audioResId: Int,
        audioUri: String?
    ) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("Synthwave") }
    var selectedMood by remember { mutableStateOf("Night Drive") }
    var selectedPresetIndex by remember { mutableIntStateOf(0) }
    var pickedAudioUri by remember { mutableStateOf<String?>(null) }
    var pickedFileLabel by remember { mutableStateOf<String?>(null) }
    var pickedDuration by remember { mutableStateOf<String?>(null) }
    var showTitleError by remember { mutableStateOf(false) }

    val genres = listOf("Synthwave", "Lo-Fi", "Indie Pop", "Deep Focus", "Electronic", "R&B", "Ambient", "Acoustic")
    val moods = listOf("Chill", "Focus", "Night Drive", "Upbeat", "Energy")

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            pickedAudioUri = uri.toString()
            pickedFileLabel = uri.lastPathSegment ?: "Selected audio file"

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                val metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                val metaAlbum = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                val metaDurationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()

                if (!metaTitle.isNullOrBlank() && title.isBlank()) {
                    title = metaTitle
                } else if (title.isBlank()) {
                    title = pickedFileLabel?.substringAfterLast('/')?.substringBeforeLast('.') ?: "My Track"
                }
                if (!metaArtist.isNullOrBlank() && artist.isBlank()) {
                    artist = metaArtist
                }
                if (!metaAlbum.isNullOrBlank() && album.isBlank()) {
                    album = metaAlbum
                }
                if (metaDurationMs != null && metaDurationMs > 0L) {
                    pickedDuration = formatDurationMs(metaDurationMs)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = CharcoalSurface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = SonicEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.add_song_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_add_song_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_collapse_player),
                            tint = InkSecondary
                        )
                    }
                }

                // Device Audio File Picker (Zero-Permission SAF)
                OutlinedButton(
                    onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_audio_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AudioFile,
                        contentDescription = null,
                        tint = SonicEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pickedFileLabel ?: stringResource(R.string.add_song_import_audio),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = InkPrimary
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showTitleError = false
                    },
                    label = { Text("Song Title *") },
                    placeholder = { Text("e.g. Electric Skyline") },
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text("Please enter a song title") }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonicEmerald,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_song_title_input")
                )

                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artist") },
                    placeholder = { Text("e.g. Kairo Vance") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonicEmerald,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_song_artist_input")
                )

                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album") },
                    placeholder = { Text("e.g. Midnight Sessions") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonicEmerald,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_song_album_input")
                )

                Text(
                    text = "Genre",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(genres) { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { selectedGenre = genre },
                            label = { Text(genre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SonicEmerald,
                                selectedLabelColor = ObsidianBackground,
                                containerColor = ElevatedSurface,
                                labelColor = InkPrimary
                            ),
                            border = null
                        )
                    }
                }

                Text(
                    text = "Mood",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(moods) { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SonicEmerald,
                                selectedLabelColor = ObsidianBackground,
                                containerColor = ElevatedSurface,
                                labelColor = InkPrimary
                            ),
                            border = null
                        )
                    }
                }

                if (pickedAudioUri == null) {
                    Text(
                        text = "Studio Audio Soundscape",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(STUDIO_PRESETS.size) { index ->
                            val preset = STUDIO_PRESETS[index]
                            FilterChip(
                                selected = selectedPresetIndex == index,
                                onClick = { selectedPresetIndex = index },
                                label = { Text(preset.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SonicEmerald,
                                    selectedLabelColor = ObsidianBackground,
                                    containerColor = ElevatedSurface,
                                    labelColor = InkPrimary
                                ),
                                border = null
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (title.isBlank()) {
                            showTitleError = true
                            return@Button
                        }
                        val preset = STUDIO_PRESETS[selectedPresetIndex]
                        onConfirmAdd(
                            title,
                            artist,
                            album,
                            selectedGenre,
                            selectedMood,
                            pickedDuration ?: preset.durationLabel,
                            preset.rawResId,
                            pickedAudioUri
                        )
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SonicEmerald,
                        contentColor = ObsidianBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_add_song_button")
                ) {
                    Text(
                        text = stringResource(R.string.add_song_save),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
