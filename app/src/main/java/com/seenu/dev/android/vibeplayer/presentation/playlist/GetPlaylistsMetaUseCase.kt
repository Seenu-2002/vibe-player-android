package com.seenu.dev.android.vibeplayer.presentation.playlist

import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Single

@Single
class GetPlaylistsMetaUseCase constructor(
    private val repository: MusicRepository
) {

    operator fun invoke(): Flow<List<PlaylistMeta>> {
        return repository.getPlaylistMetaFlow()
    }

}