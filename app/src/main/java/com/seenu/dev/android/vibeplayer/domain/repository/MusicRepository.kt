package com.seenu.dev.android.vibeplayer.domain.repository

import androidx.room.Query
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface MusicRepository {

    fun getAllScannedTracksFlow(): Flow<List<Track>>

    suspend fun getAllScannedTracks(): List<Track>

    suspend fun getScannedTracks(offset: Int, count: Int): List<Track>

    suspend fun getTrackById(trackId: Long): Track?
    fun getTrackByIdFlow(trackId: Long): Flow<Track?>
    suspend fun getTrackByUri(trackUri: String): Track?

    @Query("SELECT COUNT(*) FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracksCount(): Int

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracks(): List<Track>

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    fun getFavoriteTracksFlow(): Flow<List<Track>>

    suspend fun searchTracksByNameOrArtist(query: String): List<Track>

    suspend fun updateScannedMusicList(musicList: List<Track>)

    suspend fun scan(
        minDurationSeconds: Long,
        minFileSizeInKb: Long
    ): List<Track>

    suspend fun deleteTrackByIds(vararg trackId: Long)

    fun getPlaylistMetaFlow(): Flow<List<PlaylistMeta>>

    suspend fun createPlaylist(playlistName: String): Long

    suspend fun isPlaylistExists(playlistName: String): Boolean

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: Set<Long>)

    suspend fun updateTrackFavourite(trackId: Long, isFavourite: Boolean)

}