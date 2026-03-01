package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import org.koin.core.annotation.Single

@Single
class ChangePlaylistCoverImageUseCase constructor(
    private val repository: PlaylistRepository
) {

    suspend operator fun invoke(playlistId: Long, coverPath: String) {
        repository.updatePlaylistCover(playlistId, coverPath)
    }

}