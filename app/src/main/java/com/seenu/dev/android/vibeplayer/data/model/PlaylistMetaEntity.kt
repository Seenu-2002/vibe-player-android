package com.seenu.dev.android.vibeplayer.data.model

import androidx.room.Embedded

data class PlaylistMetaEntity constructor(
    @Embedded
    val playlistEntity: PlaylistEntity,
    val songCount: Int,
    @Embedded(prefix = "firstTrack_")
    val firstTrack: MusicTrackEntity? = null,
)