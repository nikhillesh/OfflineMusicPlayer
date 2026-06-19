package com.example.offlinemusicplayer

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.offlinemusicplayer.data.Song
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.offlinemusicplayer.service.PlaybackService
import com.example.offlinemusicplayer.ui.AppNavigation
import com.example.offlinemusicplayer.ui.state.rememberPlayerState
import com.example.offlinemusicplayer.ui.theme.OfflineMusicPlayerTheme
import com.example.offlinemusicplayer.utils.AppThemeType
import com.example.offlinemusicplayer.utils.ThemePreferences
import com.google.common.util.concurrent.ListenableFuture

class MainActivity : ComponentActivity() {

    private lateinit var controllerFuture: ListenableFuture<MediaController>
    private var mediaController by mutableStateOf<MediaController?>(null)

    private val PREFS_NAME = "PlaybackPrefs"
    private val PREF_LAST_INDEX = "LastSongIndex"
    private val PREF_LAST_POS = "LastPositionMs"
    private val PREF_QUEUE = "SavedQueueIds"
    
    private var lastLoadedProfileId: Long? = null
    
    // Guard to prevent onMediaItemTransition from corrupting saved state during restore
    @Volatile
    private var isRestoringState = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sessionToken = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
        controllerFuture.addListener(
            { 
                val controller = controllerFuture.get()
                mediaController = controller
                
                controller.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (!isPlaying && !isRestoringState) {
                            lastLoadedProfileId?.let { savePlaybackState(controller, it) }
                        }
                    }
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        if (!isRestoringState) {
                            lastLoadedProfileId?.let { savePlaybackState(controller, it) }
                        }
                    }
                })
            },
            ContextCompat.getMainExecutor(this)
        )

        setContent {
            val themePrefs = remember { ThemePreferences.getInstance(this) }
            val currentTheme by themePrefs.themeFlow.collectAsState(initial = AppThemeType.SYSTEM)

            OfflineMusicPlayerTheme(appThemeType = currentTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                    
                    if (currentTheme == AppThemeType.SYSTEM) {
                        var permissionGranted by remember { mutableStateOf(androidx.core.content.ContextCompat.checkSelfPermission(this@MainActivity, android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
                        
                        val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
                            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                        ) { isGranted: Boolean ->
                            permissionGranted = isGranted
                        }
                        
                        LaunchedEffect(Unit) {
                            if (!permissionGranted) {
                                launcher.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                            }
                        }

                        var wallpaperBitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
                        LaunchedEffect(permissionGranted) {
                            if (permissionGranted) {
                                try {
                                    val wallpaper = android.app.WallpaperManager.getInstance(this@MainActivity).drawable
                                    if (wallpaper != null) {
                                        val bmp = (wallpaper as? android.graphics.drawable.BitmapDrawable)?.bitmap
                                            ?: wallpaper.toBitmap()
                                        wallpaperBitmap = bmp.asImageBitmap()
                                    }
                                } catch (e: Exception) { e.printStackTrace() }
                            }
                        }
                        if (wallpaperBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = wallpaperBitmap!!,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().alpha(0.55f)
                            )
                        }
                    } else if (currentTheme == AppThemeType.DARK) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_starry_night), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    } else if (currentTheme == AppThemeType.COOL) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_arctic), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    } else if (currentTheme == AppThemeType.OCEAN) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_cool), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    } else if (currentTheme == AppThemeType.NEON) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_neon), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    } else if (currentTheme == AppThemeType.WARM) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_sunset_beach), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    } else if (currentTheme == AppThemeType.LIGHT) {
                        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(id = R.drawable.bg_light), contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.55f))
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        val controller = mediaController
                        val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.offlinemusicplayer.viewmodel.MainViewModel>()
                        val currentProfileId by viewModel.currentProfileId.collectAsState()
                        val songs by viewModel.songs.collectAsState()

                        // When profile changes, save old state and reset the guard
                        LaunchedEffect(currentProfileId) {
                            if (currentProfileId != null && controller != null) {
                                val newPid = currentProfileId!!
                                val oldPid = lastLoadedProfileId
                                if (oldPid != null && oldPid != newPid) {
                                    // Save the outgoing profile's state before switching
                                    savePlaybackState(controller, oldPid)
                                }
                                // Reset guard so restore will fire once songs are ready
                                if (lastLoadedProfileId != newPid) {
                                    lastLoadedProfileId = null
                                }
                            }
                        }

                        // When songs load for the correct profile, restore state
                        LaunchedEffect(currentProfileId, songs) {
                            if (currentProfileId != null && controller != null && songs.isNotEmpty()) {
                                val pid = currentProfileId!!
                                if (songs.first().profileId == pid && lastLoadedProfileId != pid) {
                                    restoreProfilePlayback(controller, pid, songs)
                                }
                            }
                        }

                        if (controller != null) {
                            val playerState = rememberPlayerState(controller)
                            AppNavigation(
                                playerState = playerState,
                                onPlaySingle = { s -> playSongs(listOf(s), controller) },
                                onPlayAll = { list -> playSongs(list, controller) },
                                onQueueItems = { list -> queueSongs(list, controller) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun playSongs(songs: List<Song>, controller: MediaController) {
        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.uri)
                .setUri(Uri.parse(song.uri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(if (song.coverArtPath != null) Uri.parse("file://${song.coverArtPath}") else null)
                        .build()
                )
                .build()
        }
        
        // If shuffle is enabled, pick a random start index
        val startIndex = if (controller.shuffleModeEnabled && mediaItems.size > 1) {
            (0 until mediaItems.size).random()
        } else {
            0
        }
        
        controller.playWhenReady = true
        controller.setMediaItems(mediaItems, startIndex, 0)
        controller.prepare()
        controller.play()
    }

    private fun queueSongs(songs: List<Song>, controller: MediaController) {
        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.uri)
                .setUri(Uri.parse(song.uri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(if (song.coverArtPath != null) Uri.parse("file://${song.coverArtPath}") else null)
                        .build()
                )
                .build()
        }
        controller.addMediaItems(mediaItems)
    }

    private fun savePlaybackState(controller: MediaController, profileId: Long) {
        if (isRestoringState) return // Don't save during restore â€” would corrupt the outgoing profile
        
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val queueIds = mutableListOf<String>()
        for (i in 0 until controller.mediaItemCount) {
            queueIds.add(controller.getMediaItemAt(i).mediaId)
        }
        val queueStr = queueIds.joinToString("\n")
        
        with(prefs.edit()) {
            putInt(PREF_LAST_INDEX + "_$profileId", controller.currentMediaItemIndex)
            putLong(PREF_LAST_POS + "_$profileId", controller.currentPosition)
            putString(PREF_QUEUE + "_$profileId", queueStr)
            apply()
        }
    }

    private fun restoreProfilePlayback(controller: MediaController, profileId: Long, songs: List<Song>) {
        if (songs.isEmpty()) return
        
        // Set the guard to prevent listener callbacks from overwriting saved state
        isRestoringState = true
        
        lastLoadedProfileId = profileId

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        val savedQueueStr = prefs.getString(PREF_QUEUE + "_$profileId", "") ?: ""
        var targetSongs = songs
        
        if (savedQueueStr.isNotBlank()) {
            val savedIds = savedQueueStr.split("\n")
            val songMap = songs.associateBy { it.uri }
            val reconstructedQueue = savedIds.mapNotNull { songMap[it] }
            if (reconstructedQueue.isNotEmpty()) {
                targetSongs = reconstructedQueue
            }
        }

        val lastIndex = prefs.getInt(PREF_LAST_INDEX + "_$profileId", 0).coerceIn(0, targetSongs.size - 1)
        val lastPos = prefs.getLong(PREF_LAST_POS + "_$profileId", 0L)

        val mediaItems = targetSongs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.uri)
                .setUri(Uri.parse(song.uri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist(song.artist)
                        .setAlbumTitle(song.album)
                        .setArtworkUri(if (song.coverArtPath != null) Uri.parse("file://${song.coverArtPath}") else null)
                        .build()
                )
                .build()
        }
        
        controller.playWhenReady = false
        controller.setMediaItems(mediaItems, lastIndex, lastPos)
        controller.prepare()
        
        // Release the guard after a short delay to let all transition callbacks settle
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            isRestoringState = false
        }, 500)
    }

    override fun onStop() {
        super.onStop()
        mediaController?.let { ctrl ->
            lastLoadedProfileId?.let { pid -> savePlaybackState(ctrl, pid) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaController?.let { ctrl ->
            lastLoadedProfileId?.let { pid -> savePlaybackState(ctrl, pid) }
        }
        MediaController.releaseFuture(controllerFuture)
    }
}

