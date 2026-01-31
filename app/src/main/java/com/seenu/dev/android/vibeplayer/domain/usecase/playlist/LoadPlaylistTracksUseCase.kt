package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import com.seenu.dev.android.vibeplayer.domain.usecase.player.LoadMediaItemsToPlayerUseCase
import org.koin.core.annotation.Single

@Single
class LoadPlaylistTracksUseCase constructor(
    private val playlistRepository: PlaylistRepository,
    private val trackRepository: TrackRepository,
    private val loadMediaItemsToPlayerUseCase: LoadMediaItemsToPlayerUseCase,
) {

    suspend operator fun invoke(playlistId: Long): Int {
        val tracks = if (playlistId == PlaylistMeta.FAVOURITE_PLAYLIST_ID) {
            trackRepository.getFavoriteTracks()
        } else {
            playlistRepository.getTracksForPlaylist(playlistId)
        }
        loadMediaItemsToPlayerUseCase(tracks)
        return tracks.size
    }

}