# 📁 VibePlayer Project Structure

This document provides a detailed breakdown of the project structure, explaining the responsibilities of each important file and folder.

---

## 🏗️ High-Level Architecture

VibePlayer follows **Clean Architecture** with **MVI (Model-View-Intent)** pattern:

```
┌─────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                   │
│  (UI, ViewModels, Composables, Navigation, Theme)       │
├─────────────────────────────────────────────────────────┤
│                      DOMAIN LAYER                       │
│  (Use Cases, Repository Interfaces, Domain Models)      │
├─────────────────────────────────────────────────────────┤
│                       DATA LAYER                        │
│  (Repository Impl, DAOs, Entities, Data Sources)        │
└─────────────────────────────────────────────────────────┘
```

---

## 📂 Root Directory

| File/Folder               | Responsibility                                 |
|---------------------------|------------------------------------------------|
| `build.gradle.kts`        | Root Gradle build configuration                |
| `settings.gradle.kts`     | Project settings, module inclusion             |
| `gradle.properties`       | Gradle properties (JVM args, Android settings) |
| `gradlew` / `gradlew.bat` | Gradle wrapper scripts                         |
| `LICENSE`                 | MIT License file                               |
| `README.md`               | Project overview and documentation             |
| `local.properties`        | Local SDK path (gitignored)                    |

### `/gradle/`
| File                 | Responsibility                            |
|----------------------|-------------------------------------------|
| `libs.versions.toml` | Version catalog for dependency management |
| `wrapper/`           | Gradle wrapper JAR and properties         |

---

## 📱 `/app/` - Main Application Module

### Build Configuration

| File                 | Responsibility                                |
|----------------------|-----------------------------------------------|
| `build.gradle.kts`   | App-level dependencies, plugins, SDK versions |
| `proguard-rules.pro` | ProGuard/R8 rules for release builds          |

---

## 📂 `/app/src/main/` - Source Code

### `AndroidManifest.xml`
Declares app components, permissions (`READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE`), and activity configuration.

---

## 🎯 `/app/src/main/java/com/seenu/dev/android/vibeplayer/`

### Entry Points

| File                       | Responsibility                                                                                                             |
|----------------------------|----------------------------------------------------------------------------------------------------------------------------|
| `MainActivity.kt`          | Single activity entry point. Sets up Compose, handles permission routing, provides responsive dimensions for tablet/mobile |
| `VibePlayerApplication.kt` | Application class. Initializes Koin DI and Timber logging                                                                  |

---

## 💉 `di` - Dependency Injection

| File                         | Responsibility                                                  |
|------------------------------|-----------------------------------------------------------------|
| `AppModule.kt`               | Koin module providing database, DAOs, and coroutine dispatchers |
| `VibePlayerDiApplication.kt` | Koin application definition for compile-time DI generation      |

---

## 📊 `data` - Data Layer

The data layer implements repository interfaces and handles data persistence.

### `data.audio`
| File                        | Responsibility                                                                                                                           |
|-----------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| `ExoAudioPlayer.android.kt` | ExoPlayer-based implementation of `AudioPlayer` interface. Handles playback, shuffle, repeat, track loading, and playback state emission |

### `data.local`
| File                    | Responsibility                                                                                        |
|-------------------------|-------------------------------------------------------------------------------------------------------|
| `VibePlayerDatabase.kt` | Room database definition with entities: `MusicTrackEntity`, `PlaylistEntity`, `PlaylistTrackCrossRef` |
| `TrackDao.kt`           | DAO for music track CRUD operations, favorites, and search                                            |
| `PlaylistDao.kt`        | DAO for playlist management, track associations, and metadata queries                                 |

### `data.model`
| File                    | Responsibility                                                                          |
|-------------------------|-----------------------------------------------------------------------------------------|
| `MusicTrackEntity.kt`   | Room entity for music tracks (id, name, path, artist, album, duration, favorite status) |
| `PlaylistEntity.kt`     | Room entity for playlists + `PlaylistTrackCrossRef` for many-to-many relationship       |
| `PlaylistMetaEntity.kt` | Embedded entity for playlist metadata with song count and first track                   |

### `data.mapper`
| File                        | Responsibility                                         |
|-----------------------------|--------------------------------------------------------|
| `MusicTrackEntityMapper.kt` | Maps between `MusicTrackEntity` ↔ `Track` domain model |
| `PlaylistMapper.kt`         | Maps between playlist entities ↔ domain models         |

