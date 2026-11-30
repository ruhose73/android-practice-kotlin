package com.example.myapplication.ui.screens

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.myapplication.data.remote.ApiClient
import com.example.myapplication.domain.Song
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun SongPlayer(song: Song) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val audioPath = song.audioUrl.orEmpty()
    val audioUrl = ApiClient.mediaUrl(audioPath)

    val player = remember(context, song.id, audioUrl) {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    var playWhenReady by remember(player) { mutableStateOf(false) }
    var isBuffering by remember(player) { mutableStateOf(false) }
    var playbackError by remember(player) { mutableStateOf<String?>(null) }
    var positionMs by remember(player) { mutableStateOf(0L) }
    var durationMs by remember(player) { mutableStateOf(0L) }
    var bufferedPositionMs by remember(player) { mutableStateOf(0L) }
    var canSeek by remember(player) { mutableStateOf(false) }

    LaunchedEffect(player, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                positionMs = player.currentPosition.coerceAtLeast(0)
                durationMs = player.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0L
                bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0)
                delay(250)
            }
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                playWhenReady = player.playWhenReady && player.playbackState != Player.STATE_ENDED
                isBuffering = player.playbackState == Player.STATE_BUFFERING
                canSeek = player.isCurrentMediaItemSeekable
                positionMs = player.currentPosition.coerceAtLeast(0)
                durationMs = player.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0L
                bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0)
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("SongPlayer", "Audio playback failed", error)
                playbackError = "Не удалось воспроизвести песню. Проверьте подключение и повторите."
            }
        }

        player.addListener(listener)
        if (audioPath.isBlank()) {
            playbackError = "Для этой песни нет аудио."
        } else {
            player.setMediaItem(MediaItem.fromUri(checkNotNull(audioUrl)))
            player.prepare()
        }

        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    DisposableEffect(player, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                player.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SongScreen(
        song = song,
        playWhenReady = playWhenReady,
        isBuffering = isBuffering,
        playbackError = playbackError,
        positionMs = positionMs,
        durationMs = durationMs,
        bufferedPositionMs = bufferedPositionMs,
        canSeek = canSeek,
        onSeek = { targetMs ->
            if (canSeek && durationMs > 0) {
                val target = targetMs.coerceIn(0, durationMs)
                player.seekTo(target)
                positionMs = target
            }
        },
        onPlayPause = {
            if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0)
                }
                player.play()
            }
        },
        onRetry = {
            if (audioPath.isNotBlank()) {
                playbackError = null
                player.prepare()
                player.play()
            }
        }
    )
}