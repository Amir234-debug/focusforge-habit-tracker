package com.amir.focusforge.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.amir.focusforge.data.*
import com.amir.focusforge.util.*
import com.amir.focusforge.ui.theme.*
import com.amir.focusforge.ui.components.*
import com.amir.focusforge.viewmodel.ForgeViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(d: Dashboard, vm: ForgeViewModel) {
    var confirm by remember { mutableStateOf(false) }
    val loaded = d.habits.any { it.sample }
    Page {
        Heading("Settings")
        Tile {
            Title("Timer durations")
            Caption("Changes apply to the next timer.")
            val p = d.preferences
            p.durations().forEachIndexed { index, minutes ->
                var value by remember(minutes) { mutableFloatStateOf(minutes.toFloat()) }
                Column {
                    Row {
                        Text(modes[index], Modifier.weight(1f))
                        Text("${value.roundToInt()} min", color = Mint)
                    }
                    val max = if (index == 0) 60 else 30
                    Slider(value, { value = it }, valueRange = 1f..max.toFloat(), steps = max - 2,
                        onValueChangeFinished = {
                            val n = value.roundToInt()
                            vm.settings(when (index) {
                                0 -> p.copy(focus = n)
                                1 -> p.copy(shortBreak = n)
                                else -> p.copy(longBreak = n)
                            })
                        })
                }
            }
        }
        Tile {
            Title("Local data")
            if (loaded) {
                Caption("Sample history loaded  ·  21 days", Mint)
            } else {
                Caption("Add six habits and 21 days of history alongside your own data.")
                Button({ vm.seed() }, Modifier.fillMaxWidth()) {
                    Text("Load Sample Habits & History")
                }
            }
            TextButton({ confirm = true }) { Text("Clear all data", color = MaterialTheme.colorScheme.error) }
        }
        Tile {
            Title("FocusForge   ·   1.0.0")
            Caption("Created by Amir Ejaz   /   Offline by design")
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Clear all data?") },
        text = { Text("Permanently delete all habits, check-ins and sessions, stop the timer and reset durations?") },
        confirmButton = { TextButton({ vm.clear(); confirm = false }) { Text("Clear everything") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancel") } })
}
