package com.seenu.dev.android.vibeplayer.presentation.music_player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.common.collect.Multimaps.index
import com.seenu.dev.android.vibeplayer.domain.audio.AudioPlayer
import com.seenu.dev.android.vibeplayer.domain.audio.PlaybackState
import com.seenu.dev.android.vibeplayer.domain.model.RepeatMode
import com.seenu.dev.android.vibeplayer.domain.usecase.GetAllTracksUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.GetTrackByUriUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.UpdateTrackFavouriteUseCase
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import com.seenu.dev.android.vibeplayer.presentation.utils.findWithIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import timber.log.Timber

@KoinViewModel
class MusicPlayerViewModel constructor(
    private val audioPlayer: AudioPlayer,
    private val getAllTracksUseCase: GetAllTracksUseCase,
    private val updateFavoriteUseCase: UpdateTrackFavouriteUseCase,
    private val getTrackByUriUseCase: GetTrackByUriUseCase
) : ViewModel() {

    private val _musicPlayerUiState: MutableStateFlow<MusicPlayerUiState> =
        MutableStateFlow(MusicPlayerUiState())
    val musicPlayerUiState: StateFlow<MusicPlayerUiState> = _musicPlayerUiState.asStateFlow()

    init {
        viewModelScope.launch {
            observerPlayerState()
        }
    }

    fun onIntent(intent: MusicPlayerIntent) {
        viewModelScope.launch {
            when (intent) {
                is MusicPlayerIntent.PrepareAndPlay -> {
                    updateTrack(trackUri = intent.trackUri)
                }

                MusicPlayerIntent.LoadStateFromAudioPlayer -> {
                    // do nothing
                }

                MusicPlayerIntent.Play -> {
                    audioPlayer.play()
                }

                MusicPlayerIntent.Pause -> {
                    audioPlayer.pause()
                }

                MusicPlayerIntent.Next -> {
                    audioPlayer.playNext()
                }

                MusicPlayerIntent.Previous -> {
                    audioPlayer.playPrevious()
                }

                is MusicPlayerIntent.Seek -> {
                    audioPlayer.seekTo(intent.to)
                }

                is MusicPlayerIntent.Shuffle -> {
                    audioPlayer.shuffle(intent.enable)
                }

                is MusicPlayerIntent.ChangeRepeatMode -> {
                    audioPlayer.changeRepeatMode(intent.mode)
                }

                MusicPlayerIntent.EnableShuffleAndPlay -> {
                    shuffleAndPlay()
                }

                MusicPlayerIntent.RevertShuffleAndPlayFromStart -> {
                    revertShuffleAndPlayFirst()
                }

                MusicPlayerIntent.MarkFavorite -> {
                    val trackState = musicPlayerUiState.value.trackState
                    if (trackState is TrackUiState.Found) {
                        val track = trackState.track ?: return@launch
                        updateFavoriteUseCase(track.id, true)
                        _musicPlayerUiState.emit(
                            musicPlayerUiState.value.copy(
                                trackState = trackState.copy(
                                    track = track.copy(
                                        isFavorite = true
                                    )
                                )
                            )
                        )
                    }
                }

                MusicPlayerIntent.UnmarkFavorite -> {
                    val trackState = musicPlayerUiState.value.trackState
                    if (trackState is TrackUiState.Found) {
                        val track = trackState.track ?: return@launch
                        updateFavoriteUseCase(track.id, false)
                        _musicPlayerUiState.emit(
                            musicPlayerUiState.value.copy(
                                trackState = trackState.copy(
                                    track = track.copy(
                                        isFavorite = false
                                    )
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    private suspend fun updateTrack(trackUri: String?) {
        if (trackUri == null) {
            _musicPlayerUiState.emit(
                MusicPlayerUiState(
                    isMusicNotFound = true,
                    isTrackLoaded = false
                )
            )
            return
        }

        val track = getTrackByUriUseCase(
            trackUri
        )

        if (track == null) {
            _musicPlayerUiState.emit(
                MusicPlayerUiState(
                    isMusicNotFound = true,
                    isTrackLoaded = false
                )
            )
        } else {
            _musicPlayerUiState.emit(
                createUiState().copy(
                    isMusicNotFound = false,
                    isTrackLoaded = true
                )
            )

            audioPlayer.playTrack(
                uri = track.filePath
            )
            trackCurrentTrackPosition()
            _musicPlayerUiState.emit(
                createUiState().copy(
                    isTrackLoaded = true,
                    isPlaying = true,
                    trackState = TrackUiState.Found(
                        track = track.toUiModel(),
                        durationMs = track.duration,
                        currentPositionMs = 0L
                    ),
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious(),
                )
            )
        }
    }


    private suspend fun revertShuffleAndPlayFirst() {

        val tracks = getAllTracksUseCase().map { it.toUiModel() }

        val track = tracks.firstOrNull() ?: return
        _musicPlayerUiState.emit(
            createUiState().copy(
                isTrackLoaded = true,
                isPlaying = true,
                trackState = TrackUiState.Found(
                    track = track,
                    durationMs = track.duration,
                    currentPositionMs = 0L
                ),
                hasNext = audioPlayer.hasNext(),
                hasPrevious = audioPlayer.hasPrevious(),
            )
        )
        audioPlayer.shuffle(false)
        audioPlayer.playTrack(0)
    }

    private suspend fun shuffleAndPlay() {
        audioPlayer.shuffle(true)
        audioPlayer.playRandomTrack()
    }

    private suspend fun updateCurrentTrack() {

        val trackUri = audioPlayer.currentTrackUri()
        if (trackUri == null) {
            _musicPlayerUiState.emit(
                _musicPlayerUiState.value.copy(
                    trackState = TrackUiState.NotFound,
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious()
                )
            )
            return
        }

        val track = getTrackByUriUseCase(trackUri)?.toUiModel()

        if (track == null) {
            _musicPlayerUiState.emit(
                _musicPlayerUiState.value.copy(
                    trackState = TrackUiState.NotFound,
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious()
                )
            )
        } else {
            _musicPlayerUiState.emit(
                _musicPlayerUiState.value.copy(
                    trackState = TrackUiState.Found(
                        track = track,
                        durationMs = track.duration,
                        currentPositionMs = 0L
                    ),
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious()
                )
            )
        }
    }

    // FIXME: Optimization needed -> Calling .copy on .copy in the usage places.
    private fun createUiState(): MusicPlayerUiState {
        val isShuffled = audioPlayer.isShuffleEnabled
        val repeatMode = audioPlayer.repeatMode
        return _musicPlayerUiState.value.copy(
            isShuffleEnabled = isShuffled,
            repeatMode = repeatMode,
            hasNext = audioPlayer.hasNext(),
            hasPrevious = audioPlayer.hasPrevious(),
        )
    }

    private var observerJob: Job? = null
    private fun trackCurrentTrackPosition() {
        observerJob?.cancel()
        observerJob = viewModelScope.launch {
            while (isActive) {
                val currentPosition = audioPlayer.currentPositionMs
                val trackState = musicPlayerUiState.value.trackState
                if (trackState is TrackUiState.Found) {
                    _musicPlayerUiState.emit(
                        musicPlayerUiState.value.copy(
                            trackState = trackState.copy(
                                currentPositionMs = currentPosition
                            )
                        )
                    )
                }
                delay(100L)
            }
        }
    }

    private suspend fun observerPlayerState() {
        audioPlayer.playbackState.collectLatest {
            when (it) {
                PlaybackState.Playing -> {
                    val track = getTrackByUriUseCase(
                        audioPlayer.currentTrackUri() ?: ""
                    )?.toUiModel()

                    _musicPlayerUiState.emit(
                        musicPlayerUiState.value.copy(
                            isPlaying = true,
                            trackState = TrackUiState.Found(
                                track = track,
                                durationMs = track?.duration ?: 0L,
                                currentPositionMs = audioPlayer.currentPositionMs
                            )
                        )
                    )
                }

                PlaybackState.Paused -> {
                    val track = getTrackByUriUseCase(
                        audioPlayer.currentTrackUri() ?: ""
                    )?.toUiModel()

                    _musicPlayerUiState.emit(
                        createUiState().copy(
                            isPlaying = false,
                            trackState = TrackUiState.Found(
                                track = track,
                                durationMs = track?.duration ?: 0L,
                                currentPositionMs = audioPlayer.currentPositionMs
                            )
                        )
                    )
                }

                PlaybackState.SeekbarJump -> {
                    val trackState =
                        if (musicPlayerUiState.value.trackState is TrackUiState.Found) {
                            val track = getTrackByUriUseCase(
                                audioPlayer.currentTrackUri() ?: ""
                            )?.toUiModel()

                            if (track != null) {
                                TrackUiState.Found(
                                    track = track,
                                    durationMs = track.duration,
                                    currentPositionMs = audioPlayer.currentPositionMs
                                )
                            } else {
                                TrackUiState.NotFound
                            }
                        } else {
                            musicPlayerUiState.value.trackState
                        }
                    _musicPlayerUiState.emit(
                        createUiState().copy(
                            trackState = trackState
                        )
                    )
                }

                PlaybackState.TrackChange -> {
                    updateCurrentTrack()
                }

                PlaybackState.ShuffleModeChange -> {
                    val isShuffled = audioPlayer.isShuffleEnabled
                    Timber.d("Shuffle mode changed: $isShuffled")
                    _musicPlayerUiState.emit(
                        createUiState().copy(
                            isShuffleEnabled = isShuffled
                        )
                    )
                }

                PlaybackState.RepeatModeChange -> {
                    val repeatMode = audioPlayer.repeatMode
                    Timber.d("Repeat mode changed: $repeatMode")
                    _musicPlayerUiState.emit(
                        createUiState().copy(
                            repeatMode = repeatMode
                        )
                    )
                }
            }
        }
    }

    override fun onCleared() {
        audioPlayer.pause()
        super.onCleared()
    }
}

data class MusicPlayerUiState constructor(
    val isTrackLoaded: Boolean = false,
    val isPlaying: Boolean = false,
    val isMusicNotFound: Boolean = false,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val trackState: TrackUiState = TrackUiState.Idle,
)

sealed interface TrackUiState {
    data class Found constructor(
        val track: TrackUiModel? = null,
        val durationMs: Long = 0L,
        val currentPositionMs: Long = 0L,
    ) : TrackUiState

    data object NotFound : TrackUiState

    data object Idle : TrackUiState
}


sealed interface MusicPlayerIntent {
    data class PrepareAndPlay constructor(val trackId: Long, val trackUri: String) :
        MusicPlayerIntent

    data object LoadStateFromAudioPlayer : MusicPlayerIntent
    data object Play : MusicPlayerIntent
    data object Pause : MusicPlayerIntent
    data object Next : MusicPlayerIntent
    data object Previous : MusicPlayerIntent
    data class Seek constructor(val to: Long) : MusicPlayerIntent
    data class Shuffle constructor(val enable: Boolean) : MusicPlayerIntent
    data class ChangeRepeatMode constructor(val mode: com.seenu.dev.android.vibeplayer.domain.model.RepeatMode) :
        MusicPlayerIntent

    data object EnableShuffleAndPlay : MusicPlayerIntent
    data object RevertShuffleAndPlayFromStart : MusicPlayerIntent

    data object MarkFavorite : MusicPlayerIntent
    data object UnmarkFavorite : MusicPlayerIntent

}