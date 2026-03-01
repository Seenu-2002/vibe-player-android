package com.seenu.dev.android.vibeplayer.presentation.music_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.model.ScanConfig
import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import com.seenu.dev.android.vibeplayer.domain.usecase.scan.GetScanConfigUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.player.LoadMediaItemsToPlayerUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.scan.MarkInitialTrackScanCompletedUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.scan.ScanMusicConfig
import com.seenu.dev.android.vibeplayer.domain.usecase.scan.ScanMusicInDiskUseCase
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistSongsSwitcherTab
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import timber.log.Timber

@KoinViewModel
class MusicListViewModel constructor(
    private val repository: TrackRepository,
    private val scanMusicUseCase: ScanMusicInDiskUseCase,
    private val loadMediaItemsToPlayerUseCase: LoadMediaItemsToPlayerUseCase,
    private val getScanConfigUseCase: GetScanConfigUseCase,
    private val markInitialTrackScanCompletedUseCase: MarkInitialTrackScanCompletedUseCase
) : ViewModel() {

    private val _isScanning: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _activeTab: MutableStateFlow<PlaylistSongsSwitcherTab> = MutableStateFlow(PlaylistSongsSwitcherTab.SONGS)
    private val _isTracksLoaded: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val musicListUiState: StateFlow<MusicListUiState> = combine(
        getScanConfigUseCase(),
        repository.getAllScannedTracksFlow(),
        _isScanning,
        _activeTab,
        _isTracksLoaded
    ) { scanConfig, tracks, scanning, activeTab, isTracksLoaded ->
        MusicListUiState(
            isLoading = false,
            isScanning = scanning,
            tracks = tracks,
            scanConfig = scanConfig,
            activeTab = activeTab,
            isTracksLoaded = isTracksLoaded
        )
    }.catch { e ->
        Timber.e(e, "Error fetching music list")
        emit(
            MusicListUiState(
                isLoading = false,
                tracks = emptyList()
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MusicListUiState(
            isLoading = true
        )
    )

    fun onIntent(intent: MusicListIntent) {
        viewModelScope.launch {
            when (intent) {
                MusicListIntent.ScanMusicInDisk -> {
                    _isScanning.emit(true)
                    val config = ScanMusicConfig(
                        minDurationInSeconds = 30,
                        minSizeInKb = 500
                    )
                    delay(500) // To show loading state
                    markInitialTrackScanCompletedUseCase()
                    scanMusicUseCase(
                        config = config
                    )
                    _isScanning.emit(false)
                }

                is MusicListIntent.ChangeActiveTab -> {
                    _activeTab.emit(intent.tab)
                }

                MusicListIntent.OnTracksLoaded -> {
                    _isTracksLoaded.emit(true)
                }
            }
        }
    }

}

data class MusicListUiState constructor(
    val isLoading: Boolean = false,
    val isScanning: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val scanConfig: ScanConfig = ScanConfig(isInitialScanDone = true),
    val activeTab: PlaylistSongsSwitcherTab = PlaylistSongsSwitcherTab.SONGS,
    val isTracksLoaded: Boolean = false
) {
    val tracksUiModel = tracks.map { track ->
        track.toUiModel()
    }
}

sealed interface MusicListIntent {
    data object ScanMusicInDisk : MusicListIntent

    data class ChangeActiveTab(val tab: PlaylistSongsSwitcherTab) : MusicListIntent
    data object OnTracksLoaded : MusicListIntent
}