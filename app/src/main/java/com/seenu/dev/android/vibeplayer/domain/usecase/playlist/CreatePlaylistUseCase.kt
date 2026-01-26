package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.exceptions.PlaylistAlreadyExistException
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import org.koin.core.annotation.Single

@Single
class CreatePlaylistUseCase constructor(
    private val repository: PlaylistRepository
) {

    suspend operator fun invoke(name: String): Long {
        if (name.isBlank()) {
            throw IllegalArgumentException("Playlist name cannot be blank")
        }

        if (repository.isPlaylistExists(name)) {
            throw PlaylistAlreadyExistException(name)
        }

        return repository.createPlaylist(name)
    }

}
