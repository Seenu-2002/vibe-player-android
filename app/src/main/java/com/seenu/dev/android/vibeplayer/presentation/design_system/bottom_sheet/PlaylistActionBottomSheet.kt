package com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.domain.model.Playlist
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistImage
import com.seenu.dev.android.vibeplayer.presentation.theme.VibePlayerTheme
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyLargeMedium
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyLargeRegular
import com.seenu.dev.android.vibeplayer.presentation.theme.buttonHover

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistActionBottomSheet(
    meta: PlaylistMeta,
    onChangeCover: () -> Unit = {}, modifier: Modifier = Modifier,
    onPlay: () -> Unit = {},
    onRename: () -> Unit = {},
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit = {},
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = {},
        modifier = modifier,
    ) {
        PlaylistActionBottomSheetContent(
            meta = meta,
            onPlay = onPlay,
            onRename = onRename,
            onDelete = onDelete,
            onChangeCover = onChangeCover
        )
    }
}

@Preview
@Composable
private fun PlaylistActionBottomSheetContentPreview() {
    VibePlayerTheme {
        PlaylistActionBottomSheetContent(
            meta = PlaylistMeta(
                playlist = Playlist(
                    id = 1L,
                    name = "My Playlist",
                    customImagePath = null
                ),
                songsCount = 10,
            )
        )
    }
}

@Composable
fun PlaylistActionBottomSheetContent(
    meta: PlaylistMeta,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit = {},
    onRename: () -> Unit = {},
    onDelete: () -> Unit = {},
    onChangeCover: () -> Unit = {},
) {
    val isFavouritePlaylist = remember(meta) {
        meta.playlist.id == PlaylistMeta.FAVOURITE_PLAYLIST_ID
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlaylistImage(
                meta = meta,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
            )

            Column(
                modifier = Modifier
                    .weight(1F)
            ) {
                Text(
                    text = meta.playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                val songsCount = meta.songsCount
                Text(
                    text = pluralStringResource(
                        R.plurals.song_quantity,
                        count = songsCount,
                        songsCount
                    ),
                    style = MaterialTheme.typography.bodyLargeRegular,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
        }
        Spacer(
            modifier = Modifier
                .height(12.dp)
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )
        ActionItemRow(
            icon = R.drawable.ic_play_outline,
            text = stringResource(R.string.play),
            onClick = onPlay,
        )

        if (isFavouritePlaylist) {
            return
        }

        ActionItemRow(
            icon = R.drawable.ic_edit,
            text = stringResource(R.string.rename),
            onClick = onRename,
        )
        ActionItemRow(
            icon = R.drawable.ic_img_edit,
            text = stringResource(R.string.change_cover),
            onClick = onChangeCover,
        )
        ActionItemRow(
            icon = R.drawable.ic_bin,
            text = stringResource(R.string.delete),
            onClick = onDelete,
        )

    }
}

@Composable
private fun ActionItemRow(
    icon: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape = MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.buttonHover,
                    shape = CircleShape
                ), contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = text,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLargeMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}