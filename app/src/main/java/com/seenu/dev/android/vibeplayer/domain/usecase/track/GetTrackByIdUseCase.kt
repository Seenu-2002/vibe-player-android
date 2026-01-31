package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class GetTrackByIdUseCase constructor(
    private val repository: TrackRepository
) {

    suspend operator fun invoke(trackId: Long): Track? =
        repository.getTrackById(trackId)

}