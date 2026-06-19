package com.example.offlinemusicplayer.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.offlinemusicplayer.data.Song
import com.example.offlinemusicplayer.ui.screens.*
import com.example.offlinemusicplayer.ui.state.PlayerState
import com.example.offlinemusicplayer.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    playerState: PlayerState, 
    onPlaySingle: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onQueueItems: (List<Song>) -> Unit
) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentProfileId by viewModel.currentProfileId.collectAsState()

    val openDrawer = { scope.launch { drawerState.open() } }
    val closeDrawer = { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                modifier = Modifier.width(220.dp)
            ) {
                // App branding header
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.example.offlinemusicplayer.R.drawable.app_icon_pro),
                            contentDescription = "App Icon",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Music Vibed",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Library") },
                    selected = false,
                    icon = { Icon(Icons.Default.LibraryMusic, null) },
                    modifier = Modifier.padding(vertical = 3.dp),
                    onClick = {
                        navController.navigate("library") { popUpTo(0) }
                        closeDrawer()
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Profiles") },
                    selected = false,
                    icon = { Icon(Icons.Default.Person, null) },
                    modifier = Modifier.padding(vertical = 3.dp),
                    onClick = {
                        navController.navigate("profiles")
                        closeDrawer()
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = false,
                    icon = { Icon(Icons.Default.Settings, null) },
                    modifier = Modifier.padding(vertical = 3.dp),
                    onClick = {
                        navController.navigate("settings")
                        closeDrawer()
                    }
                )
                
                Spacer(Modifier.weight(1f))
                
                // Version footer
                Text(
                    "v1.0.0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = if (currentProfileId == null) "profiles" else "library",
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500)) },
            popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500)) },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500)) }
        ) {
            composable("profiles") {
                ProfileScreen(
                    viewModel = viewModel,
                    playerState = playerState,
                    onProfileSelected = { navController.navigate("library") { popUpTo(0) } },
                    onNavigateToNowPlaying = { navController.navigate("now_playing") }
                )
            }
            composable("library") {
                LibraryScreen(
                    viewModel = viewModel,
                    playerState = playerState,
                    onOpenDrawer = { openDrawer() },
                    onNavigateToNowPlaying = { navController.navigate("now_playing") },
                    onPlaySingle = onPlaySingle,
                    onPlayAll = onPlayAll,
                    onQueueItems = onQueueItems
                )
            }
            composable("settings") {
                SettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("now_playing") {
                NowPlayingScreen(
                    playerState = playerState,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenQueue = {
                        if (playerState.controller.mediaItemCount > 1) {
                            navController.navigate("queue")
                        } else {
                            navController.navigate("library") { popUpTo(0) }
                        }
                    }
                )
            }
            composable(
                "queue",
                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, animationSpec = tween(500)) },
                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(500)) },
                popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, animationSpec = tween(500)) },
                popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, animationSpec = tween(500)) }
            ) {
                QueueScreen(
                    playerState = playerState,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToNowPlaying = { 
                        navController.navigate("now_playing") { 
                           popUpTo("library") 
                        } 
                    },
                    onNavigateToLibrary = { navController.navigate("library") { popUpTo(0) } }
                )
            }
        }
    }
}
