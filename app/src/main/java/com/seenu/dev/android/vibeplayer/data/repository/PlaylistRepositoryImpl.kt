package com.seenu.dev.android.vibeplayer.data.repository

import com.seenu.dev.android.vibeplayer.data.local.PlaylistDao
import com.seenu.dev.android.vibeplayer.data.mapper.toDomain
import com.seenu.dev.android.vibeplayer.di.IoDispatcher
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta
import com.seenu.dev.android.vibeplayer.domain.model.Track
import com.seenu.dev.android.vibeplayer.domain.repository.playlist.PlaylistRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Single

@Single(binds = [PlaylistRepository::class])
class PlaylistRepositoryImpl constructor(
    private val dao: PlaylistDao,
    @IoDispatcher
    private val ioDispatcher: CoroutineDispatcher,
) : PlaylistRepository {

    override fun getPlaylistMetaFlow(): Flow<List<PlaylistMeta>> {
        return dao.getAllPlaylistMetaFlow()
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun createPlaylist(playlistName: String): Long {
        return dao.createPlaylist(
            playlistName = playlistName
        )
    }

    override suspend fun isPlaylistExists(playlistName: String): Boolean {
        return dao.isPlaylistExists(playlistName)
    }

    override suspend fun addSongsToPlaylist(playlistId: Long, songIds: Set<Long>) {
        return dao.addTracksToPlaylist(
            playlistId = playlistId,
            trackIds = songIds
        )
    }

    override fun getTracksForPlaylistFlow(playlistId: Long): Flow<List<Track>> {
        return dao.getTracksForPlaylistFlow(playlistId)
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getTracksForPlaylist(playlistId: Long): List<Track> {
        return withContext(ioDispatcher) {
            dao.getTracksForPlaylist(playlistId)
                .map { it.toDomain() }
        }
    }

    override suspend fun getPlaylistMetaById(playlistId: Long): PlaylistMeta? {
        return dao.getPlaylistMetaById(playlistId)?.toDomain()
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        return dao.deletePlaylistById(playlistId)
    }

    override suspend fun updatePlaylistName(playlistId: Long, newName: String) {
        return dao.updatePlaylistName(playlistId, newName)
    }

    override suspend fun updatePlaylistCover(playlistId: Long, coverPath: String) {
        return dao.updatePlaylistCover(playlistId, coverPath)
    }

}