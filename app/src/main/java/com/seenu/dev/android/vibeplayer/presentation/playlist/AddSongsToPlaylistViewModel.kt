package com.seenu.dev.android.vibeplayer.presentation.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.usecase.AddSongsToPlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.SearchTracksByNameOrArtistUseCase
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class AddSongsToPlaylistViewModel constructor(
    private val playlistId: Long,
    private val searchTracksUseCase: SearchTracksByNameOrArtistUseCase,
    private val addSongsToPlaylist: AddSongsToPlaylistUseCase
) : ViewModel() {

    private val _uiState: MutableStateFlow<AddSongsUiState> = MutableStateFlow(AddSongsUiState())
    val uiState: StateFlow<AddSongsUiState> = _uiState.onStart {
        searchQuery.emit("")
    }.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        _uiState.value
    )

    private val _sideEffect: MutableSharedFlow<AddSongsSideEffect> = MutableSharedFlow()
    val sideEffect: SharedFlow<AddSongsSideEffect> = _sideEffect.asSharedFlow()

    private val searchQuery: MutableSharedFlow<String> = MutableSharedFlow()

    init {
        observeSearchQuery()
    }

    fun onIntent(intent: AddSongsIntent) {
        when (intent) {
            is AddSongsIntent.OnSearchQueryChange -> {
                viewModelScope.launch {
                    _uiState.value =
                        _uiState.value.copy(searchQuery = intent.query, isLoading = true)
                    searchQuery.emit(intent.query)
                }
            }

            is AddSongsIntent.OnSongSelected -> {
                val currentSelected = _uiState.value.selectedSongIds.toMutableSet()
                currentSelected.add(intent.songId)
                _uiState.value = _uiState.value.copy(selectedSongIds = currentSelected)
            }

            is AddSongsIntent.OnSongDeselected -> {
                val currentSelected = _uiState.value.selectedSongIds.toMutableSet()
                currentSelected.remove(intent.songId)
                _uiState.value = _uiState.value.copy(selectedSongIds = currentSelected, isSelectAllChecked = false)
            }

            AddSongsIntent.AddSongsToPlaylist -> {
                if (uiState.value.selectedSongIds.isEmpty()) return

                viewModelScope.launch {
                    try {
                        addSongsToPlaylist(playlistId, uiState.value.selectedSongIds)
                    } catch (exp: Exception) {
                        exp.printStackTrace()
                    } finally {
                        _sideEffect.emit(AddSongsSideEffect.OnSongsAdded(
                            uiState.value.selectedSongIds.size
                        ))
                    }
                }
            }

            AddSongsIntent.OnSelectAll -> {
                val allSongIds = _uiState.value.tracks.map { it.id }.toSet()
                _uiState.value = _uiState.value.copy(
                    selectedSongIds = allSongIds,
                    isSelectAllChecked = true
                )
            }

            AddSongsIntent.OnDeselectAll -> {
                _uiState.value = _uiState.value.copy(
                    selectedSongIds = emptySet(),
                    isSelectAllChecked = false
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeSearchQuery() {
        searchQuery
            .distinctUntilChanged()
            .debounce(400)
            .flatMapLatest { query ->
                flow {
                    val result = searchTracksUseCase(query)
                    emit(result)
                }
            }
            .onEach { tracks ->
                _uiState.value = _uiState.value.copy(
                    tracks = tracks.map(Track::toUiModel),
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)
    }

}

data class AddSongsUiState constructor(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val tracks: List<TrackUiModel> = emptyList(),
    val selectedSongIds: Set<Long> = emptySet(),
    val isSelectAllChecked: Boolean = false
)

sealed interface AddSongsIntent {
    data class OnSearchQueryChange(val query: String) : AddSongsIntent
    data class OnSongSelected(val songId: Long) : AddSongsIntent
    data class OnSongDeselected(val songId: Long) : AddSongsIntent
    data object AddSongsToPlaylist : AddSongsIntent
    data object OnSelectAll : AddSongsIntent
    data object OnDeselectAll : AddSongsIntent
}

sealed interface AddSongsSideEffect {
    data class OnSongsAdded(val songCount: Int) : AddSongsSideEffect
}