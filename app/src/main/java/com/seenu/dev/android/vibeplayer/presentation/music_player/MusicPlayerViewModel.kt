package com.seenu.dev.android.vibeplayer.presentation.music_player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seenu.dev.android.vibeplayer.domain.audio.AudioPlayer
import com.seenu.dev.android.vibeplayer.domain.audio.PlaybackState
import com.seenu.dev.android.vibeplayer.domain.exceptions.PlaylistAlreadyExistException
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.model.RepeatMode
import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.usecase.player.LoadMediaItemsToPlayerUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.AddSongsToPlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.CreatePlaylistUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.track.GetAllTracksUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.track.GetTrackByUriUseCase
import com.seenu.dev.android.vibeplayer.domain.usecase.track.UpdateTrackFavouriteUseCase
import com.seenu.dev.android.vibeplayer.presentation.mapper.toUiModel
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import com.seenu.dev.android.vibeplayer.domain.usecase.playlist.GetPlaylistsMetaUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import timber.log.Timber

// FIXME: Break player actions and screen actions into separate viewmodel
@KoinViewModel
class MusicPlayerViewModel constructor(
    private val audioPlayer: AudioPlayer,
    private val loadMediaItemsToPlayerUseCase: LoadMediaItemsToPlayerUseCase,
    private val getAllTracksUseCase: GetAllTracksUseCase,
    private val updateFavoriteUseCase: UpdateTrackFavouriteUseCase,
    private val getTrackByUriUseCase: GetTrackByUriUseCase,
    private val getPlaylistsMetaUseCase: GetPlaylistsMetaUseCase,
    private val createPlaylistUseCase: CreatePlaylistUseCase,
    private val addSongsToPlaylistUseCase: AddSongsToPlaylistUseCase
) : ViewModel() {

    private val _uiState: MutableStateFlow<MusicPlayerUiState> =
        MutableStateFlow(MusicPlayerUiState())
    val uiState: StateFlow<MusicPlayerUiState> = _uiState.asStateFlow()

    private val _sideEffect: MutableSharedFlow<MusicPlayerSideEffect> = MutableSharedFlow()
    val sideEffect: SharedFlow<MusicPlayerSideEffect> = _sideEffect.asSharedFlow()

    init {
        viewModelScope.launch {
            observerPlayerState()
        }
    }

    private var playlistCollectJob: Job? = null

    fun onIntent(intent: MusicPlayerIntent) {
        viewModelScope.launch {
            when (intent) {
                is MusicPlayerIntent.LoadTracksToPlayer -> {
                    _uiState.emit(
                        uiState.value.copy(
                            loadTrackState = LoadTracksState.Loading
                        )
                    )
                    try {
                        loadMediaItemsToPlayerUseCase(
                            intent.tracks
                        )
                        _uiState.emit(
                            uiState.value.copy(
                                loadTrackState = LoadTracksState.Loaded
                            )
                        )
                    } catch(exp: Exception) {
                        exp.printStackTrace()
                        _uiState.emit(
                            uiState.value.copy(
                                loadTrackState = LoadTracksState.Error
                            )
                        )
                    }
                }

                is MusicPlayerIntent.PlayTrack -> {
                    updateTrack(trackUri = intent.trackUri)
                }

                MusicPlayerIntent.LoadStateFromAudioPlayer -> {
                    // do nothing
                }

                MusicPlayerIntent.Play -> {
                    audioPlayer.play()
                }

                MusicPlayerIntent.PlayFirstTrack -> {
                    audioPlayer.playTrack(0)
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
                    val trackState = uiState.value.trackState
                    if (trackState is TrackUiState.Found) {
                        val track = trackState.track ?: return@launch
                        updateFavoriteUseCase(track.id, true)
                        _uiState.emit(
                            uiState.value.copy(
                                trackState = trackState.copy(
                                    track = track.copy(
                                        isFavorite = true
                                    )
                                )
                            )
                        )
                        _sideEffect.emit(MusicPlayerSideEffect.SongAddedToFavorites)
                    }
                }

                MusicPlayerIntent.UnmarkFavorite -> {
                    val trackState = uiState.value.trackState
                    if (trackState is TrackUiState.Found) {
                        val track = trackState.track ?: return@launch
                        updateFavoriteUseCase(track.id, false)
                        _uiState.emit(
                            uiState.value.copy(
                                trackState = trackState.copy(
                                    track = track.copy(
                                        isFavorite = false
                                    )
                                )
                            )
                        )
                        _sideEffect.emit(MusicPlayerSideEffect.SongRemovedFromFavorites)
                    }
                }

                is MusicPlayerIntent.ShowPlaylistList -> {
                    viewModelScope.launch {
                        if (playlistCollectJob != null) {
                            playlistCollectJob?.cancel()
                            playlistCollectJob = null
                        }
                        playlistCollectJob = viewModelScope.launch {
                            getPlaylistsMetaUseCase().collectLatest { playlists ->
                                _uiState.value = _uiState.value.copy(
                                    playlistListState = PlaylistListState(playlists)
                                )
                            }
                        }
                    }
                }

                is MusicPlayerIntent.HidePlaylistList -> {
                    _uiState.value = _uiState.value.copy(
                        playlistListState = null
                    )
                    if (playlistCollectJob != null) {
                        playlistCollectJob?.cancel()
                        playlistCollectJob = null
                    }
                }

                MusicPlayerIntent.OpenCreatePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        createPlaylistState = CreatePlaylistState()
                    )
                }

                is MusicPlayerIntent.UpdatePlaylistName -> {
                    val currentState = _uiState.value.createPlaylistState
                    if (currentState != null) {
                        _uiState.value = _uiState.value.copy(
                            createPlaylistState = currentState.copy(
                                name = intent.name
                            )
                        )
                    }
                }

                MusicPlayerIntent.CloseCreatePlaylistSheet -> {
                    _uiState.value = _uiState.value.copy(
                        createPlaylistState = null
                    )
                }

                is MusicPlayerIntent.CreatePlaylistAndAddSong -> {
                    try {
                        val playlistId = createPlaylistUseCase(
                            intent.name
                        )
                        if (playlistCollectJob != null) {
                            playlistCollectJob?.cancel()
                            playlistCollectJob = null
                        }

                        addSongsToPlaylistUseCase(
                            playlistId,
                            setOf(intent.trackId)
                        )
                        _uiState.value = _uiState.value.copy(
                            createPlaylistState = null,
                            playlistListState = null,
                        )
                        _sideEffect.emit(
                            MusicPlayerSideEffect.OnSongAddedToPlaylist(
                                playlistName = intent.name
                            )
                        )
                    } catch (exp: PlaylistAlreadyExistException) {
                        exp.printStackTrace()
                        _uiState.value = _uiState.value.copy(
                            createPlaylistState = null,
                        )
                        _sideEffect.emit(
                            MusicPlayerSideEffect.PlaylistAlreadyExists(
                                playlistName = intent.name
                            )
                        )
                    }
                }

                is MusicPlayerIntent.AddTrackToPlaylist -> {
                    addSongsToPlaylistUseCase(
                        intent.playlistMeta.playlist.id,
                        setOf(intent.trackId)
                    )
                    _uiState.value = _uiState.value.copy(
                        playlistListState = null
                    )
                    _sideEffect.emit(
                        MusicPlayerSideEffect.OnSongAddedToPlaylist(
                            playlistName = intent.playlistMeta.playlist.name
                        )
                    )
                }
            }
        }
    }

    private suspend fun updateTrack(trackUri: String?) {
        if (trackUri == null) {
            _uiState.emit(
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
            _uiState.emit(
                MusicPlayerUiState(
                    isMusicNotFound = true,
                    isTrackLoaded = false
                )
            )
        } else {
            _uiState.emit(
                createUiState().copy(
                    isMusicNotFound = false,
                    isTrackLoaded = true
                )
            )

            audioPlayer.playTrack(
                uri = track.filePath
            )
            trackCurrentTrackPosition()
            _uiState.emit(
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
        _uiState.emit(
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

    private fun shuffleAndPlay() {
        audioPlayer.shuffle(true)
        audioPlayer.playRandomTrack()
    }

    private suspend fun updateCurrentTrack() {

        val trackUri = audioPlayer.currentTrackUri()
        if (trackUri == null) {
            _uiState.emit(
                _uiState.value.copy(
                    trackState = TrackUiState.NotFound,
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious()
                )
            )
            return
        }

        val track = getTrackByUriUseCase(trackUri)?.toUiModel()

        if (track == null) {
            _uiState.emit(
                _uiState.value.copy(
                    trackState = TrackUiState.NotFound,
                    hasNext = audioPlayer.hasNext(),
                    hasPrevious = audioPlayer.hasPrevious()
                )
            )
        } else {
            _uiState.emit(
                _uiState.value.copy(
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
        return _uiState.value.copy(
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
                val trackState = uiState.value.trackState
                if (trackState is TrackUiState.Found) {
                    _uiState.emit(
                        uiState.value.copy(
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

                    _uiState.emit(
                        uiState.value.copy(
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

                    _uiState.emit(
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
                        if (uiState.value.trackState is TrackUiState.Found) {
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
                            uiState.value.trackState
                        }
                    _uiState.emit(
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
                    _uiState.emit(
                        createUiState().copy(
                            isShuffleEnabled = isShuffled
                        )
                    )
                }

                PlaybackState.RepeatModeChange -> {
                    val repeatMode = audioPlayer.repeatMode
                    Timber.d("Repeat mode changed: $repeatMode")
                    _uiState.emit(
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
    val loadTrackState: LoadTracksState = LoadTracksState.Idle,
    val createPlaylistState: CreatePlaylistState? = null,
    val playlistListState: PlaylistListState? = null
)

data class CreatePlaylistState(val name: String = "")

data class PlaylistListState(val playlists: List<PlaylistMeta>)

enum class LoadTracksState {
    Idle,
    Loading,
    Loaded,
    Error
}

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
    data class LoadTracksToPlayer(val tracks: List<Track>) : MusicPlayerIntent
    data class PlayTrack constructor(val trackId: Long, val trackUri: String) :
        MusicPlayerIntent
    data object LoadStateFromAudioPlayer : MusicPlayerIntent
    data object PlayFirstTrack : MusicPlayerIntent
    data object Play : MusicPlayerIntent
    data object Pause : MusicPlayerIntent
    data object Next : MusicPlayerIntent
    data object Previous : MusicPlayerIntent
    data class Seek constructor(val to: Long) : MusicPlayerIntent
    data class Shuffle constructor(val enable: Boolean) : MusicPlayerIntent
    data class ChangeRepeatMode constructor(val mode: RepeatMode) :
        MusicPlayerIntent
    data object EnableShuffleAndPlay : MusicPlayerIntent
    data object RevertShuffleAndPlayFromStart : MusicPlayerIntent
    data object MarkFavorite : MusicPlayerIntent
    data object UnmarkFavorite : MusicPlayerIntent
    data object ShowPlaylistList : MusicPlayerIntent
    data object HidePlaylistList : MusicPlayerIntent
    data object OpenCreatePlaylistSheet : MusicPlayerIntent
    data class UpdatePlaylistName(val name: String) : MusicPlayerIntent
    data class CreatePlaylistAndAddSong(val name: String, val trackId: Long) : MusicPlayerIntent
    data object CloseCreatePlaylistSheet : MusicPlayerIntent
    data class AddTrackToPlaylist(val playlistMeta: PlaylistMeta, val trackId: Long) : MusicPlayerIntent

}

sealed interface MusicPlayerSideEffect {
    data object SongAddedToFavorites : MusicPlayerSideEffect
    data object SongRemovedFromFavorites : MusicPlayerSideEffect
    data class OnSongAddedToPlaylist(val playlistName: String) : MusicPlayerSideEffect
    data class PlaylistAlreadyExists(val playlistName: String) : MusicPlayerSideEffect
}