package com.seenu.dev.android.vibeplayer.domain.model

data class Playlist constructor(
    val id: Long,
    val name: String,
    val customImagePath: String?
)

data class PlaylistMeta constructor(
    val playlist: Playlist,
    val songsCount: Int,
    val firstTrack: Track? = null,
) {
    companion object {
        const val FAVOURITE_PLAYLIST_ID = -1L
        const val FAVOURITE_PLAYLIST_NAME = "Favorites"
    }
}