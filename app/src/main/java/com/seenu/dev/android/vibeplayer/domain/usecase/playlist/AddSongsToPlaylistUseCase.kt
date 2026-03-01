package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import org.koin.core.annotation.Single

@Single
class AddSongsToPlaylistUseCase constructor(
    private val repository: PlaylistRepository
) {

    suspend operator fun invoke(playlistId: Long, songIds: Set<Long>) {
        repository.addSongsToPlaylist(playlistId, songIds)
    }

}