### `data.repository`
| File                             | Responsibility                                                                       |
|----------------------------------|--------------------------------------------------------------------------------------|
| `TrackRepositoryImpl.kt`         | Implementation of `TrackRepository`. Handles track scanning, caching, favorites      |
| `PlaylistRepositoryImpl.kt`      | Implementation of `PlaylistRepository`. Manages playlist CRUD and track associations |
| `AppPreferenceRepositoryImpl.kt` | DataStore-based preferences for scan config and app settings                         |

### `data.source`
| File                   | Responsibility                                                                                                 |
|------------------------|----------------------------------------------------------------------------------------------------------------|
| `LocalMusicScanner.kt` | Scans device storage using `MediaStore` API for audio files with configurable filters (min duration, min size) |

---

## 🎯 `domain` - Domain Layer

Pure business logic with no Android dependencies (except model classes).

### `domain.audio`
| File             | Responsibility                                                                                                                                   |
|------------------|--------------------------------------------------------------------------------------------------------------------------------------------------|
| `AudioPlayer.kt` | Interface defining audio playback contract (play, pause, seek, shuffle, repeat, track management). Also defines `PlaybackState` sealed interface |

### `domain.model`
| File            | Responsibility                                                              |
|-----------------|-----------------------------------------------------------------------------|
| `Track.kt`      | Domain model for a music track                                              |
| `Playlist.kt`   | Domain models: `Playlist` and `PlaylistMeta` (with song count, first track) |
| `RepeatMode.kt` | Enum for repeat modes: `NONE`, `ONE`, `ALL`                                 |
| `ScanConfig.kt` | Configuration for music scanning (initial scan status, filters)             |

### `domain.exceptions`
| File                               | Responsibility                                   |
|------------------------------------|--------------------------------------------------|
| `PlaylistAlreadyExistException.kt` | Custom exception for duplicate playlist creation |

### `domain.repository`
Repository interfaces defining data access contracts:

| File                             | Responsibility                                                |
|----------------------------------|---------------------------------------------------------------|
| `music/TrackRepository.kt`       | Contract for track operations (scan, search, favorites, CRUD) |
| `playlist/PlaylistRepository.kt` | Contract for playlist operations (create, delete, add songs)  |
| `AppPreferenceRepository.kt`     | Contract for app preferences/settings                         |
| `PlayerStateRepository.kt`       | Contract for persisting player state                          |

### `domain.usecase`
Single-responsibility use cases following the Command pattern:

#### `usecase.track`
| File                                   | Responsibility                                 |
|----------------------------------------|------------------------------------------------|
| `GetAllTracksUseCase.kt`               | Retrieves all scanned tracks                   |
| `GetTrackByIdUseCase.kt`               | Retrieves a track by ID                        |
| `GetTrackByUriUseCase.kt`              | Retrieves a track by file URI                  |
| `SearchTracksByNameOrArtistUseCase.kt` | Searches tracks by name/artist                 |
| `UpdateTrackFavouriteUseCase.kt`       | Toggles track favorite status                  |
| `GetFavoriteTracksPlaylistUseCase.kt`  | Gets all favorite tracks as a virtual playlist |

#### `usecase.playlist`
| File                                 | Responsibility                      |
|--------------------------------------|-------------------------------------|
| `CreatePlaylistUseCase.kt`           | Creates a new playlist              |
| `DeletePlaylistUseCase.kt`           | Deletes a playlist                  |
| `RenamePlaylistUseCase.kt`           | Renames a playlist                  |
| `AddSongsToPlaylistUseCase.kt`       | Adds tracks to a playlist           |
| `GetPlaylistMetaUseCase.kt`          | Gets playlist metadata              |
| `GetPlaylistsMetaUseCase.kt`         | Gets all playlists metadata as Flow |
| `GetPlaylistTracksUseCase.kt`        | Gets tracks in a playlist           |
| `LoadPlaylistTracksUseCase.kt`       | Loads playlist tracks to player     |
| `ChangePlaylistCoverImageUseCase.kt` | Updates playlist cover image        |

#### `usecase.scan`
| File                                      | Responsibility                   |
|-------------------------------------------|----------------------------------|
| `ScanMusicInDiskUseCase.kt`               | Scans device for music files     |
| `GetScanConfigUseCase.kt`                 | Gets current scan configuration  |
| `GetScanMusicConfigUseCase.kt`            | Gets music scan settings         |
| `UpdateScanConfigsUseCase.kt`             | Updates scan configuration       |
| `MarkInitialTrackScanCompletedUseCase.kt` | Marks first scan as complete     |
| `ScanForDeletedFilesUseCase.kt`           | Removes tracks for deleted files |

