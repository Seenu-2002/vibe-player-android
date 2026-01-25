package com.seenu.dev.android.vibeplayer.presentation.shared_vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PlaylistSharedViewModel : ViewModel() {

    private val _sideEffect: Channel<PlaylistSharedSideEffect> = Channel(
        Channel.BUFFERED
    )
    val sideEffect: Flow<PlaylistSharedSideEffect> = _sideEffect.receiveAsFlow()

    fun onIntent(intent: PlaylistSharedIntent) {
        viewModelScope.launch {
            when (intent) {
                is PlaylistSharedIntent.OnSongsAddedToPlaylist -> {
                    _sideEffect.send(
                        PlaylistSharedSideEffect.OnSongsAddedToPlaylist(intent.count)
                    )
                }
            }
        }
    }

}

sealed interface PlaylistSharedIntent {
    data class OnSongsAddedToPlaylist(val count: Int) : PlaylistSharedIntent
}

sealed interface PlaylistSharedSideEffect {
    data class OnSongsAddedToPlaylist(val count: Int) : PlaylistSharedSideEffect
}