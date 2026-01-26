package com.seenu.dev.android.vibeplayer.domain.usecase

import com.seenu.dev.android.vibeplayer.domain.model.Playlist
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import org.koin.core.annotation.Single

@Single
class GetFavoriteTracksPlaylistUseCase constructor(
    private val repository: MusicRepository
) {

    suspend operator fun invoke(): PlaylistMeta {
        val count = repository.getFavoriteTracksCount()
        return PlaylistMeta(
            playlist = Playlist(
                id = PlaylistMeta.FAVOURITE_PLAYLIST_ID,
                name = PlaylistMeta.FAVOURITE_PLAYLIST_NAME
            ),
            songsCount = count,
            firstTrack = null
        )
    }

}