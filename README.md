# Offline Music Player

A premium, modern Android Offline Music Player built with Jetpack Compose, Material3, and Media3. The app is designed with a sleek, responsive user interface featuring dynamic, theme-aware layouts, smooth animations, and advanced playback controls.

## Features

- **Multi-Profile Isolation**: Create and manage independent listener profiles. Each profile maintains its own completely isolated playback state, last played track, queue history, and theme settings.
- **Persistent Playback States**: The app saves and restores the current track, queue, play/pause state, and playback position, ensuring a seamless experience when switching between profiles or returning to the app.
- **Adaptive Shrinking Dynamics**: A beautiful, premium UI where components like song thumbnails shrink and expand dynamically based on screen real estate, optimizing viewability across various device dimensions.
- **Modern Themes**: Includes multiple theme presets, such as **Dark Mode** and **Ocean Night**, which adapt the entire color scheme. High-contrast typography and theme-aware elements ensure text readability across all background presets.
- **Media3 Playback Service**: Leveraging Android Media3 `PlaybackService` and `MediaController` for robust background audio playback, system notification integration, and stable session management.
- **Shuffle & Queue Controls**: Shuffle play is designed to start with a truly random track, and the queue manager makes it easy to add/remove and view tracks.
- **Sleek Navigation**: Modern navigation drawer and customized mini-player that is adjusted to avoid obstruction by system navigation keys.

## Architecture

- **UI Layer**: Jetpack Compose with Material Design 3.
- **Audio Playback**: AndroidX Media3 (`media3-session`, `media3-exoplayer`).
- **State Management**: Isolated profile databases/preferences and reactive state mapping.
- **Design System**: Fully theme-aware components utilizing customized `OfflineMusicPlayerTheme`.

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer recommended)
- JDK 17+
- Android SDK 34+

### Building and Running

1. Clone this repository:
   ```bash
   git clone https://github.com/nikhillesh/OfflineMusicPlayer.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and build the project.
4. Run the application on an emulator or a physical Android device.

## License

This project is licensed under the MIT License - see the LICENSE file for details.
