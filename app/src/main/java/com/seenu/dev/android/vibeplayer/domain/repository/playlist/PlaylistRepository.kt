package com.seenu.dev.android.vibeplayer.domain.repository.playlist

import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {

    suspend fun createPlaylist(playlistName: String): Long

    fun getPlaylistMetaFlow(): Flow<List<PlaylistMeta>>

    suspend fun isPlaylistExists(playlistName: String): Boolean

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: Set<Long>)

    fun getTracksForPlaylistFlow(playlistId: Long): Flow<List<Track>>

    suspend fun getPlaylistMetaById(playlistId: Long): PlaylistMeta?

}