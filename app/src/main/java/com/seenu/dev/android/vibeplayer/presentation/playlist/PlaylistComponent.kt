package com.seenu.dev.android.vibeplayer.presentation.playlist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.CreatePlaylistBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.design_system.FavouritePlaylistThumbnail
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.PlaylistActionBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistImage
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.RenamePlaylistBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.design_system.bottom_sheet.DeletePlaylistConfirmationBottomSheet
import com.seenu.dev.android.vibeplayer.presentation.design_system.dimension.LocalDimensions
import com.seenu.dev.android.vibeplayer.presentation.music_player.MusicPlayerIntent
import com.seenu.dev.android.vibeplayer.presentation.music_player.MusicPlayerViewModel
import com.seenu.dev.android.vibeplayer.presentation.shared_vm.PlaylistSharedSideEffect
import com.seenu.dev.android.vibeplayer.presentation.shared_vm.PlaylistSharedViewModel
import com.seenu.dev.android.vibeplayer.presentation.theme.VibePlayerTheme
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyLargeMedium
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyLargeRegular
import com.seenu.dev.android.vibeplayer.presentation.theme.buttonHover
import com.seenu.dev.android.vibeplayer.presentation.utils.ObserveAsEvents
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.viewmodel.koinActivityViewModel
import timber.log.Timber

@Preview
@Composable
private fun PlaylistComponentPreview() {
    VibePlayerTheme {
        PlaylistComponent({ _, _ -> }, modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun PlaylistComponent(
    openAddSongsToPlaylistScreen: (id: Long, name: String) -> Unit,
    showSnackBar: (String) -> Unit = {},
    openPlaylistDetailScreen: (Long) -> Unit = {},
    openNowPlayingScreen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: PlaylistViewModel = koinViewModel()
    val sharedViewModel: PlaylistSharedViewModel = koinActivityViewModel()
    val musicPlayerViewModel: MusicPlayerViewModel = koinActivityViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val pickMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val sheetState = uiState.sheetState as? SheetState.ChangeCoverImageSheet
                if (sheetState == null) {
                    Timber.e("Playlist meta is null while changing cover image")
                    viewModel.onIntent(
                        PlaylistScreenIntent.CloseChangeCoverImageSheet
                    )

                } else {
                    viewModel.onIntent(
                        PlaylistScreenIntent.UpdateCoverImagePlaylist(
                            sheetState.meta,
                            uri,
                        )
                    )
                }
            } else {
                Timber.d("No media selected")
                viewModel.onIntent(
                    PlaylistScreenIntent.CloseChangeCoverImageSheet
                )
            }
        }
    ObserveAsEvents(viewModel.sideEffect) { sideEffect ->
        when (sideEffect) {
            is PlaylistScreenSideEffect.OnPlaylistCreated -> {
                openAddSongsToPlaylistScreen(
                    sideEffect.id,
                    sideEffect.name
                )
            }

            is PlaylistScreenSideEffect.ShowPlaylistAlreadyExistsMessage -> {
                showSnackBar(
                    context.getString(R.string.playlist_already_exists, sideEffect.name)
                )
            }

            is PlaylistScreenSideEffect.OpenImagePickerForCoverImage -> {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }

            is PlaylistScreenSideEffect.OpenMusicPlayerScreen -> {
                openNowPlayingScreen()
            }

            is PlaylistScreenSideEffect.PlayPlaylistTrack -> {
                musicPlayerViewModel.onIntent(
                    MusicPlayerIntent.Play
                )
            }

            PlaylistScreenSideEffect.OnPlaylistDeleted -> {
                showSnackBar(context.getString(R.string.playlist_deleted_msg))
            }
        }
    }

    ObserveAsEvents(sharedViewModel.sideEffect) { sideEffect ->
        when (sideEffect) {
            is PlaylistSharedSideEffect.OnSongsAddedToPlaylist -> {
                val message = context.resources.getQuantityString(
                    R.plurals.songs_added_msg,
                    sideEffect.count,
                    sideEffect.count
                )
                showSnackBar(message)
            }
        }
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pluralStringResource(
                    R.plurals.playlist_quantity,
                    count = uiState.playlists.size + 1,
                    uiState.playlists.size + 1
                ),
                style = MaterialTheme.typography.bodyLargeMedium,
                color = MaterialTheme.colorScheme.onSecondary
            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.buttonHover,
                        shape = CircleShape
                    )
                    .clip(shape = CircleShape)
                    .clickable {
                        viewModel.onIntent(
                            PlaylistScreenIntent.OpenCreatePlaylistSheet
                        )
                    }, contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_plus),
                    contentDescription = stringResource(id = R.string.add_playlist)
                )
            }
        }

        val horizontalPadding = LocalDimensions.current.musicListScreenDimensions.horizontalPadding
        val favoriteSongCount = uiState.favouritePlaylist?.songsCount ?: 0
        FavouritesPlaylistRow(
            songsCount = favoriteSongCount,
            onMenuClick = {
                val meta = uiState.favouritePlaylist
                if (meta != null) {
                    val intent = PlaylistScreenIntent.OpenPlaylistActionsSheet(meta)
                    viewModel.onIntent(intent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding / 2, vertical = 6.dp)
                .clip(
                    MaterialTheme.shapes.medium
                )
                .clickable(enabled = favoriteSongCount > 0) {
                    val meta = uiState.favouritePlaylist
                    if (meta != null) {
                        val intent = PlaylistScreenIntent.OpenPlaylistActionsSheet(meta)
                        viewModel.onIntent(intent)
                    }
                }
                .padding(horizontal = horizontalPadding / 2, vertical = 6.dp),

            )

        PlaylistList(playlists = uiState.playlists, onCreatePlaylist = {
            viewModel.onIntent(
                PlaylistScreenIntent.OpenCreatePlaylistSheet
            )
        }, onPlaylistClick = openPlaylistDetailScreen, onMenuClick = {
            val intent = PlaylistScreenIntent.OpenPlaylistActionsSheet(it)
            viewModel.onIntent(intent)
        })

        when (val sheetState = uiState.sheetState) {
            is SheetState.ActionSheet -> {
                PlaylistActionBottomSheet(
                    meta = sheetState.meta,
                    onPlay = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.PlayPlaylist(sheetState.meta)
                        )
                    },
                    onRename = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.OpenRenamePlaylistSheet(
                                sheetState.meta
                            )
                        )
                    },
                    onChangeCover = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.ChangePlaylistCoverImage(
                                sheetState.meta
                            )
                        )
                    },
                    onDelete = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.OpenDeleteConfirmationSheet(sheetState.meta)
                        )
                    },
                    onDismissRequest = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.OnActionsSheetClosed
                        )
                    }
                )
            }

            is SheetState.RenameSheet -> {
                RenamePlaylistBottomSheet(
                    playlistName = uiState.playlistName,
                    onNameChange = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.UpdatePlaylistName(it)
                        )
                    },
                    onDismissRequest = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.CloseRenamePlaylistSheet
                        )
                    },
                    onRename = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.RenamePlaylist(
                                sheetState.meta,
                                uiState.playlistName
                            )
                        )
                    }
                )
            }

            is SheetState.DeleteSheet -> {
                DeletePlaylistConfirmationBottomSheet(
                    onDismissRequest = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.CloseDeleteConfirmationSheet
                        )
                    },
                    onDelete = {
                        viewModel.onIntent(
                            PlaylistScreenIntent.DeletePlaylist(
                                sheetState.meta
                            )
                        )
                    },
                    playlistName = sheetState.meta.playlist.name
                )
            }

            is SheetState.ChangeCoverImageSheet -> {}
            null -> {}
        }

    }

    if (uiState.openCreatePlaylistSheet) {
        CreatePlaylistBottomSheet(
            onDismissRequest = {
                viewModel.onIntent(
                    PlaylistScreenIntent.CloseCreatePlaylistSheet
                )
            },
            playlistName = uiState.playlistName,
            onCreate = {
                viewModel.onIntent(
                    PlaylistScreenIntent.CreatePlaylist(
                        uiState.playlistName
                    )
                )
            },
            onNameChange = {
                viewModel.onIntent(
                    PlaylistScreenIntent.UpdatePlaylistName(it)
                )
            },
        )
    }
}

