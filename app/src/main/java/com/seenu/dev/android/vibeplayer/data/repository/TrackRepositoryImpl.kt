package com.seenu.dev.android.vibeplayer.data.repository

import com.seenu.dev.android.vibeplayer.data.local.TrackDao
import com.seenu.dev.android.vibeplayer.data.mapper.toDomain
import com.seenu.dev.android.vibeplayer.data.mapper.toEntity
import com.seenu.dev.android.vibeplayer.data.model.MusicTrackEntity
import com.seenu.dev.android.vibeplayer.data.source.LocalMusicScanner
import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.repository.music.TrackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single(binds = [TrackRepository::class])
class TrackRepositoryImpl constructor(
    private val dao: TrackDao,
    private val localMusicScanner: LocalMusicScanner
) : TrackRepository {

    override fun getAllScannedTracksFlow(): Flow<List<Track>> {
        return dao.getAllScannedTracksFlow()
            .map { list -> list.map(MusicTrackEntity::toDomain) }
    }

    override suspend fun getAllScannedTracks(): List<Track> {
        return dao.getScannedTracks().map { it.toDomain() }
    }

    override suspend fun getScannedTracks(offset: Int, count: Int): List<Track> {
        return dao.getScannedTracks(offset, count).map { it.toDomain() }
    }

    override suspend fun getTrackById(trackId: Long): Track? {
        return dao.getTrackById(trackId)?.toDomain()
    }

    override fun getTrackByIdFlow(trackId: Long): Flow<Track?> {
        return dao.getTrackByIdFlow(trackId).map { it?.toDomain() }
    }

    override suspend fun getTrackByUri(trackUri: String): Track? {
        return dao.getTrackByUri(trackUri)?.toDomain()
    }

    override suspend fun getFavoriteTracks(): List<Track> {
        return dao.getFavoriteTracks().map { it.toDomain() }
    }

    override fun getFavoriteTracksFlow(): Flow<List<Track>> {
        return dao.getFavoriteTracksFlow()
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getFavoriteTracksCount(): Int {
        return dao.getFavoriteTracksCount()
    }

    override suspend fun searchTracksByNameOrArtist(query: String): List<Track> {
        return dao.searchTracksByNameOrArtist(query).map { it.toDomain() }
    }

    override suspend fun updateScannedMusicList(musicList: List<Track>) {
        return dao.updateAllInsertedTracks(musicList.map { it.toEntity() })
    }

    override suspend fun scan(
        minDurationSeconds: Long,
        minFileSizeInKb: Long
    ): List<Track> {
        return withContext(Dispatchers.IO) {
            localMusicScanner.scanMusic(
                minDurationMs = minDurationSeconds * 1000,
                minFileSizeInBytes = minFileSizeInKb * 1024
            ).map { it.toDomain() }
        }
    }

    override suspend fun deleteTrackByIds(vararg trackId: Long) {
        dao.deleteByIds(trackId.toList())
    }

    override suspend fun updateTrackFavourite(trackId: Long, isFavourite: Boolean) {
        return dao.updateTrackFavourite(trackId, isFavourite)
    }

}