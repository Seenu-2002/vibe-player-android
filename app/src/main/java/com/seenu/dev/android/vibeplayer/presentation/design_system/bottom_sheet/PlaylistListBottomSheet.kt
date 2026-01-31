package com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistImage
import com.seenu.dev.android.vibeplayer.presentation.playlist.PlaylistCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistListBottomSheet(
    onDismissRequest: () -> Unit,
    playlists: List<PlaylistMeta>,
    modifier: Modifier = Modifier,
    onCreatePlaylistClicked: () -> Unit = {},
    onPlaylistClicked: (PlaylistMeta) -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        dragHandle = {},
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        PlaylistListBottomSheetContent(
            playlists = playlists,
            modifier = Modifier.fillMaxSize(),
            onCreatePlaylistClicked = onCreatePlaylistClicked,
            onPlaylistClicked = onPlaylistClicked,
        )
    }
}

@Composable
fun PlaylistListBottomSheetContent(
    playlists: List<PlaylistMeta>,
    modifier: Modifier = Modifier,
    onCreatePlaylistClicked: () -> Unit = {},
    onPlaylistClicked: (PlaylistMeta) -> Unit = {}
) {
    LazyColumn(modifier = modifier) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .clip(
                            MaterialTheme.shapes.medium
                        )
                        .clickable(onClick = onCreatePlaylistClicked)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFA7BBD1).copy(0.14F),
                                        Color(0xFFA7BBD1).copy(.028F)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = "Create Playlist",
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSecondary
                        )
                    }

                    Text(
                        text = stringResource(R.string.create_playlist),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (playlists.isNotEmpty()) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    )
                }
            }
        }

        items(playlists.size, key = { index ->
            playlists[index].playlist.id
        }) { index ->
            val playlist = playlists[index]

            PlaylistCard(
                name = playlist.playlist.name,
                songsCount = playlist.songsCount,
                icon = {
                    PlaylistImage(
                        meta = playlist,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .clip(
                        MaterialTheme.shapes.medium
                    )
                    .clickable {
                        onPlaylistClicked(playlist)
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .animateItem(),
                showMenu = false
            )

            if (index != playlists.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                )
            }
        }
    }
}