@Preview
@Composable
private fun FavouritesPlaylistRowPreview() {
    VibePlayerTheme {
        FavouritesPlaylistRow(10, {}, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun FavouritesPlaylistRow(songsCount: Int, onMenuClick: () -> Unit, modifier: Modifier = Modifier) {
    PlaylistCard(
        name = stringResource(R.string.favourites),
        songsCount = songsCount,
        icon = {
            FavouritePlaylistThumbnail(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
            )
        },
        onMenuClick = onMenuClick,
        modifier = modifier,
    )
}

@Composable
fun ColumnScope.PlaylistList(
    playlists: List<PlaylistMeta>,
    onPlaylistClick: (Long) -> Unit = {},
    onCreatePlaylist: () -> Unit = {},
    onMenuClick: (PlaylistMeta) -> Unit = {}
) {
    Text(
        text = stringResource(R.string.playlist_count, playlists.size),
        style = MaterialTheme.typography.bodyLargeMedium,
        color = MaterialTheme.colorScheme.onSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp, vertical = 8.dp
            )
    )

    val horizontalPadding = LocalDimensions.current.musicListScreenDimensions.horizontalPadding
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1F)
    ) {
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
                    .padding(horizontal = horizontalPadding / 2, vertical = 6.dp)
                    .clip(
                        MaterialTheme.shapes.medium
                    )
                    .clickable {
                        onPlaylistClick(playlist.playlist.id)
                    }
                    .padding(horizontal = horizontalPadding / 2, vertical = 6.dp)
                    .animateItem(),
                onMenuClick = {
                    onMenuClick(playlist)
                }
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
        if (playlists.isEmpty()) {
            item {
                CreatePlaylistButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    onClick = onCreatePlaylist
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        modifier = modifier.border(
            width = 1.dp,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.outline
        ), onClick = onClick
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = stringResource(R.string.create_playlist),
            tint = MaterialTheme.colorScheme.onPrimary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.create_playlist),
            style = MaterialTheme.typography.bodyLargeMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun PlaylistCard(
    name: String,
    songsCount: Int,
    icon: @Composable (() -> Unit),
    modifier: Modifier = Modifier,
    showMenu: Boolean = true,
    onMenuClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()

        Column(
            modifier = Modifier
                .weight(1F)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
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

        if (showMenu){
            IconButton(
                onClick = onMenuClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Unspecified
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_dots),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondary
                )
            }
        }
    }
}

