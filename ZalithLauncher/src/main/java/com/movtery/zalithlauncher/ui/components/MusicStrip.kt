package com.movtery.zalithlauncher.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.music.LauncherMusicPlayer
import com.movtery.zalithlauncher.music.MusicSource
import com.movtery.zalithlauncher.ui.theme.BlackGlowTheme

/**
 * Ana ekrandaki ince müzik şeridi.
 *
 * Sol tuş müzik kaynağı seçimini açar. "Kendi oynatıcı" seçiliyken şerit, seçilen klasördeki
 * şarkıyı gösterir ve önceki / oynat-duraklat / sonraki tuşlarını sunar.
 * "Başka uygulamayı kontrol et" seçeneği henüz eklenmedi, listede devre dışı görünür.
 */
@Composable
fun MusicStrip(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { LauncherMusicPlayer.init(context) }

    var showSourceDialog by remember { mutableStateOf(false) }
    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) LauncherMusicPlayer.setFolder(uri)
    }

    val source = LauncherMusicPlayer.source
    val folderName = LauncherMusicPlayer.folderName
    val hasFolder = folderName != null
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .width(380.dp)
            .height(48.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.60f))
            .border(1.dp, BlackGlowTheme.EdgeColor, shape)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlowIconButton(
            painter = painterResource(R.drawable.ic_music_note),
            contentDescription = stringResource(R.string.music_source_title),
            onClick = { showSourceDialog = true }
        )

        val statusText = when {
            source == MusicSource.APP -> stringResource(R.string.music_source_app)
            !hasFolder -> stringResource(R.string.music_no_folder)
            LauncherMusicPlayer.isLoading -> "…"
            LauncherMusicPlayer.folderEmpty -> stringResource(R.string.music_no_tracks)
            else -> LauncherMusicPlayer.currentTitle ?: folderName.orEmpty()
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .clickable(enabled = source == MusicSource.OWN && !hasFolder) {
                    folderLauncher.launch(null)
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = BlackGlowTheme.GlowColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (source == MusicSource.OWN && hasFolder) {
            GlowIconButton(
                painter = painterResource(R.drawable.ic_skip_previous_filled),
                contentDescription = stringResource(R.string.music_previous),
                onClick = { LauncherMusicPlayer.previous() }
            )
            GlowIconButton(
                painter = painterResource(
                    if (LauncherMusicPlayer.isPlaying) R.drawable.ic_pause_filled else R.drawable.ic_play_arrow_filled
                ),
                contentDescription = stringResource(
                    if (LauncherMusicPlayer.isPlaying) R.string.music_pause else R.string.music_play
                ),
                onClick = { LauncherMusicPlayer.togglePlayPause() }
            )
            GlowIconButton(
                painter = painterResource(R.drawable.ic_skip_next_filled),
                contentDescription = stringResource(R.string.music_next),
                onClick = { LauncherMusicPlayer.next() }
            )
        }
    }

    if (showSourceDialog) {
        AlertDialog(
            onDismissRequest = { showSourceDialog = false },
            title = { Text(text = stringResource(R.string.music_source_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SourceOption(
                        selected = source == MusicSource.OWN,
                        label = stringResource(R.string.music_source_own),
                        enabled = true,
                        onClick = { LauncherMusicPlayer.selectSource(MusicSource.OWN) }
                    )
                    SourceOption(
                        selected = source == MusicSource.APP,
                        label = stringResource(R.string.music_source_app),
                        enabled = false,
                        onClick = { LauncherMusicPlayer.selectSource(MusicSource.APP) }
                    )
                    if (source == MusicSource.OWN) {
                        TextButton(onClick = { folderLauncher.launch(null) }) {
                            Text(text = stringResource(R.string.music_choose_folder))
                        }
                        if (hasFolder) {
                            Text(
                                text = folderName.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSourceDialog = false }) {
                    Text(text = stringResource(R.string.generic_close))
                }
            }
        )
    }
}

@Composable
private fun SourceOption(
    selected: Boolean,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null, enabled = enabled)
        Text(
            modifier = Modifier.padding(start = 8.dp),
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
