package com.seenu.dev.android.vibeplayer.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "playlists")
data class PlaylistEntity constructor(
    @PrimaryKey(autoGenerate = true)
    val playlistId: Long,
    val name: String,
    val customImagePath: String? = null
)

@Entity(
    tableName = "playlist_track_cross_ref",
    primaryKeys = ["playlistId", "musicId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["playlistId"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MusicTrackEntity::class,
            parentColumns = ["musicId"],
            childColumns = ["musicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
)
data class PlaylistTrackCrossRef(
    val playlistId: Long,
    val musicId: Long
)

data class PlaylistWithTracksEntity(
    @Embedded
    val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "playlistId",
        entityColumn = "musicId",
    )
    val tracks: List<MusicTrackEntity>
)
