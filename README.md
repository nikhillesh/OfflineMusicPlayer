# Offline Music Player

A premium, modern Android Offline Music Player built with Jetpack Compose, Material3, and Media3. The app is designed with a sleek, responsive user interface featuring dynamic, theme-aware layouts, smooth animations, and advanced playback controls.

---


## Architecture & App Setup

The application is structured around standard Android architectural practices using a **Single Activity** design powered by **Jetpack Compose** and **Media3**.

### 1. Data & State Persistence (`AppDatabase.kt`)
The app utilizes a localized SQLite database configured with **Room**:
- **Profiles Table**: Stores individual listener accounts (names, profile colors, selected theme type).
- **Tracks & Queues**: Caches track metadata scanned from the device.
- **Isolated Play States**: Stores the exact state of playback for each profile, including:
  - Active track ID
  - Playback position (milliseconds)
  - The ordered list of track IDs in the active queue

### 2. Audio Playback Engine (`PlaybackService.kt`)
Built on Android's **Media3** framework:
- Runs a foreground service containing an instance of `ExoPlayer` to ensure uninterrupted background audio.
- Integrates with system media controls (notification drawer, lock screen controls).
- Communicates with the UI layer using a `MediaController` bound to the active session.

### 3. State Orchestration (`MainViewModel.kt` & `PlayerState.kt`)
- **MainViewModel**: Serves as the single source of truth for the UI. It handles database transactions, profile switching, local media scanner triggers, and saves state to the Room database.
- **State Synchronization**: Detects playback changes (transitions, play/pause, seek) and saves states in real-time. A synchronization guard prevents state corruption when restoring previous sessions.

### 4. Navigation & View Hierarchy (`AppNavigation.kt`)
A centralized navigation manager orchestrates switching between:
- `ProfileScreen`
- `LibraryScreen`
- `NowPlayingScreen`
- `QueueScreen`
- `SettingsScreen`

---

## User Guide & How to Use

Follow these steps to explore and use the application:

### 1. Getting Started: Profile Management
1. When you launch the app, you will be greeted by the **Select Profile** screen.
2. Click **Create Profile** to add a new listener. Choose a profile name and a customized theme color.
3. Select a profile to enter the main interface. The app isolates all favorites, queues, and playback positions under this profile.
4. If you switch to another profile, your current play state is saved instantly. Returning to this profile restores your player exactly where you left off.

### 2. Audio Playback & Media Scan
1. The app automatically triggers a local storage media scan (`MediaScanner`) to discover audio files.
2. Under the **Library** screen, click any track to initiate playback.
3. A customizable **Mini-Player** will appear at the bottom of your screen, permitting quick play/pause toggles or access to the active queue.

### 3. Dynamic Themes
- You can personalize the app theme (Light, Dark, Ocean Night) and profile cards.
- Change the background art preset (e.g., Starry Night, Sunset Beach, Arctic, Cool, or Neon) dynamically.

### 4. Advanced Controls (Now Playing Screen)
- Tap the mini-player to open the **Now Playing** screen.
- **Adaptive Thumbnails**: Watch the artwork scale dynamically depending on your screen dimension limits.
- **Speed Dialog**: Change playback speed with the controls.
- **Equalizer Dialog**: Adjust band frequencies using the equalizer preset slider.
- **Shuffle & Repeat**: Enable shuffle mode (starts from a truly random track) or toggle track repeating.

---

## Building and Running

### Prerequisites
- Android Studio (Ladybug or newer recommended)
- JDK 17+
- Android SDK 34+

### Step-by-Step Setup
1. Clone this repository:
   ```bash
   git clone https://github.com/nikhillesh/OfflineMusicPlayer.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and verify build dependencies.
4. Run the application on an emulator or a physical Android device.

## License
This project is licensed under the MIT License.
