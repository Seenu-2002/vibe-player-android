package com.seenu.dev.android.vibeplayer.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.seenu.dev.android.vibeplayer.data.model.MusicTrackEntity
import com.seenu.dev.android.vibeplayer.data.model.PlaylistMetaEntity
import com.seenu.dev.android.vibeplayer.domain.model.Track
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {

    @Query(
        "SELECT * FROM music_track_table"
    )
    fun getAllScannedTracksFlow(): Flow<List<MusicTrackEntity>>

    @Query(
        "SELECT * FROM music_track_table"
    )
    suspend fun getScannedTracks(): List<MusicTrackEntity>

    @Query(
        "SELECT * FROM music_track_table WHERE name LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%'"
    )
    suspend fun searchTracksByNameOrArtist(query: String): List<MusicTrackEntity>

    @Query(
        "SELECT * FROM music_track_table LIMIT :count OFFSET :offset"
    )
    suspend fun getScannedTracks(offset: Int = 0, count: Int = 100): List<MusicTrackEntity>

    @Query(
        "SELECT * FROM music_track_table WHERE trackId = :id LIMIT 1"
    )
    suspend fun getTrackById(id: Long): MusicTrackEntity?

    @Query(
        "SELECT * FROM music_track_table WHERE trackId = :id LIMIT 1"
    )
    fun getTrackByIdFlow(id: Long): Flow<MusicTrackEntity?>

    @Query(
        "SELECT * FROM music_track_table WHERE path = :trackUri LIMIT 1"
    )
    suspend fun getTrackByUri(trackUri: String): MusicTrackEntity?

    @Transaction
    suspend fun updateAllInsertedTracks(tracks: List<MusicTrackEntity>) {
        insert(tracks)
        val ids = tracks.map { it.trackId }
        deleteIfNotPresent(ids)
    }

    @Upsert()
    suspend fun insert(music: List<MusicTrackEntity>)

    @Delete
    suspend fun delete(entity: MusicTrackEntity)

    @Query(
        "DELETE FROM music_track_table WHERE trackId IN (:ids)"
    )
    suspend fun deleteByIds(ids: List<Long>)

    @Query(
        "DELETE FROM music_track_table WHERE trackId NOT IN (:ids)"
    )
    suspend fun deleteIfNotPresent(ids: List<Long>)

    @Query("DELETE FROM music_track_table WHERE trackId IN (:ids)")
    suspend fun deleteAll(ids: List<Long>)

    @Transaction
    @Query("""
        SELECT
            p.*,
            COUNT(pc.trackId) AS songCount,
    
            t.trackId   AS firstTrack_trackId,
            t.musicId   AS firstTrack_musicId,
            t.name      AS firstTrack_name,
            t.path      AS firstTrack_path,
            t.artist    AS firstTrack_artist,
            t.albumId   AS firstTrack_albumId,
            t.album     AS firstTrack_album,
            t.size      AS firstTrack_size,
            t.duration  AS firstTrack_duration,
            t.isFavorite AS firstTrack_isFavorite
    
        FROM playlists p
        LEFT JOIN playlist_track_cross_ref pc
            ON p.playlistId = pc.playlistId
    
        LEFT JOIN music_track_table t
            ON t.trackId = (
                SELECT pc2.trackId
                FROM playlist_track_cross_ref pc2
                WHERE pc2.playlistId = p.playlistId
                ORDER BY pc2.trackId
                LIMIT 1
            )
    
        GROUP BY p.playlistId
    """)
    fun getAllPlaylistMetaFlow(): Flow<List<PlaylistMetaEntity>>

    @Query("INSERT INTO playlists (name) VALUES (:playlistName)")
    suspend fun createPlaylist(playlistName: String): Long

    @Query("INSERT INTO playlist_track_cross_ref (playlistId, trackId) VALUES (:playlistId, :trackId)")
    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long)

    @Transaction
    suspend fun addTracksToPlaylist(playlistId: Long, trackIds: Set<Long>) {
        trackIds.forEach { trackId ->
            addTrackToPlaylist(playlistId, trackId)
        }
    }

    @Query("SELECT COUNT(*) FROM playlists WHERE name = :playlistName")
    suspend fun getPlaylistCountByName(playlistName: String): Long

    suspend fun isPlaylistExists(playlistName: String): Boolean {
        val count = getPlaylistCountByName(playlistName)
        return count > 0
    }

    @Query(
        "UPDATE music_track_table SET isFavorite = :isFavourite WHERE trackId = :trackId"
    )
    suspend fun updateTrackFavourite(trackId: Long, isFavourite: Boolean)

    @Query("SELECT COUNT(*) FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracksCount(): Int

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracks(): List<MusicTrackEntity>

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    fun getFavoriteTracksFlow(): Flow<List<MusicTrackEntity>>

}