#### `usecase.player`
| File                               | Responsibility                  |
|------------------------------------|---------------------------------|
| `LoadMediaItemsToPlayerUseCase.kt` | Loads track list into ExoPlayer |

---

## 🎨 `presentation` - Presentation Layer

UI components, ViewModels, and screen composables.

### `presentation.theme`
| File       | Responsibility                                                   |
|------------|------------------------------------------------------------------|
| `Color.kt` | App color palette (ButtonPrimary, TextPrimary, Background, etc.) |
| `Theme.kt` | Material 3 theme configuration                                   |
| `Type.kt`  | Typography definitions                                           |

### `presentation.navigation`
| File                      | Responsibility                                                                            |
|---------------------------|-------------------------------------------------------------------------------------------|
| `Route.kt`                | Sealed interface defining all navigation routes (Permission, MusicList, NowPlaying, etc.) |
| `VibePlayerNavigation.kt` | Navigation host using Navigation3, handles route transitions and backstack                |

### `presentation.model`
| File              | Responsibility                                                 |
|-------------------|----------------------------------------------------------------|
| `TrackUiModel.kt` | UI-specific track model with formatted duration, album art URI |

### `presentation.mapper`
| File                    | Responsibility                             |
|-------------------------|--------------------------------------------|
| `TrackUiModelMapper.kt` | Maps `Track` domain model → `TrackUiModel` |

### Screen Packages

Each screen follows the MVI pattern with a Screen composable + ViewModel:

#### `presentation.permission`
| File                     | Responsibility                          |
|--------------------------|-----------------------------------------|
| `PermissionScreen.kt`    | UI for requesting media permissions     |
| `PermissionViewModel.kt` | Handles permission state and validation |

#### `presentation.music_list`
| File                    | Responsibility                                                                                      |
|-------------------------|-----------------------------------------------------------------------------------------------------|
| `MusicListScreen.kt`    | Main screen showing songs/playlists tabs                                                            |
| `MusicListViewModel.kt` | Manages track list state, scanning, tab switching. Defines `MusicListUiState` and `MusicListIntent` |

#### `presentation.music_player`
| File                      | Responsibility                                                                                                      |
|---------------------------|---------------------------------------------------------------------------------------------------------------------|
| `NowPlayingScreen.kt`     | Full-screen player with controls, seek bar, album art                                                               |
| `MusicPlayerViewModel.kt` | Central player VM handling playback, favorites, playlist actions. Shared across screens via `koinActivityViewModel` |

#### `presentation.search`
| File                      | Responsibility                     |
|---------------------------|------------------------------------|
| `TrackSearchScreen.kt`    | Search UI with real-time filtering |
| `TrackSearchViewModel.kt` | Handles search query and results   |

#### `presentation.playlist`
| File                             | Responsibility                         |
|----------------------------------|----------------------------------------|
| `PlaylistComponent.kt`           | Reusable playlist tab composable       |
| `PlaylistViewModel.kt`           | Manages playlist list and CRUD actions |
| `AddSongsToPlaylistScreen.kt`    | UI for adding songs to a playlist      |
| `AddSongsToPlaylistViewModel.kt` | Handles song selection state           |

#### `presentation.playlist_detail`
| File                         | Responsibility                                  |
|------------------------------|-------------------------------------------------|
| `PlaylistDetailScreen.kt`    | Shows playlist tracks with play/shuffle options |
| `PlaylistDetailViewModel.kt` | Manages playlist detail state                   |

#### `presentation.scan_music_config`
| File                          | Responsibility                                            |
|-------------------------------|-----------------------------------------------------------|
| `ScanMusicConfigScreen.kt`    | UI for configuring scan settings (min duration, min size) |
| `ScanMusicConfigViewModel.kt` | Handles scan config state                                 |

#### `presentation.shared_vm`
| File                         | Responsibility                                       |
|------------------------------|------------------------------------------------------|
| `ScanResultViewModel.kt`     | Shared VM for publishing scan results across screens |
| `PlaylistSharedViewModel.kt` | Shared VM for playlist state synchronization         |

### `presentation.design_system`
Reusable UI components:

| File                           | Responsibility                                |
|--------------------------------|-----------------------------------------------|
| `MiniMusicPlayer.kt`           | Compact player bar shown at bottom of screens |
| `MiniMusicPlayerScaffold.kt`   | Scaffold wrapper that includes mini player    |
| `MusicListCard.kt`             | Track list item card                          |
| `NoMusicFoundCard.kt`          | Empty state card                              |
| `PermissionRequiredCard.kt`    | Permission prompt card                        |
| `PlaylistImage.kt`             | Playlist cover image composable               |
| `PlaylistSongsSwitcher.kt`     | Tab switcher for Songs/Playlists              |
| `ScanInputsCard.kt`            | Scan configuration input fields               |
| `ScanningMusicCard.kt`         | Scanning progress indicator                   |
| `ShuffleAndRepeatButtonRow.kt` | Shuffle/repeat controls                       |
| `TrackImage.kt`                | Track album art with placeholder              |
| `VibePlayerButton.kt`          | Styled primary button                         |
| `VibePlayerNavIconButton.kt`   | Navigation icon button                        |

