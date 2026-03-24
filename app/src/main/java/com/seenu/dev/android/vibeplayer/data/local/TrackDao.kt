package com.seenu.dev.android.vibeplayer.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.seenu.dev.android.vibeplayer.data.model.MusicTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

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
        "SELECT * FROM music_track_table WHERE musicId = :id LIMIT 1"
    )
    suspend fun getTrackById(id: Long): MusicTrackEntity?

    @Query(
        "SELECT * FROM music_track_table WHERE musicId = :id LIMIT 1"
    )
    fun getTrackByIdFlow(id: Long): Flow<MusicTrackEntity?>

    @Query(
        "SELECT * FROM music_track_table WHERE path = :trackUri LIMIT 1"
    )
    suspend fun getTrackByUri(trackUri: String): MusicTrackEntity?

    @Transaction
    suspend fun updateAllInsertedTracks(tracks: List<MusicTrackEntity>) {
        insert(tracks)
        val ids = tracks.map { it.musicId }
        deleteIfNotPresent(ids)
    }

    @Upsert()
    suspend fun insert(music: List<MusicTrackEntity>)

    @Delete
    suspend fun delete(entity: MusicTrackEntity)

    @Query(
        "DELETE FROM music_track_table WHERE musicId IN (:ids)"
    )
    suspend fun deleteByIds(ids: List<Long>)

    @Query(
        "DELETE FROM music_track_table WHERE musicId NOT IN (:ids)"
    )
    suspend fun deleteIfNotPresent(ids: List<Long>)

    @Query("DELETE FROM music_track_table WHERE musicId IN (:ids)")
    suspend fun deleteAll(ids: List<Long>)

    @Query(
        "UPDATE music_track_table SET isFavorite = :isFavourite WHERE musicId = :trackId"
    )
    suspend fun updateTrackFavourite(trackId: Long, isFavourite: Boolean)

    @Query("SELECT COUNT(*) FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracksCount(): Int

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    suspend fun getFavoriteTracks(): List<MusicTrackEntity>

    @Query("SELECT * FROM music_track_table WHERE isFavorite = 1")
    fun getFavoriteTracksFlow(): Flow<List<MusicTrackEntity>>

}
