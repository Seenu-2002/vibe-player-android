package com.seenu.dev.android.vibeplayer.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.seenu.dev.android.vibeplayer.data.model.MusicTrackEntity
import com.seenu.dev.android.vibeplayer.data.model.PlaylistMetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query("""
        SELECT t.* FROM music_track_table t
        INNER JOIN playlist_track_cross_ref pc on t.trackId = pc.trackId
        WHERE pc.playlistId = :playlistId
        ORDER BY pc.trackId
    """)
    fun getTracksForPlaylistFlow(playlistId: Long): Flow<List<MusicTrackEntity>>

    @Query("""
        SELECT t.* FROM music_track_table t
        INNER JOIN playlist_track_cross_ref pc on t.trackId = pc.trackId
        WHERE pc.playlistId = :playlistId
        ORDER BY pc.trackId
    """)
    fun getTracksForPlaylist(playlistId: Long): List<MusicTrackEntity>

    @Query("INSERT INTO playlists (name) VALUES (:playlistName)")
    suspend fun createPlaylist(playlistName: String): Long

    @Query("INSERT OR IGNORE INTO playlist_track_cross_ref (playlistId, trackId) VALUES (:playlistId, :trackId)")
    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long)

    @Transaction
    suspend fun addTracksToPlaylist(playlistId: Long, trackIds: Set<Long>) {
        trackIds.forEach { trackId ->
            addTrackToPlaylist(playlistId, trackId)
        }
    }

    @Transaction
    @Query(
        """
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
    """
    )
    fun getAllPlaylistMetaFlow(): Flow<List<PlaylistMetaEntity>>

    @Query("SELECT COUNT(*) FROM playlists WHERE name = :playlistName")
    suspend fun getPlaylistCountByName(playlistName: String): Long

    suspend fun isPlaylistExists(playlistName: String): Boolean {
        val count = getPlaylistCountByName(playlistName)
        return count > 0
    }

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
            
        WHERE p.playlistId = :playlistId
        GROUP BY p.playlistId
    """)
    suspend fun getPlaylistMetaById(playlistId: Long): PlaylistMetaEntity?

    @Query("DELETE FROM playlists WHERE playlistId = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Query("UPDATE playlists SET name = :newName WHERE playlistId = :playlistId")
    suspend fun updatePlaylistName(playlistId: Long, newName: String)

    @Query("UPDATE playlists SET customImagePath = :coverImagePath WHERE playlistId = :playlistId")
    suspend fun updatePlaylistCover(playlistId: Long, coverImagePath: String)

}