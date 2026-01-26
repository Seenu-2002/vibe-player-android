package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class GetAllTracksUseCase constructor(
    private val repository: TrackRepository
) {

    suspend operator fun invoke() =
        repository.getAllScannedTracks()

}