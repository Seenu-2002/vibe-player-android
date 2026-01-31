package com.seenu.dev.android.vibeplayer.presentation.playlist_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistTracksUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistMetaUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.LoadPlaylistTracksUseCase
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PlaylistDetailViewModel constructor(
    private val playlistId: Long,
    private val getPlaylistMetaUseCase: GetPlaylistMetaUseCase,
    private val getPlaylistTracksUseCase: GetPlaylistTracksUseCase,
    private val loadPlaylistTracksUseCase: LoadPlaylistTracksUseCase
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

    private val _sideEffect: MutableSharedFlow<PlaylistDetailSideEffect> = MutableSharedFlow()
    val sideEffect: SharedFlow<PlaylistDetailSideEffect> = _sideEffect.asSharedFlow()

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

    fun onIntent(intent: PlaylistDetailIntent) {
        viewModelScope.launch {
            when (intent) {
                is PlaylistDetailIntent.PlayPlaylist -> {
                    val meta = uiState.value.meta ?: return@launch
                    val trackCount = loadPlaylistTracksUseCase(meta.playlist.id)
                    if (trackCount > 0) {
                        _sideEffect.emit(PlaylistDetailSideEffect.OnPlaylistTracksLoaded(intent.shouldShuffle))
                    }
                }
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
    data class PlayPlaylist(val shouldShuffle: Boolean) : PlaylistDetailIntent
}

sealed interface PlaylistDetailSideEffect {
    data class OnPlaylistTracksLoaded(val shouldShuffle: Boolean) : PlaylistDetailSideEffect
}