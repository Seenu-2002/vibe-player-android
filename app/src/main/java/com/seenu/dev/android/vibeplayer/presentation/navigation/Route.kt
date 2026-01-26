package com.seenu.dev.android.vibeplayer.presentation.navigation

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import com.seenu.dev.android.vibeplayer.presentation.model.TrackUiModel
import kotlinx.serialization.Serializable

@Immutable
@Serializable
sealed interface Route : NavKey {
    @Serializable

    data object Permission : Route

    @Serializable

    data object MusicList : Route


    @Serializable
    data class MusicPlayer constructor(val trackId: Long, val trackUri: String, val isFromMiniPlayer: Boolean) : Route

    @Serializable

    data object ScanMusic : Route

    @Serializable
    data object TrackSearch : Route

    @Serializable
    data class AddSongsToPlaylist constructor(val playlistId: Long, val playlistName: String) : Route

    @Serializable
    data class PlaylistDetail constructor(val playlistId: Long) : Route

}