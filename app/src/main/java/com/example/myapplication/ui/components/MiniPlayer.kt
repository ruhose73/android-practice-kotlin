package com.example.myapplication.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.playback.PlaybackState

@Composable
fun MiniPlayer(
    state: PlaybackState,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = state.song ?: return
    val seekEnabled = state.connected && state.canSeek && state.duration > 0 && state.error == null
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
                    .clickable(role = Role.Button, onClickLabel = "Открыть плеер", onClick = onOpen)
                    .padding(8.dp)
            ) {
                Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall)
                Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onPrevious, enabled = state.connected && state.hasPrevious) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Предыдущая песня")
            }
            IconButton(onClick = { onSeek(state.position - 10_000) }, enabled = seekEnabled) {
                Icon(Icons.Rounded.Replay10, contentDescription = "Назад на 10 секунд")
            }
            IconButton(onClick = onPlayPause, enabled = state.connected && state.error == null) {
                Icon(
                    if (state.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (state.playing) "Пауза" else "Воспроизвести"
                )
            }
            IconButton(onClick = { onSeek(state.position + 10_000) }, enabled = seekEnabled) {
                Icon(Icons.Rounded.Forward10, contentDescription = "Вперёд на 10 секунд")
            }
            IconButton(onClick = onNext, enabled = state.connected && state.hasNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Следующая песня")
            }
        }    }}