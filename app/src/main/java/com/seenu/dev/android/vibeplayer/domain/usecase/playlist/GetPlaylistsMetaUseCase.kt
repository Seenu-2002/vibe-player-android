package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class GetPlaylistsMetaUseCase constructor(
    private val repository: PlaylistRepository
) {

    operator fun invoke(): Flow<List<PlaylistMeta>> {
        return repository.getPlaylistMetaFlow()
    }

}