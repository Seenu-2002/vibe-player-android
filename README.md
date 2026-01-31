![Cover Image](docs/images/cover_img.png)

# 🎵 Vibe Player

**Vibe Player** is a modern **offline Android music player** built with **Jetpack Compose**, **Media3 (ExoPlayer)**, and a **unidirectional MVI architecture**.  
The project focuses on clean architecture, predictable state management, and polished user experience.

---

## ✨ Highlights

- Fully local music playback (no network dependency)
- Predictable **MVI (Model–View–Intent)** architecture
- Smooth animations and Material 3 UI
- Optimized media scanning with local persistence
- Playlist-first listening experience

---

## 🧠 Architecture

The app follows **MVI (Model–View–Intent)**:

- **Intent** – User actions and UI events
- **Model (State)** – Single source of truth exposed as immutable UI state
- **View** – Stateless composables rendering state

### Why MVI?
- Clear data flow
- Easy reasoning about UI state
- Test-friendly ViewModels
- No hidden side effects

State is managed using:
- `ViewModel`
- `StateFlow`
- Immutable UI state models

---

## 🎧 Features

### Music Playback
- Play / Pause / Next / Previous
- Interactive seek bar
- Shuffle & Repeat (Off / One / All)
- Mini player for continuous playback

### Library
- Local audio file scanning
- Cached scan results with validation on app launch
- Automatic removal of missing files
- Album art via `MediaMetadataRetriever`

### Search
- Search by song title or artist
- Real-time, local filtering
- Zero network usage

### Playlists
- System **Favourites** playlist
- Create custom playlists
- Add / remove songs
- Rename & delete playlists
- Change playlist cover image
- Playlist playback (Play / Shuffle)

### UI / UX
- Jetpack Compose + Material 3
- Bottom sheets for contextual actions
- Smooth transitions and animations
- Snackbar feedback
- Portrait-only support

---

## 🧱 Tech Stack

- **Kotlin**
- **Jetpack Compose**
- **Media3 / ExoPlayer**
- **Room**
- **Coroutines**
- **StateFlow**
- **Material 3**

---

## 🔐 Permissions

- **Android 13+** → `READ_MEDIA_AUDIO`
- **Android 12 and below** → `READ_EXTERNAL_STORAGE`

Media permission is mandatory for app functionality.

---

## 📱 Screens

- Splash Screen
- Permission Screen
- Songs (Main) Screen
- Search Screen
- Now Playing Screen
- Mini Player
- Playlists Tab
- Playlist Playback Screen
- Create / Rename / Delete Playlist Bottom Sheets
- Add Songs Flow

---

## 🚧 Work In Progress (WIP)

- ⏳ **Large screen / tablet support (840dp+)**
- ⏳ **Multi-module architecture**
- ⏳ **Split `MusicPlayerViewModel`** into smaller, focused ViewModels (PlayerControls, PlaylistActions)
- ⏳ **SavedStateHandle** for ViewModel state restoration on process death
- ⏳ Landscape support
- ⏳ Background playback & media notification
- ⏳ Filter using artist, album
- ⏳ Last played song / playlist persistence

---

## 📁 Project Structure

For a detailed breakdown of the project architecture, folder structure, and file responsibilities, see the **[Project Structure Documentation](docs/project-structure.md)**.

---

## 🛠️ Setup

1. Clone the repository
2. Open with **Android Studio (latest stable)**
3. Sync Gradle
4. Run on a physical device (recommended for media scanning)

---

## 📌 Notes

- Playback is fully local
- Optimized scanning avoids full rescans on every launch
- Designed for extensibility and clean separation of concerns

---

## 📜 License
[MIT LICENSE](LICENSE)