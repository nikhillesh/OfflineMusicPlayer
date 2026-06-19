package com.example.offlinemusicplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.ui.state.PlayerState
import com.example.offlinemusicplayer.viewmodel.MainViewModel
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    playerState: PlayerState,
    onProfileSelected: (Long) -> Unit,
    onNavigateToNowPlaying: () -> Unit
) {
    val profiles by viewModel.profiles.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    
    var selectedProfileId by remember { mutableStateOf<Long?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("New Profile") },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Profile Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newProfileName.isNotBlank()) {
                            viewModel.createProfileAndSelect(newProfileName)
                            showDialog = false
                            newProfileName = ""
                            onProfileSelected(-1L) // Navigation handles actual loading
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirm && selectedProfileId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Profile") },
            text = { Text("Are you sure you want to completely delete this profile? All associated songs and states will be removed from the database.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedProfileId?.let { viewModel.deleteProfile(it) }
                        selectedProfileId = null
                        showDeleteConfirm = false
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Profile")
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
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp, top = 8.dp)) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.offlinemusicplayer.R.drawable.app_icon_pro),
                    contentDescription = "App Icon",
                    modifier = Modifier.size(48.dp).padding(end = 12.dp)
                )
                Text(
                    "Select Profile", 
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                if (selectedProfileId != null) {
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, "Delete Profile", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            LazyColumn {
                itemsIndexed(profiles) { index, profile ->
                    val animatedAlpha by animateFloatAsState(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 400, delayMillis = index * 80),
                        label = "ProfileFade"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .graphicsLayer {
                                alpha = animatedAlpha
                                translationY = (1f - animatedAlpha) * 30f
                            }
                            .combinedClickable(
                                onClick = {
                                    if (selectedProfileId == null) {
                                        viewModel.selectProfile(profile.id)
                                        onProfileSelected(profile.id)
                                    } else {
                                        selectedProfileId = null
                                    }
                                },
                                onLongClick = {
                                    selectedProfileId = profile.id
                                }
                            ),
                        color = if (selectedProfileId == profile.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha=0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            if (selectedProfileId == profile.id) {
                                Box(
                                    modifier = Modifier.padding(end = 16.dp).size(24.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, "Selected", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                }
                            } else {
                                Text(
                                    text = "0${index + 1}".takeLast(2),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 16.dp)
                                )
                            }
                            
                            // Gradient avatar
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.tertiary
                                            )
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
