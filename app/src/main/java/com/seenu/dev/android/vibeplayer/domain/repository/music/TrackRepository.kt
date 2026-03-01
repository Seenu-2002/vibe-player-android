package com.seenu.dev.android.vibeplayer.domain.repository.music

import com.seenu.dev.android.vibeplayer.domain.model.Track
import kotlinx.coroutines.flow.Flow

interface TrackRepository {

    fun getAllScannedTracksFlow(): Flow<List<Track>>

    suspend fun getAllScannedTracks(): List<Track>

    suspend fun getScannedTracks(offset: Int, count: Int): List<Track>

    suspend fun getTrackById(trackId: Long): Track?
    fun getTrackByIdFlow(trackId: Long): Flow<Track?>
    suspend fun getTrackByUri(trackUri: String): Track?

    suspend fun getFavoriteTracksCount(): Int

    suspend fun getFavoriteTracks(): List<Track>

    fun getFavoriteTracksFlow(): Flow<List<Track>>

    suspend fun searchTracksByNameOrArtist(query: String): List<Track>

    suspend fun updateScannedMusicList(musicList: List<Track>)

    suspend fun scan(
        minDurationSeconds: Long,
        minFileSizeInKb: Long
    ): List<Track>

    suspend fun deleteTrackByIds(vararg trackId: Long)

    suspend fun updateTrackFavourite(trackId: Long, isFavourite: Boolean)

}