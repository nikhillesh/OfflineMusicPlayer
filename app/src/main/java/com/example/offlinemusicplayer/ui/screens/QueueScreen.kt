package com.example.offlinemusicplayer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.ui.state.PlayerState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun QueueScreen(
    playerState: PlayerState, 
    onNavigateBack: () -> Unit,
    onNavigateToNowPlaying: () -> Unit,
    onNavigateToLibrary: () -> Unit
) {
    var queueItems by remember { mutableStateOf(emptyList<androidx.media3.common.MediaItem>()) }
    var selectedIndices by remember { mutableStateOf(setOf<Int>()) }
    var showClearDialog by remember { mutableStateOf(false) }
    
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var swipeOffset by remember { mutableFloatStateOf(0f) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 && available.y > 0) {
                    swipeOffset += available.y
                    if (swipeOffset > 150f) {
                        onNavigateToNowPlaying()
                        swipeOffset = 0f
                    }
                } else {
                    swipeOffset = 0f
                }
                return Offset.Zero
            }
        }
    }

    DisposableEffect(playerState.currentMediaItem) {
        val items = mutableListOf<androidx.media3.common.MediaItem>()
        for (i in 0 until playerState.controller.mediaItemCount) {
            items.add(playerState.controller.getMediaItemAt(i))
        }
        queueItems = items
        onDispose {}
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Queue") },
            text = { Text("Remove all songs from the playback queue except the currently playing track?") },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    val index = playerState.controller.currentMediaItemIndex
                    if (index >= 0) {
                        val total = playerState.controller.mediaItemCount
                        if (total - 1 > index) playerState.controller.removeMediaItems(index + 1, total)
                        if (index > 0) playerState.controller.removeMediaItems(0, index)
                    }
                    
                    val items = mutableListOf<androidx.media3.common.MediaItem>()
                    for (i in 0 until playerState.controller.mediaItemCount) {
                        items.add(playerState.controller.getMediaItemAt(i))
                    }
                    queueItems = items
                }) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            if (selectedIndices.isNotEmpty()) {
                TopAppBar(
                    title = { Text("${selectedIndices.size} Selected") },
                    navigationIcon = {
                        IconButton(onClick = { selectedIndices = emptySet() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Clear")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val sortedIndices = selectedIndices.sortedDescending()
                            sortedIndices.forEach { index ->
                                playerState.controller.removeMediaItem(index)
                            }
                            selectedIndices = emptySet()
                            
                            val items = mutableListOf<androidx.media3.common.MediaItem>()
                            for (i in 0 until playerState.controller.mediaItemCount) {
                                items.add(playerState.controller.getMediaItemAt(i))
                            }
                            queueItems = items
                        }) {
                            Icon(Icons.Default.Delete, "Remove from Queue")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                TopAppBar(
                    title = { Text("Playing Queue") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToLibrary) {
                            Icon(Icons.Default.Add, "Add to Queue")
                        }
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Default.DeleteSweep, "Clear Queue")
                        }
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
            itemsIndexed(queueItems) { index, item ->
                val isSelected = selectedIndices.contains(index)
                val isPlaying = playerState.currentMediaItem?.mediaId == item.mediaId

                Surface(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                if (selectedIndices.isNotEmpty()) {
                                    selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                                } else {
                                    playerState.controller.seekTo(index, 0)
                                    playerState.controller.play()
                                }
                            },
                            onLongClick = {
                                selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                            }
                        ),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha=0.3f) 
                            else if (isPlaying) MaterialTheme.colorScheme.secondaryContainer.copy(alpha=0.6f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier.size(24.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, "Selected", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.width(36.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val artUri = item.mediaMetadata.artworkUri
                        if (artUri != null) {
                            val bitmap = remember(artUri) { android.graphics.BitmapFactory.decodeFile(artUri.path) }
                            if (bitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Cover",
                                    modifier = Modifier.size(width = 44.dp, height = 36.dp).padding(horizontal = 4.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(width = 44.dp, height = 36.dp).padding(horizontal = 4.dp))
                            }
                        } else {
                            Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(width = 44.dp, height = 36.dp).padding(horizontal = 4.dp))
                        }

                        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(text = item.mediaMetadata.title?.toString() ?: "Unknown", style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                            Text(text = item.mediaMetadata.artist?.toString() ?: "Unknown", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
