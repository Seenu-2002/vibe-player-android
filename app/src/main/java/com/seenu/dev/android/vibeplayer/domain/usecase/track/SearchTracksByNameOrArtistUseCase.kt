package com.seenu.dev.android.vibeplayer.domain.usecase.track

import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import org.koin.core.annotation.Single

@Single
class SearchTracksByNameOrArtistUseCase constructor(
    private val repository: TrackRepository
) {

    suspend operator fun invoke(query: String): List<Track> {
        return if (query.isBlank()) {
            repository.getAllScannedTracks()
        } else {
            repository.searchTracksByNameOrArtist(query)
        }
    }

}