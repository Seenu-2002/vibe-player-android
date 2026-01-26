package com.seenu.dev.android.vibeplayer.domain.usecase

import com.seenu.dev.android.vibeplayer.domain.repository.MusicRepository
import org.koin.core.annotation.Single

@Single
class GetTrackByUriUseCase constructor(private val repository: MusicRepository) {

    suspend operator fun invoke(trackUri: String) =
        repository.getTrackByUri(trackUri)
}