package com.seenu.dev.android.vibeplayer.presentation.design_system

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta

@Composable
fun PlaylistImage(meta: PlaylistMeta, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val track = meta.firstTrack

    val model = when {
        meta.playlist.customImagePath != null -> {
            ImageRequest.Builder(context)
                .data(meta.playlist.customImagePath)
                .crossfade(true)
                .build()
        }

        else -> {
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
                ImageRequest.Builder(context)
                    .data(albumArtUri)
                    .crossfade(true)
                    .build()
            } else {
                null
            }
        }
    }


    if (model != null) {
        SubcomposeAsyncImage(
            model = model,
            error = {
                PlaylistDefaultThumbnail()
            },
            contentScale = ContentScale.Crop,
            contentDescription = "${meta.playlist.name} playlist image",
            modifier = modifier
        )
    } else {
        PlaylistDefaultThumbnail()
    }
}

@Composable
fun PlaylistDefaultThumbnail(modifier: Modifier = Modifier) {
    PlaylistDefaultThumbnailContainer(icon = {
        Icon(
            painter = painterResource(R.drawable.ic_playlist),
            contentDescription = null,
            modifier = modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary
        )
    })
}

@Composable
fun FavouritePlaylistThumbnail(modifier: Modifier = Modifier) {
    PlaylistDefaultThumbnailContainer(icon = {
        Icon(
            painter = painterResource(R.drawable.ic_heart),
            contentDescription = null,
            modifier = modifier.matchParentSize(),
            tint = Color.Unspecified
        )
    })
}

@Composable
private fun PlaylistDefaultThumbnailContainer(
    icon: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = .14F),
                        MaterialTheme.colorScheme.primary.copy(alpha = .028F)
                    )
                ),
                shape = CircleShape
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        icon(this)
    }
}