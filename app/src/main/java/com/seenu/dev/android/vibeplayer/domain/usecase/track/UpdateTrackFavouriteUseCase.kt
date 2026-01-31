package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class UpdateTrackFavouriteUseCase constructor(
    private val repository: TrackRepository
) {

    suspend operator fun invoke(trackId: Long, isFavourite: Boolean) =
        repository.updateTrackFavourite(trackId, isFavourite)
}