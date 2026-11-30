package com.example.myapplication.ui.screens

import android.util.Log
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.myapplication.playback.PlaybackViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun SongPlayer(playback: PlaybackViewModel) {

    val state by playback.state.collectAsState()
    val song = state.song
    if(song == null) {
        Text(state.error ?: "Подключение к плееру")
        return
    }

    SongScreen(
        song = song,
        playWhenReady = state.playing,
        isBuffering = state.buffering,
        playbackError = state.error,
        positionMs = state.position,
        durationMs = state.duration,
        bufferedPositionMs = state.bufferedPosition,
        canSeek = state.canSeek,
        onSeek = playback::seekTo,
        onPlayPause = playback::playPause,
        onRetry = playback::retry,
        hasPrevious = state.hasPrevious,
        hasNext = state.hasNext,
        onPrevious = playback::previous,
        onNext = playback::next
    )
}