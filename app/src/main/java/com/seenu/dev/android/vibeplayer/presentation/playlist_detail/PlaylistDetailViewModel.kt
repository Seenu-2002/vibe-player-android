package com.seenu.dev.android.vibeplayer.presentation.playlist_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistTracksUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistMetaUseCase
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PlaylistDetailViewModel constructor(
    private val playlistId: Long,
    private val getPlaylistMetaUseCase: GetPlaylistMetaUseCase,
    private val getPlaylistTracksUseCase: GetPlaylistTracksUseCase
) : ViewModel() {

    private val _uiState: MutableStateFlow<PlaylistDetailUiState> = MutableStateFlow(
        PlaylistDetailUiState()
    )
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.onStart {
        getPlaylistTracks()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlaylistDetailUiState()
    )

    private fun getPlaylistTracks() {
        viewModelScope.launch {
            _uiState.emit(_uiState.value.copy(isLoading = true))
            val meta = getPlaylistMetaUseCase(playlistId)
                ?: throw IllegalArgumentException("Invalid playlist id: $playlistId")

            getPlaylistTracksUseCase(playlistId).collectLatest { tracks ->
                _uiState.emit(
                    _uiState.value.copy(
                        isLoading = false,
                        meta = meta,
                        tracks = tracks.map { it.toUiModel() }
                    ))
            }
        }
    }

}

data class PlaylistDetailUiState(
    val isLoading: Boolean = false,
    val meta: PlaylistMeta? = null,
    val tracks: List<TrackUiModel> = emptyList()
)

sealed interface PlaylistDetailIntent {
    data object AddSongsToPlaylist : PlaylistDetailIntent
}