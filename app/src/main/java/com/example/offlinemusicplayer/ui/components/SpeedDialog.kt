package com.example.offlinemusicplayer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.PlaybackParameters
import com.example.offlinemusicplayer.ui.state.PlayerState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpeedDialog(playerState: PlayerState, onDismiss: () -> Unit) {
    var speed by remember { mutableFloatStateOf(playerState.controller.playbackParameters.speed) }

    val applySpeed = { newSpeed: Float ->
        speed = newSpeed
        playerState.controller.playbackParameters = PlaybackParameters(newSpeed)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playback Speed") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                val presets = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f)
                
                FlowRow(modifier = Modifier.padding(vertical = 8.dp)) {
                    presets.forEach { presetSpeed ->
                        FilterChip(
                            selected = speed == presetSpeed,
                            onClick = { applySpeed(presetSpeed) },
                            label = { Text("${presetSpeed}x") },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(String.format("Custom Speed: %.2fx", speed), style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = speed,
                    onValueChange = { speed = it },
                    onValueChangeFinished = { applySpeed(speed) },
                    valueRange = 0.25f..3.0f,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
