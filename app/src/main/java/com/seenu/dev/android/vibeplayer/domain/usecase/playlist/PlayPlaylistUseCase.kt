package com.seenu.dev.android.vibeplayer.domain.usecase.playlist

import com.seenu.dev.android.vibeplayer.domain.audio.AudioPlayer
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import org.koin.core.annotation.Single

@Single
class PlayPlaylistUseCase constructor(
    private val repository: PlaylistRepository,
    private val audioPlayer: AudioPlayer
) {

    suspend operator fun invoke(playlistId: Long) {
        val tracks = repository.getTracksForPlaylist(playlistId)
        if (tracks.isNotEmpty()) {
            audioPlayer.loadTracks(
                tracks.map { it.filePath }
            )
            audioPlayer.playTrack(0)
        }
    }

}