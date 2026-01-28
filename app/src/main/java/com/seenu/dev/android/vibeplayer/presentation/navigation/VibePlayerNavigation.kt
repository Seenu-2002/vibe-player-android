package com.seenu.dev.android.vibeplayer.presentation.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.seenu.dev.android.vibeplayer.presentation.music_list.MusicListScreen
import com.seenu.dev.android.vibeplayer.presentation.music_player.MusicPlayerScreen
import com.seenu.dev.android.vibeplayer.presentation.permission.PermissionScreen
import com.seenu.dev.android.vibeplayer.presentation.playlist.AddSongsToPlaylistScreen
import com.seenu.dev.android.vibeplayer.presentation.playlist_detail.PlaylistDetailScreen
import com.seenu.dev.android.vibeplayer.presentation.scan_music_config.ScanMusicScreen
import com.seenu.dev.android.vibeplayer.presentation.search.TrackSearchScreen
import kotlin.collections.removeLastOrNull

@Composable
fun VibePlayerNavigation(startRoute: Route) {
    SharedTransitionLayout {
        val backstack = rememberNavBackStack(startRoute)
        NavDisplay(
            backStack = backstack,
            modifier = Modifier.fillMaxSize(),
            onBack = { backstack.removeLastOrNull() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            sharedTransitionScope = this,
            entryProvider = { key ->
                when (key) {
                    Route.Permission -> {
                        NavEntry(key) {
                            PermissionScreen(onAllowed = {
                                backstack.clear()
                                backstack.add(Route.MusicList)
                            })
                        }
                    }

                    Route.MusicList -> {
                        NavEntry(key) {
                            MusicListScreen(openAddSongsToPlaylistScreen = { id, name ->
                                backstack.add(
                                    Route.AddSongsToPlaylist(
                                        playlistId = id,
                                        playlistName = name
                                    )
                                )
                            }, onPlay = { track ->
                                val route = Route.MusicPlayer(
                                    trackId = track.id,
                                    trackUri = track.filePath,
                                    isFromMiniPlayer = false
                                )
                                backstack.add(route)
                            }, onScanMusic = {
                                backstack.add(Route.ScanMusic)
                            }, onSearch = {
                                backstack.add(Route.TrackSearch)
                            }, openNowPlayingScreen = {
                                val route = Route.MusicPlayer(
                                    trackId = -1L,
                                    trackUri = "",
                                    isFromMiniPlayer = true
                                )
                                backstack.add(route)
                            }, openPlaylistDetailScreen = { playlistId ->
                                backstack.add(Route.PlaylistDetail(playlistId = playlistId))
                            })
                        }
                    }

                    is Route.MusicPlayer -> {
                        NavEntry(key) {
                            MusicPlayerScreen(
                                trackId = key.trackId,
                                trackUri = key.trackUri,
                                isFromMiniPlayer = key.isFromMiniPlayer,
                                onNavigateUp = {
                                    backstack.removeLastOrNull()
                                }
                            )
                        }
                    }

                    Route.ScanMusic -> {
                        NavEntry(key) {
                            ScanMusicScreen(
                                onScanCompleted = {
                                    backstack.removeLastOrNull()
                                },
                                onNavigateUp = {
                                    backstack.removeLastOrNull()
                                }
                            )
                        }
                    }

                    Route.TrackSearch -> {
                        NavEntry(key) {
                            TrackSearchScreen(onNavigateUp = {
                                backstack.removeLastOrNull()
                            })
                        }
                    }

                    is Route.AddSongsToPlaylist -> {
                        NavEntry(key) {
                            AddSongsToPlaylistScreen(
                                playlistId = key.playlistId,
                                onNavigateUp = {
                                    backstack.removeLastOrNull()
                                }
                            )
                        }
                    }

                    is Route.PlaylistDetail -> {
                        NavEntry(key) {
                            PlaylistDetailScreen(
                                playlistId = key.playlistId,
                                onNavigateUp = {
                                    backstack.removeLastOrNull()
                                },
                                onAddSongs = { playlistId, playlistName ->
                                    backstack.add(
                                        Route.AddSongsToPlaylist(
                                            playlistId = playlistId,
                                            playlistName = playlistName
                                        )
                                    )
                                }
                            )
                        }
                    }

                    else -> error("Unknown NavKey: $key")
                }
            }
        )
    }
}