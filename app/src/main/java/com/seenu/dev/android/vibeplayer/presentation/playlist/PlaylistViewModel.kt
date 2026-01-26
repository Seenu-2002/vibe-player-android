package com.seenu.dev.android.vibeplayer.presentation.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.exceptions.PlaylistAlreadyExistException
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.CreatePlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.track.GetFavoriteTracksPlaylistUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PlaylistViewModel constructor(
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val getPlaylistsUseCase: GetPlaylistsMetaUseCase,
    private val getFavouriteTracksPlaylistUseCase: GetFavoriteTracksPlaylistUseCase
) : ViewModel() {

    private val _uiState: MutableStateFlow<PlaylistScreenUiState> = MutableStateFlow(
        PlaylistScreenUiState()
    )
    val uiState: StateFlow<PlaylistScreenUiState> = _uiState
        .onStart {
            getPlaylists()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = _uiState.value
        )

    private val _sideEffect: MutableSharedFlow<PlaylistScreenSideEffect> = MutableSharedFlow()
    val sideEffect: SharedFlow<PlaylistScreenSideEffect> = _sideEffect.asSharedFlow()

    private fun getPlaylists() {
        viewModelScope.launch {
            val favouritePlaylist = getFavouriteTracksPlaylistUseCase()
            getPlaylistsUseCase().collect { playlists ->
                _uiState.value = _uiState.value.copy(
                    favouritePlaylist = favouritePlaylist,
                    playlists = playlists
                )
            }
        }
    }

    fun onIntent(intent: PlaylistScreenIntent) {
        viewModelScope.launch {
            when (intent) {
                is PlaylistScreenIntent.CreatePlaylist -> {
                    try {
                        val id = createPlaylistUseCase(intent.name)
                        _uiState.value = _uiState.value.copy(
                            openCreatePlaylistSheet = false,
                            playlistName = ""
                        )
                        _sideEffect.emit(
                            PlaylistScreenSideEffect.OnPlaylistCreated(
                                id = id,
                                name = intent.name
                            )
                        )
                    } catch (e: PlaylistAlreadyExistException) {
                        e.printStackTrace()
                        _uiState.value = _uiState.value.copy(
                            openCreatePlaylistSheet = false,
                            playlistName = ""
                        )
                        _sideEffect.emit(
                            PlaylistScreenSideEffect.ShowPlaylistAlreadyExistsMessage(
                                intent.name
                            )
                        )
                    }
                }

                PlaylistScreenIntent.OpenCreatePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        openCreatePlaylistSheet = true
                    )
                }

                PlaylistScreenIntent.CloseCreatePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        openCreatePlaylistSheet = false
                    )
                }

                is PlaylistScreenIntent.UpdatePlaylistName -> {
                    _uiState.value = _uiState.value.copy(
                        playlistName = intent.name
                    )
                }
            }
        }
    }

}

data class PlaylistScreenUiState constructor(
    val favouritePlaylist: PlaylistMeta? = null,
    val playlists: List<PlaylistMeta> = emptyList(),
    val openCreatePlaylistSheet: Boolean = false,
    val playlistName: String = ""
)

sealed interface PlaylistScreenIntent {
    data class CreatePlaylist(val name: String) : PlaylistScreenIntent
    data object OpenCreatePlaylistSheet : PlaylistScreenIntent
    data object CloseCreatePlaylistSheet : PlaylistScreenIntent

    data class UpdatePlaylistName(val name: String) : PlaylistScreenIntent
}

sealed interface PlaylistScreenSideEffect {
    data class ShowPlaylistAlreadyExistsMessage(val name: String) : PlaylistScreenSideEffect
    data class OnPlaylistCreated constructor(val id: Long, val name: String) : PlaylistScreenSideEffect
}