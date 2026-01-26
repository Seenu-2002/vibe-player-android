package com.seenu.dev.android.vibeplayer.domain.usecase

import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import org.koin.core.annotation.Single

@Single
class UpdateTrackFavouriteUseCase constructor(
    private val repository: MusicRepository
) {

    suspend operator fun invoke(trackId: Long, isFavourite: Boolean) =
        repository.updateTrackFavourite(trackId, isFavourite)
}