package com.seenu.dev.android.vibeplayer.presentation.design_system

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import com.seenu.dev.android.vibeplayer.presentation.theme.accent

@Composable
fun TrackImage(
    track: TrackUiModel?,
    modifier: Modifier = Modifier,
    placeholderPadding: PaddingValues = PaddingValues(14.dp)
) {
    val context = LocalContext.current
    val albumArtUri = remember(track) {
        if (track == null) {
            return@remember null
        }

        if (track.albumId > 0) {
            ContentUris.withAppendedId(
                MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                track.albumId
            )
        } else null
    }

    if (albumArtUri != null) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(albumArtUri)
                .crossfade(true)
                .build(),
            error = {
                MusicDefaultImageThumbnail(
                    modifier = modifier,
                    padding = placeholderPadding
                )
            },
            contentDescription = null,
            modifier = modifier
        )
    } else {
        MusicDefaultImageThumbnail(
            modifier = modifier,
            padding = placeholderPadding
        )
    }
}

@Composable
fun MusicDefaultImageThumbnail(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp)
) {
    val accent = MaterialTheme.colorScheme.accent
    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = .14F),
                        accent.copy(alpha = .028F),
                    )
                ),
                shape = MaterialTheme.shapes.small
            )
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_music_placeholder),
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
    }
}