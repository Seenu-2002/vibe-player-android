package com.seenu.dev.android.vibeplayer.presentation.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seenu.dev.android.vibeplayer.R
import com.seenu.dev.android.vibeplayer.presentation.design_system.MusicListCardSelectionMode
import com.seenu.dev.android.vibeplayer.presentation.design_system.VibePlayerNavIconButton
import com.seenu.dev.android.vibeplayer.presentation.design_system.dimension.LocalDimensions
import com.seenu.dev.android.vibeplayer.presentation.search.TrackSearchBar
import com.seenu.dev.android.vibeplayer.presentation.shared_vm.PlaylistSharedIntent
import com.seenu.dev.android.vibeplayer.presentation.shared_vm.PlaylistSharedViewModel
import com.seenu.dev.android.vibeplayer.presentation.theme.bodyLargeMedium
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.viewmodel.koinActivityViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSongsToPlaylistScreen(playlistId: Long, onNavigateUp: () -> Unit) {
    val viewModel: AddSongsToPlaylistViewModel = koinViewModel(
        parameters = { parametersOf(playlistId) },
        key = "AddSongsToPlaylistViewModel_$playlistId"
    )
    val sharedViewModel: PlaylistSharedViewModel = koinActivityViewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val horizontalPadding =
        LocalDimensions.current.musicListScreenDimensions.horizontalPadding
    val focusRequester = remember {
        FocusRequester()
    }

    LaunchedEffect(viewModel) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(viewModel) {
        viewModel.sideEffect.collect { sideEffect ->
            when (sideEffect) {
                is AddSongsSideEffect.OnSongsAdded -> {
                    sharedViewModel.onIntent(
                        PlaylistSharedIntent.OnSongsAddedToPlaylist(sideEffect.songCount)
                    )
                    onNavigateUp()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxWidth(),
        topBar = {
            val title = if (uiState.tracks.isEmpty()) {
                stringResource(R.string.add_songs)
            } else {
                pluralStringResource(
                    R.plurals.selected,
                    uiState.selectedSongIds.size,
                    uiState.selectedSongIds.size
                )
            }
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLargeMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    VibePlayerNavIconButton(
                        onClick = onNavigateUp
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TrackSearchBar(
                text = uiState.searchQuery,
                onValueChange = { query ->
                    viewModel.onIntent(AddSongsIntent.OnSearchQueryChange(query))
                },
                onClear = {
                    viewModel.onIntent(AddSongsIntent.OnSearchQueryChange(""))
                },
                modifier = Modifier
                    .fillMaxWidth(1F)
                    .padding(
                        horizontal = 16.dp
                    ),
                focusRequester = focusRequester
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1F),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    LazyColumn(modifier = Modifier.matchParentSize()) {
                        stickyHeader {
                            if (uiState.tracks.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(color = MaterialTheme.colorScheme.background)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = uiState.isSelectAllChecked,
                                            onClick = {
                                                if (uiState.isSelectAllChecked) {
                                                    viewModel.onIntent(
                                                        AddSongsIntent.OnDeselectAll
                                                    )
                                                } else {
                                                    viewModel.onIntent(
                                                        AddSongsIntent.OnSelectAll
                                                    )
                                                }
                                            },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = MaterialTheme.colorScheme.primary,
                                                unselectedColor = MaterialTheme.colorScheme.onSecondary
                                            ),
                                            modifier = Modifier
                                                .padding(start = 16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.select_all),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .weight(1F)
                                                .padding(start = 8.dp)
                                                .clickable {
                                                    if (uiState.isSelectAllChecked) {
                                                        viewModel.onIntent(
                                                            AddSongsIntent.OnDeselectAll
                                                        )
                                                    } else {
                                                        viewModel.onIntent(
                                                            AddSongsIntent.OnSelectAll
                                                        )
                                                    }
                                                }
                                        )
                                    }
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
                        items(
                            uiState.tracks.size,
                            key = { index -> uiState.tracks[index].id }) { index ->
                            val item = uiState.tracks[index]
                            val isSelected = uiState.selectedSongIds.contains(item.id)

                            MusicListCardSelectionMode(
                                selected = isSelected,
                                track = item,
                                onClick = {
                                    viewModel.onIntent(
                                        if (isSelected) {
                                            AddSongsIntent.OnSongDeselected(item.id)
                                        } else {
                                            AddSongsIntent.OnSongSelected(item.id)
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .padding(
                                        horizontal = horizontalPadding / 2,
                                        vertical = 6.dp
                                    )
                                    .clip(
                                        MaterialTheme.shapes.medium
                                    )
                                    .clickable {
                                        viewModel.onIntent(
                                            if (isSelected) {
                                                AddSongsIntent.OnSongDeselected(item.id)
                                            } else {
                                                AddSongsIntent.OnSongSelected(item.id)
                                            }
                                        )
                                    }
                                    .padding(horizontal = horizontalPadding / 2, vertical = 6.dp)
                            )
                            if (index != uiState.tracks.lastIndex) {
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

                    if (uiState.selectedSongIds.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                viewModel.onIntent(AddSongsIntent.AddSongsToPlaylist)
                            }, colors = ButtonDefaults.textButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontalPadding)
                                .align(Alignment.BottomCenter)
                        ) {
                            Text(
                                text = stringResource(R.string.ok),
                                style = MaterialTheme.typography.bodyLargeMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}