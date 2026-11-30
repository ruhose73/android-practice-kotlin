package com.example.myapplication.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.myapplication.data.remote.ApiClient
import com.example.myapplication.domain.Song
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun Song.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setUri(requireNotNull(ApiClient.mediaUrl(audioUrl)))
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setArtworkUri(ApiClient.mediaUrl(coverUrl)?.let(Uri::parse))
            .setExtras(Bundle().apply { putString("song", Json.encodeToString(this@toMediaItem)) })
            .build()
    )
    .build()

fun MediaItem.toSong(): Song? = mediaMetadata.extras?.getString("song")?.let {
    runCatching { Json.decodeFromString<Song>(it) }.getOrNull()
}