#### `design_system.bottom_sheet`
| File                                       | Responsibility                                   |
|--------------------------------------------|--------------------------------------------------|
| `CreatePlaylistBottomSheet.kt`             | Sheet for creating new playlist                  |
| `DeletePlaylistConfirmationBottomSheet.kt` | Confirmation dialog for deletion                 |
| `PlaylistActionBottomSheet.kt`             | Actions menu for playlist (rename, delete, etc.) |
| `PlaylistListBottomSheet.kt`               | Playlist selection sheet                         |
| `RenamePlaylistBottomSheet.kt`             | Sheet for renaming playlist                      |

#### `design_system.dimension`
| File                 | Responsibility                                                |
|----------------------|---------------------------------------------------------------|
| `Dimension.kt`       | Dimension values for spacing, sizing                          |
| `LocalDimensions.kt` | CompositionLocal for responsive dimensions (mobile vs tablet) |

### `presentation.utils`
| File                    | Responsibility                        |
|-------------------------|---------------------------------------|
| `ActivityExtensions.kt` | Activity extension functions          |
| `ListUtils.kt`          | List manipulation utilities           |
| `ObserveAsEvents.kt`    | Composable helper for one-time events |
| `PermissionUtils.kt`    | Permission checking utilities         |
| `Utils.kt`              | General utility functions             |

---

## 🔧 `util`
| File           | Responsibility                |
|----------------|-------------------------------|
| `FileUtils.kt` | File system utility functions |

---

## 📂 `res` - Resources

| Folder      | Responsibility                          |
|-------------|-----------------------------------------|
| `drawable/` | Vector drawables and icons              |
| `font/`     | Custom font files                       |
| `mipmap-*/` | App launcher icons (adaptive)           |
| `values/`   | Colors, strings, themes                 |
| `xml/`      | XML configurations (backup rules, etc.) |

---

## 🔄 Data Flow

```
┌──────────────┐     Intent      ┌──────────────┐
│    Screen    │ ──────────────► │  ViewModel   │
│  (Composable)│                 │              │
└──────────────┘                 └──────────────┘
       ▲                                │
       │                                │ Calls
       │ State                          ▼
       │                         ┌──────────────┐
       │                         │   UseCase    │
       │                         └──────────────┘
       │                                │
       │                                │ Calls
       │                                ▼
       │                         ┌──────────────┐
       │                         │  Repository  │
       │                         │   (Impl)     │
       │                         └──────────────┘
       │                                │
       │                                │ Queries
       │                                ▼
       │                         ┌──────────────┐
       └──── StateFlow ◄──────── │   DAO/Data   │
                                 │    Source    │
                                 └──────────────┘
```

---

## 🎵 Audio Playback Flow

```
User taps track
       │
       ▼
MusicPlayerViewModel.onIntent(PlayTrack)
       │
       ▼
LoadMediaItemsToPlayerUseCase
       │
       ▼
AudioPlayer.loadTracks() / playTrack()
       │
       ▼
ExoAudioPlayer (ExoPlayer)
       │
       ▼
PlaybackState emitted via Channel → Flow
       │
       ▼
UI updates (MiniPlayer, NowPlaying)
```

---


## 🗺️ Navigation Graph

```
Permission ──► MusicList ──┬──► NowPlaying
                           ├──► TrackSearch
                           ├──► ScanMusic
                           ├──► PlaylistDetail ──┬──► NowPlaying
                           │                     └──► AddSongsToPlaylist
                           └──► AddSongsToPlaylist
```

---

## 📝 Key Technologies

| Technology        | Purpose                   |
|-------------------|---------------------------|
| Jetpack Compose   | Declarative UI            |
| Navigation3       | Type-safe navigation      |
| Room              | Local database            |
| Media3/ExoPlayer  | Audio playback            |
| Koin              | Dependency injection      |
| DataStore         | Preferences storage       |
| Coil              | Image loading             |
| Kotlin Coroutines | Async operations          |
| StateFlow         | Reactive state management |
| Timber            | Logging                   |

---

*Last updated: January 2026*