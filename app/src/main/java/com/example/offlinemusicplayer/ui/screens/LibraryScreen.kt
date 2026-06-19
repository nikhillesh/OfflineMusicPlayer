package com.example.offlinemusicplayer.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import com.example.offlinemusicplayer.data.Song
import com.example.offlinemusicplayer.ui.state.PlayerState
import com.example.offlinemusicplayer.viewmodel.MainViewModel
import com.example.offlinemusicplayer.viewmodel.SortOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    viewModel: MainViewModel,
    playerState: PlayerState,
    onOpenDrawer: () -> Unit,
    onNavigateToNowPlaying: () -> Unit,
    onPlaySingle: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onQueueItems: (List<Song>) -> Unit
) {
    val songs by viewModel.songs.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var swipeOffset by remember { mutableFloatStateOf(0f) }
    var selectedIndices by remember { mutableStateOf(setOf<Int>()) }
    
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                viewModel.setRootFolderForCurrentProfile(uri)
            }
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            if (selectedIndices.isNotEmpty()) {
                TopAppBar(
                    title = { Text("${selectedIndices.size} Selected") },
                    navigationIcon = {
                        IconButton(onClick = { selectedIndices = emptySet() }) {
                            Icon(Icons.Default.Close, "Clear selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val itemsToAdd = selectedIndices.map { i -> songs[i] }
                            onQueueItems(itemsToAdd)
                            selectedIndices = emptySet()
                        }) {
                            Icon(Icons.Default.Add, "Add to Queue")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
                )
            } else {
                TopAppBar(
                    title = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Library")
                            if (songs.isNotEmpty()) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "${songs.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Default.Menu, "Open Menu")
                        }
                    },
                    actions = {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.FilterList, contentDescription = "Sort")
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("A-Z") },
                                    onClick = { viewModel.setSortOption(SortOption.ALPHA_ASC); expanded = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Z-A") },
                                    onClick = { viewModel.setSortOption(SortOption.ALPHA_DESC); expanded = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Date Added (Newest)") },
                                    onClick = { viewModel.setSortOption(SortOption.DATE_DESC); expanded = false }
                                )
                                DropdownMenuItem(
                                    text = { Text("Date Added (Oldest)") },
                                    onClick = { viewModel.setSortOption(SortOption.DATE_ASC); expanded = false }
                                )
                            }
                        }

                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            launcher.launch(intent)
                        }) {
                            Icon(Icons.Default.FolderOpen, contentDescription = "Select Folder")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color.Transparent)
                )
            }
        },
        bottomBar = {
            if (playerState.currentMediaItem != null) {
                MiniPlayer(
                    playerState = playerState,
                    onClick = onNavigateToNowPlaying
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (swipeOffset < -150f) {
                                onNavigateToNowPlaying()
                            } else if (swipeOffset > 150f) {
                                onOpenDrawer()
                            }
                            swipeOffset = 0f
                        }
                    ) { _, dragAmount ->
                        swipeOffset += dragAmount
                    }
                }
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    if (it.isEmpty()) viewModel.searchSongs("") else viewModel.searchSongs(it)
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                placeholder = { Text("Search title, artist, album...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(24.dp)
            )

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(
                    onClick = { 
                        playerState.controller.shuffleModeEnabled = false
                        if (songs.isNotEmpty()) onPlayAll(songs) 
                    },
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play All")
                }
                Button(
                    onClick = { 
                        playerState.controller.shuffleModeEnabled = true
                        if (songs.isNotEmpty()) onPlayAll(songs)
                    },
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                ) {
                    Icon(Icons.Default.Shuffle, null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Shuffle Play")
                }
            }
            
            if (isScanning) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Scanning folder...", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(songs.size) { index ->
                        val song = songs[index]
                        val isSelected = selectedIndices.contains(index)
                        
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {
                                        if (selectedIndices.isNotEmpty()) {
                                            selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                                        } else {
                                            onPlaySingle(song)
                                        }
                                    },
                                    onLongClick = {
                                        selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                                    }
                                ),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha=0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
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

                                val artPath = song.coverArtPath
                                if (artPath != null) {
                                    val bitmap = remember(artPath) { android.graphics.BitmapFactory.decodeFile(artPath) }
                                    if (bitmap != null) {
                                        androidx.compose.foundation.Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = "Cover",
                                            modifier = Modifier.size(width = 56.dp, height = 48.dp).padding(horizontal = 4.dp).clip(RoundedCornerShape(8.dp)),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(width = 56.dp, height = 48.dp).padding(horizontal = 4.dp))
                                    }
                                } else {
                                    Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(width = 56.dp, height = 48.dp).padding(horizontal = 4.dp))
                                }

                                Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                    Text(text = song.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                                    Text(text = "${song.artist} • ${song.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MiniPlayer(playerState: PlayerState, onClick: () -> Unit) {
    val meta = playerState.currentMediaItem?.mediaMetadata
    val dur = playerState.duration.coerceAtLeast(1L)
    val pos = playerState.playbackPosition.coerceIn(0L, dur)
    val progress = if (dur > 0) pos.toFloat() / dur.toFloat() else 0f

    // Get the navigation bar inset so we sit above the home buttons
    val navBarInsets = androidx.compose.foundation.layout.WindowInsets.navigationBars
    val density = androidx.compose.ui.platform.LocalDensity.current
    val navBarPadding = with(density) { navBarInsets.getBottom(density).toDp() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .padding(top = 6.dp, bottom = 6.dp + navBarPadding)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        tonalElevation = 6.dp,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        )
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val artUri = meta?.artworkUri
                if (artUri != null) {
                    val bitmap = remember(artUri) { android.graphics.BitmapFactory.decodeFile(artUri.path) }
                    if (bitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Cover",
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(
                        text = meta?.title?.toString() ?: "Unknown Track",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = meta?.artist?.toString() ?: "Unknown Artist",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        if (playerState.isPlaying) playerState.controller.pause()
                        else playerState.controller.play()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        "Play/Pause",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Animated progress bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }
    }
}

