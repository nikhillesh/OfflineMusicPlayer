package com.example.offlinemusicplayer.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.offlinemusicplayer.utils.EqualizerManager

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EqDialog(onDismiss: () -> Unit) {
    val eq = EqualizerManager.equalizer

    var activePreset by remember { mutableStateOf<Short?>(eq?.currentPreset) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Equalizer") },
        text = {
            if (eq == null) {
                Text("Equalizer not available on this device", style = MaterialTheme.typography.bodyLarge)
            } else {
                val bands = eq.numberOfBands
                val minLevel = eq.bandLevelRange[0]
                val maxLevel = eq.bandLevelRange[1]

                Column(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0 until bands) {
                        val bandId = i.toShort()
                        val freq = eq.getCenterFreq(bandId) / 1000 // in Hz
                        var sliderValue by remember(bandId, activePreset) { mutableFloatStateOf(eq.getBandLevel(bandId).toFloat()) }

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                if (freq >= 1000) "${freq / 1000}kHz" else "${freq}Hz",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.width(48.dp)
                            )
                            Slider(
                                value = sliderValue,
                                onValueChange = { newVal ->
                                    sliderValue = newVal
                                },
                                onValueChangeFinished = {
                                    try {
                                        eq.setBandLevel(bandId, sliderValue.toInt().toShort())
                                        activePreset = null // Manual change overrides preset
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                valueRange = minLevel.toFloat()..maxLevel.toFloat(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Presets", style = MaterialTheme.typography.titleSmall)
                    FlowRow(modifier = Modifier.padding(top = 8.dp)) {
                        FilterChip(
                            selected = activePreset == null,
                            onClick = {
                                activePreset = null
                                try {
                                    for(i in 0 until eq.numberOfBands) {
                                        eq.setBandLevel(i.toShort(), 0)
                                    }
                                } catch(e: Exception) {}
                            },
                            label = { Text("Custom") },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        val numPresets = eq.numberOfPresets
                        for (i in 0 until numPresets) {
                            val presetId = i.toShort()
                            val presetName = try { eq.getPresetName(presetId) } catch (e: Exception) { "Preset $i" }
                            FilterChip(
                                selected = activePreset == presetId,
                                onClick = {
                                    try {
                                        eq.usePreset(presetId)
                                        activePreset = presetId
                                    } catch (e: Exception) { e.printStackTrace() }
                                },
                                label = { Text(presetName) },
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
