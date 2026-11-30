package com.example.myapplication.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.Song
import com.example.myapplication.ui.components.CoverArt
import com.example.myapplication.ui.components.PreviewWrapper
import com.example.myapplication.ui.components.sampleSong
import java.util.Locale

internal fun formatPlaybackTime(timeMs: Long): String {
    val seconds = timeMs.coerceAtLeast(0) / 1000
    return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongScreen(
    song: Song,
    playWhenReady: Boolean = false,
    isBuffering: Boolean = false,
    playbackError: String? = null,
    positionMs: Long = 0,
    durationMs: Long = 0,
    bufferedPositionMs: Long = 0,
    canSeek: Boolean = false,
    onSeek: (Long) -> Unit = {},
    onPlayPause: () -> Unit = {},
    onRetry: () -> Unit = {},
    hasPrevious: Boolean = false,
    hasNext: Boolean = false,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var scrubPositionMs by remember(song.id) { mutableStateOf<Float?>(null) }
    val knownDuration = durationMs > 0
    val displayedPosition = (scrubPositionMs?.toLong() ?: positionMs).coerceAtLeast(0)
    val seekEnabled = canSeek && knownDuration && playbackError == null
    val bufferedFraction = if (knownDuration) {
        (bufferedPositionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        CoverArt(
            coverUrl = song.coverUrl,
            coverColor = song.coverColor,
            modifier = Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // The translucent bar shows buffered media time, not downloaded file bytes.
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth(bufferedFraction).height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    )
                }
                Slider(
                    value = displayedPosition.toFloat().coerceIn(0f, durationMs.coerceAtLeast(1).toFloat()),
                    onValueChange = { scrubPositionMs = it },
                    onValueChangeFinished = {
                        scrubPositionMs?.let { onSeek(it.toLong()) }
                        scrubPositionMs = null
                    },
                    valueRange = 0f..durationMs.coerceAtLeast(1).toFloat(),
                    enabled = seekEnabled,
                    thumb = {},
                    colors = SliderDefaults.colors(
                        inactiveTrackColor = Color.Transparent,
                        disabledInactiveTrackColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatPlaybackTime(displayedPosition), style = MaterialTheme.typography.labelMedium)
                Text(
                    if (knownDuration) formatPlaybackTime(durationMs) else song.duration,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                text = if (knownDuration) {
                    "В буфере до ${formatPlaybackTime(bufferedPositionMs.coerceIn(0, durationMs))}"
                } else if (playbackError != null) "Аудио недоступно" else "Подготовка аудио…",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onPrevious, enabled = hasPrevious) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Предыдущая песня")
            }
            IconButton(onClick = { onSeek(positionMs - 10_000) }, enabled = seekEnabled) {
                Icon(Icons.Rounded.Replay10, contentDescription = "Назад на 10 секунд", modifier = Modifier.size(32.dp))
            }
            FilledIconButton(
                onClick = onPlayPause,
                enabled = playbackError == null,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = if (playWhenReady) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playWhenReady) "Пауза" else "Воспроизвести",
                    modifier = Modifier.size(44.dp)
                )
            }
            IconButton(onClick = { onSeek(positionMs + 10_000) }, enabled = seekEnabled) {
                Icon(Icons.Rounded.Forward10, contentDescription = "Вперёд на 10 секунд", modifier = Modifier.size(32.dp))
            }
            IconButton(onClick = onNext, enabled = hasNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Следующая песня")
            }
        }

        if (isBuffering) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("Загрузка аудио…", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (playbackError != null) {
            Text(playbackError, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            if (!song.audioUrl.isNullOrBlank()) {
                Button(onClick = onRetry) { Text("Повторить") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SongScreenPreview() {
    PreviewWrapper {
        SongScreen(song = sampleSong)
    }
}