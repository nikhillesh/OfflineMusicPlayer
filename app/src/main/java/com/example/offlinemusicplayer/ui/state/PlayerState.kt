package com.example.offlinemusicplayer.ui.state

import androidx.compose.runtime.*
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Stable
class PlayerState(val controller: MediaController) {
    var isPlaying by mutableStateOf(controller.isPlaying)
        private set
    var currentMediaItem by mutableStateOf(controller.currentMediaItem)
        private set
    var playbackPosition by mutableLongStateOf(controller.currentPosition)
        private set
    var duration by mutableLongStateOf(controller.duration)
        private set

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying_new: Boolean) {
            isPlaying = isPlaying_new
        }
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            currentMediaItem = mediaItem
            duration = controller.duration
        }
        override fun onPlaybackStateChanged(playbackState: Int) {
            duration = controller.duration
        }
    }

    init {
        controller.addListener(listener)
    }

    fun dispose() {
        controller.removeListener(listener)
    }

    fun updatePosition(pos: Long) {
        playbackPosition = pos
    }
}

@Composable
fun rememberPlayerState(controller: MediaController): PlayerState {
    val playerState = remember(controller) { PlayerState(controller) }

    // Update the position continuously while playing
    LaunchedEffect(playerState.isPlaying) {
        if (playerState.isPlaying) {
            while (isActive) {
                playerState.updatePosition(controller.currentPosition)
                delay(1000L) // update every second
            }
        }
    }

    DisposableEffect(playerState) {
        onDispose {
            playerState.dispose()
        }
    }

    return playerState
}
