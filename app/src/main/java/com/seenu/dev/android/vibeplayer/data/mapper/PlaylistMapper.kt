package com.seenu.dev.android.vibeplayer.data.mapper

import com.seenu.dev.android.vibeplayer.data.model.PlaylistEntity
import com.seenu.dev.android.vibeplayer.data.model.PlaylistMetaEntity
import com.seenu.dev.android.vibeplayer.domain.model.Playlist
import com.seenu.dev.android.vibeplayer.domain.model.PlaylistMeta

fun PlaylistEntity.toDomain() = Playlist(
    id = this.playlistId,
    name = this.name,
    customImagePath = this.customImagePath
)

fun Playlist.toEntity() = PlaylistEntity(
    playlistId = this.id,
    name = this.name,
    customImagePath = this.customImagePath
)

fun PlaylistMetaEntity.toDomain() = PlaylistMeta(
    playlist = this.playlistEntity.toDomain(),
    songsCount = this.songCount,
    firstTrack = this.firstTrack?.toDomain()
)

fun PlaylistMeta.toEntity() = PlaylistMetaEntity(
    playlistEntity = this.playlist.toEntity(),
    songCount = this.songsCount,
    firstTrack = this.firstTrack?.toEntity()
)