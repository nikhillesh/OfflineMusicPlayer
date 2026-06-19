package com.example.offlinemusicplayer.ui.screens

import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.palette.graphics.Palette
import com.example.offlinemusicplayer.ui.state.PlayerState
import com.example.offlinemusicplayer.ui.components.EqDialog
import com.example.offlinemusicplayer.ui.components.SpeedDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NowPlayingScreen(
    playerState: PlayerState,
    onNavigateBack: () -> Unit,
    onOpenQueue: () -> Unit
) {
    val context = LocalContext.current
    val song = playerState.currentMediaItem

    var artworkData by remember { mutableStateOf<ByteArray?>(null) }
    var dominantColor by remember { mutableStateOf<Color?>(null) }
    var showEqDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    val animatedBgColor by animateColorAsState(
        targetValue = dominantColor ?: MaterialTheme.colorScheme.background,
        animationSpec = tween(1000),
        label = "BgColor"
    )

    LaunchedEffect(song) {
        artworkData = null
        dominantColor = null
        if (song != null) {
            withContext(Dispatchers.IO) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, Uri.parse(song.mediaId))
                    artworkData = retriever.embeddedPicture
                } catch (e: Exception) {
                    try {
                        song.localConfiguration?.uri?.let {
                            retriever.setDataSource(context, it)
                            artworkData = retriever.embeddedPicture
                        }
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                    }
                } finally {
                    try { retriever.release() } catch (e: Exception) {}
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            animatedBgColor.copy(alpha = 0.6f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                        )
                    )
                )
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }

                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 2.sp
                )

                Row {
                    TextButton(onClick = { showSpeedDialog = true }) {
                        Text(
                            String.format("%.1fx", playerState.controller.playbackParameters.speed),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    IconButton(onClick = { showEqDialog = true }) {
                        Icon(Icons.Default.Tune, "Equalizer", modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Album Art with Glow
            val data = artworkData
            val bitmap = remember(data) {
                if (data != null && data.isNotEmpty()) BitmapFactory.decodeByteArray(data, 0, data.size) else null
            }

            LaunchedEffect(bitmap) {
                bitmap?.let { bmp ->
                    Palette.from(bmp).generate { palette ->
                        palette?.dominantSwatch?.rgb?.let { rgb ->
                            dominantColor = Color(rgb)
                        }
                    }
                }
            }

            val glowColor = dominantColor ?: MaterialTheme.colorScheme.primary

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .drawBehind {
                        // Glow ring effect behind album art
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = 0.3f),
                                    glowColor.copy(alpha = 0.1f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2, size.height / 2),
                                radius = size.minDimension * 0.6f
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Album Art",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 700.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .shadow(16.dp, RoundedCornerShape(20.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.MusicNote,
                            "No Art",
                            modifier = Modifier.size(120.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Metadata — with marquee for long text
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = song?.mediaMetadata?.title?.toString() ?: "Unknown Title",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = song?.mediaMetadata?.artist?.toString() ?: "Unknown Artist",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song?.mediaMetadata?.albumTitle?.toString() ?: "Unknown Album",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Playback Controls — glassmorphism panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                        RoundedCornerShape(28.dp)
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(vertical = 16.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Progress
                val dur = playerState.duration.coerceAtLeast(0L)
                val pos = playerState.playbackPosition.coerceIn(0L, dur)

                Slider(
                    value = if (dur > 0) pos.toFloat() / dur.toFloat() else 0f,
                    onValueChange = { newVal ->
                        if (dur > 0) {
                            playerState.controller.seekTo((newVal * dur).toLong())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDuration(pos), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatDuration(dur), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(8.dp))

                val isPlaying = playerState.isPlaying

                // Play button press animation
                val playInteraction = remember { MutableInteractionSource() }
                val isPressed by playInteraction.collectIsPressedAsState()
                val playScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.88f else 1f,
                    animationSpec = tween(100),
                    label = "PlayScale"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { playerState.controller.shuffleModeEnabled = !playerState.controller.shuffleModeEnabled }) {
                        Icon(
                            Icons.Default.Shuffle,
                            "Shuffle",
                            tint = if (playerState.controller.shuffleModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(onClick = { playerState.controller.seekToPrevious() }) {
                        Icon(Icons.Default.SkipPrevious, "Previous", modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }

                    // Circular play/pause button
                    IconButton(
                        onClick = {
                            if (isPlaying) playerState.controller.pause() else playerState.controller.play()
                        },
                        interactionSource = playInteraction,
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer { scaleX = playScale; scaleY = playScale }
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            "Play/Pause",
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    IconButton(onClick = { playerState.controller.seekToNext() }) {
                        Icon(Icons.Default.SkipNext, "Next", modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurface)
                    }

                    IconButton(onClick = onOpenQueue) {
                        Icon(
                            Icons.AutoMirrored.Filled.QueueMusic,
                            "Play Queue",
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(0.2f))
        }
    }

    if (showEqDialog) EqDialog { showEqDialog = false }
    if (showSpeedDialog) SpeedDialog(playerState) { showSpeedDialog = false }
}

// Handles hours for audiobooks (e.g. 2:07:45)
private fun formatDuration(ms: Long): String {
    val totalSecs = ms / 1000
    val hours = totalSecs / 3600
    val minutes = (totalSecs % 3600) / 60
    val seconds = totalSecs % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
