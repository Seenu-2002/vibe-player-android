package com.seenu.dev.android.vibeplayer.domain.usecase

import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import org.koin.core.annotation.Single

@Single
class AddSongsToPlaylistUseCase constructor(
    private val repository: MusicRepository
) {

    suspend operator fun invoke(playlistId: Long, songIds: Set<Long>) {
        repository.addSongsToPlaylist(playlistId, songIds)
    }

}