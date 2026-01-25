package com.seenu.dev.android.vibeplayer.presentation.music_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.model.ScanConfig
import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import com.seenu.dev.android.vibeplayer.domain.usecase.GetScanConfigUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.LoadMediaItemsToPlayerUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.MarkInitialTrackScanCompletedUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.ScanMusicConfig
import com.seenu.dev.android.vibeplayer.domain.usecase.ScanMusicInDiskUseCase
import com.seenu.dev.android.vibeplayer.presentation.design_system.PlaylistSongsSwitcherTab
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import timber.log.Timber

@KoinViewModel
class MusicListViewModel constructor(
    private val repository: MusicRepository,
    private val scanMusicUseCase: ScanMusicInDiskUseCase,
    private val loadMediaItemsToPlayerUseCase: LoadMediaItemsToPlayerUseCase,
    private val getScanConfigUseCase: GetScanConfigUseCase,
    private val markInitialTrackScanCompletedUseCase: MarkInitialTrackScanCompletedUseCase
) : ViewModel() {

    private val _isScanning: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _activeTab: MutableStateFlow<PlaylistSongsSwitcherTab> = MutableStateFlow(PlaylistSongsSwitcherTab.SONGS)

    val musicListUiState: StateFlow<MusicListUiState> = combine(
        getScanConfigUseCase(),
        repository.getAllScannedTracksFlow(),
        _isScanning,
        _activeTab
    ) { scanConfig, tracks, scanning, activeTab ->
        loadMediaItemsToPlayerUseCase(tracks)
        val musicList = tracks.map { musicEntity ->
            musicEntity.toUiModel()
        }
        MusicListUiState(
            isLoading = false,
            isScanning = scanning,
            musicList = musicList,
            scanConfig = scanConfig,
            activeTab = activeTab
        )
    }.catch { e ->
        Timber.e(e, "Error fetching music list")
        emit(
            MusicListUiState(
                isLoading = false,
                musicList = emptyList()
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
            }
        }
    }

}

data class MusicListUiState constructor(
    val isLoading: Boolean = false,
    val isScanning: Boolean = false,
    val musicList: List<TrackUiModel> = emptyList(),
    val scanConfig: ScanConfig = ScanConfig(isInitialScanDone = true),
    val activeTab: PlaylistSongsSwitcherTab = PlaylistSongsSwitcherTab.SONGS
)

sealed interface MusicListIntent {
    data object ScanMusicInDisk : MusicListIntent

    data class ChangeActiveTab(val tab: PlaylistSongsSwitcherTab) : MusicListIntent
}