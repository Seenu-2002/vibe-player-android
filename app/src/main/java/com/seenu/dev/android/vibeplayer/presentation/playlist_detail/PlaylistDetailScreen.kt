package com.seenu.dev.android.vibeplayer.presentation.playlist_detail

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.presentation.design_system.MusicListCard
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistImage
import com.seenu.dev.android.vibeplayer.presentation.design_system.ShuffleAndPlayButtonRow
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerNavIconButton
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import com.seenu.dev.android.vibeplayer.presentation.music_player.MusicPlayerIntent
import com.seenu.dev.android.vibeplayer.presentation.music_player.MusicPlayerViewModel
import com.seenu.dev.android.vibeplayer.presentation.theme.HostGrotesk
import com.seenu.dev.android.vibeplayer.presentation.theme.VibePlayerTheme
import com.seenu.dev.android.vibeplayer.presentation.utils.ObserveAsEvents
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.viewmodel.koinActivityViewModel
import org.koin.core.parameter.parametersOf

@Preview
@Composable
private fun PlaylistDetailScreenPreview() {
    VibePlayerTheme {
        PlaylistDetailScreen(playlistId = 1L, onNavigateUp = {})
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    onNavigateUp: () -> Unit,
    onAddSongs: (Long, String) -> Unit = { _, _ -> },
    openNowPlayingScreen: () -> Unit = {}
) {
    val viewModel: PlaylistDetailViewModel =
        koinViewModel(parameters = { parametersOf(playlistId) }, key = "playlist_$playlistId")
    val playerViewModel: MusicPlayerViewModel = koinActivityViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.sideEffect) { sideEffect ->
        when (sideEffect) {
            is PlaylistDetailSideEffect.OnPlaylistTracksLoaded -> {
                val shouldShuffle = sideEffect.shouldShuffle
                if (shouldShuffle) {
                    playerViewModel.onIntent(
                        MusicPlayerIntent.EnableShuffleAndPlay
                    )
                } else {
                    playerViewModel.onIntent(
                        MusicPlayerIntent.PlayFirstTrack
                    )
                }
                openNowPlayingScreen()
            }
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            navigationIcon = {
                VibePlayerNavIconButton(onClick = onNavigateUp)
            }, title = {}
        )
    }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                if (uiState.meta != null) {
                    PlaylistDetailContent(
                        meta = uiState.meta!!,
                        tracks = uiState.tracks,
                        onPlay = {
                            viewModel.onIntent(
                                PlaylistDetailIntent.PlayPlaylist(shouldShuffle = false)
                            )
                        },
                        onShuffleAndPlay = {
                            viewModel.onIntent(
                                PlaylistDetailIntent.PlayPlaylist(shouldShuffle = true)
                            )
                        },
                        onAdd = {
                            onAddSongs(playlistId, uiState.meta?.playlist?.name ?: "")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailContent(
    meta: PlaylistMeta,
    tracks: List<TrackUiModel>,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit = {},
    onShuffleAndPlay: () -> Unit = {},
    onAdd: () -> Unit = {}
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlaylistImage(
                    meta = meta,
                    modifier = Modifier
                        .sizeIn(maxWidth = 200.dp, maxHeight = 200.dp)
                        .aspectRatio(1F)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = meta.playlist.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        item {
            if (tracks.isEmpty()) {
                EmptyPlaylist(
                    onAdd = onAdd,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            } else {
                ShuffleAndPlayButtonRow(
                    totalSongsCount = tracks.size,
                    showAddButton = true,
                    onShuffleAndPlay = onShuffleAndPlay,
                    onPlay = onPlay,
                    onAdd = onAdd,
                )
            }
        }

        items(tracks.size) { index ->
            val track = tracks[index]
            MusicListCard(
                track = track,
                modifier = Modifier.clickable {
                    playerViewModel.onIntent(
                        MusicPlayerIntent.PlayTrack(
                            trackId = track.id,
                            trackUri = track.filePath
                        )
                    )
                    openNowPlayingScreen()
                }
            )
            if (index != tracks.lastIndex) {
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

@Composable
fun EmptyPlaylist(
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.no_songs),
            fontSize = 15.sp,
            fontFamily = HostGrotesk,
            color = MaterialTheme.colorScheme.onSecondary
        )

        Row(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .clickable(onClick = onAdd)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = "Add Songs to playlist",
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = stringResource(R.string.add_songs),
                fontSize = 15.sp,
                fontFamily = HostGrotesk,
                color = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
            )

        }
    }
}