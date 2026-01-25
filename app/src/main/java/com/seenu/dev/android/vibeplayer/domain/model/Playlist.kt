package com.seenu.dev.android.vibeplayer.domain.model

data class Playlist constructor(
    val id: Long,
    val name: String
)

data class PlaylistMeta constructor(
    val playlist: Playlist,
    val songsCount: Int,
    val firstTrack: Track? = null,
)