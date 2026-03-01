package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import org.koin.core.annotation.Single

@Single
class GetPlaylistTracksUseCase constructor(
    private val repository: PlaylistRepository
) {

    operator fun invoke(playlistId: Long) =
        repository.getTracksForPlaylistFlow(playlistId)

}