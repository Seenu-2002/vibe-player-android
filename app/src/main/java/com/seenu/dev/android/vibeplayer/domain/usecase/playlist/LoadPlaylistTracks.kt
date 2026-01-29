package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import com.seenu.dev.android.vibeplayer.domain.usecase.player.LoadMediaItemsToPlayerUseCase
import org.koin.core.annotation.Single

@Single
class LoadPlaylistTracks constructor(
    private val repository: PlaylistRepository,
    private val loadMediaItemsToPlayerUseCase: LoadMediaItemsToPlayerUseCase,
) {

    suspend operator fun invoke(playlistId: Long): Int {
        val tracks = repository.getTracksForPlaylist(playlistId)
        loadMediaItemsToPlayerUseCase(tracks)
        return tracks.size
    }

}