package com.example.myapplication.playback

import android.app.Application
import android.content.ComponentName
import android.se.omapi.Session
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.myapplication.domain.Song
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val connected: Boolean = false,
    val song: Song? = null,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val position: Long = 0,
    val duration: Long = 0,
    val bufferedPosition: Long = 0,
    val canSeek: Boolean = false,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
    val error: String? = null
)

class PlaybackViewModel (application: Application): AndroidViewModel(application) {
    private val _state = MutableStateFlow(PlaybackState())
    val state = _state.asStateFlow()
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = updateState()
    }

    private val future = MediaController.Builder(
        application,
        SessionToken(application, ComponentName(application, PlaybackService::class.java))).buildAsync()

    init {
        future.addListener({
            runCatching { future.get() }
                .onSuccess {
                    controller = it
                    it.addListener(listener)
                    updateState()
                }
                .onFailure {
                    _state.value = PlaybackState(error = "Не удалось подключиться к плееру. Откройте приложение заново.")
                }
        }, ContextCompat.getMainExecutor(application))
        viewModelScope.launch {
            while (isActive) {
                updateState()
                delay(250)
            }
        }
    }

    private fun updateState() {
        val player = controller ?: return
        _state.value = PlaybackState(
            connected = player.isConnected,
            song = player.currentMediaItem?.toSong(),
            playing = player.playWhenReady && player.playbackState != Player.STATE_ENDED,
            buffering = player.playbackState == Player.STATE_BUFFERING,
            position = player.currentPosition.coerceAtLeast(0),
            duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0,
            bufferedPosition = player.bufferedPosition.coerceAtLeast(0),
            canSeek = player.isCurrentMediaItemSeekable,
            hasPrevious = player.hasPreviousMediaItem(),
            hasNext = player.hasNextMediaItem(),
            error = if (player.playerError != null) "Не удалось воспроизвести песню. Проверьте подключение и повторите." else null
        )
    }

    fun select(songs: List<Song>, songId: String) {
        val player = controller ?: return
        val queue = songs.filter { !it.audioUrl.isNullOrBlank() }
        val index = queue.indexOfFirst { it.id == songId }
        if (index < 0) return
        val currentIds = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
        if (player.currentMediaItem?.mediaId == songId && currentIds == queue.map { it.id }) return
        player.setMediaItems(queue.map { it.toMediaItem() }, index, 0)
        player.prepare()
        player.play()
    }

    fun playPause() {
        val player = controller ?: return
        if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }

    fun seekTo(position: Long) {
        val player = controller ?: return
        if (_state.value.canSeek && _state.value.duration > 0) {
            player.seekTo(position.coerceIn(0, _state.value.duration))
        }
    }

    fun previous() { controller?.seekToPreviousMediaItem() }
    fun next() { controller?.seekToNextMediaItem() }
    fun retry() { controller?.run { prepare(); play() } }

    override fun onCleared() {
        controller?.removeListener(listener)
        MediaController.releaseFuture(future)
        controller = null
        super.onCleared()
    }



}