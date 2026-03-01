package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class GetTrackByUriUseCase constructor(private val repository: TrackRepository) {

    suspend operator fun invoke(trackUri: String) =
        repository.getTrackByUri(trackUri)
}