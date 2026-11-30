package com.example.myapplication.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.foundation.Image
import coil.compose.AsyncImage
import com.example.myapplication.data.remote.ApiClient

@Composable
fun CoverArt(
    coverUrl: String?,
    coverColor: Long,
    modifier: Modifier = Modifier
) {
    val placeholder = ColorPainter(Color(coverColor))
    if (LocalInspectionMode.current) {
        Image(painter = placeholder, contentDescription = null, modifier = modifier)
    } else {
        AsyncImage(
            model = ApiClient.mediaUrl(coverUrl),
            contentDescription = null,
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}