package com.seenu.dev.android.vibeplayer.presentation.music_player

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.presentation.design_system.TrackImage
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerNavIconButton
import com.seenu.dev.android.vibeplayer.presentation.design_system.dimension.LocalDimensions
import com.seenu.dev.android.vibeplayer.domain.model.RepeatMode
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.CreatePlaylistBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.PlaylistListBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.theme.VibePlayerTheme
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyMediumRegular
import com.seenu.dev.android.vibeplayer.presentation.theme.bodySmallRegular
import com.seenu.dev.android.vibeplayer.presentation.theme.buttonHover
import com.seenu.dev.android.vibeplayer.presentation.theme.textDisabled
import com.seenu.dev.android.vibeplayer.presentation.utils.ObserveAsEvents
import com.seenu.dev.android.vibeplayer.presentation.utils.toDurationLabel
import org.koin.compose.viewmodel.koinActivityViewModel

@Preview
@Composable
private fun NowPlayingScreenPreview() {
    VibePlayerTheme {
        SharedTransitionScope {
            NowPlayingScreen(onNavigateUp = {})
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.NowPlayingScreen(
    onNavigateUp: () -> Unit
) {
    val viewModel: MusicPlayerViewModel = koinActivityViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val trackState = uiState.trackState as? TrackUiState.Found?
    val snackBarHostState = remember {
        SnackbarHostState()
    }

    val context = LocalContext.current
    ObserveAsEvents(viewModel.sideEffect) { sideEffect ->
        when (sideEffect) {
            MusicPlayerSideEffect.SongAddedToFavorites -> {
                snackBarHostState.showSnackbar(
                    message = context.getString(R.string.song_added_to_favourites)
                )
            }

            MusicPlayerSideEffect.SongRemovedFromFavorites -> {
                snackBarHostState.showSnackbar(
                    message = context.getString(R.string.song_removed_from_favourites)
                )
            }

            is MusicPlayerSideEffect.OnSongAddedToPlaylist -> {
                snackBarHostState.showSnackbar(
                    message = context.getString(
                        R.string.song_added_to_playlist,
                        sideEffect.playlistName
                    )
                )
            }

            is MusicPlayerSideEffect.PlaylistAlreadyExists -> {
                snackBarHostState.showSnackbar(
                    message = context.getString(
                        R.string.playlist_already_exists,
                        sideEffect.playlistName
                    )
                )
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    VibePlayerNavIconButton(
                        iconRes = R.drawable.ic_chevron_down,
                        onClick = {
                            onNavigateUp()
                        }
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.onIntent(
                                MusicPlayerIntent.ShowPlaylistList
                            )
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.buttonHover,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_playlist),
                            contentDescription = "Playlist Icon",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val trackState = uiState.trackState
                            if (trackState is TrackUiState.Found && trackState.track != null) {
                                val isFavorite = trackState.track.isFavorite
                                if (isFavorite) {
                                    viewModel.onIntent(
                                        MusicPlayerIntent.UnmarkFavorite
                                    )
                                } else {
                                    viewModel.onIntent(
                                        MusicPlayerIntent.MarkFavorite
                                    )
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.buttonHover,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        val iconRes =
                            (uiState.trackState as? TrackUiState.Found)?.track?.isFavorite?.let {
                                if (it) {
                                    R.drawable.ic_heart_filled
                                } else {
                                    R.drawable.ic_heart_outline
                                }
                            } ?: R.drawable.ic_heart_outline
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = "Favorite Icon",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState,
            )
        }
    ) { innerPadding ->
        val horizontalPadding =
            LocalDimensions.current.musicPlayerScreenDimensions.horizontalPadding
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(vertical = 12.dp, horizontal = horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1F)
            )
            TrackImage(
                track = trackState?.track,
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .aspectRatio(1F)
                    .clip(MaterialTheme.shapes.small)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "track_image()"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                placeholderPadding = PaddingValues(
                    70.dp
                )
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = trackState?.track?.name ?: "<unknown>",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "track_title()"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = trackState?.track?.artistName ?: "<unknown>",
                style = MaterialTheme.typography.bodyMediumRegular,
                color = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "track_artist()"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1F)
            )
            PlayerSeekBar(
                currentDuration = trackState?.currentPositionMs ?: 0L,
                totalDuration = trackState?.track?.duration ?: 1L,
                isPlaying = uiState.isPlaying,
                hasNext = uiState.hasNext,
                hasPrevious = uiState.hasPrevious,
                isShuffled = uiState.isShuffleEnabled,
                repeat = uiState.repeatMode,
                onPlayPause = {
                    viewModel.onIntent(
                        if (it) MusicPlayerIntent.Play else MusicPlayerIntent.Pause
                    )
                },
                onNext = {
                    viewModel.onIntent(MusicPlayerIntent.Next)
                },
                onPrevious = {
                    viewModel.onIntent(MusicPlayerIntent.Previous)
                },
                onSeekTo = {
                    viewModel.onIntent(MusicPlayerIntent.Seek(to = it))
                },
                onShuffleToggle = {
                    viewModel.onIntent(MusicPlayerIntent.Shuffle(it))
                },
                onRepeatModeChange = {
                    viewModel.onIntent(MusicPlayerIntent.ChangeRepeatMode(it))
                },
                modifier = Modifier
                    .fillMaxWidth()
            )
        }

        val playlistListState = uiState.playlistListState
        if (playlistListState != null) {
            PlaylistListBottomSheet(
                onDismissRequest = {
                    viewModel.onIntent(
                        MusicPlayerIntent.HidePlaylistList
                    )
                },
                playlists = playlistListState.playlists,
                onPlaylistClicked = { playlist ->
                    // FIXME: What if the song has been changed before adding to the playlist?
                    val trackId = trackState?.track?.id ?: return@PlaylistListBottomSheet
                    viewModel.onIntent(
                        MusicPlayerIntent.AddTrackToPlaylist(
                            trackId = trackId,
                            playlistMeta = playlist
                        )
                    )
                },
                onCreatePlaylistClicked = {
                    viewModel.onIntent(
                        MusicPlayerIntent.OpenCreatePlaylistSheet
                    )
                }
            )
        }

        val createPlaylistState = uiState.createPlaylistState
        if (createPlaylistState != null) {
            CreatePlaylistBottomSheet(
                onDismissRequest = {
                    viewModel.onIntent(
                        MusicPlayerIntent.CloseCreatePlaylistSheet
                    )
                },
                playlistName = createPlaylistState.name,
                onNameChange = {
                    viewModel.onIntent(
                        MusicPlayerIntent.UpdatePlaylistName(it)
                    )
                },
                onCreate = {
                    val track = trackState?.track ?: return@CreatePlaylistBottomSheet
                    viewModel.onIntent(
                        MusicPlayerIntent.CreatePlaylistAndAddSong(createPlaylistState.name, track.id)
                    )
                }
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedTransitionScope.PlayerSeekBar(
    currentDuration: Long,
    totalDuration: Long,
    isPlaying: Boolean,
    isShuffled: Boolean,
    repeat: RepeatMode,
    hasNext: Boolean,
    hasPrevious: Boolean,
    onPlayPause: (Boolean) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onRepeatModeChange: (RepeatMode) -> Unit,
    onShuffleToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Slider(
            modifier = Modifier
                .fillMaxWidth()
                .sharedElement(
                    sharedContentState = rememberSharedContentState(
                        "player_seekbar"
                    ),
                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    boundsTransform = { _, _ ->
                        tween(500)
                    }
                ),
            value = currentDuration.toFloat(),
            onValueChange = {
                onSeekTo(it.toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.onPrimary,
                activeTrackColor = MaterialTheme.colorScheme.onPrimary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline,
            ),
            thumb = {
                val current = currentDuration.toDurationLabel()
                val total = totalDuration.toDurationLabel()
                Text(
                    text = "$current / $total",
                    color = MaterialTheme.colorScheme.surface,
                    style = MaterialTheme.typography.bodySmallRegular,
                    modifier = Modifier
                        .dropShadow(
                            shape = CircleShape,
                            shadow = Shadow(
                                color = Color(0x4D0A131D),
                                radius = 4.dp,
                            )
                        )
                        .background(
                            color = MaterialTheme.colorScheme.onPrimary,
                            shape = CircleShape
                        )
                        .padding(horizontal = 4.dp)
                )
            },
            track = { state ->
                SliderDefaults.Track(
                    colors = SliderDefaults.colors(
                        activeTrackColor = MaterialTheme.colorScheme.onPrimary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    sliderState = state,
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                )
            },
            valueRange = 0F..totalDuration.toFloat(),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val (shuffleButtonColor, shuffleContentColor) = if (isShuffled) {
                MaterialTheme.colorScheme.buttonHover to MaterialTheme.colorScheme.onSecondary
            } else {
                MaterialTheme.colorScheme.buttonHover.copy(.28F) to MaterialTheme.colorScheme.textDisabled
            }
            IconButton(
                modifier = Modifier,
                onClick = {
                    onShuffleToggle(!isShuffled)
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = shuffleButtonColor,
                    contentColor = shuffleContentColor
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shuffle),
                    contentDescription = "Shuffle",
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1F))

            IconButton(
                modifier = Modifier
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "player_previous"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                enabled = hasPrevious,
                onClick = onPrevious,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.buttonHover,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    disabledContainerColor = MaterialTheme.colorScheme.buttonHover.copy(.28F),
                    disabledContentColor = MaterialTheme.colorScheme.textDisabled
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_previous),
                    contentDescription = "Previous",
                    modifier = Modifier.size(16.dp)
                )
            }

            IconButton(
                modifier = Modifier
                    .size(60.dp)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "player_play_pause"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                onClick = {
                    onPlayPause(!isPlaying)
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.surface
                )
            ) {
                val (icon, desc) = if (!isPlaying) {
                    R.drawable.ic_play to "Play"
                } else {
                    R.drawable.ic_pause to "Pause"
                }
                Icon(
                    painter = painterResource(icon),
                    contentDescription = desc
                )
            }

            IconButton(
                modifier = Modifier
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(
                            "player_next"
                        ),
                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                        boundsTransform = { _, _ ->
                            tween(500)
                        }
                    ),
                enabled = hasNext,
                onClick = onNext,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.buttonHover,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    disabledContainerColor = MaterialTheme.colorScheme.buttonHover.copy(.28F),
                    disabledContentColor = MaterialTheme.colorScheme.textDisabled
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = "Next",
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1F))

            val (repeatButtonColor, repeatContentColor) = if (repeat != RepeatMode.NONE) {
                MaterialTheme.colorScheme.buttonHover to MaterialTheme.colorScheme.onSecondary
            } else {
                MaterialTheme.colorScheme.buttonHover.copy(.28F) to MaterialTheme.colorScheme.textDisabled
            }
            IconButton(
                modifier = Modifier,
                onClick = {
                    onRepeatModeChange(repeat.next())
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = repeatButtonColor,
                    contentColor = repeatContentColor
                )
            ) {
                val iconRes = when (repeat) {
                    RepeatMode.NONE -> R.drawable.ic_repeat_off
                    RepeatMode.ALL -> R.drawable.ic_repeat
                    RepeatMode.ONE -> R.drawable.ic_repeat_one
                }

                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = "Shuffle",
                    modifier = Modifier.size(16.dp),
                    tint = repeatContentColor
                )
            }
        }
    }
}