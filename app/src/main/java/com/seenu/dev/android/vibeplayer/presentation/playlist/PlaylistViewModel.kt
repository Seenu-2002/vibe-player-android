package com.seenu.dev.android.vibeplayer.presentation.playlist

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.exceptions.PlaylistAlreadyExistException
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.ChangePlaylistCoverImageUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.CreatePlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.DeletePlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistsMetaUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.LoadPlaylistTracksUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.RenamePlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.track.GetFavoriteTracksPlaylistUseCase
import com.seenu.dev.android.vibeplayer.util.FileUtils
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
    private val context: Context,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val getPlaylistsUseCase: GetPlaylistsMetaUseCase,
    private val getFavouriteTracksPlaylistUseCase: GetFavoriteTracksPlaylistUseCase,
    private val renamePlaylistUseCase: RenamePlaylistUseCase,
    private val changePlaylistCoverImageUseCase: ChangePlaylistCoverImageUseCase,
    private val deletePlaylistUseCase: DeletePlaylistUseCase,
    private val loadPlaylistTracksUseCase: LoadPlaylistTracksUseCase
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

                is PlaylistScreenIntent.OpenPlaylistActionsSheet -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = SheetState.ActionSheet(intent.meta)
                    )
                }

                PlaylistScreenIntent.OnActionsSheetClosed -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                }

                is PlaylistScreenIntent.OpenRenamePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        playlistName = intent.meta.playlist.name,
                        sheetState = SheetState.RenameSheet(intent.meta)
                    )
                }

                is PlaylistScreenIntent.RenamePlaylist -> {
                    renamePlaylistUseCase(
                        intent.meta.playlist.id,
                        intent.newName
                    )
                    _uiState.value = _uiState.value.copy(
                        sheetState = null,
                        playlistName = ""
                    )
                }

                PlaylistScreenIntent.CloseRenamePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = null,
                        playlistName = ""
                    )
                }

                is PlaylistScreenIntent.DeletePlaylist -> {
                    deletePlaylistUseCase(intent.meta.playlist.id)
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                    _sideEffect.emit(
                        PlaylistScreenSideEffect.OnPlaylistDeleted
                    )
                }

                is PlaylistScreenIntent.OpenDeleteConfirmationSheet -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = SheetState.DeleteSheet(intent.meta)
                    )
                }

                PlaylistScreenIntent.CloseDeleteConfirmationSheet -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                }

                is PlaylistScreenIntent.ChangePlaylistCoverImage -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = SheetState.ChangeCoverImageSheet(intent.meta)
                    )
                    _sideEffect.emit(
                        PlaylistScreenSideEffect.OpenImagePickerForCoverImage
                    )
                }

                is PlaylistScreenIntent.UpdateCoverImagePlaylist -> {
                    val file = FileUtils.copyUriToCache(
                        context = context,
                        uri = intent.uri,
                        fileName = "playlist_${intent.meta.playlist.id}_cover.png"
                    )
                    changePlaylistCoverImageUseCase(
                        playlistId = intent.meta.playlist.id,
                        coverPath = file.absolutePath,
                    )
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                }

                is PlaylistScreenIntent.CloseChangeCoverImageSheet -> {
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                }

                is PlaylistScreenIntent.PlayPlaylist -> {
                    loadPlaylistTracksUseCase(intent.meta.playlist.id)
                    _uiState.value = _uiState.value.copy(
                        sheetState = null
                    )
                    _sideEffect.emit(
                        PlaylistScreenSideEffect.PlayPlaylistTrack(isShuffle = false)
                    )
                    _sideEffect.emit(
                        PlaylistScreenSideEffect.OpenMusicPlayerScreen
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
    val playlistName: String = "",
    val sheetState: SheetState? = null
)

sealed interface SheetState {
    data class ActionSheet constructor(val meta: PlaylistMeta) : SheetState
    data class RenameSheet constructor(val meta: PlaylistMeta) : SheetState
    data class ChangeCoverImageSheet constructor(val meta: PlaylistMeta) : SheetState
    data class DeleteSheet constructor(val meta: PlaylistMeta) : SheetState
}

sealed interface PlaylistScreenIntent {
    data class CreatePlaylist(val name: String) : PlaylistScreenIntent
    data object OpenCreatePlaylistSheet : PlaylistScreenIntent
    data object CloseCreatePlaylistSheet : PlaylistScreenIntent
    data class UpdatePlaylistName(val name: String) : PlaylistScreenIntent
    data class OpenPlaylistActionsSheet(val meta: PlaylistMeta) : PlaylistScreenIntent
    data object OnActionsSheetClosed : PlaylistScreenIntent
    data class OpenDeleteConfirmationSheet(val meta: PlaylistMeta) : PlaylistScreenIntent
    data object CloseDeleteConfirmationSheet : PlaylistScreenIntent
    data class DeletePlaylist(val meta: PlaylistMeta) : PlaylistScreenIntent
    data class OpenRenamePlaylistSheet(val meta: PlaylistMeta) : PlaylistScreenIntent
    data object CloseRenamePlaylistSheet : PlaylistScreenIntent
    data class RenamePlaylist(val meta: PlaylistMeta, val newName: String) : PlaylistScreenIntent
    data class ChangePlaylistCoverImage(val meta: PlaylistMeta) : PlaylistScreenIntent
    data class UpdateCoverImagePlaylist(val meta: PlaylistMeta, val uri: Uri) : PlaylistScreenIntent
    data object CloseChangeCoverImageSheet : PlaylistScreenIntent

    data class PlayPlaylist(val meta: PlaylistMeta) : PlaylistScreenIntent
}

sealed interface PlaylistScreenSideEffect {
    data class ShowPlaylistAlreadyExistsMessage(val name: String) : PlaylistScreenSideEffect
    data class OnPlaylistCreated constructor(val id: Long, val name: String) :
        PlaylistScreenSideEffect

    data object OpenImagePickerForCoverImage : PlaylistScreenSideEffect
    data class PlayPlaylistTrack(val isShuffle: Boolean) : PlaylistScreenSideEffect
    data object OpenMusicPlayerScreen : PlaylistScreenSideEffect

    data object OnPlaylistDeleted : PlaylistScreenSideEffect
}