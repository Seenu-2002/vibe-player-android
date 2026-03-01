package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.model.Playlist
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class GetFavoriteTracksPlaylistUseCase constructor(
    private val repository: TrackRepository
) {

    suspend operator fun invoke(): PlaylistMeta {
        val count = repository.getFavoriteTracksCount()
        return PlaylistMeta(
            playlist = Playlist(
                id = PlaylistMeta.FAVOURITE_PLAYLIST_ID,
                name = PlaylistMeta.FAVOURITE_PLAYLIST_NAME,
                customImagePath = null
            ),
            songsCount = count,
            firstTrack = null
        )
    }

}